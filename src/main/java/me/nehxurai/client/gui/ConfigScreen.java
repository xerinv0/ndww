package me.nehxurai.client.gui;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import me.nehxurai.client.config.ModConfig;

import net.minecraft.client.gui.components.Button;
//? if >=1.19.3 {
import net.minecraft.client.gui.components.CycleButton;
//?}
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} elif >=1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}

public class ConfigScreen extends Screen {
    //? if <1.19.3 {
    private Button pressesButton;
    private Button windowButton;
    private Button holdButton;
    //?}

    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(translatableText("ndww.config.title"));
        this.parent = parent;
    }

    private static Component literalText(String text) {
        //? if >=1.19 {
        return Component.literal(text);
        //?} else {
        /*return new net.minecraft.network.chat.TextComponent(text);
        *///?}
    }

    private static Component translatableText(String key) {
        //? if >=1.19 {
        return Component.translatable(key);
        //?} else {
        /*return new net.minecraft.network.chat.TranslatableComponent(key);
        *///?}
    }

    private Button addButtonCompat(Button button) {
        //? if >=1.17 {
        return addRenderableWidget(button);
        //?} else {
        /*return addButton(button);
        *///?}
    }

    private Component pressesLabel() {
        return literalText(translatableText("ndww.config.required_presses").getString() + ": " + ModConfig.get().requiredPresses);
    }

    private Component windowLabel() {
        return literalText(translatableText("ndww.config.reset_window").getString() + ": " + ModConfig.get().windowMillis + " ms");
    }

    private Component holdLabel() {
        return literalText(translatableText("ndww.config.prevent_hold").getString() + ": " + translatableText(ModConfig.get().preventHold ? "ndww.config.on" : "ndww.config.off").getString());
    }

    @Override
    protected void init() {
        super.init();
        int cx = this.width / 2;
        int x = cx - 100;
        int y = this.height / 2 - 50;

        //? if >=1.21.11 {
        addRenderableWidget(
            CycleButton.<Integer>builder(
                    value -> literalText(String.valueOf(value)),
                    () -> ModConfig.get().requiredPresses)
                .withValues(IntStream.rangeClosed(ModConfig.MIN_PRESSES, ModConfig.MAX_PRESSES).boxed().collect(Collectors.toList()))
                .create(x, y, 200, 20, translatableText("ndww.config.required_presses"),
                    (button, value) -> {
                        ModConfig.get().requiredPresses = value;
                        ModConfig.save();
                    }));

        addRenderableWidget(
            CycleButton.<Integer>builder(
                    value -> literalText(value + " ms"),
                    () -> ModConfig.get().windowMillis)
                .withValues(ModConfig.WINDOW_VALUES)
                .create(x, y + 24, 200, 20, translatableText("ndww.config.reset_window"),
                    (button, value) -> {
                        ModConfig.get().windowMillis = value;
                        ModConfig.save();
                    }));

        addRenderableWidget(
            CycleButton.<Boolean>builder(
                    value -> translatableText(value ? "ndww.config.on" : "ndww.config.off"),
                    () -> ModConfig.get().preventHold)
                .withValues(Arrays.asList(true, false))
                .create(x, y + 48, 200, 20, translatableText("ndww.config.prevent_hold"),
                    (button, value) -> {
                        ModConfig.get().preventHold = value;
                        ModConfig.save();
                    }));

        addRenderableWidget(
            Button.builder(translatableText("ndww.config.done"), button -> onClose())
                .bounds(x, this.height - 30, 200, 20)
                .build());
        //?} elif >=1.19.3 {
        /*addRenderableWidget(
            CycleButton.<Integer>builder(value -> literalText(String.valueOf(value)))
                .withValues(IntStream.rangeClosed(ModConfig.MIN_PRESSES, ModConfig.MAX_PRESSES).boxed().collect(Collectors.toList()))
                .withInitialValue(ModConfig.get().requiredPresses)
                .create(x, y, 200, 20, translatableText("ndww.config.required_presses"),
                    (button, value) -> {
                        ModConfig.get().requiredPresses = value;
                        ModConfig.save();
                    }));

        addRenderableWidget(
            CycleButton.<Integer>builder(value -> literalText(value + " ms"))
                .withValues(ModConfig.WINDOW_VALUES)
                .withInitialValue(ModConfig.get().windowMillis)
                .create(x, y + 24, 200, 20, translatableText("ndww.config.reset_window"),
                    (button, value) -> {
                        ModConfig.get().windowMillis = value;
                        ModConfig.save();
                    }));

        addRenderableWidget(
            CycleButton.<Boolean>builder(value -> translatableText(value ? "ndww.config.on" : "ndww.config.off"))
                .withValues(Arrays.asList(true, false))
                .withInitialValue(ModConfig.get().preventHold)
                .create(x, y + 48, 200, 20, translatableText("ndww.config.prevent_hold"),
                    (button, value) -> {
                        ModConfig.get().preventHold = value;
                        ModConfig.save();
                    }));

        addRenderableWidget(
            Button.builder(translatableText("ndww.config.done"), button -> onClose())
                .bounds(x, this.height - 30, 200, 20)
                .build());
        *///?} else {
        /*this.pressesButton = addButtonCompat(new Button(x, y, 200, 20, this.pressesLabel(), button -> {
            ModConfig config = ModConfig.get();
            config.requiredPresses = config.requiredPresses >= ModConfig.MAX_PRESSES ? ModConfig.MIN_PRESSES : config.requiredPresses + 1;
            ModConfig.save();
            this.pressesButton.setMessage(this.pressesLabel());
        }));

        this.windowButton = addButtonCompat(new Button(x, y + 24, 200, 20, this.windowLabel(), button -> {
            ModConfig config = ModConfig.get();
            int index = ModConfig.WINDOW_VALUES.indexOf(config.windowMillis);
            config.windowMillis = ModConfig.WINDOW_VALUES.get((index + 1) % ModConfig.WINDOW_VALUES.size());
            ModConfig.save();
            this.windowButton.setMessage(this.windowLabel());
        }));

        this.holdButton = addButtonCompat(new Button(x, y + 48, 200, 20, this.holdLabel(), button -> {
            ModConfig config = ModConfig.get();
            config.preventHold = !config.preventHold;
            ModConfig.save();
            this.holdButton.setMessage(this.holdLabel());
        }));

        addButtonCompat(new Button(x, this.height - 30, 200, 20, translatableText("ndww.config.done"), button -> onClose()));
        *///?}
    }

    //? if >=26.4 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, this.height / 2 - 72, -1);
    }
    *///?} elif >=26.1 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, this.height / 2 - 72, -1);
    }
    //?} elif >=1.20.2 {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 72, 0xFFFFFF);
    }
    *///?} elif >=1.20 {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 72, 0xFFFFFF);
    }
    *///?} else {
    /*@Override
    public void render(PoseStack matrices, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(matrices);
        super.render(matrices, mouseX, mouseY, partialTick);
        this.font.drawShadow(matrices, this.title, this.width / 2f - this.font.width(this.title.getString()) / 2f, this.height / 2 - 72, 0xFFFFFF);
    }
    *///?}

    @Override
    public void onClose() {
        //? if >=26.2 {
        this.minecraft.gui.setScreen(this.parent);
        //?} else {
        /*this.minecraft.setScreen(this.parent);
        *///?}
    }
}
