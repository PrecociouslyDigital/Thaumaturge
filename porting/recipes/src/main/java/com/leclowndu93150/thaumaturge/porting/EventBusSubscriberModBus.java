package com.leclowndu93150.thaumaturge.porting;

import static java.util.Collections.emptyList;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.Tree;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JLeftPadded;
import org.openrewrite.java.tree.Space;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.Statement;
import org.openrewrite.java.tree.TypeUtils;
import org.openrewrite.marker.Markers;

/**
 * NeoForge 21.1 sends each {@code @SubscribeEvent} method of an {@code @EventBusSubscriber} class to the bus its event
 * belongs to. Forge 47 sends the whole class to one bus, the game bus unless {@code bus} says otherwise. Classes whose
 * listeners all take mod bus events get {@code bus = EventBusSubscriber.Bus.MOD}.
 */
public class EventBusSubscriberModBus extends Recipe {
    private static final String SUBSCRIBER = "net.neoforged.fml.common.EventBusSubscriber";
    private static final String SUBSCRIBE_EVENT = "net.neoforged.bus.api.SubscribeEvent";
    private static final String MOD_BUS_EVENT = "net.neoforged.fml.event.IModBusEvent";

    @Override
    public String getDisplayName() {
        return "Put mod bus subscribers on the mod bus";
    }

    @Override
    public String getDescription() {
        return "Adds `bus = EventBusSubscriber.Bus.MOD` to `@EventBusSubscriber` classes whose listeners all take mod bus events.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.ClassDeclaration visitClassDeclaration(J.ClassDeclaration classDecl, ExecutionContext ctx) {
                J.ClassDeclaration c = super.visitClassDeclaration(classDecl, ctx);
                if (!allListenersOnModBus(c)) {
                    return c;
                }
                return c.withLeadingAnnotations(ListUtils.map(
                        c.getLeadingAnnotations(), a -> isSubscriber(a) && !hasBus(a) ? addModBus(a) : a));
            }
        };
    }

    private static J.Annotation addModBus(J.Annotation annotation) {
        List<Expression> arguments = new ArrayList<>();
        if (annotation.getArguments() != null) {
            annotation.getArguments().stream().filter(arg -> !(arg instanceof J.Empty)).forEach(arguments::add);
        }
        J.FieldAccess bus = new J.FieldAccess(
                Tree.randomId(),
                Space.EMPTY,
                Markers.EMPTY,
                identifier("EventBusSubscriber", Space.EMPTY).withType(annotation.getType()),
                JLeftPadded.build(identifier("Bus", Space.EMPTY)),
                null);
        J.FieldAccess mod = new J.FieldAccess(
                Tree.randomId(), Space.EMPTY, Markers.EMPTY, bus, JLeftPadded.build(identifier("MOD", Space.EMPTY)), null);
        arguments.add(new J.Assignment(
                Tree.randomId(),
                arguments.isEmpty() ? Space.EMPTY : Space.format(" "),
                Markers.EMPTY,
                identifier("bus", Space.EMPTY),
                new JLeftPadded<>(Space.format(" "), mod.withPrefix(Space.format(" ")), Markers.EMPTY),
                null));
        return annotation.withArguments(arguments);
    }

    private static J.Identifier identifier(String name, Space prefix) {
        return new J.Identifier(Tree.randomId(), prefix, Markers.EMPTY, emptyList(), name, null, null);
    }

    private static boolean isSubscriber(J.Annotation annotation) {
        return TypeUtils.isOfClassType(annotation.getType(), SUBSCRIBER);
    }

    private static boolean hasBus(J.Annotation annotation) {
        return annotation.getArguments() != null
                && annotation.getArguments().stream().anyMatch(arg -> arg instanceof J.Assignment assignment
                        && assignment.getVariable() instanceof J.Identifier name
                        && name.getSimpleName().equals("bus"));
    }

    private static boolean allListenersOnModBus(J.ClassDeclaration c) {
        if (c.getLeadingAnnotations().stream().noneMatch(EventBusSubscriberModBus::isSubscriber)) {
            return false;
        }
        List<JavaType> events = c.getBody().getStatements().stream()
                .filter(J.MethodDeclaration.class::isInstance)
                .map(J.MethodDeclaration.class::cast)
                .filter(m -> m.getLeadingAnnotations().stream()
                        .anyMatch(a -> TypeUtils.isOfClassType(a.getType(), SUBSCRIBE_EVENT)))
                .map(EventBusSubscriberModBus::eventType)
                .collect(Collectors.toList());
        return !events.isEmpty() && events.stream().allMatch(type -> TypeUtils.isAssignableTo(MOD_BUS_EVENT, type));
    }

    private static JavaType eventType(J.MethodDeclaration m) {
        Statement first = m.getParameters().get(0);
        return first instanceof J.VariableDeclarations param ? param.getType() : null;
    }
}
