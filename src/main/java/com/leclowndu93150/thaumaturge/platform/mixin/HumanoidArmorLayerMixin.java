package com.leclowndu93150.thaumaturge.platform.mixin;

import com.leclowndu93150.thaumaturge.platform.client.IClientItemExtensions;
import com.leclowndu93150.thaumaturge.platform.world.PortArmorMaterial;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraftforge.client.ForgeHooksClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Renders PortArmorMaterial armor one layer at a time, as 1.21 does, with each layer's tint from the item's client
 * extensions. 1.20.1 renders at most a dyed base and an undyed overlay.
 */
@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>>
        extends RenderLayer<T, M> {
    private HumanoidArmorLayerMixin(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Shadow
    protected abstract void setPartVisibility(A model, EquipmentSlot slot);

    @Shadow
    private boolean usesInnerModel(EquipmentSlot slot) {
        throw new AssertionError();
    }

    @Shadow(remap = false)
    protected abstract Model getArmorModelHook(T entity, ItemStack stack, EquipmentSlot slot, A model);

    @Shadow(remap = false)
    private void renderModel(
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light,
            ArmorItem armor,
            Model model,
            boolean innerModel,
            float red,
            float green,
            float blue,
            ResourceLocation texture) {
        throw new AssertionError();
    }

    @Shadow(remap = false)
    private void renderTrim(
            ArmorMaterial material,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light,
            ArmorTrim trim,
            Model model,
            boolean innerModel) {
        throw new AssertionError();
    }

    @Shadow(remap = false)
    private void renderGlint(PoseStack poseStack, MultiBufferSource buffers, int light, Model model) {
        throw new AssertionError();
    }

    @Inject(method = "renderArmorPiece", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$renderLayers(
            PoseStack poseStack,
            MultiBufferSource buffers,
            T entity,
            EquipmentSlot slot,
            int light,
            A model,
            CallbackInfo callback) {
        ItemStack stack = entity.getItemBySlot(slot);
        if (!(stack.getItem() instanceof ArmorItem armor)
                || armor.getEquipmentSlot() != slot
                || !(armor.getMaterial() instanceof PortArmorMaterial material)) {
            return;
        }
        callback.cancel();
        getParentModel().copyPropertiesTo(model);
        setPartVisibility(model, slot);
        Model armorModel = getArmorModelHook(entity, stack, slot, model);
        boolean innerModel = usesInnerModel(slot);
        IClientItemExtensions extensions =
                net.minecraftforge.client.extensions.common.IClientItemExtensions.of(stack)
                                instanceof IClientItemExtensions ported
                        ? ported
                        : new IClientItemExtensions() {};
        int fallbackColor = extensions.getDefaultDyeColor(stack);
        List<PortArmorMaterial.Layer> layers = material.layers();
        for (int index = 0; index < layers.size(); index++) {
            PortArmorMaterial.Layer layer = layers.get(index);
            int color = extensions.getArmorLayerTintColor(stack, entity, layer, index, fallbackColor);
            if (color == 0) {
                continue;
            }
            ResourceLocation texture = new ResourceLocation(ForgeHooksClient.getArmorTexture(
                    entity, stack, layer.texture(innerModel).toString(), slot, null));
            renderModel(
                    poseStack,
                    buffers,
                    light,
                    armor,
                    armorModel,
                    innerModel,
                    (color >> 16 & 0xFF) / 255.0F,
                    (color >> 8 & 0xFF) / 255.0F,
                    (color & 0xFF) / 255.0F,
                    texture);
        }
        ArmorTrim.getTrim(entity.level().registryAccess(), stack)
                .ifPresent(trim -> renderTrim(material, poseStack, buffers, light, trim, armorModel, innerModel));
        if (stack.hasFoil()) {
            renderGlint(poseStack, buffers, light, armorModel);
        }
    }
}
