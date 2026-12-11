package com.leclowndu93150.thaumaturge.porting;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Option;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.JavaVisitor;
import org.openrewrite.java.MethodMatcher;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;

/**
 * Replaces each call that matches a method pattern with a template built from its receiver and arguments. A
 * constructor pattern ({@code Type <constructor>(..)}) replaces {@code new} expressions, whose templates use only
 * the arguments.
 */
public class ReplaceInvocation extends Recipe {
    private static final Pattern HOLE = Pattern.compile("\\{(select|\\d+)}");

    @Option(displayName = "Method pattern", description = "An OpenRewrite method pattern, such as `java.util.List getFirst()`.")
    private final String methodPattern;

    @Option(
            displayName = "Template",
            description = "Java code for the replacement. `{select}` is the receiver, or `this` when the call has none. `{0}`, `{1}` are the arguments.")
    private final String template;

    @Option(displayName = "Imports", description = "Types the template uses.", required = false)
    private final @Nullable List<String> imports;

    @Option(
            displayName = "Simple receiver only",
            description = "Skip calls whose receiver is not a variable or field, for templates that repeat `{select}`.",
            required = false)
    private final @Nullable Boolean simpleReceiverOnly;

    @JsonCreator
    public ReplaceInvocation(
            @JsonProperty("methodPattern") String methodPattern,
            @JsonProperty("template") String template,
            @JsonProperty("imports") @Nullable List<String> imports,
            @JsonProperty("simpleReceiverOnly") @Nullable Boolean simpleReceiverOnly) {
        this.methodPattern = methodPattern;
        this.template = template;
        this.imports = imports;
        this.simpleReceiverOnly = simpleReceiverOnly;
    }

    @Override
    public String getDisplayName() {
        return "Replace a method call with a template";
    }

    @Override
    public String getDescription() {
        return "Rewrites calls that match a method pattern into the given code.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        MethodMatcher matcher = new MethodMatcher(methodPattern, true);
        List<String> types = imports == null ? List.of() : imports;
        return new JavaVisitor<>() {
            @Override
            public J visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
                J j = super.visitMethodInvocation(method, ctx);
                if (!(j instanceof J.MethodInvocation m) || !matcher.matches(m)) {
                    return j;
                }
                if (Boolean.TRUE.equals(simpleReceiverOnly) && !isSimple(m.getSelect())) {
                    return m;
                }
                List<Object> parameters = new ArrayList<>();
                StringBuilder code = new StringBuilder();
                Matcher hole = HOLE.matcher(template);
                while (hole.find()) {
                    boolean select = hole.group(1).equals("select");
                    if (select && m.getSelect() == null) {
                        hole.appendReplacement(code, "this");
                        continue;
                    }
                    parameters.add(select ? m.getSelect() : m.getArguments().get(Integer.parseInt(hole.group(1))));
                    hole.appendReplacement(code, Matcher.quoteReplacement("#{any()}"));
                }
                hole.appendTail(code);
                types.forEach(type -> maybeAddImport(type, null, false));
                return JavaTemplate.builder(code.toString())
                        .imports(types.toArray(String[]::new))
                        .build()
                        .apply(updateCursor(m), m.getCoordinates().replace(), parameters.toArray());
            }

            @Override
            public J visitNewClass(J.NewClass newClass, ExecutionContext ctx) {
                J j = super.visitNewClass(newClass, ctx);
                if (!(j instanceof J.NewClass n) || n.getBody() != null || !matcher.matches(n)) {
                    return j;
                }
                List<Object> parameters = new ArrayList<>();
                StringBuilder code = new StringBuilder();
                Matcher hole = HOLE.matcher(template);
                while (hole.find()) {
                    parameters.add(n.getArguments().get(Integer.parseInt(hole.group(1))));
                    hole.appendReplacement(code, Matcher.quoteReplacement("#{any()}"));
                }
                hole.appendTail(code);
                types.forEach(type -> maybeAddImport(type, null, false));
                return JavaTemplate.builder(code.toString())
                        .imports(types.toArray(String[]::new))
                        .build()
                        .apply(updateCursor(n), n.getCoordinates().replace(), parameters.toArray());
            }
        };
    }

    private static boolean isSimple(@Nullable Expression select) {
        return select == null
                || select instanceof J.Identifier
                || (select instanceof J.FieldAccess access && isSimple(access.getTarget()));
    }
}
