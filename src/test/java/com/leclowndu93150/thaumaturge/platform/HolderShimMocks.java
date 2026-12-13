package com.leclowndu93150.thaumaturge.platform;

import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.withSettings;

import com.leclowndu93150.thaumaturge.platform.attachment.Attachments;
import com.leclowndu93150.thaumaturge.platform.capabilities.CapabilityLookups;
import com.leclowndu93150.thaumaturge.platform.component.Components;
import com.leclowndu93150.thaumaturge.platform.crafting.Recipes;
import com.leclowndu93150.thaumaturge.platform.registries.datamaps.DataMaps;
import com.leclowndu93150.thaumaturge.platform.world.Entities;
import com.leclowndu93150.thaumaturge.platform.world.ItemStacks;
import com.leclowndu93150.thaumaturge.platform.world.PotionMixes;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.mockito.Answers;
import org.mockito.InOrder;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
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

    private static final ThreadLocal<List<MockedStatic<?>>> OPEN = ThreadLocal.withInitial(ArrayList::new);

    @Override
    public void beforeEach(ExtensionContext context) {
        for (Class<?> shim : SHIMS) {
            OPEN.get().add(Mockito.mockStatic(shim, withSettings().defaultAnswer(HolderShimMocks::answer)));
        }
    }

    @Override
    public void afterEach(ExtensionContext context) {
        OPEN.get().forEach(MockedStatic::close);
        OPEN.remove();
    }

    /** While a test stubs with matchers, such as eq(level), the holder argument arrives as null. */
    private static Object answer(InvocationOnMock invocation) throws Throwable {
        Object[] arguments = invocation.getArguments();
        if (arguments.length > 0
                && (arguments[0] == null || mockingDetails(arguments[0]).isMock())) {
            return Answers.RETURNS_DEFAULTS.answer(invocation);
        }
        return invocation.callRealMethod();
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

    public static MockedStatic<?> mocked(Class<?> shim) {
        return OPEN.get().get(SHIMS.indexOf(shim));
    }
}
