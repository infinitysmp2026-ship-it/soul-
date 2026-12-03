package com.pixy.respect.client;

/** Added to the biped render state by a mixin; carries the pose + blend weight for one frame. */
public interface RespectStateAccess {
    int getRespectPose();

    float getRespectWeight();

    void setRespect(int pose, float weight);
}
