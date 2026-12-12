package me.nehxurai.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import me.nehxurai.client.gui.ConfigScreen;

import net.minecraft.client.gui.screens.Screen;

/**
 * Mod Menu integration. This class is only ever loaded by Mod Menu itself
 * (via the "modmenu" entrypoint in fabric.mod.json), so the mod runs fine
 * when Mod Menu is not installed.
 */
public class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<Screen> getModConfigScreenFactory() {
		return parent -> new ConfigScreen(parent);
	}
}
