package com.lemonclient.mixin.mixins.accessor;

import net.minecraft.util.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({Timer.class})
public interface AccessorTimer {
  @Accessor("field_194149_e")
  float getTickLength();

  @Accessor("field_194149_e")
  void setTickLength(float paramFloat);
}
