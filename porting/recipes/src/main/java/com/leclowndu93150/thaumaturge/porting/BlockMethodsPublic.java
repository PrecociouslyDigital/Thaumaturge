package com.leclowndu93150.thaumaturge.porting;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.Flag;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;

/** 1.21 made many block methods protected. 1.20.1 declares them public, so overrides must be public too. */
public class BlockMethodsPublic extends Recipe {
    private static final String BLOCK_PACKAGE = "net.minecraft.world.level.block";

    @Override
    public String getDisplayName() {
        return "Make block method overrides public";
    }

    @Override
    public String getDescription() {
        return "Widens protected overrides of vanilla block methods to public.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.MethodDeclaration visitMethodDeclaration(J.MethodDeclaration method, ExecutionContext ctx) {
                J.MethodDeclaration m = super.visitMethodDeclaration(method, ctx);
                if (!m.hasModifier(J.Modifier.Type.Protected) || !overridesVanillaBlockMethod(m.getMethodType())) {
                    return m;
                }
                return m.withModifiers(ListUtils.map(m.getModifiers(), modifier -> modifier.getType() == J.Modifier.Type.Protected
                        ? modifier.withType(J.Modifier.Type.Public).withKeyword("public")
                        : modifier));
            }
        };
    }

    private static boolean overridesVanillaBlockMethod(JavaType.Method method) {
        if (method == null) {
            return false;
        }
        for (JavaType.FullyQualified type = method.getDeclaringType().getSupertype();
                type != null;
                type = type.getSupertype()) {
            if (!type.getPackageName().startsWith(BLOCK_PACKAGE)) {
                continue;
            }
            for (JavaType.Method candidate : type.getMethods()) {
                if (candidate.getName().equals(method.getName())
                        && candidate.getParameterTypes().size() == method.getParameterTypes().size()
                        && candidate.hasFlags(Flag.Protected)) {
                    return true;
                }
            }
        }
        return false;
    }
}
