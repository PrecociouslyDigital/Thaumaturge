package com.leclowndu93150.thaumaturge.porting;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Option;
import org.openrewrite.Recipe;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.JavaVisitor;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.TypeUtils;
import org.openrewrite.marker.Marker;

/**
 * 1.21 tests stub and verify holder methods on mocks, as in {@code verify(chunk).setData(TYPE, value)} or
 * {@code when(level.getCapability(eq(CAP), any(), any()))}. Once the holder call becomes a static shim call, the test
 * mocks the shim instead (see HolderShimMocks in the 1.20.1 tests). This recipe moves {@code verify(holder)} out of the
 * shim call into a HolderShimMocks.verify call, wraps the holder in {@code eq()} when the other arguments are matchers,
 * shifts answer arguments past the holder, and sends clearInvocations through HolderShimMocks.
 */
public class MockedHolderShimCalls extends Recipe {
    private static final String SHIM_MOCKS = "com.leclowndu93150.thaumaturge.platform.HolderShimMocks";
    private static final String MATCHERS = "org.mockito.ArgumentMatchers";
    private static final Set<String> MATCHER_CLASSES =
            Set.of(MATCHERS, "org.mockito.Mockito", "org.mockito.AdditionalMatchers");

    @Option(displayName = "Shim classes", description = "Static classes whose methods take the holder first.")
    private final List<String> shimClasses;

    @JsonCreator
    public MockedHolderShimCalls(@JsonProperty("shimClasses") List<String> shimClasses) {
        this.shimClasses = shimClasses;
    }

    @Override
    public String getDisplayName() {
        return "Stub and verify static shim calls the way tests stubbed holder calls";
    }

