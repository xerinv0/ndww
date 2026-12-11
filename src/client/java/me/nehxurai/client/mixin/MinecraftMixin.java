package me.nehxurai.client.mixin;

import me.nehxurai.client.config.ModConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow
    @Final
    public Options options;

    @Unique
    private int nehxurai$dropPresses = 0;

    @Unique
    private long nehxurai$dropWindowStartMillis = 0L;

    @Unique
    private boolean nehxurai$dropKeyWasDown = false;

    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void interceptDrop(CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        ModConfig config = ModConfig.get();

        // Track the drop key state every tick (even on the early returns below) so that
        // clicks generated while the key is simply held down can be told apart from taps.
        boolean dropWasDown = nehxurai$dropKeyWasDown;
        nehxurai$dropKeyWasDown = options.keyDrop.isDown();

        LocalPlayer player = client.player;

        if (player == null) {
            nehxurai$dropPresses = 0;
            nehxurai$dropWindowStartMillis = 0L;
            return;
        }

        boolean moving =
            options.keyUp.isDown() ||
            options.keyDown.isDown() ||
            options.keyLeft.isDown() ||
            options.keyRight.isDown();

        if (!moving) {
            nehxurai$dropPresses = 0;
            nehxurai$dropWindowStartMillis = 0L;
            return;
        }

        long now = System.currentTimeMillis();

        if (nehxurai$dropPresses > 0 && now - nehxurai$dropWindowStartMillis >= config.windowMillis) {
            nehxurai$dropPresses = 0;
            nehxurai$dropWindowStartMillis = 0L;
        }

        int presses = ((KeyMapAccessor) options.keyDrop).getClickCount();

        if (presses > 0 && !(config.preventHold && dropWasDown)) {
            if (nehxurai$dropPresses == 0) {
                nehxurai$dropWindowStartMillis = now;
            }
            nehxurai$dropPresses += presses;
        }

        if (nehxurai$dropPresses < config.requiredPresses) {
            ((KeyMapAccessor) options.keyDrop).setTimesPressed(0);
        } else {
            nehxurai$dropPresses = 0;
            nehxurai$dropWindowStartMillis = 0L;
        }
    }
}
