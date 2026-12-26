package com.tsomain;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public class Tsomain implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
            dispatcher.register(ClientCommandManager.literal("trailer")
                .executes(c -> { Trailer.start(); return 1; })
                .then(ClientCommandManager.literal("stop")
                    .executes(c -> { Trailer.stop(); return 1; }))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> Trailer.tick());
        WorldRenderEvents.AFTER_ENTITIES.register(Dome::render);
    }
}
