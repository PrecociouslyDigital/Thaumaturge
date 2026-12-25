package com.leclowndu93150.thaumaturge.porting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaVisitor;
import org.openrewrite.java.MethodMatcher;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.Space;

/**
 * 1.20.1 silently skips a vertex element that arrives out of order, and endVertex() then throws. 1.21 takes any order.
 *
 * <p>The recipe guesses the vertex format from the chain. The mod's formats with a normal store color before uv, and its
 * other textured formats store uv before color.
 */
public class VertexElementOrder extends Recipe {
    private static final MethodMatcher ADD_VERTEX = new MethodMatcher("com.mojang.blaze3d.vertex.VertexConsumer addVertex(..)", true);
    private static final Map<String, Element> ELEMENTS = Map.of(
            "setColor", Element.COLOR,
            "setWhiteAlpha", Element.COLOR,
            "setUv", Element.UV,
            "setOverlay", Element.OVERLAY,
            "setUv1", Element.OVERLAY,
            "setLight", Element.LIGHT,
            "setUv2", Element.LIGHT,
            "setNormal", Element.NORMAL);
    private static final List<Element> WITH_NORMAL =
            List.of(Element.COLOR, Element.UV, Element.OVERLAY, Element.LIGHT, Element.NORMAL);
    private static final List<Element> WITHOUT_NORMAL =
            List.of(Element.UV, Element.COLOR, Element.OVERLAY, Element.LIGHT);

    private enum Element {
        COLOR,
        UV,
        OVERLAY,
        LIGHT,
        NORMAL
    }

    @Override
    public String getDisplayName() {
        return "Put vertex elements in format order";
    }

    @Override
    public String getDescription() {
        return "Sorts the calls of VertexConsumer.addVertex chains into the order their vertex format stores them.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaVisitor<>() {
            @Override
            public J visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
                J j = super.visitMethodInvocation(method, ctx);
                return j instanceof J.MethodInvocation call ? inFormatOrder(call) : j;
            }
        };
    }

    private static J.MethodInvocation inFormatOrder(J.MethodInvocation chain) {
        List<J.MethodInvocation> elements = new ArrayList<>();
        Expression current = chain;
        while (current instanceof J.MethodInvocation call && ELEMENTS.containsKey(call.getSimpleName())) {
            elements.add(0, call);
            current = call.getSelect();
        }
        if (!(current instanceof J.MethodInvocation start) || !ADD_VERTEX.matches(start)) {
            return chain;
        }
        List<Element> format = elements.stream().anyMatch(call -> element(call) == Element.NORMAL) ? WITH_NORMAL : WITHOUT_NORMAL;
        List<J.MethodInvocation> ordered = elements.stream()
                .sorted(Comparator.comparing(call -> format.indexOf(element(call))))
                .toList();
        if (ordered.equals(elements)) {
            return chain;
        }
        J.MethodInvocation rebuilt = start;
        for (J.MethodInvocation call : ordered) {
            rebuilt = call.withSelect(rebuilt).withPrefix(Space.EMPTY);
        }
        return rebuilt.withPrefix(chain.getPrefix());
    }

    private static Element element(J.MethodInvocation call) {
        return ELEMENTS.get(call.getSimpleName());
    }
}
