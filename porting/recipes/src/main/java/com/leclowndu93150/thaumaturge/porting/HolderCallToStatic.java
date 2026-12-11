package com.leclowndu93150.thaumaturge.porting;

import static java.util.Collections.emptyList;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Option;
import org.openrewrite.Recipe;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.Space;
import org.openrewrite.java.tree.TypeUtils;
import org.openrewrite.marker.Markers;

/**
 * Turns {@code holder.method(key, ...)} into {@code StaticClass.method(holder, key, ...)}. NeoForge adds methods such
 * as {@code getData} and {@code get(DataComponentType)} to vanilla classes. 1.20.1 classes lack them, so the shims
 * offer the same methods as statics that take the holder first.
 */
public class HolderCallToStatic extends Recipe {
    @Option(displayName = "Receiver types", description = "Rewrite calls on these types and their subtypes.")
    private final List<String> receiverTypes;

    @Option(displayName = "Method names", description = "Rewrite calls to these methods.")
    private final List<String> methodNames;

    @Option(displayName = "Key type", description = "Rewrite only when the first argument is this type, or a holder of it.")
    private final String keyType;

    @Option(displayName = "Static class", description = "The class that holds the static methods.")
    private final String staticClass;

    @Option(
            displayName = "Excluded constants",
            description = "Leave calls alone when the key is a constant of this class.",
            required = false)
    private final @Nullable String excludedConstantsOf;

    @JsonCreator
    public HolderCallToStatic(
            @JsonProperty("receiverTypes") List<String> receiverTypes,
            @JsonProperty("methodNames") List<String> methodNames,
            @JsonProperty("keyType") String keyType,
            @JsonProperty("staticClass") String staticClass,
            @JsonProperty("excludedConstantsOf") @Nullable String excludedConstantsOf) {
        this.receiverTypes = receiverTypes;
        this.methodNames = methodNames;
        this.keyType = keyType;
        this.staticClass = staticClass;
        this.excludedConstantsOf = excludedConstantsOf;
    }

    @Override
    public String getDisplayName() {
        return "Move holder calls to a static class";
    }

    @Override
    public String getDescription() {
        return "Turns `holder.method(key, ...)` into `StaticClass.method(holder, key, ...)`.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        String simpleName = staticClass.substring(staticClass.lastIndexOf('.') + 1);
        return new JavaIsoVisitor<>() {
            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
                J.MethodInvocation m = super.visitMethodInvocation(method, ctx);
                Expression holder = m.getSelect();
                if (holder == null
                        || !methodNames.contains(m.getSimpleName())
                        || receiverTypes.stream().noneMatch(type -> TypeUtils.isAssignableTo(type, holder.getType()))
                        || m.getArguments().isEmpty()
                        || !isKey(m.getArguments().get(0))) {
                    return m;
                }
                List<Expression> arguments = new ArrayList<>();
                arguments.add(holder.withPrefix(Space.EMPTY));
                for (Expression argument : m.getArguments()) {
                    arguments.add(argument.withPrefix(Space.format(" ")));
                }
                maybeAddImport(staticClass);
                return m.withSelect(new J.Identifier(
                                Tree.randomId(),
                                holder.getPrefix(),
                                Markers.EMPTY,
                                emptyList(),
                                simpleName,
                                JavaType.ShallowClass.build(staticClass),
                                null))
                        .withArguments(arguments)
                        .withMethodType(null);
            }
        };
    }

    private boolean isKey(Expression argument) {
        JavaType type = argument.getType();
        boolean key = TypeUtils.isAssignableTo(keyType, type)
                || (type instanceof JavaType.Parameterized parameterized
                        && parameterized.getTypeParameters().stream()
                                .anyMatch(parameter -> TypeUtils.isAssignableTo(keyType, parameter)));
        if (!key || excludedConstantsOf == null) {
            return key;
        }
        JavaType.Variable field = argument instanceof J.FieldAccess access
                ? access.getName().getFieldType()
                : argument instanceof J.Identifier identifier ? identifier.getFieldType() : null;
        return field == null || !TypeUtils.isOfClassType(field.getOwner(), excludedConstantsOf);
    }
}
