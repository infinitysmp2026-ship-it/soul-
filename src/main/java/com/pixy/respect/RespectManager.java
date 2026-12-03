package com.pixy.respect;

import com.pixy.respect.net.RespectPosePayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Authoritative server-side pose state. One pose per player, so animations can never conflict. */
public final class RespectManager {
    private static final Map<UUID, RespectPose> STATES = new HashMap<>();
    private static MinecraftServer server;

    private RespectManager() {}

    public static void setServer(MinecraftServer s) {
        server = s;
    }

    public static RespectPose get(UUID id) {
        return STATES.getOrDefault(id, RespectPose.NONE);
    }

    /** Sets (or clears, with NONE) the pose and tells every client. Setting a new pose replaces the old one. */
    public static void set(MinecraftServer srv, UUID id, RespectPose pose) {
        if (pose == RespectPose.NONE) {
            STATES.remove(id);
        } else {
            STATES.put(id, pose);
        }
        MinecraftServer target = srv != null ? srv : server;
        if (target != null) {
            broadcast(target, id, pose);
        }
    }

    public static void clear(UUID id) {
        set(null, id, RespectPose.NONE);
    }

    private static void broadcast(MinecraftServer srv, UUID id, RespectPose pose) {
        RespectPosePayload payload = new RespectPosePayload(id, pose.id());
        for (ServerPlayerEntity p : srv.getPlayerManager().getPlayerList()) {
            if (ServerPlayNetworking.canSend(p, RespectPosePayload.ID)) {
                ServerPlayNetworking.send(p, payload);
            }
        }
    }

    /** Sends all active poses to a player who just joined. */
    public static void syncTo(ServerPlayerEntity joiner) {
        if (!ServerPlayNetworking.canSend(joiner, RespectPosePayload.ID)) return;
        for (Map.Entry<UUID, RespectPose> e : STATES.entrySet()) {
            ServerPlayNetworking.send(joiner, new RespectPosePayload(e.getKey(), e.getValue().id()));
        }
    }

    public static void clearAll() {
        STATES.clear();
        server = null;
    }
}
