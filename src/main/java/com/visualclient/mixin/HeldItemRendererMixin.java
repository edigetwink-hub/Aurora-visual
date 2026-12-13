package com.visualclient.mixin;

import com.visualclient.core.Module;
import com.visualclient.core.ModuleManager;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"))
    private void onRenderItem(MatrixStack matrices, CallbackInfo ci) {
        Module viewModel = ModuleManager.modules.stream().filter(m -> m.getName().equals("ViewModel") && m.isEnabled()).findFirst().orElse(null);
        if (viewModel != null) {
            double x = ((com.visualclient.core.Setting<Double>) viewModel.getSettings().get(0)).getValue();
            double y = ((com.visualclient.core.Setting<Double>) viewModel.getSettings().get(1)).getValue();
            double z = ((com.visualclient.core.Setting<Double>) viewModel.getSettings().get(2)).getValue();
            matrices.translate(x, y, z);
        }
    }
}
