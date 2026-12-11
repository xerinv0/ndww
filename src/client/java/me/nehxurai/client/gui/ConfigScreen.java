package me.nehxurai.client.gui;

import java.util.List;
import java.util.stream.IntStream;

import me.nehxurai.client.config.ModConfig;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("ndww.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        ModConfig config = ModConfig.get();
        int cx = this.width / 2;
        int x = cx - 100;
        int y = this.height / 2 - 50;

        addRenderableWidget(
            CycleButton.<Integer>builder(
                    value -> Component.literal(String.valueOf(value)),
                    () -> ModConfig.get().requiredPresses)
                .withValues(IntStream.rangeClosed(ModConfig.MIN_PRESSES, ModConfig.MAX_PRESSES).boxed().toList())
                .create(x, y, 200, 20, Component.translatable("ndww.config.required_presses"),
                    (button, value) -> {
                        ModConfig.get().requiredPresses = value;
                        ModConfig.save();
                    }));

        addRenderableWidget(
            CycleButton.<Integer>builder(
                    value -> Component.literal(value + " ms"),
                    () -> ModConfig.get().windowMillis)
                .withValues(ModConfig.WINDOW_VALUES)
                .create(x, y + 24, 200, 20, Component.translatable("ndww.config.reset_window"),
                    (button, value) -> {
                        ModConfig.get().windowMillis = value;
                        ModConfig.save();
                    }));

        addRenderableWidget(
            CycleButton.<Boolean>builder(
                    value -> Component.translatable(value ? "ndww.config.on" : "ndww.config.off"),
                    () -> ModConfig.get().preventHold)
                .withValues(List.of(true, false))
                .create(x, y + 48, 200, 20, Component.translatable("ndww.config.prevent_hold"),
                    (button, value) -> {
                        ModConfig.get().preventHold = value;
                        ModConfig.save();
                    }));

        addRenderableWidget(
            Button.builder(Component.translatable("ndww.config.done"), button -> onClose())
                .bounds(x, this.height - 30, 200, 20)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, this.height / 2 - 72, -1);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
