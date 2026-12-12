package com.leclowndu93150.thaumaturge.porting;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.openrewrite.Cursor;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Option;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.MethodMatcher;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.Statement;

/**
 * Appends a parameter to overrides of a method and an argument to calls to it. A super call inside an override passes
 * the new parameter along. Other calls pass a fixed expression, such as null.
 */
public class AddParameter extends Recipe {
    @Option(displayName = "Method pattern", description = "The 1.21.1 method, as an OpenRewrite method pattern.")
    private final String methodPattern;

    @Option(displayName = "Parameter type", description = "The fully qualified type of the new last parameter.")
    private final String parameterType;

    @Option(displayName = "Parameter name", description = "The name overrides give the new parameter.")
    private final String parameterName;

    @Option(displayName = "Argument", description = "The expression other calls pass, such as null.")
    private final String argument;

    @JsonCreator
    public AddParameter(
            @JsonProperty("methodPattern") String methodPattern,
            @JsonProperty("parameterType") String parameterType,
            @JsonProperty("parameterName") String parameterName,
            @JsonProperty("argument") String argument) {
        this.methodPattern = methodPattern;
        this.parameterType = parameterType;
        this.parameterName = parameterName;
        this.argument = argument;
    }

    @Override
    public String getDisplayName() {
        return "Add a method parameter";
    }

    @Override
    public String getDescription() {
        return "Appends a parameter to overrides of a method and an argument to calls to it.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        MethodMatcher matcher = new MethodMatcher(methodPattern, true);
        String simpleType = parameterType.substring(parameterType.lastIndexOf('.') + 1);
        String methodName = methodPattern.substring(methodPattern.indexOf(' ') + 1, methodPattern.indexOf('('));
        return new JavaIsoVisitor<>() {
            @Override
            public J.MethodDeclaration visitMethodDeclaration(J.MethodDeclaration method, ExecutionContext ctx) {
                J.MethodDeclaration m = super.visitMethodDeclaration(method, ctx);
                if (m.getMethodType() == null || !matcher.matches(m.getMethodType())) {
                    return m;
                }
                JavaType.Method retyped = retype(m.getMethodType());
                List<String> parameters = new ArrayList<>();
                for (Statement parameter : m.getParameters()) {
                    if (!(parameter instanceof J.Empty)) {
                        parameters.add(parameter.printTrimmed(getCursor()));
                    }
                }
                parameters.add(simpleType + " " + parameterName);
                maybeAddImport(parameterType, null, false);
                m = JavaTemplate.builder(String.join(", ", parameters))
                        .contextSensitive()
                        .imports(parameterType)
                        .build()
                        .apply(updateCursor(m), m.getCoordinates().replaceParameters());
                return m.withMethodType(retyped);
            }

            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
                J.MethodInvocation m = super.visitMethodInvocation(method, ctx);
                if (!matcher.matches(m) || m.getMethodType() == null) {
                    return m;
                }
                JavaType.Method retyped = retype(m.getMethodType());
                boolean passAlong = m.getSelect() instanceof J.Identifier select
                        && select.getSimpleName().equals("super")
                        && insideOverride(getCursor());
                List<Object> arguments = new ArrayList<>();
                m.getArguments().stream().filter(a -> !(a instanceof J.Empty)).forEach(arguments::add);
                String holes = arguments.stream().map(a -> "#{any()}").collect(Collectors.joining(", "));
                String added = passAlong ? parameterName : argument;
                m = JavaTemplate.builder(holes.isEmpty() ? added : holes + ", " + added)
                        .contextSensitive()
                        .build()
                        .apply(getCursor(), m.getCoordinates().replaceArguments(), arguments.toArray());
                return m.withMethodType(retyped);
            }

            private boolean insideOverride(Cursor cursor) {
                J.MethodDeclaration enclosing = cursor.firstEnclosing(J.MethodDeclaration.class);
                return enclosing != null && enclosing.getSimpleName().equals(methodName);
            }
        };
    }

    private JavaType.Method retype(JavaType.Method type) {
        List<String> names = new ArrayList<>(type.getParameterNames());
        names.add(parameterName);
        List<JavaType> parameterTypes = new ArrayList<>(type.getParameterTypes());
        parameterTypes.add(JavaType.ShallowClass.build(parameterType));
        return type.withParameterNames(names).withParameterTypes(parameterTypes);
    }
}
