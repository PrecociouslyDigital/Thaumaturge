package com.leclowndu93150.thaumaturge.porting;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.jspecify.annotations.Nullable;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Option;
import org.openrewrite.Recipe;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.MethodMatcher;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.Space;
import org.openrewrite.java.tree.Statement;
import org.openrewrite.marker.Markers;

/**
 * Removes a parameter from a method's overrides and the matching argument from its calls. A body that still reads
 * the parameter gets a local variable of the same name, set to the replacement expression.
 */
public class DropParameter extends Recipe {
    @Option(displayName = "Method pattern", description = "The 1.21.1 method, as an OpenRewrite method pattern.")
    private final String methodPattern;

    @Option(displayName = "Parameter index", description = "The parameter to drop, counting from 0.")
    private final int parameterIndex;

    @Option(displayName = "New method name", description = "The 1.20.1 name, when it differs.", required = false)
    private final @Nullable String newMethodName;

    @Option(displayName = "Make public", description = "Widen protected overrides to public.", required = false)
    private final @Nullable Boolean makePublic;

    @Option(
            displayName = "Replacement",
            description = "An expression for bodies that still read the dropped parameter.",
            required = false)
    private final @Nullable String replacement;

    @Option(displayName = "Imports", description = "Types the replacement uses.", required = false)
    private final @Nullable List<String> imports;

    @JsonCreator
    public DropParameter(
            @JsonProperty("methodPattern") String methodPattern,
            @JsonProperty("parameterIndex") int parameterIndex,
            @JsonProperty("newMethodName") @Nullable String newMethodName,
            @JsonProperty("makePublic") @Nullable Boolean makePublic,
            @JsonProperty("replacement") @Nullable String replacement,
            @JsonProperty("imports") @Nullable List<String> imports) {
        this.methodPattern = methodPattern;
        this.parameterIndex = parameterIndex;
        this.newMethodName = newMethodName;
        this.makePublic = makePublic;
        this.replacement = replacement;
        this.imports = imports;
    }

    @Override
    public String getDisplayName() {
        return "Drop a method parameter";
    }

    @Override
    public String getDescription() {
        return "Removes a parameter from overrides of a method and the argument from calls to it.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        MethodMatcher matcher = new MethodMatcher(methodPattern, true);
        List<String> types = imports == null ? List.of() : imports;
        return new JavaIsoVisitor<>() {
            @Override
            public J.MethodDeclaration visitMethodDeclaration(J.MethodDeclaration method, ExecutionContext ctx) {
                J.MethodDeclaration m = super.visitMethodDeclaration(method, ctx);
                if (m.getMethodType() == null
                        || !matcher.matches(m.getMethodType())
                        || m.getParameters().size() <= parameterIndex
                        || !(m.getParameters().get(parameterIndex) instanceof J.VariableDeclarations dropped)) {
                    return m;
                }
                String name = dropped.getVariables().get(0).getSimpleName();
                String type = dropped.getTypeExpression() == null
                        ? "var"
                        : dropped.getTypeExpression().printTrimmed(getCursor());
                List<Statement> parameters = new ArrayList<>(m.getParameters());
                parameters.remove(parameterIndex);
                if (parameters.isEmpty()) {
                    parameters.add(new J.Empty(Tree.randomId(), Space.EMPTY, Markers.EMPTY));
                } else if (parameterIndex == 0) {
                    parameters.set(0, parameters.get(0).withPrefix(Space.EMPTY));
                }
                m = m.withParameters(parameters).withMethodType(retype(m.getMethodType()));
                if (newMethodName != null) {
                    m = m.withName(m.getName().withSimpleName(newMethodName));
                }
                if (Boolean.TRUE.equals(makePublic)) {
                    m = m.withModifiers(ListUtils.map(m.getModifiers(), modifier ->
                            modifier.getType() == J.Modifier.Type.Protected
                                    ? modifier.withType(J.Modifier.Type.Public).withKeyword("public")
                                    : modifier));
                }
                if (replacement == null || m.getBody() == null || !reads(m.getBody(), name)) {
                    return m;
                }
                types.forEach(t -> maybeAddImport(t, null, false));
                return JavaTemplate.builder(type + " " + name + " = " + replacement + ";")
                        .imports(types.toArray(String[]::new))
                        .build()
                        .apply(updateCursor(m), m.getBody().getCoordinates().firstStatement());
            }

            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
                J.MethodInvocation m = super.visitMethodInvocation(method, ctx);
                if (!matcher.matches(m) || m.getArguments().size() <= parameterIndex) {
                    return m;
                }
                List<Expression> arguments = new ArrayList<>(m.getArguments());
                arguments.remove(parameterIndex);
                if (arguments.isEmpty()) {
                    arguments.add(new J.Empty(Tree.randomId(), Space.EMPTY, Markers.EMPTY));
                } else if (parameterIndex == 0) {
                    arguments.set(0, arguments.get(0).withPrefix(Space.EMPTY));
                }
                m = m.withArguments(arguments).withMethodType(retype(m.getMethodType()));
                return newMethodName == null ? m : m.withName(m.getName().withSimpleName(newMethodName));
            }
        };
    }

    private JavaType.@Nullable Method retype(JavaType.@Nullable Method type) {
        if (type == null) {
            return null;
        }
        List<String> names = new ArrayList<>(type.getParameterNames());
        List<JavaType> parameterTypes = new ArrayList<>(type.getParameterTypes());
        if (parameterIndex < names.size()) {
            names.remove(parameterIndex);
        }
        if (parameterIndex < parameterTypes.size()) {
            parameterTypes.remove(parameterIndex);
        }
        JavaType.Method retyped = type.withParameterNames(names).withParameterTypes(parameterTypes);
        return newMethodName == null ? retyped : retyped.withName(newMethodName);
    }

    private static boolean reads(J.Block body, String name) {
        AtomicBoolean found = new AtomicBoolean();
        new JavaIsoVisitor<AtomicBoolean>() {
            @Override
            public J.Identifier visitIdentifier(J.Identifier identifier, AtomicBoolean seen) {
                if (identifier.getSimpleName().equals(name)) {
                    seen.set(true);
                }
                return identifier;
            }
        }.visit(body, found);
        return found.get();
    }
}
