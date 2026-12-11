package com.leclowndu93150.thaumaturge.porting;

import java.util.Comparator;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.TypeTree;
import org.openrewrite.java.tree.TypeUtils;

/** NeoForge marks a cancellable event with the ICancellableEvent interface. Forge 47 uses the @Cancelable annotation. */
public class CancelableEvents extends Recipe {
    private static final String NEOFORGE = "net.neoforged.bus.api.ICancellableEvent";
    private static final String FORGE = "net.minecraftforge.eventbus.api.Cancelable";

    @Override
    public String getDisplayName() {
        return "Mark cancellable events with @Cancelable";
    }

    @Override
    public String getDescription() {
        return "Replaces `implements ICancellableEvent` with Forge's `@Cancelable`.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.ClassDeclaration visitClassDeclaration(J.ClassDeclaration classDecl, ExecutionContext ctx) {
                J.ClassDeclaration c = super.visitClassDeclaration(classDecl, ctx);
                if (c.getImplements() == null
                        || c.getImplements().stream().noneMatch(t -> TypeUtils.isOfClassType(t.getType(), NEOFORGE))) {
                    return c;
                }
                c = c.withImplements(ListUtils.map(c.getImplements(), (TypeTree t) ->
                        TypeUtils.isOfClassType(t.getType(), NEOFORGE) ? null : t));
                if (c.getImplements() != null && c.getImplements().isEmpty()) {
                    c = c.withImplements(null);
                }
                maybeRemoveImport(NEOFORGE);
                maybeAddImport(FORGE, null, false);
                return JavaTemplate.builder("@Cancelable")
                        .imports(FORGE)
                        .build()
                        .apply(updateCursor(c), c.getCoordinates().addAnnotation(Comparator.comparing(J.Annotation::getSimpleName)));
            }
        };
    }
}
