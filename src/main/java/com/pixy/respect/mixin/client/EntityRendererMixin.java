package com.pixy.respect.mixin.client;

import com.pixy.respect.RespectPose;
import com.pixy.respect.client.ClientRespectState;
import com.pixy.respect.client.RespectStateAccess;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    /** Copies this frame's pose + eased weight for the entity into its render state. */
    @Inject(method = "updateRenderState(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/entity/state/EntityRenderState;F)V",
            at = @At("TAIL"))
    private void pixyrespect$fillState(Entity entity, EntityRenderState state, float tickProgress, CallbackInfo ci) {
        if (!(state instanceof RespectStateAccess access)) return;
        RespectPose pose = RespectPose.NONE;
        float weight = 0f;
        if (ClientRespectState.canAnimate(entity)) {
            UUID id = entity.getUuid();
            pose = ClientRespectState.poseOf(id);
            if (pose != RespectPose.NONE) {
                weight = ClientRespectState.weightOf(id, tickProgress);
            }
        }
        access.setRespect(pose.id(), weight);
    }
}
