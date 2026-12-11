package com.leclowndu93150.thaumaturge.porting;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.Space;
import org.openrewrite.java.tree.Statement;
import org.openrewrite.java.tree.TypeUtils;

/**
 * 1.21 blocks return a MapCodec from {@code codec()}. 1.20.1 blocks have no codec, so the override goes, and so does
 * the {@code CODEC} field when nothing else in the file reads it.
 */
public class BlockCodecRemoval extends Recipe {
    private static final String BLOCK = "net.minecraft.world.level.block.state.BlockBehaviour";
    private static final String MAP_CODEC = "com.mojang.serialization.MapCodec";

    @Override
    public String getDisplayName() {
        return "Remove block codecs";
    }

    @Override
    public String getDescription() {
        return "Deletes `codec()` overrides on blocks and the `CODEC` fields they return.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.ClassDeclaration visitClassDeclaration(J.ClassDeclaration classDecl, ExecutionContext ctx) {
                J.ClassDeclaration c = super.visitClassDeclaration(classDecl, ctx);
                if (!TypeUtils.isAssignableTo(BLOCK, c.getType())) {
                    return c;
                }
                J.Block body = remove(c.getBody(), BlockCodecRemoval::isCodecOverride);
                if (body == c.getBody()) {
                    return c;
                }
                J.ClassDeclaration withoutOverride = c.withBody(body);
                if (codecReads(withoutOverride) == 0) {
                    withoutOverride = withoutOverride.withBody(remove(body, BlockCodecRemoval::isCodecField));
                }
                maybeRemoveImport(MAP_CODEC);
                return withoutOverride;
            }
        };
    }

    /** The statement that becomes first takes the old first statement's spacing, so no blank line opens the class. */
    private static J.Block remove(J.Block body, Predicate<Statement> unwanted) {
        List<Statement> statements = body.getStatements();
        List<Statement> kept = ListUtils.map(statements, s -> unwanted.test(s) ? null : s);
        if (kept != statements && !kept.isEmpty() && unwanted.test(statements.get(0))) {
            Space first = statements.get(0).getPrefix().withComments(List.of());
            kept = ListUtils.mapFirst(kept, s -> s.withPrefix(first));
        }
        return body.withStatements(kept);
    }

    private static boolean isCodecOverride(Statement statement) {
        return statement instanceof J.MethodDeclaration m
                && m.getSimpleName().equals("codec")
                && m.getParameters().stream().allMatch(J.Empty.class::isInstance)
                && TypeUtils.isOfClassType(m.getReturnTypeExpression() == null ? null : m.getReturnTypeExpression().getType(), MAP_CODEC);
    }

    private static boolean isCodecField(Statement statement) {
        return statement instanceof J.VariableDeclarations v
                && v.getVariables().size() == 1
                && v.getVariables().get(0).getSimpleName().equals("CODEC")
                && TypeUtils.isOfClassType(v.getType(), MAP_CODEC);
    }

    /** Counts reads of CODEC outside its own declaration. */
    private static int codecReads(J.ClassDeclaration c) {
        AtomicInteger reads = new AtomicInteger();
        new JavaIsoVisitor<AtomicInteger>() {
            @Override
            public J.Identifier visitIdentifier(J.Identifier identifier, AtomicInteger count) {
                Object parent = getCursor().getParentTreeCursor().getValue();
                boolean declaration = parent instanceof J.VariableDeclarations.NamedVariable variable
                        && variable.getName() == identifier;
                if (identifier.getSimpleName().equals("CODEC") && !declaration) {
                    count.incrementAndGet();
                }
                return identifier;
            }
        }.visit(c, reads);
        return reads.get();
    }
}
