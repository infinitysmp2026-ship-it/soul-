package com.pixy.respect;

import com.pixy.respect.command.RespectCommands;
import com.pixy.respect.net.RespectPosePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;

public class PixyRespectMod implements ModInitializer {
    public static final String MOD_ID = "pixyrespect";

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(RespectPosePayload.ID, RespectPosePayload.CODEC);

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                RespectCommands.register(dispatcher));

        ServerLifecycleEvents.SERVER_STARTING.register(RespectManager::setServer);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> RespectManager.clearAll());

        // Late joiners must see poses that are already active.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                RespectManager.syncTo(handler.getPlayer()));

        // Never leave a stuck state behind.
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                RespectManager.set(server, handler.getPlayer().getUuid(), RespectPose.NONE));

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayerEntity p) {
                RespectManager.clear(p.getUuid());
            }
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
                RespectManager.clear(newPlayer.getUuid()));

        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) ->
                RespectManager.clear(player.getUuid()));
    }
}
