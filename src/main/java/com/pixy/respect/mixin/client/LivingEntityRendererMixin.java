package com.pixy.respect.mixin.client;

import com.pixy.respect.RespectPose;
import com.pixy.respect.client.PoseApplier;
import com.pixy.respect.client.RespectStateAccess;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    private static final String RENDER =
            "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V";

    @Inject(method = RENDER, at = @At("HEAD"))
    private void pixyrespect$pre(LivingEntityRenderState state, MatrixStack matrices,
                                 OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo ci) {
        matrices.push();
        if (state instanceof RespectStateAccess access && access.getRespectPose() == RespectPose.KNEEL.id()) {
            matrices.translate(0.0, -PoseApplier.KNEEL_DROP * access.getRespectWeight(), 0.0);
        }
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void pixyrespect$post(LivingEntityRenderState state, MatrixStack matrices,
                                  OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo ci) {
        matrices.pop();
    }
}
