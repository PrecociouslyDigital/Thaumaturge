package com.leclowndu93150.thaumaturge.porting;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Option;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.TypeUtils;

/** Renames references to a field that 1.20.1 spells differently in the same class. Imports stay as they are. */
public class RenameField extends Recipe {
    @Option(displayName = "Owner", description = "The class that declares the field, with $ for nested classes.")
    private final String owner;

    @Option(displayName = "Old name", description = "The 1.21.1 field name.")
    private final String oldName;

    @Option(displayName = "New name", description = "The 1.20.1 field name.")
    private final String newName;

    @JsonCreator
    public RenameField(
            @JsonProperty("owner") String owner,
            @JsonProperty("oldName") String oldName,
            @JsonProperty("newName") String newName) {
        this.owner = owner;
        this.oldName = oldName;
        this.newName = newName;
    }

    @Override
    public String getDisplayName() {
        return "Rename a field reference";
    }

    @Override
    public String getDescription() {
        return "Renames references to a field of a class.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.Identifier visitIdentifier(J.Identifier identifier, ExecutionContext ctx) {
                J.Identifier i = super.visitIdentifier(identifier, ctx);
                JavaType.Variable field = i.getFieldType();
                if (field == null
                        || !i.getSimpleName().equals(oldName)
                        || !TypeUtils.isOfClassType(field.getOwner(), owner)) {
                    return i;
                }
                return i.withSimpleName(newName).withFieldType(field.withName(newName));
            }
        };
    }
}
