package com.bott.nametag.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets vanilla draw your own nametag, so position, sneaking and shadows stay vanilla. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z",
            at = @At("HEAD"), cancellable = true)
    private void bott$showOwnName(LivingEntity entity, double distanceSq, CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        // Only you, and only in F5. Everyone else is left to vanilla.
        if (entity != mc.player || mc.getCameraEntity() != entity
                || mc.options.getCameraType().isFirstPerson()) {
            return;
        }
        cir.setReturnValue(!mc.gui.hud.isHidden()          // F1
                && !entity.isInvisibleTo(mc.player)
                && !entity.isVehicle());
    }
}
