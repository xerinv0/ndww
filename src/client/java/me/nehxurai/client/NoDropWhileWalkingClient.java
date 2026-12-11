package me.nehxurai.client;

import com.mojang.blaze3d.platform.InputConstants;

import me.nehxurai.NoDropWhileWalking;
import me.nehxurai.client.config.ModConfig;
import me.nehxurai.client.gui.ConfigScreen;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class NoDropWhileWalkingClient implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
		Identifier.fromNamespaceAndPath(NoDropWhileWalking.MOD_ID, "config"));
	private static final KeyMapping OPEN_CONFIG = KeyMappingHelper.registerKeyMapping(
		new KeyMapping("key.ndww.open_config", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY));

	@Override
	public void onInitializeClient() {
		ModConfig.load();

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
			dispatcher.register(ClientCommands.literal("ndww")
				.then(ClientCommands.literal("config")
					.executes(source -> {
						source.getSource().getClient().execute(() ->
							source.getSource().getClient().gui.setScreen(new ConfigScreen(null)));
						return 1;
					}))));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (OPEN_CONFIG.consumeClick()) {
				if (client.gui.screen() == null) {
					client.gui.setScreen(new ConfigScreen(null));
				}
			}
		});
	}
}
