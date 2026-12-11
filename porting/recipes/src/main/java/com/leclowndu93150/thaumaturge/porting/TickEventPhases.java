package com.leclowndu93150.thaumaturge.porting;

import java.util.Map;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaParser;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JLeftPadded;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.Space;
import org.openrewrite.java.tree.TypeTree;
import org.openrewrite.java.tree.TypeUtils;
import org.openrewrite.marker.Markers;

/**
 * NeoForge splits each tick event into Pre and Post classes. Forge 47 has one {@code TickEvent} per kind with a
 * {@code phase} field, so a listener for {@code LevelTickEvent.Post} takes {@code TickEvent.LevelTickEvent} and returns
 * early unless the phase is END. Getters that became public fields, such as {@code getLevel()}, become field reads.
 */
public class TickEventPhases extends Recipe {
    private static final String TICK_EVENT = "net.minecraftforge.event.TickEvent";

    private record Target(String forgeName, String phase, Map<String, String> getterFields) {}

    private static final Map<String, Target> TARGETS = Map.ofEntries(
            Map.entry("net.neoforged.neoforge.event.tick.LevelTickEvent$Post",
                    new Target("LevelTickEvent", "END", Map.of("getLevel", "level"))),
            Map.entry("net.neoforged.neoforge.event.tick.LevelTickEvent$Pre",
                    new Target("LevelTickEvent", "START", Map.of("getLevel", "level"))),
            Map.entry("net.neoforged.neoforge.event.tick.PlayerTickEvent$Post",
                    new Target("PlayerTickEvent", "END", Map.of("getEntity", "player"))),
            Map.entry("net.neoforged.neoforge.event.tick.PlayerTickEvent$Pre",
                    new Target("PlayerTickEvent", "START", Map.of("getEntity", "player"))),
            Map.entry("net.neoforged.neoforge.event.tick.ServerTickEvent$Post",
                    new Target("ServerTickEvent", "END", Map.of())),
            Map.entry("net.neoforged.neoforge.event.tick.ServerTickEvent$Pre",
                    new Target("ServerTickEvent", "START", Map.of())),
            Map.entry("net.neoforged.neoforge.client.event.ClientTickEvent$Post",
                    new Target("ClientTickEvent", "END", Map.of())),
            Map.entry("net.neoforged.neoforge.client.event.ClientTickEvent$Pre",
                    new Target("ClientTickEvent", "START", Map.of())));

    @Override
    public String getDisplayName() {
        return "Use Forge tick events with a phase check";
    }

    @Override
    public String getDescription() {
        return "Turns NeoForge Pre and Post tick event listeners into Forge TickEvent listeners that check the phase.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.MethodDeclaration visitMethodDeclaration(J.MethodDeclaration method, ExecutionContext ctx) {
                J.MethodDeclaration m = super.visitMethodDeclaration(method, ctx);
                if (m.getBody() == null
                        || m.getParameters().size() != 1
                        || !(m.getParameters().get(0) instanceof J.VariableDeclarations param)) {
                    return m;
                }
                JavaType.FullyQualified type = TypeUtils.asFullyQualified(param.getType());
                Target target = type == null ? null : TARGETS.get(type.getFullyQualifiedName());
                if (target == null) {
                    return m;
                }
                String name = param.getVariables().get(0).getSimpleName();
                J.VariableDeclarations retyped = param.withTypeExpression(
                        TypeTree.<J.FieldAccess>build("TickEvent." + target.forgeName())
                                .withType(JavaType.ShallowClass.build(TICK_EVENT + "$" + target.forgeName()))
                                .withPrefix(param.getTypeExpression().getPrefix()));
                J.MethodDeclaration rewritten = m.withParameters(java.util.List.of(retyped))
                        .withBody((J.Block) new GetterToField(name, target.getterFields())
                                .visitNonNull(m.getBody(), ctx));
                maybeAddImport(TICK_EVENT);
                maybeRemoveImport(type.getOwningClass() == null ? type.getFullyQualifiedName() : type.getOwningClass().getFullyQualifiedName());
                return JavaTemplate.builder("if (" + name + ".phase != TickEvent.Phase." + target.phase() + ") {\n    return;\n}")
                        .imports(TICK_EVENT)
                        .javaParser(JavaParser.fromJavaVersion().dependsOn(
                                "package net.minecraftforge.event; public class TickEvent { public enum Phase { START, END } public Phase phase; }"))
                        .build()
                        .apply(updateCursor(rewritten), rewritten.getBody().getCoordinates().firstStatement());
            }
        };
    }

    private static final class GetterToField extends JavaIsoVisitor<ExecutionContext> {
        private final String eventName;
        private final Map<String, String> getterFields;

        GetterToField(String eventName, Map<String, String> getterFields) {
            this.eventName = eventName;
            this.getterFields = getterFields;
        }

        @Override
        public J visit(Tree tree, ExecutionContext ctx) {
            if (tree instanceof J.MethodInvocation call
                    && call.getSelect() instanceof J.Identifier select
                    && select.getSimpleName().equals(eventName)
                    && getterFields.containsKey(call.getSimpleName())
                    && call.getArguments().stream().allMatch(J.Empty.class::isInstance)) {
                return new J.FieldAccess(
                        Tree.randomId(),
                        call.getPrefix(),
                        Markers.EMPTY,
                        select.withPrefix(Space.EMPTY),
                        JLeftPadded.build(new J.Identifier(
                                Tree.randomId(),
                                Space.EMPTY,
                                Markers.EMPTY,
                                java.util.Collections.emptyList(),
                                getterFields.get(call.getSimpleName()),
                                null,
                                null)),
                        null);
            }
            return (J) super.visit(tree, ctx);
        }
    }
}
