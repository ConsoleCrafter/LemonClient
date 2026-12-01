package com.lemonclient.mixin.mixins.accessor;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({Minecraft.class})
public interface AccessorMinecraft {
  @Accessor("field_71428_T")
  Timer getTimer();

  @Accessor("field_71467_ac")
  int getRightClickDelayTimer();

  @Accessor("field_71467_ac")
  void setRightClickDelayTimer(int paramInt);
}
