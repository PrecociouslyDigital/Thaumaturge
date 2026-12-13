package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class MockedHolderShimCallsTest implements RewriteTest {
    private static final String MOCKITO =
            """
            package org.mockito;
            public class ArgumentMatchers {
                public static <T> T any() { return null; }
                public static <T> T any(Class<T> type) { return null; }
                public static <T> T eq(T value) { return null; }
            }
            """;
    private static final String MOCKITO_CLASS =
            """
            package org.mockito;
            import org.mockito.verification.VerificationMode;
            public class Mockito extends ArgumentMatchers {
                public static <T> T verify(T mock) { return mock; }
                public static <T> T verify(T mock, VerificationMode mode) { return mock; }
                public static <T> Stubbing<T> when(T call) { return null; }
                public static VerificationMode never() { return null; }
                public static InOrder inOrder(Object... mocks) { return null; }
                public static void clearInvocations(Object... mocks) {}
            }
            """;
    private static final String IN_ORDER =
            """
            package org.mockito;
            public interface InOrder {
                <T> T verify(T mock);
            }
            """;
    private static final String STUBBING =
            """
            package org.mockito;
            public interface Stubbing<T> {
                Stubbing<T> thenAnswer(Answer answer);
            }
            """;
    private static final String ANSWER =
            """
            package org.mockito;
            public interface Answer {
                Object answer(Call call);
            }
            """;
    private static final String CALL =
            """
            package org.mockito;
            public interface Call {
                <T> T getArgument(int index);
            }
            """;
    private static final String MODE =
            """
            package org.mockito.verification;
            public interface VerificationMode {}
            """;
    private static final String SHIM =
            """
            package com.example;
            public final class Shim {
                public static void sync(Object holder, String type) {}
                public static Object lookup(Object holder, String cap, Integer pos) { return null; }
            }
            """;

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new MockedHolderShimCalls(List.of("com.example.Shim")))
                .afterTypeValidationOptions(TypeValidation.none())
                .parser(JavaParser.fromJavaVersion().dependsOn(MOCKITO, MOCKITO_CLASS, IN_ORDER, STUBBING, ANSWER, CALL, MODE, SHIM));
    }

    @Test
    void movesVerifyOutOfTheShimCall() {
        rewriteRun(java(
                """
                import static org.mockito.Mockito.inOrder;
                import static org.mockito.Mockito.never;
                import static org.mockito.Mockito.verify;

                import com.example.Shim;
                import org.mockito.InOrder;

                class ShimTest {
                    void check(Object player) {
                        Shim.sync(verify(player), "warp");
                        Shim.sync(verify(player, never()), "warp");
                        InOrder order = inOrder(player);
                        Shim.sync(order.verify(player), "warp");
                    }
                }
                """,
                """
                import static org.mockito.Mockito.inOrder;
                import static org.mockito.Mockito.never;
                import static org.mockito.Mockito.verify;

                import com.example.Shim;
                import com.leclowndu93150.thaumaturge.platform.HolderShimMocks;
                import org.mockito.InOrder;

                class ShimTest {
                    void check(Object player) {
                        HolderShimMocks.verify(Shim.class, () -> Shim.sync(player, "warp"));
                        HolderShimMocks.verify(Shim.class, () -> Shim.sync(player, "warp"), never());
                        InOrder order = inOrder(player);
                        HolderShimMocks.verify(order, Shim.class, () -> Shim.sync(player, "warp"));
                    }
                }
                """));
    }

    @Test
    void wrapsTheHolderInEqNextToMatchers() {
        rewriteRun(java(
                """
                import static org.mockito.ArgumentMatchers.any;
                import static org.mockito.ArgumentMatchers.eq;
                import static org.mockito.Mockito.never;
                import static org.mockito.Mockito.verify;

                import com.example.Shim;

                class ShimTest {
                    void check(Object level) {
                        Shim.lookup(level, eq("conduit"), any(Integer.class));
                        Shim.lookup(verify(level, never()), eq("conduit"), any());
                        Shim.lookup(level, "conduit", 1);
                    }
                }
                """,
                """
                import static org.mockito.ArgumentMatchers.any;
                import static org.mockito.ArgumentMatchers.eq;
                import static org.mockito.Mockito.never;
                import static org.mockito.Mockito.verify;

                import com.example.Shim;
                import com.leclowndu93150.thaumaturge.platform.HolderShimMocks;
                import org.mockito.ArgumentMatchers;

                class ShimTest {
                    void check(Object level) {
                        Shim.lookup(ArgumentMatchers.eq(level), eq("conduit"), any(Integer.class));
                        HolderShimMocks.verify(Shim.class, () -> Shim.lookup(ArgumentMatchers.eq(level), eq("conduit"), any()), never());
                        Shim.lookup(level, "conduit", 1);
                    }
                }
                """));
    }

    @Test
    void shiftsAnswerArgumentsPastTheHolder() {
        rewriteRun(java(
                """
                import static org.mockito.Mockito.when;

                import com.example.Shim;
                import java.util.Map;

                class ShimTest {
                    void check(Object level, Map<Integer, Object> peers) {
                        when(Shim.lookup(level, "conduit", 1)).thenAnswer(call -> peers.get(call.getArgument(2)));
                    }
                }
                """,
                """
                import static org.mockito.Mockito.when;

                import com.example.Shim;
                import java.util.Map;

                class ShimTest {
                    void check(Object level, Map<Integer, Object> peers) {
                        when(Shim.lookup(level, "conduit", 1)).thenAnswer(call -> peers.get(call.getArgument(3)));
                    }
                }
                """));
    }

    @Test
    void clearsShimCallsWithTheirHolders() {
        rewriteRun(java(
                """
                import static org.mockito.Mockito.clearInvocations;

                class ShimTest {
                    void check(Object level, Object source) {
                        clearInvocations(level, source);
                    }
                }
                """,
                """
                import com.leclowndu93150.thaumaturge.platform.HolderShimMocks;

                class ShimTest {
                    void check(Object level, Object source) {
                        HolderShimMocks.clearInvocations(level, source);
                    }
                }
                """));
    }
}
