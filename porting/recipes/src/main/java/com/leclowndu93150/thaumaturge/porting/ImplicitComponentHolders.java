package com.leclowndu93150.thaumaturge.porting;

import static java.util.Collections.emptyList;

import java.util.List;
import java.util.Set;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JContainer;
import org.openrewrite.java.tree.JRightPadded;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.Space;
import org.openrewrite.java.tree.Statement;
import org.openrewrite.java.tree.TypeTree;
import org.openrewrite.java.tree.TypeUtils;
import org.openrewrite.marker.Markers;

/**
 * 1.21 block entities override collectImplicitComponents, applyImplicitComponents and removeComponentsFromTag from
 * BlockEntity. 1.20.1's BlockEntity has none of them, so a block entity that overrides one implements the platform's
 * ImplicitComponents instead. The overrides become public, and their calls to vanilla's versions go away.
 */
public class ImplicitComponentHolders extends Recipe {
    private static final String BLOCK_ENTITY = "net.minecraft.world.level.block.entity.BlockEntity";
    private static final String HOLDER = "com.leclowndu93150.thaumaturge.platform.component.ImplicitComponents";
    private static final Set<String> HOOKS =
            Set.of("collectImplicitComponents", "applyImplicitComponents", "removeComponentsFromTag");

    @Override
    public String getDisplayName() {
        return "Move implicit component hooks onto ImplicitComponents";
    }

    @Override
    public String getDescription() {
        return "Adds ImplicitComponents to block entities that override the 1.21 implicit component hooks.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.ClassDeclaration visitClassDeclaration(J.ClassDeclaration classDecl, ExecutionContext ctx) {
                J.ClassDeclaration c = super.visitClassDeclaration(classDecl, ctx);
                if (!TypeUtils.isAssignableTo(BLOCK_ENTITY, c.getType()) || !declaresHook(c) || implementsHolder(c)) {
                    return c;
                }
                J.Identifier holder = new J.Identifier(
                        Tree.randomId(), Space.SINGLE_SPACE, Markers.EMPTY, emptyList(), "ImplicitComponents",
                        JavaType.ShallowClass.build(HOLDER), null);
                maybeAddImport(HOLDER, null, false);
                if (c.getImplements() == null) {
                    return c.getPadding().withImplements(JContainer.build(
                            Space.SINGLE_SPACE, List.of(JRightPadded.<TypeTree>build(holder)), Markers.EMPTY));
                }
                return c.withImplements(ListUtils.concat(c.getImplements(), holder));
            }

            @Override
            public J.MethodDeclaration visitMethodDeclaration(J.MethodDeclaration method, ExecutionContext ctx) {
                J.MethodDeclaration m = super.visitMethodDeclaration(method, ctx);
                if (!isHook(m)) {
                    return m;
                }
                m = m.withModifiers(ListUtils.map(m.getModifiers(), modifier -> modifier.getType() == J.Modifier.Type.Protected
                        ? modifier.withType(J.Modifier.Type.Public).withKeyword("public")
                        : modifier));
                if (m.getBody() == null) {
                    return m;
                }
                return m.withBody(m.getBody().withStatements(
                        ListUtils.map(m.getBody().getStatements(), statement -> callsVanillaHook(statement) ? null : statement)));
            }
        };
    }

    private static boolean declaresHook(J.ClassDeclaration c) {
        for (Statement statement : c.getBody().getStatements()) {
            if (statement instanceof J.MethodDeclaration method && isHook(method)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isHook(J.MethodDeclaration method) {
        return HOOKS.contains(method.getSimpleName()) && method.getParameters().size() == 1;
    }

    private static boolean implementsHolder(J.ClassDeclaration c) {
        return c.getImplements() != null
                && c.getImplements().stream().anyMatch(tree -> TypeUtils.isOfClassType(tree.getType(), HOLDER));
    }

    private static boolean callsVanillaHook(Statement statement) {
        if (!(statement instanceof J.MethodInvocation call)
                || !(call.getSelect() instanceof J.Identifier select)
                || !select.getSimpleName().equals("super")
                || !HOOKS.contains(call.getSimpleName())
                || call.getMethodType() == null) {
            return false;
        }
        return call.getMethodType().getDeclaringType().getFullyQualifiedName().startsWith("net.minecraft.");
    }
}
