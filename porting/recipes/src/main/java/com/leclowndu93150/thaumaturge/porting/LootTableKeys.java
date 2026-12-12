package com.leclowndu93150.thaumaturge.porting;

import static java.util.Collections.emptyList;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.JavaVisitor;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.TypeUtils;
import org.openrewrite.marker.Markers;

/**
 * 1.21 names loot tables with ResourceKey&lt;LootTable&gt; in the LOOT_TABLE registry. 1.20.1 has no loot table registry
 * and names them with a ResourceLocation, as BuiltInLootTables and Mob.getDefaultLootTable do.
 */
public class LootTableKeys extends Recipe {
    private static final String RESOURCE_KEY = "net.minecraft.resources.ResourceKey";
    private static final String RESOURCE_LOCATION = "net.minecraft.resources.ResourceLocation";
    private static final String LOOT_TABLE = "net.minecraft.world.level.storage.loot.LootTable";
    private static final String REGISTRIES = "net.minecraft.core.registries.Registries";

    @Override
    public String getDisplayName() {
        return "Name loot tables with ResourceLocation";
    }

    @Override
    public String getDescription() {
        return "Turns ResourceKey<LootTable> into ResourceLocation and drops the LOOT_TABLE registry wrapping.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaVisitor<>() {
            @Override
            public J visitParameterizedType(J.ParameterizedType type, ExecutionContext ctx) {
                J visited = super.visitParameterizedType(type, ctx);
                if (!(visited instanceof J.ParameterizedType parameterized) || !isLootKey(parameterized.getType())) {
                    return visited;
                }
                maybeAddImport(RESOURCE_LOCATION, null, false);
                maybeRemoveImport(RESOURCE_KEY);
                maybeRemoveImport(LOOT_TABLE);
                return new J.Identifier(
                        Tree.randomId(), parameterized.getPrefix(), Markers.EMPTY, emptyList(), "ResourceLocation",
                        JavaType.ShallowClass.build(RESOURCE_LOCATION), null);
            }

            @Override
            public J visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
                J visited = super.visitMethodInvocation(method, ctx);
                if (!(visited instanceof J.MethodInvocation m)) {
                    return visited;
                }
                if (isStaticOnResourceKey(m, "create") && m.getArguments().size() == 2 && isLootRegistry(m.getArguments().get(0))) {
                    maybeRemoveImport(REGISTRIES);
                    maybeRemoveImport(RESOURCE_KEY);
                    return m.getArguments().get(1).withPrefix(m.getPrefix());
                }
                if (isStaticOnResourceKey(m, "codec") && m.getArguments().size() == 1 && isLootRegistry(m.getArguments().get(0))) {
                    maybeRemoveImport(REGISTRIES);
                    maybeRemoveImport(RESOURCE_KEY);
                    maybeAddImport(RESOURCE_LOCATION, null, false);
                    return JavaTemplate.builder("ResourceLocation.CODEC")
                            .imports(RESOURCE_LOCATION)
                            .build()
                            .apply(getCursor(), m.getCoordinates().replace());
                }
                if (m.getSimpleName().equals("location")
                        && m.getArguments().stream().allMatch(a -> a instanceof J.Empty)
                        && m.getSelect() != null
                        && isLootKey(m.getSelect().getType())) {
                    return m.getSelect().withPrefix(m.getPrefix());
                }
                return m;
            }
        };
    }

    private static boolean isStaticOnResourceKey(J.MethodInvocation m, String name) {
        return m.getSimpleName().equals(name)
                && m.getMethodType() != null
                && TypeUtils.isOfClassType(m.getMethodType().getDeclaringType(), RESOURCE_KEY);
    }

    private static boolean isLootRegistry(Expression argument) {
        String name = argument instanceof J.FieldAccess access
                ? access.getSimpleName()
                : argument instanceof J.Identifier identifier ? identifier.getSimpleName() : "";
        return name.equals("LOOT_TABLE")
                && (argument.getType() == null || TypeUtils.isOfClassType(argument.getType(), RESOURCE_KEY));
    }

    private static boolean isLootKey(JavaType type) {
        return type instanceof JavaType.Parameterized parameterized
                && TypeUtils.isOfClassType(parameterized, RESOURCE_KEY)
                && parameterized.getTypeParameters().size() == 1
                && TypeUtils.isOfClassType(parameterized.getTypeParameters().get(0), LOOT_TABLE);
    }
}
