package com.leclowndu93150.thaumaturge.porting;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.openrewrite.Cursor;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Option;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.JavaVisitor;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.TypeTree;
import org.openrewrite.java.tree.TypeUtils;

/**
 * 1.21 passes some registry entries around as Holder&lt;E&gt;, where 1.20.1 passes E itself: MobEffect, Attribute and
 * ArmorMaterial. Holder&lt;E&gt; types become E, value() on a plain Holder&lt;E&gt; goes away, and a DeferredHolder&lt;E, ?&gt;
 * gets value() wherever 1.21 expected a Holder&lt;E&gt;.
 */
public class UnwrapHolder extends Recipe {
    private static final String HOLDER = "net.minecraft.core.Holder";

    @Option(displayName = "Element type", description = "The registry element type, such as net.minecraft.world.effect.MobEffect.")
    private final String elementType;

    @JsonCreator
    public UnwrapHolder(@JsonProperty("elementType") String elementType) {
        this.elementType = elementType;
    }

    @Override
    public String getDisplayName() {
        return "Use registry entries in place of their holders";
    }

    @Override
    public String getDescription() {
        return "Replaces Holder<E> with E for one element type.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaVisitor<>() {
            @Override
            public J visitParameterizedType(J.ParameterizedType type, ExecutionContext ctx) {
                J j = super.visitParameterizedType(type, ctx);
                if (j instanceof J.ParameterizedType p
                        && isPlainHolder(p.getType())
                        && p.getTypeParameters() != null
                        && p.getTypeParameters().size() == 1
                        && p.getTypeParameters().get(0) instanceof TypeTree element) {
                    return element.withPrefix(p.getPrefix());
                }
                return j;
            }

            @Override
            public J visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
                J j = super.visitMethodInvocation(method, ctx);
                if (!(j instanceof J.MethodInvocation m)) {
                    return j;
                }
                if (m.getSimpleName().equals("value")
                        && m.getSelect() != null
                        && isPlainHolder(m.getSelect().getType())
                        && m.getArguments().stream().allMatch(J.Empty.class::isInstance)) {
                    return m.getSelect().withPrefix(m.getPrefix());
                }
                return withUnwrappedArguments(m, m.getMethodType(), ctx);
            }

            @Override
            public J visitNewClass(J.NewClass newClass, ExecutionContext ctx) {
                J j = super.visitNewClass(newClass, ctx);
                if (!(j instanceof J.NewClass n) || n.getConstructorType() == null) {
                    return j;
                }
                List<JavaType> parameters = n.getConstructorType().getParameterTypes();
                return n.withArguments(ListUtils.map(n.getArguments(), (i, arg) ->
                        i < parameters.size() && isPlainHolder(parameters.get(i)) ? unwrapped(arg, ctx) : arg));
            }

            @Override
            public J visitVariable(J.VariableDeclarations.NamedVariable variable, ExecutionContext ctx) {
                J j = super.visitVariable(variable, ctx);
                if (j instanceof J.VariableDeclarations.NamedVariable v
                        && v.getInitializer() != null
                        && v.getVariableType() != null
                        && isPlainHolder(v.getVariableType().getType())) {
                    return v.withInitializer(unwrapped(v.getInitializer(), ctx));
                }
                return j;
            }

            @Override
            public J visitAssignment(J.Assignment assignment, ExecutionContext ctx) {
                J j = super.visitAssignment(assignment, ctx);
                if (j instanceof J.Assignment a && isPlainHolder(a.getVariable().getType())) {
                    return a.withAssignment(unwrapped(a.getAssignment(), ctx));
                }
                return j;
            }

            @Override
            public J visitReturn(J.Return ret, ExecutionContext ctx) {
                J j = super.visitReturn(ret, ctx);
                if (!(j instanceof J.Return r) || r.getExpression() == null) {
                    return j;
                }
                J.MethodDeclaration enclosing = getCursor().firstEnclosing(J.MethodDeclaration.class);
                if (enclosing != null
                        && enclosing.getMethodType() != null
                        && isPlainHolder(enclosing.getMethodType().getReturnType())) {
                    return r.withExpression(unwrapped(r.getExpression(), ctx));
                }
                return j;
            }

            @Override
            public J visitBinary(J.Binary binary, ExecutionContext ctx) {
                J j = super.visitBinary(binary, ctx);
                if (!(j instanceof J.Binary b)
                        || (b.getOperator() != J.Binary.Type.Equal && b.getOperator() != J.Binary.Type.NotEqual)) {
                    return j;
                }
                return b.withLeft(unwrapped(b.getLeft(), ctx)).withRight(unwrapped(b.getRight(), ctx));
            }

            private J.MethodInvocation withUnwrappedArguments(
                    J.MethodInvocation m, JavaType.@Nullable Method type, ExecutionContext ctx) {
                if (type == null) {
                    return m;
                }
                List<JavaType> parameters = type.getParameterTypes();
                return m.withArguments(ListUtils.map(m.getArguments(), (i, arg) ->
                        i < parameters.size() && isPlainHolder(parameters.get(i)) ? unwrapped(arg, ctx) : arg));
            }

            /** A DeferredHolder or other Holder subtype becomes holder.value(). Anything else stays. */
            private Expression unwrapped(Expression expression, ExecutionContext ctx) {
                if (!isHolderSubtype(expression.getType())) {
                    return expression;
                }
                return JavaTemplate.builder("#{any()}.value()")
                        .build()
                        .apply(new Cursor(getCursor(), expression), expression.getCoordinates().replace(), expression);
            }
        };
    }

    /** Holder&lt;E&gt; itself, as vanilla 1.21 declares it in signatures. */
    private boolean isPlainHolder(@Nullable JavaType type) {
        return type instanceof JavaType.Parameterized p
                && p.getFullyQualifiedName().equals(HOLDER)
                && p.getTypeParameters().size() == 1
                && TypeUtils.isOfClassType(p.getTypeParameters().get(0), elementType);
    }

    /** A class that implements Holder&lt;E&gt;, such as DeferredHolder&lt;E, X&gt;. */
    private boolean isHolderSubtype(@Nullable JavaType type) {
        JavaType.FullyQualified fq = TypeUtils.asFullyQualified(type);
        if (fq == null || fq.getFullyQualifiedName().equals(HOLDER) || !TypeUtils.isAssignableTo(HOLDER, fq)) {
            return false;
        }
        return type instanceof JavaType.Parameterized p
                && !p.getTypeParameters().isEmpty()
                && TypeUtils.isOfClassType(p.getTypeParameters().get(0), elementType);
    }
}