    @Override
    public String getDescription() {
        return "Turns `Shim.method(verify(holder), ...)` into `HolderShimMocks.verify(Shim.class, () -> Shim.method(holder, ...))`, and wraps the holder in `eq()` next to matchers.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaVisitor<>() {
            @Override
            public J visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
                J j = super.visitMethodInvocation(method, ctx);
                if (!(j instanceof J.MethodInvocation m) || m.getArguments().isEmpty()) {
                    return j;
                }
                if (answersShimCall(m)) {
                    return m.withArguments(ListUtils.map(m.getArguments(), MockedHolderShimCalls::shiftArguments));
                }
                if (clearsInvocations(m)) {
                    maybeAddImport(SHIM_MOCKS, null, false);
                    maybeRemoveImport("org.mockito.Mockito.clearInvocations");
                    String holes = String.join(", ", Collections.nCopies(m.getArguments().size(), "#{any()}"));
                    return JavaTemplate.builder("HolderShimMocks.clearInvocations(" + holes + ")")
                            .imports(SHIM_MOCKS)
                            .build()
                            .apply(updateCursor(m), m.getCoordinates().replace(), m.getArguments().toArray());
                }
                String shim = shimName(m.getSelect());
                if (shim == null) {
                    return m;
                }
                List<Expression> arguments = m.getArguments();
                J.MethodInvocation verify = verifyCall(arguments.get(0));
                Expression holder = verify == null ? arguments.get(0) : verify.getArguments().get(0);
                boolean wrap = arguments.stream().skip(1).anyMatch(MockedHolderShimCalls::isMatcher)
                        && !isMatcher(holder);
                if (verify == null && !wrap) {
                    return m;
                }

                List<Object> parameters = new ArrayList<>();
                StringBuilder call = new StringBuilder(shim + "." + m.getSimpleName() + "(");
                call.append(wrap ? "ArgumentMatchers.eq(#{any()})" : "#{any()}");
                parameters.add(holder);
                for (Expression argument : arguments.subList(1, arguments.size())) {
                    call.append(", #{any()}");
                    parameters.add(argument);
                }
                call.append(")");

                String code;
                if (verify == null) {
                    code = call.toString();
                } else {
                    List<Object> outer = new ArrayList<>();
                    StringBuilder wrapper = new StringBuilder("HolderShimMocks.verify(");
                    if (verify.getSelect() != null) {
                        wrapper.append("#{any()}, ");
                        outer.add(verify.getSelect());
                    }
                    wrapper.append(shim).append(".class, () -> ").append(call);
                    outer.addAll(parameters);
                    if (verify.getArguments().size() > 1) {
                        wrapper.append(", #{any()}");
                        outer.add(verify.getArguments().get(1));
                    }
                    code = wrapper.append(")").toString();
                    parameters = outer;
                    maybeAddImport(SHIM_MOCKS, null, false);
                }
                if (wrap) {
                    maybeAddImport(MATCHERS, null, false);
                }
                String shimClass = shimClasses.stream()
                        .filter(name -> name.endsWith("." + shim))
                        .findFirst()
                        .orElseThrow();
                return JavaTemplate.builder(code)
                        .imports(shimClass, SHIM_MOCKS, MATCHERS)
                        .build()
                        .apply(updateCursor(m), m.getCoordinates().replace(), parameters.toArray());
            }
        };
    }

    /** Mockito.clearInvocations(mocks), which must also clear the shim calls made on those mocks. */
    private static boolean clearsInvocations(J.MethodInvocation m) {
        return m.getSimpleName().equals("clearInvocations")
                && m.getMethodType() != null
                && TypeUtils.isOfClassType(m.getMethodType().getDeclaringType(), "org.mockito.Mockito");
    }

    /** {@code when(Shim.m(holder, ...)).thenAnswer(call -> ...)}. */
    private boolean answersShimCall(J.MethodInvocation m) {
        return Set.of("thenAnswer", "then").contains(m.getSimpleName())
                && m.getSelect() instanceof J.MethodInvocation when
                && when.getSimpleName().equals("when")
                && when.getArguments().size() == 1
                && when.getArguments().get(0) instanceof J.MethodInvocation stubbed
                && shimName(stubbed.getSelect()) != null;
    }

    /**
     * The holder used to be the receiver and is now argument 0, so the answer's {@code call.getArgument(n)} moves to
     * {@code n + 1}. A marker keeps later cycles from moving it again.
     */
    private static Expression shiftArguments(Expression argument) {
        if (!(argument instanceof J.Lambda lambda)
                || lambda.getMarkers().findFirst(ArgumentsShifted.class).isPresent()
                || lambda.getParameters().getParameters().size() != 1
                || !(lambda.getParameters().getParameters().get(0) instanceof J.VariableDeclarations declarations
                        || lambda.getParameters().getParameters().get(0) instanceof J.Identifier)) {
            return argument;
        }
        J parameter = lambda.getParameters().getParameters().get(0);
        String name = parameter instanceof J.Identifier identifier
                ? identifier.getSimpleName()
                : ((J.VariableDeclarations) parameter).getVariables().get(0).getSimpleName();
        J.Lambda shifted = (J.Lambda) new JavaIsoVisitor<Integer>() {
            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation call, Integer p) {
                J.MethodInvocation c = super.visitMethodInvocation(call, p);
                if (c.getSimpleName().equals("getArgument")
                        && c.getSelect() instanceof J.Identifier select
                        && select.getSimpleName().equals(name)
                        && !c.getArguments().isEmpty()
                        && c.getArguments().get(0) instanceof J.Literal literal
                        && literal.getValue() instanceof Integer index) {
                    return c.withArguments(ListUtils.mapFirst(c.getArguments(), first -> literal
                            .withValue(index + 1)
                            .withValueSource(String.valueOf(index + 1))));
                }
                return c;
            }
        }.visitNonNull(lambda, 0);
        return shifted.withMarkers(shifted.getMarkers().add(new ArgumentsShifted(Tree.randomId())));
    }

    private record ArgumentsShifted(UUID id) implements Marker {
        @Override
        public ArgumentsShifted withId(UUID id) {
            return new ArgumentsShifted(id);
        }

        @Override
        public UUID getId() {
            return id;
        }
    }

    private @Nullable String shimName(@Nullable Expression select) {
        if (!(select instanceof J.Identifier identifier)) {
            return null;
        }
        return shimClasses.stream()
                .map(name -> name.substring(name.lastIndexOf('.') + 1))
                .filter(identifier.getSimpleName()::equals)
                .findFirst()
                .orElse(null);
    }

    /** Mockito.verify(holder[, mode]) or inOrder.verify(holder[, mode]). */
    private static J.@Nullable MethodInvocation verifyCall(Expression argument) {
        if (!(argument instanceof J.MethodInvocation call)
                || !call.getSimpleName().equals("verify")
                || call.getArguments().isEmpty()
                || call.getMethodType() == null) {
            return null;
        }
        JavaType.FullyQualified owner = call.getMethodType().getDeclaringType();
        boolean mockito = TypeUtils.isOfClassType(owner, "org.mockito.Mockito");
        boolean inOrder = TypeUtils.isAssignableTo("org.mockito.InOrder", owner);
        return mockito || inOrder ? call : null;
    }

    private static boolean isMatcher(Expression argument) {
        if (!(argument instanceof J.MethodInvocation call)) {
            return false;
        }
        if (call.getSelect() instanceof J.Identifier select && select.getSimpleName().equals("ArgumentMatchers")) {
            return true;
        }
        return call.getMethodType() != null
                && MATCHER_CLASSES.stream()
                        .anyMatch(owner -> TypeUtils.isOfClassType(call.getMethodType().getDeclaringType(), owner))
                && !Set.of("verify", "mock", "spy", "when", "inOrder", "times", "never", "atLeast", "atMost")
                        .contains(call.getSimpleName());
    }
}
