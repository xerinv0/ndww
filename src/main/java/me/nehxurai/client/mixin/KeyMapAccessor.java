package me.nehxurai.client.mixin;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMapping.class)
public interface KeyMapAccessor {
    @Accessor("isDown")
    void setPressed(boolean pressed);

    @Accessor("clickCount")
    void setTimesPressed(int count);

    @Accessor("clickCount")
    int getClickCount();
}
