package com.lemonclient.mixin.mixins.accessor;

import net.minecraft.network.play.client.CPacketPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({CPacketPlayer.class})
public interface AccessorCPacketPlayer {
  @Accessor("field_149479_a")
  void setX(double paramDouble);

  @Accessor("field_149477_b")
  void setY(double paramDouble);

  @Accessor("field_149478_c")
  void setZ(double paramDouble);

  @Accessor("field_149476_e")
  void setYaw(float paramFloat);

  @Accessor("field_149473_f")
  void setPitch(float paramFloat);

  @Accessor("field_149474_g")
  void setOnGround(boolean paramBoolean);

  @Accessor("field_149480_h")
  boolean getMoving();

  @Accessor("field_149481_i")
  boolean getRotating();
}
