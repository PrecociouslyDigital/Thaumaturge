package com.leclowndu93150.thaumaturge.porting;

import static java.util.Collections.emptyList;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.jspecify.annotations.Nullable;
import org.openrewrite.Cursor;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Option;
import org.openrewrite.Recipe;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.MethodMatcher;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.marker.Markers;

/**
 * Gives overrides of a method the parameter type 1.20.1 uses. A body that reads the old parameter gets a local of
 * the old name, built from the new parameter. Calls to the method convert the argument.
 */
public class ChangeParameterType extends Recipe {
    @Option(displayName = "Method pattern", description = "The 1.21.1 method, as an OpenRewrite method pattern.")
    private final String methodPattern;

    @Option(displayName = "Parameter index", description = "The parameter to change, counting from 0.")
    private final int parameterIndex;

    @Option(displayName = "New type", description = "The 1.20.1 parameter type.")
    private final String newType;

    @Option(displayName = "New name", description = "The name of the new parameter. Pick one that bodies do not already use.")
    private final String newName;

    @Option(displayName = "To old", description = "Builds the old value from `{param}`, the new parameter.")
    private final String toOld;

    @Option(displayName = "To new", description = "Builds the new argument from `{arg}`, the old one, at call sites.")
    private final String toNew;

    @Option(
            displayName = "Local type",
            description = "The type of the local that holds the old value, when it differs from the old parameter's.",
            required = false)
    private final @Nullable String localType;

    @Option(
            displayName = "Inline uses",
            description = "Wrap each use of the parameter in `toOld` and keep its name, for constructors that start with this() or super().",
            required = false)
    private final @Nullable Boolean inlineUses;

    @Option(displayName = "Imports", description = "Types the templates use.", required = false)
    private final @Nullable List<String> imports;

    @JsonCreator
    public ChangeParameterType(
            @JsonProperty("methodPattern") String methodPattern,
            @JsonProperty("parameterIndex") int parameterIndex,
            @JsonProperty("newType") String newType,
            @JsonProperty("newName") String newName,
            @JsonProperty("toOld") String toOld,
            @JsonProperty("toNew") String toNew,
            @JsonProperty("localType") @Nullable String localType,
            @JsonProperty("inlineUses") @Nullable Boolean inlineUses,
            @JsonProperty("imports") @Nullable List<String> imports) {
        this.methodPattern = methodPattern;
        this.parameterIndex = parameterIndex;
        this.newType = newType;
        this.newName = newName;
        this.toOld = toOld;
        this.toNew = toNew;
        this.localType = localType;
        this.inlineUses = inlineUses;
        this.imports = imports;
    }

    @Override
    public String getDisplayName() {
        return "Change a parameter type";
    }

    @Override
    public String getDescription() {
        return "Changes a parameter's type in overrides of a method and converts the argument at its calls.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        MethodMatcher matcher = new MethodMatcher(methodPattern, true);
        List<String> types = imports == null ? List.of() : imports;
        String simpleType = newType.substring(newType.lastIndexOf('.') + 1).replace('$', '.');
        return new JavaIsoVisitor<>() {
            @Override
            public J.MethodDeclaration visitMethodDeclaration(J.MethodDeclaration method, ExecutionContext ctx) {
                J.MethodDeclaration m = super.visitMethodDeclaration(method, ctx);
                if (m.getMethodType() == null
                        || !matcher.matches(m.getMethodType())
                        || m.getParameters().size() <= parameterIndex
                        || !(m.getParameters().get(parameterIndex) instanceof J.VariableDeclarations old)
                        || old.getTypeExpression() == null) {
                    return m;
                }
                String oldName = old.getVariables().get(0).getSimpleName();
                String declared = localType != null ? localType : old.getTypeExpression().printTrimmed(getCursor());
                String name = Boolean.TRUE.equals(inlineUses) ? oldName : newName;
                if (Boolean.TRUE.equals(inlineUses) && m.getBody() != null) {
                    types.forEach(t -> maybeAddImport(t, null, false));
                    m = m.withBody((J.Block) new WrapUses(oldName).visitNonNull(m.getBody(), ctx, getCursor()));
                } else if (m.getBody() != null && mentions(m.getBody(), oldName)) {
                    types.forEach(t -> maybeAddImport(t, null, false));
                    m = JavaTemplate.builder(declared + " " + oldName + " = " + toOld.replace("{param}", newName) + ";")
                            .imports(types.toArray(String[]::new))
                            .contextSensitive()
                            .build()
                            .apply(updateCursor(m), m.getBody().getCoordinates().firstStatement());
                }
                J.VariableDeclarations retyped = old.withTypeExpression(new J.Identifier(
                                Tree.randomId(),
                                old.getTypeExpression().getPrefix(),
                                Markers.EMPTY,
                                emptyList(),
                                simpleType,
                                JavaType.ShallowClass.build(newType),
                                null))
                        .withVariables(ListUtils.map(old.getVariables(), v -> v.withName(v.getName().withSimpleName(name))));
                maybeAddImport(newType, null, false);
                return m.withParameters(ListUtils.map(m.getParameters(), (i, p) -> i == parameterIndex ? retyped : p))
                        .withMethodType(retype(m.getMethodType()));
            }

            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
                J.MethodInvocation m = super.visitMethodInvocation(method, ctx);
                if (!matcher.matches(m) || m.getArguments().size() <= parameterIndex) {
                    return m;
                }
                J.MethodInvocation call = m.withMethodType(retype(m.getMethodType()));
                return call.withArguments(ListUtils.map(m.getArguments(), (i, arg) -> i != parameterIndex
                        ? arg
                        : JavaTemplate.builder(toNew.replace("{arg}", "#{any()}"))
                                .build()
                                .apply(new Cursor(new Cursor(getCursor(), call), arg), arg.getCoordinates().replace(), arg)));
            }
        };
    }

    /** The new parameter type, so that the method no longer matches the pattern on the next cycle. */
    private JavaType.@Nullable Method retype(JavaType.@Nullable Method type) {
        if (type == null || type.getParameterTypes().size() <= parameterIndex) {
            return type;
        }
        return type.withParameterTypes(ListUtils.map(
                type.getParameterTypes(), (i, t) -> i == parameterIndex ? JavaType.ShallowClass.build(newType) : t));
    }

    /** Wraps each read of the parameter, so the body keeps the old type. */
    private final class WrapUses extends org.openrewrite.java.JavaVisitor<ExecutionContext> {
        private final String name;

        WrapUses(String name) {
            this.name = name;
        }

        @Override
        public J visitIdentifier(J.Identifier identifier, ExecutionContext ctx) {
            Object parent = getCursor().getParentTreeCursor().getValue();
            boolean read = identifier.getSimpleName().equals(name)
                    && identifier.getFieldType() != null
                    && identifier.getFieldType().getOwner() instanceof JavaType.Method
                    && !(parent instanceof J.VariableDeclarations.NamedVariable)
                    && !(parent instanceof J.FieldAccess access && access.getName() == identifier)
                    && !(parent instanceof J.MethodInvocation call && call.getName() == identifier);
            if (!read) {
                return identifier;
            }
            return JavaTemplate.builder(toOld.replace("{param}", "#{any()}"))
                    .imports(imports == null ? new String[0] : imports.toArray(String[]::new))
                    .build()
                    .apply(getCursor(), identifier.getCoordinates().replace(), identifier);
        }
    }

    private static boolean mentions(J.Block body, String name) {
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
