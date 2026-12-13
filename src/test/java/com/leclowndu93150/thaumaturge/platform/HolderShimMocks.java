package com.leclowndu93150.thaumaturge.platform;

import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.withSettings;
import static org.mockito.internal.progress.ThreadSafeMockingProgress.mockingProgress;

import com.leclowndu93150.thaumaturge.platform.attachment.Attachments;
import com.leclowndu93150.thaumaturge.platform.capabilities.CapabilityLookups;
import com.leclowndu93150.thaumaturge.platform.component.Components;
import com.leclowndu93150.thaumaturge.platform.crafting.Recipes;
import com.leclowndu93150.thaumaturge.platform.registries.datamaps.DataMaps;
import com.leclowndu93150.thaumaturge.platform.world.Entities;
import com.leclowndu93150.thaumaturge.platform.world.ItemStacks;
import com.leclowndu93150.thaumaturge.platform.world.PotionMixes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.mockito.Answers;
import org.mockito.InOrder;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.verification.VerificationMode;

/**
 * In 1.21, {@code chunk.getData(type)} and {@code level.getCapability(cap, pos, side)} are methods on the holder, so
 * a mocked holder answers them the way Mockito answers any mock. The port calls static shims instead. During each
 * test this extension mocks the shims: a call whose first argument is a mock or null is answered as a mock call, and
 * stubs and verifications on it work as they did on the holder. Any other call runs the shim.
 */
public final class HolderShimMocks implements BeforeEachCallback, AfterEachCallback {
    /** The same classes as MockedHolderShimCalls in porting.yml. */
    private static final List<Class<?>> SHIMS = List.of(
            Attachments.class,
            CapabilityLookups.class,
            Components.class,
            Entities.class,
            ItemStacks.class,
            PotionMixes.class,
            Recipes.class,
            DataMaps.class);

    private static final Object NOT_A_HOLDER = new Object();
    private static final ThreadLocal<List<MockedStatic<?>>> OPEN = ThreadLocal.withInitial(ArrayList::new);

    @Override
    public void beforeEach(ExtensionContext context) {
        for (Class<?> shim : SHIMS) {
            OPEN.get().add(Mockito.mockStatic(shim, withSettings().defaultAnswer(HolderShimMocks::answer)));
        }
    }

    @Override
    public void afterEach(ExtensionContext context) {
        // mockStatic registers the mock before it checks for leftover matchers or stubbings. A test that leaves them
        // behind makes the next beforeEach throw with a mock still open, which breaks every later test on the thread.
        // validateMockitoUsage fails the test that left them, but stops at the first problem, so the reset clears
        // the rest.
        try {
            Mockito.validateMockitoUsage();
        } finally {
            mockingProgress().reset();
            OPEN.get().forEach(MockedStatic::close);
            OPEN.remove();
        }
    }

    /**
     * A spied holder ran its real method in 1.21, so the shim runs for it too. While a test stubs with matchers, such
     * as eq(level), the holder argument arrives as null.
     */
    private static Object answer(InvocationOnMock invocation) throws Throwable {
        Object holder = invocation.getArguments().length > 0 ? invocation.getArguments()[0] : NOT_A_HOLDER;
        boolean mockedHolder = holder == null
                || (mockingDetails(holder).isMock()
                        && mockingDetails(holder).getMockCreationSettings().getSpiedInstance() == null);
        return mockedHolder ? Answers.RETURNS_DEFAULTS.answer(invocation) : invocation.callRealMethod();
    }

    /** The 1.21 form is {@code verify(holder, mode).method(args)}. */
    public static void verify(Class<?> shim, MockedStatic.Verification call, VerificationMode mode) {
        mocked(shim).verify(call, mode);
    }

    public static void verify(Class<?> shim, MockedStatic.Verification call) {
        verify(shim, call, Mockito.times(1));
    }

    /** The 1.21 form is {@code order.verify(holder).method(args)}. */
    public static void verify(InOrder order, Class<?> shim, MockedStatic.Verification call, VerificationMode mode) {
        order.verify(mocked(shim), call, mode);
    }

    public static void verify(InOrder order, Class<?> shim, MockedStatic.Verification call) {
        verify(order, shim, call, Mockito.times(1));
    }

    /**
     * The 1.21 form is {@code clearInvocations(mocks)}, which also cleared those mocks' holder calls, now on the shims.
     * Mockito clears a static mock only as a whole. A shim whose calls are all on the given mocks is cleared, a shim
     * with none on them is left alone, and a shim with calls on both fails loudly.
     */
    public static void clearInvocations(Object... mocks) {
        Mockito.clearInvocations(mocks);
        Set<Object> cleared = Collections.newSetFromMap(new IdentityHashMap<>());
        cleared.addAll(Arrays.asList(mocks));
        for (int i = 0; i < OPEN.get().size(); i++) {
            Set<Object> holders = Collections.newSetFromMap(new IdentityHashMap<>());
            for (Invocation call : mockingDetails(SHIMS.get(i)).getInvocations()) {
                Object holder = call.getArguments().length > 0 ? call.getArguments()[0] : null;
                if (holder != null && mockingDetails(holder).isMock()) {
                    holders.add(holder);
                }
            }
            if (holders.stream().noneMatch(cleared::contains)) {
                continue;
            }
            if (!cleared.containsAll(holders)) {
                throw new IllegalStateException(
                        "Cannot clear only some of the " + SHIMS.get(i).getSimpleName() + " calls. They are on "
                                + holders + ", and the test clears " + cleared);
            }
            OPEN.get().get(i).clearInvocations();
        }
    }

    public static MockedStatic<?> mocked(Class<?> shim) {
        return OPEN.get().get(SHIMS.indexOf(shim));
    }
}
