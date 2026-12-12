package me.nehxurai.client;

import me.nehxurai.NoDropWhileWalking;
import me.nehxurai.client.config.ModConfig;
import me.nehxurai.client.gui.ConfigScreen;

import net.fabricmc.api.ClientModInitializer;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
//?} elif >=1.19.2 {
/*import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
*///?} else {
/*import net.fabricmc.fabric.api.client.command.v1.ClientCommandManager;
*///?}
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} elif >=1.21.9 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
//? if >=1.21.9 {
import com.mojang.blaze3d.platform.InputConstants;
//?}

public class NoDropWhileWalkingClient implements ClientModInitializer {

	//? if >=26.3 {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
		Identifier.fromNamespaceAndPath(NoDropWhileWalking.MOD_ID, "config"));
	private static final KeyMapping OPEN_CONFIG = KeyMappingHelper.registerKeyMapping(
		new KeyMapping("key.ndww.open_config", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY));
	//?} elif >=26.1 {
	/*private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
		Identifier.fromNamespaceAndPath(NoDropWhileWalking.MOD_ID, "config"));
	private static final KeyMapping OPEN_CONFIG = KeyMappingHelper.registerKeyMapping(
		new KeyMapping("key.ndww.open_config", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), CATEGORY));
	*///?} elif >=1.21.11 {
	/*private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
		Identifier.fromNamespaceAndPath(NoDropWhileWalking.MOD_ID, "config"));
	private static final KeyMapping OPEN_CONFIG = KeyBindingHelper.registerKeyBinding(
		new KeyMapping("key.ndww.open_config", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), CATEGORY));
	*///?} elif >=1.21.9 {
	/*private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
		ResourceLocation.fromNamespaceAndPath(NoDropWhileWalking.MOD_ID, "config"));
	private static final KeyMapping OPEN_CONFIG = KeyBindingHelper.registerKeyBinding(
		new KeyMapping("key.ndww.open_config", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), CATEGORY));
	*///?} else {
	/*private static final KeyMapping OPEN_CONFIG = KeyBindingHelper.registerKeyBinding(
		new KeyMapping("key.ndww.open_config", -1, "key.category.ndww.config"));
	*///?}

	@Override
	public void onInitializeClient() {
		ModConfig.load();

		//? if >=26.1 {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
			dispatcher.register(ClientCommands.literal("ndww")
				.then(ClientCommands.literal("config")
					.executes(source -> {
						source.getSource().getClient().execute(() -> openConfig(source.getSource().getClient()));
						return 1;
					}))));
		//?} elif >=1.19.2 {
		/*ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
			dispatcher.register(ClientCommandManager.literal("ndww")
				.then(ClientCommandManager.literal("config")
					.executes(source -> {
						source.getSource().getClient().execute(() -> openConfig(source.getSource().getClient()));
						return 1;
					}))));
		*///?} else {
		/*ClientCommandManager.DISPATCHER.register(ClientCommandManager.literal("ndww")
			.then(ClientCommandManager.literal("config")
				.executes(source -> {
					source.getSource().getClient().execute(() -> openConfig(source.getSource().getClient()));
					return 1;
				})));
		*///?}

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (OPEN_CONFIG.consumeClick()) {
				openConfig(client);
			}
		});
	}

	private static void openConfig(Minecraft client) {
		//? if >=26.2 {
		if (client.gui.screen() == null) {
			client.gui.setScreen(new ConfigScreen(null));
		}
		//?} else {
		/*if (client.screen == null) {
			client.setScreen(new ConfigScreen(null));
		}
		*///?}
	}
}
