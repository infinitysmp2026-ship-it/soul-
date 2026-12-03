package com.pixy.respect.mixin.client;

import com.pixy.respect.client.RespectStateAccess;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BipedEntityRenderState.class)
public abstract class BipedEntityRenderStateMixin implements RespectStateAccess {
    @Unique
    private int pixyrespect$pose;
    @Unique
    private float pixyrespect$weight;

    @Override
    public int getRespectPose() {
        return pixyrespect$pose;
    }

    @Override
    public float getRespectWeight() {
        return pixyrespect$weight;
    }

    @Override
    public void setRespect(int pose, float weight) {
        this.pixyrespect$pose = pose;
        this.pixyrespect$weight = weight;
    }
}
