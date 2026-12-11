package com.leclowndu93150.thaumaturge.porting;

import static java.util.Collections.emptyList;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Option;
import org.openrewrite.Recipe;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.TypeUtils;
import org.openrewrite.marker.Markers;

/** Reads static fields of one class through another class that declares the same names. */
public class ChangeStaticFieldOwner extends Recipe {
    @Option(displayName = "Old owner", description = "The class whose static fields are read.")
    private final String oldOwner;

    @Option(displayName = "New owner", description = "The class that offers the same fields.")
    private final String newOwner;

    @JsonCreator
    public ChangeStaticFieldOwner(
            @JsonProperty("oldOwner") String oldOwner, @JsonProperty("newOwner") String newOwner) {
        this.oldOwner = oldOwner;
        this.newOwner = newOwner;
    }

    @Override
    public String getDisplayName() {
        return "Read static fields through another class";
    }

    @Override
    public String getDescription() {
        return "Turns `OldOwner.FIELD` into `NewOwner.FIELD`.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        String simpleName = newOwner.substring(newOwner.lastIndexOf('.') + 1);
        return new JavaIsoVisitor<>() {
            @Override
            public J.FieldAccess visitFieldAccess(J.FieldAccess fieldAccess, ExecutionContext ctx) {
                J.FieldAccess f = super.visitFieldAccess(fieldAccess, ctx);
                JavaType.Variable field = f.getName().getFieldType();
                if (field == null
                        || !field.hasFlags(org.openrewrite.java.tree.Flag.Static)
                        || !TypeUtils.isOfClassType(field.getOwner(), oldOwner)
                        || !(f.getTarget() instanceof J.Identifier || f.getTarget() instanceof J.FieldAccess)
                        || !TypeUtils.isOfClassType(f.getTarget().getType(), oldOwner)) {
                    return f;
                }
                maybeAddImport(newOwner, null, false);
                return f.withTarget(new J.Identifier(
                        Tree.randomId(),
                        f.getTarget().getPrefix(),
                        Markers.EMPTY,
                        emptyList(),
                        simpleName,
                        JavaType.ShallowClass.build(newOwner),
                        null));
            }
        };
    }
}
