package com.leclowndu93150.thaumaturge.porting;

import static java.util.Collections.emptyList;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Option;
import org.openrewrite.Recipe;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.TypeTree;
import org.openrewrite.java.tree.TypeUtils;
import org.openrewrite.marker.Markers;

/**
 * Changes a supertype in the extends and implements clauses of declared types and of anonymous classes, and leaves
 * every other use of the old type alone. Mod recipes move to PortRecipe this way, while RecipeManager and the registries keep vanilla's Recipe.
 */
public class ChangeSupertype extends Recipe {
    @Option(displayName = "Old type", description = "The supertype to replace.")
    private final String oldType;

    @Option(displayName = "New type", description = "The supertype to use instead. It keeps the type arguments.")
    private final String newType;

    @JsonCreator
    public ChangeSupertype(@JsonProperty("oldType") String oldType, @JsonProperty("newType") String newType) {
        this.oldType = oldType;
        this.newType = newType;
    }

    @Override
    public String getDisplayName() {
        return "Change a supertype in declarations";
    }

    @Override
    public String getDescription() {
        return "Replaces a type in extends and implements clauses only.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        String simpleName = newType.substring(newType.lastIndexOf('.') + 1);
        return new JavaIsoVisitor<>() {
            @Override
            public J.ClassDeclaration visitClassDeclaration(J.ClassDeclaration classDecl, ExecutionContext ctx) {
                J.ClassDeclaration c = super.visitClassDeclaration(classDecl, ctx);
                J.ClassDeclaration changed = c.withImplements(ListUtils.map(c.getImplements(), this::replace));
                if (changed.getExtends() != null) {
                    changed = changed.withExtends(replace(changed.getExtends()));
                }
                if (changed != c) {
                    maybeAddImport(newType, null, false);
                }
                return changed;
            }

            @Override
            public J.NewClass visitNewClass(J.NewClass newClass, ExecutionContext ctx) {
                J.NewClass n = super.visitNewClass(newClass, ctx);
                if (n.getBody() == null || n.getClazz() == null) {
                    return n;
                }
                TypeTree replaced = replace(n.getClazz());
                if (replaced == n.getClazz()) {
                    return n;
                }
                maybeAddImport(newType, null, false);
                return n.withClazz(replaced);
            }

            private TypeTree replace(TypeTree tree) {
                if (!TypeUtils.isOfClassType(tree.getType(), oldType)) {
                    return tree;
                }
                J.Identifier name = new J.Identifier(
                        Tree.randomId(), org.openrewrite.java.tree.Space.EMPTY, Markers.EMPTY, emptyList(), simpleName,
                        JavaType.ShallowClass.build(newType), null);
                if (tree instanceof J.ParameterizedType parameterized) {
                    return parameterized.withClazz(name.withPrefix(parameterized.getClazz().getPrefix()))
                            .withType(JavaType.ShallowClass.build(newType));
                }
                return name.withPrefix(tree.getPrefix());
            }
        };
    }
}
