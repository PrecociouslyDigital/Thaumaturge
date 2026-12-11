package com.leclowndu93150.thaumaturge.porting;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.JavaVisitor;
import org.openrewrite.java.MethodMatcher;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;

/**
 * In 1.21 each addVertex call starts a new vertex. In 1.20.1 a vertex ends with endVertex(), so a statement that
 * builds a vertex with a chain starting at addVertex gets endVertex() at its end.
 */
public class VertexChainEnd extends Recipe {
    private static final MethodMatcher ADD_VERTEX = new MethodMatcher("com.mojang.blaze3d.vertex.VertexConsumer addVertex(..)", true);
    private static final MethodMatcher BULK_VERTEX = new MethodMatcher(
            "com.mojang.blaze3d.vertex.VertexConsumer addVertex(float, float, float, int, float, float, int, int, float, float, float)",
            true);

    @Override
    public String getDisplayName() {
        return "End vertex chains with endVertex()";
    }

    @Override
    public String getDescription() {
        return "Appends endVertex() to statements whose chain starts with VertexConsumer.addVertex.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaVisitor<>() {
            @Override
            public J visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
                J j = super.visitMethodInvocation(method, ctx);
                if (!(j instanceof J.MethodInvocation call)
                        || !(getCursor().getParentTreeCursor().getValue() instanceof J.Block)
                        || !startsWithAddVertex(call)) {
                    return j;
                }
                return JavaTemplate.builder("#{any()}.endVertex()")
                        .build()
                        .apply(getCursor(), call.getCoordinates().replace(), call);
            }
        };
    }

    private static boolean startsWithAddVertex(J.MethodInvocation call) {
        if (call.getSimpleName().equals("endVertex")) {
            return false;
        }
        Expression current = call;
        while (current instanceof J.MethodInvocation m) {
            if (ADD_VERTEX.matches(m)) {
                return !BULK_VERTEX.matches(m);
            }
            current = m.getSelect();
        }
        return false;
    }
}
