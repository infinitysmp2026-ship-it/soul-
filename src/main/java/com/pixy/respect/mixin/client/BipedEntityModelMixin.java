package com.pixy.respect.mixin.client;

import com.pixy.respect.RespectPose;
import com.pixy.respect.client.PoseApplier;
import com.pixy.respect.client.RespectStateAccess;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hooks the shared biped pose so the player model AND armor models follow the animation. */
@Mixin(BipedEntityModel.class)
public abstract class BipedEntityModelMixin {
    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V",
            at = @At("TAIL"))
    private void pixyrespect$applyPose(BipedEntityRenderState state, CallbackInfo ci) {
        if (!(state instanceof RespectStateAccess access)) return;
        RespectPose pose = RespectPose.fromId(access.getRespectPose());
        float w = access.getRespectWeight();
        if (pose == RespectPose.NONE || w <= 0f) return;
        PoseApplier.apply((BipedEntityModel<?>) (Object) this, pose, w);
    }
}
