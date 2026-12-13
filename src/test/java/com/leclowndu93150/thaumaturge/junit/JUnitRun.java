package com.leclowndu93150.thaumaturge.junit;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.junit.jupiter.engine.JupiterTestEngine;
import org.junit.platform.engine.DiscoverySelector;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.PostDiscoveryFilter;
import org.junit.platform.launcher.TagFilter;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherConfig;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

/**
 * Discovers the test classes in the compiled test output and runs them with the JUnit platform launcher. A client runs
 * only the {@link ClientTest} tests, and a server runs all the others.
 *
 * <p>System properties: thaumaturge.junit.classes is the test classes directory, thaumaturge.junit.report is the
 * TSV file to write, and thaumaturge.junit.include is an optional regular expression on class names.
 */
final class JUnitRun {
    private JUnitRun() {}

    record Summary(int classes, int passed, int failed, int skipped, List<String> failures) {
        boolean succeeded() {
            return failed == 0 && passed > 0;
        }

        String describe() {
            if (passed + failed == 0) {
                return "No JUnit tests ran from " + classes + " classes";
            }
            return failed + " of " + (passed + failed) + " JUnit tests failed, first: " + failures.get(0);
        }
    }

    static Summary run() {
        Path classes = Path.of(System.getProperty("thaumaturge.junit.classes"));
        Path report = Path.of(System.getProperty("thaumaturge.junit.report"));
        Pattern include = Pattern.compile(System.getProperty("thaumaturge.junit.include", ".*"));
        boolean client = FMLEnvironment.dist.isClient();
        Recorder recorder = new Recorder();
        List<DiscoverySelector> selectors = selectors(classes, include, client, recorder);
        PostDiscoveryFilter side =
                client ? TagFilter.includeTags(ClientTest.TAG) : TagFilter.excludeTags(ClientTest.TAG);
        LauncherFactory.create(config())
                .execute(
                        LauncherDiscoveryRequestBuilder.request()
                                .selectors(selectors)
                                .filters(side)
                                .configurationParameter("junit.jupiter.extensions.autodetection.enabled", "true")
                                .build(),
                        recorder);
        try {
            Files.createDirectories(report.getParent());
            Files.write(report, recorder.rows);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new Summary(
                selectors.size(), recorder.passed, recorder.failures.size(), recorder.skipped, recorder.failures);
    }

    /**
     * The game's class loaders hide the JUnit jars' service registrations, so the launcher gets its engine directly and
     * looks for nothing else.
     */
    private static LauncherConfig config() {
        return LauncherConfig.builder()
                .enableTestEngineAutoRegistration(false)
                .enableLauncherSessionListenerAutoRegistration(false)
                .enableLauncherDiscoveryListenerAutoRegistration(false)
                .enablePostDiscoveryFilterAutoRegistration(false)
                .enableTestExecutionListenerAutoRegistration(false)
                .addTestEngines(new JupiterTestEngine())
                .build();
    }

    /**
     * Selects each matching top-level test class. A server skips classes marked {@link ClientTest} before it resolves
     * their members. A class that cannot load gets an "unloadable" row and counts as a failure.
     */
    private static List<DiscoverySelector> selectors(Path classes, Pattern include, boolean client, Recorder recorder) {
        try (Stream<Path> files = Files.walk(classes)) {
            List<DiscoverySelector> selectors = new ArrayList<>();
            for (Path file : files.filter(f -> f.toString().endsWith(".class")).toList()) {
                String name =
                        classes.relativize(file).toString().replace('/', '.').replaceAll("\\.class$", "");
                if (name.contains("$")
                        || name.startsWith(JUnitRun.class.getPackageName() + ".")
                        || !include.matcher(name).find()) {
                    continue;
                }
                try {
                    Class<?> testClass = Class.forName(name, false, JUnitRun.class.getClassLoader());
                    if (!client && testClass.isAnnotationPresent(ClientTest.class)) {
                        continue;
                    }
                    resolveMembers(testClass);
                    selectors.add(selectClass(testClass));
                } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
                    String cause = e.getClass().getName() + ": "
                            + String.valueOf(e.getMessage()).replace('\t', ' ');
                    recorder.failures.add(name + " " + cause);
                    recorder.rows.add(
                            String.join("\t", "ClassSource [className = '" + name + "']", "", "unloadable", cause));
                }
            }
            return selectors;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** JUnit reflects on every member and nested class, which loads the classes their signatures name. */
    private static void resolveMembers(Class<?> type) {
        type.getDeclaredMethods();
        type.getDeclaredFields();
        type.getDeclaredConstructors();
        for (Class<?> nested : type.getDeclaredClasses()) {
            resolveMembers(nested);
        }
    }

    /**
     * Writes one TSV row per test: class, display name, status, and for a failure its first line and where it came
     * from.
     */
    private static final class Recorder implements TestExecutionListener {
        final List<String> rows = new ArrayList<>();
        final List<String> failures = new ArrayList<>();
        int passed;
        int skipped;

        @Override
        public void executionSkipped(TestIdentifier test, String reason) {
            if (test.isTest()) {
                skipped++;
                rows.add(row(test, "skipped", reason));
            }
        }

        @Override
        public void executionFinished(TestIdentifier test, TestExecutionResult result) {
            if (!test.isTest() && result.getStatus() == TestExecutionResult.Status.SUCCESSFUL) {
                return;
            }
            String cause = result.getThrowable().map(Recorder::firstLine).orElse("");
            if (result.getStatus() == TestExecutionResult.Status.SUCCESSFUL) {
                passed++;
                rows.add(row(test, "passed", ""));
            } else {
                failures.add(test.getUniqueId() + " " + cause);
                rows.add(row(
                        test,
                        "failed",
                        cause,
                        result.getThrowable().map(Recorder::where).orElse("")));
            }
        }

        private static String firstLine(Throwable t) {
            return t.getClass().getName() + ": "
                    + String.valueOf(t.getMessage()).lines().findFirst().orElse("");
        }

        /** The root cause, and the first stack frames in the mod's own code, so failures can be grouped by cause. */
        private static String where(Throwable t) {
            Throwable root = t;
            while (root.getCause() != null && root.getCause() != root) {
                root = root.getCause();
            }
            String message = String.valueOf(t.getMessage()).replaceAll("\\s+", " ");
            List<String> frames = Stream.of(root.getStackTrace())
                    .filter(frame -> frame.getClassName().startsWith("com.leclowndu93150."))
                    .map(frame -> frame.getClassName() + "." + frame.getMethodName() + ":" + frame.getLineNumber())
                    .limit(3)
                    .toList();
            return String.join(
                    " | ",
                    message.substring(0, Math.min(message.length(), 1500)),
                    root == t ? "" : firstLine(root),
                    String.join(" < ", frames));
        }

        private static String row(TestIdentifier test, String status, String... detail) {
            String source = test.getSource().map(Object::toString).orElse("");
            List<String> columns = new ArrayList<>(List.of(source, test.getDisplayName(), status));
            for (String part : detail) {
                columns.add(part.replace('\t', ' ').replace('\n', ' '));
            }
            return String.join("\t", columns);
        }
    }
}
