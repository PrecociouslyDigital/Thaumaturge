package com.leclowndu93150.thaumaturge.porting;

import java.util.List;
import org.jspecify.annotations.Nullable;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.JavaVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.Statement;

/**
 * 1.21 blocks override useItemOn and useWithoutItem. 1.20.1 blocks override use. The two methods stay as plain
 * methods, and the first class in a hierarchy that declares one gets a use override that calls
 * BlockInteractions.use. Calls to the vanilla defaults through super become the values those defaults return.
 */
public class BlockUseDispatch extends Recipe {
    private static final String BLOCK = "net.minecraft.world.level.block.state.BlockBehaviour";
    private static final String ITEM_USE = "useItemOn";
    private static final String NO_ITEM_USE = "useWithoutItem";
    private static final String DISPATCH = "com.leclowndu93150.thaumaturge.platform.world.BlockInteractions";
    private static final List<String> USE_TYPES = List.of(
            DISPATCH,
            "net.minecraft.core.BlockPos",
            "net.minecraft.world.InteractionHand",
            "net.minecraft.world.InteractionResult",
            "net.minecraft.world.entity.player.Player",
            "net.minecraft.world.level.Level",
            "net.minecraft.world.level.block.state.BlockState",
            "net.minecraft.world.phys.BlockHitResult");

    @Override
    public String getDisplayName() {
        return "Dispatch block use through BlockInteractions";
    }

    @Override
    public String getDescription() {
        return "Adds a 1.20.1 use override to blocks that override useItemOn or useWithoutItem.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.ClassDeclaration visitClassDeclaration(J.ClassDeclaration classDecl, ExecutionContext ctx) {
                J.ClassDeclaration c = super.visitClassDeclaration(classDecl, ctx);
                JavaType.FullyQualified type = c.getType();
                if (type == null || !isBlock(type)) {
                    return c;
                }
                boolean itemUseIsNew = declaresOverOnlyVanilla(c, type, ITEM_USE);
                boolean noItemUseIsNew = declaresOverOnlyVanilla(c, type, NO_ITEM_USE);
                boolean hasUse = c.getBody().getStatements().stream()
                        .anyMatch(s -> s instanceof J.MethodDeclaration m && m.getSimpleName().equals("use"));
                if ((!itemUseIsNew && !noItemUseIsNew) || hasUse) {
                    return c;
                }
                c = c.withBody(c.getBody().withStatements(ListUtils.map(c.getBody().getStatements(), s ->
                        isUseMethod(s, itemUseIsNew, noItemUseIsNew) ? withoutOverride((J.MethodDeclaration) s) : s)));
                c = (J.ClassDeclaration) new VanillaSuperCalls().visitNonNull(c, ctx, getCursor().getParentOrThrow());
                String itemUse = hasOwnOrModMethod(type, ITEM_USE) ? "this::useItemOn" : "BlockInteractions.DEFAULT_ITEM_USE";
                String noItemUse = hasOwnOrModMethod(type, NO_ITEM_USE)
                        ? "this::useWithoutItem"
                        : "BlockInteractions.DEFAULT_NO_ITEM_USE";
                USE_TYPES.forEach(t -> maybeAddImport(t, null, false));
                return JavaTemplate.builder("""
                                @Override
                                public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
                                    return BlockInteractions.use(%s, %s, state, level, pos, player, hand, hit);
                                }
                                """.formatted(itemUse, noItemUse))
                        .imports(USE_TYPES.toArray(String[]::new))
                        .build()
                        .apply(updateCursor(c), c.getBody().getCoordinates().lastStatement());
            }
        };
    }

    private static boolean isBlock(JavaType.FullyQualified type) {
        for (JavaType.FullyQualified t = type; t != null; t = t.getSupertype()) {
            if (t.getFullyQualifiedName().equals(BLOCK)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isUseMethod(Statement s, boolean itemUse, boolean noItemUse) {
        return s instanceof J.MethodDeclaration m
                && ((itemUse && m.getSimpleName().equals(ITEM_USE)) || (noItemUse && m.getSimpleName().equals(NO_ITEM_USE)));
    }

    private static J.MethodDeclaration withoutOverride(J.MethodDeclaration m) {
        J.MethodDeclaration stripped = m.withLeadingAnnotations(ListUtils.map(m.getLeadingAnnotations(), a ->
                a.getSimpleName().equals("Override") ? null : a));
        if (stripped.getLeadingAnnotations().isEmpty() && !m.getLeadingAnnotations().isEmpty()) {
            stripped = stripped.withModifiers(ListUtils.mapFirst(stripped.getModifiers(), mod ->
                    mod.withPrefix(m.getLeadingAnnotations().get(0).getPrefix())));
        }
        return stripped;
    }

    /** The class declares the method, and the nearest declaration above it is vanilla. */
    private static boolean declaresOverOnlyVanilla(J.ClassDeclaration c, JavaType.FullyQualified type, String name) {
        boolean declares = c.getBody().getStatements().stream()
                .anyMatch(s -> s instanceof J.MethodDeclaration m && m.getSimpleName().equals(name));
        JavaType.FullyQualified owner = nearestDeclaring(type.getSupertype(), name);
        return declares && owner != null && isVanilla(owner);
    }

    private static boolean hasOwnOrModMethod(JavaType.FullyQualified type, String name) {
        JavaType.FullyQualified owner = nearestDeclaring(type, name);
        return owner != null && !isVanilla(owner);
    }

    private static JavaType.@Nullable FullyQualified nearestDeclaring(JavaType.@Nullable FullyQualified type, String name) {
        for (JavaType.FullyQualified t = type; t != null; t = t.getSupertype()) {
            if (t.getMethods().stream().anyMatch(m -> m.getName().equals(name))) {
                return t;
            }
        }
        return null;
    }

    private static boolean isVanilla(JavaType.FullyQualified type) {
        return type.getPackageName().startsWith("net.minecraft.");
    }

    /**
     * super.useItemOn and super.useWithoutItem, where the super method is BlockBehaviour's default. The class already
     * imports both result types, because the two methods return them.
     */
    private static final class VanillaSuperCalls extends JavaVisitor<ExecutionContext> {
        @Override
        public J visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
            J j = super.visitMethodInvocation(method, ctx);
            if (!(j instanceof J.MethodInvocation m)
                    || !(m.getSelect() instanceof J.Identifier select)
                    || !select.getSimpleName().equals("super")
                    || m.getMethodType() == null
                    || !m.getMethodType().getDeclaringType().getFullyQualifiedName().equals(BLOCK)) {
                return j;
            }
            String value = switch (m.getSimpleName()) {
                case ITEM_USE -> "ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION";
                case NO_ITEM_USE -> "InteractionResult.PASS";
                default -> null;
            };
            if (value == null) {
                return j;
            }
            String type = "net.minecraft.world." + value.substring(0, value.indexOf('.'));
            return JavaTemplate.builder(value)
                    .imports(type)
                    .build()
                    .apply(getCursor(), m.getCoordinates().replace());
        }
    }
}
