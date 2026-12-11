package com.leclowndu93150.thaumaturge.porting;

import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;

import java.util.ArrayList;
import java.util.List;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JLeftPadded;
import org.openrewrite.java.tree.Space;
import org.openrewrite.java.tree.Statement;
import org.openrewrite.java.tree.TypeUtils;
import org.openrewrite.marker.Markers;

/**
 * 1.21 entities declare synched data through a builder parameter. 1.20.1 entities call {@code this.entityData.define}
 * from a parameterless {@code defineSynchedData()}.
 */
public class DefineSynchedDataWithoutBuilder extends Recipe {
    private static final String BUILDER = "net.minecraft.network.syncher.SynchedEntityData$Builder";
    private static final String METHOD = "defineSynchedData";

    @Override
    public String getDisplayName() {
        return "Define synched data on this.entityData";
    }

    @Override
    public String getDescription() {
        return "Drops the `SynchedEntityData.Builder` parameter from `defineSynchedData` and defines each value on `this.entityData`.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.MethodDeclaration visitMethodDeclaration(J.MethodDeclaration method, ExecutionContext ctx) {
                J.MethodDeclaration m = super.visitMethodDeclaration(method, ctx);
                String builder = builderParameter(m);
                if (builder == null || m.getBody() == null) {
                    return m;
                }
                List<Statement> statements = new ArrayList<>();
                for (Statement statement : m.getBody().getStatements()) {
                    statements.addAll(rewrite(statement, builder));
                }
                return m.withParameters(singletonList(empty()))
                        .withBody(m.getBody().withStatements(statements));
            }
        };
    }

    private static String builderParameter(J.MethodDeclaration m) {
        if (!m.getSimpleName().equals(METHOD) || m.getParameters().size() != 1) {
            return null;
        }
        if (!(m.getParameters().get(0) instanceof J.VariableDeclarations param)) {
            return null;
        }
        if (!TypeUtils.isOfClassType(param.getType(), BUILDER)) {
            return null;
        }
        return param.getVariables().get(0).getSimpleName();
    }

    /** Splits {@code builder.define(a, x).define(b, y);} into one {@code this.entityData.define} statement per call. */
    private static List<Statement> rewrite(Statement statement, String builder) {
        if (!(statement instanceof J.MethodInvocation call)) {
            return singletonList(statement);
        }
        if (isSuperCall(call, builder)) {
            return singletonList(call.withArguments(singletonList(empty())));
        }
        List<J.MethodInvocation> chain = new ArrayList<>();
        Expression cursor = call;
        while (cursor instanceof J.MethodInvocation link && link.getSimpleName().equals("define")) {
            chain.add(0, link);
            cursor = link.getSelect();
        }
        if (chain.isEmpty() || !isIdentifier(cursor, builder)) {
            return singletonList(statement);
        }
        List<Statement> split = new ArrayList<>();
        for (J.MethodInvocation link : chain) {
            split.add(link.withSelect(thisEntityData()).withPrefix(call.getPrefix()));
        }
        return split;
    }

    private static boolean isSuperCall(J.MethodInvocation call, String builder) {
        return call.getSimpleName().equals(METHOD)
                && call.getSelect() instanceof J.Identifier select
                && select.getSimpleName().equals("super")
                && call.getArguments().size() == 1
                && isIdentifier(call.getArguments().get(0), builder);
    }

    private static boolean isIdentifier(Expression expression, String name) {
        return expression instanceof J.Identifier identifier && identifier.getSimpleName().equals(name);
    }

    private static J.FieldAccess thisEntityData() {
        return new J.FieldAccess(
                Tree.randomId(),
                Space.EMPTY,
                Markers.EMPTY,
                identifier("this"),
                JLeftPadded.build(identifier("entityData")),
                null);
    }

    private static J.Identifier identifier(String name) {
        return new J.Identifier(Tree.randomId(), Space.EMPTY, Markers.EMPTY, emptyList(), name, null, null);
    }

    private static J.Empty empty() {
        return new J.Empty(Tree.randomId(), Space.EMPTY, Markers.EMPTY);
    }
}
