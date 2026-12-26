package com.bott.nametag.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Badges: vanilla's nametag already includes the server's team prefix and suffix.
 * If it is only your bare username, use the server's tab list name instead.
 * The Component is passed through untouched, so colors, bold and icon fonts survive.
 */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("RETURN"))
    private void bott$addBadge(Avatar avatar, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (avatar != mc.player || state.nameTag == null || mc.getConnection() == null) {
            return;
        }
        String username = mc.player.getScoreboardName();
        if (!state.nameTag.getString().equals(username)) {
            return; // the team already supplied a badge
        }
        PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
        if (info == null) {
            return;
        }
        Component tabName = info.getTabListDisplayName();
        if (tabName != null && tabName.getString().contains(username)) {
            state.nameTag = tabName;
        }
    }
}
