package com.leclowndu93150.thaumaturge.porting;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.stream.Collectors;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;

/**
 * 1.21 made many block methods protected that 1.20.1 declares public, so their overrides must be public again.
 * block-public-methods.txt lists them; porting/block-access.py generates it from the two Minecraft jars.
 */
public class BlockMethodsPublic extends Recipe {
    private static final String VANILLA_BLOCKS = "net.minecraft.world.level.block";
    private static final Set<String> PUBLIC_IN_1_20_1 = readTable();

    @Override
    public String getDisplayName() {
        return "Make block method overrides public";
    }

    @Override
    public String getDescription() {
        return "Widens protected overrides of vanilla block methods that 1.20.1 declares public.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.MethodDeclaration visitMethodDeclaration(J.MethodDeclaration method, ExecutionContext ctx) {
                J.MethodDeclaration m = super.visitMethodDeclaration(method, ctx);
                if (!m.hasModifier(J.Modifier.Type.Protected) || !publicIn1201(m.getMethodType())) {
                    return m;
                }
                return m.withModifiers(ListUtils.map(m.getModifiers(), modifier -> modifier.getType() == J.Modifier.Type.Protected
                        ? modifier.withType(J.Modifier.Type.Public).withKeyword("public")
                        : modifier));
            }
        };
    }

    private static boolean publicIn1201(JavaType.Method method) {
        if (method == null) {
            return false;
        }
        for (JavaType.FullyQualified type = method.getDeclaringType().getSupertype();
                type != null;
                type = type.getSupertype()) {
            if (type.getPackageName().startsWith(VANILLA_BLOCKS)) {
                return PUBLIC_IN_1_20_1.contains(
                        type.getFullyQualifiedName() + "#" + method.getName() + "/" + method.getParameterTypes().size());
            }
        }
        return false;
    }

    private static Set<String> readTable() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                BlockMethodsPublic.class.getResourceAsStream("block-public-methods.txt"), StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.toUnmodifiableSet());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
