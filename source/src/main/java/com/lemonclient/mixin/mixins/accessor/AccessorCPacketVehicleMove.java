package com.lemonclient.mixin.mixins.accessor;

import net.minecraft.network.play.client.CPacketVehicleMove;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({CPacketVehicleMove.class})
public interface AccessorCPacketVehicleMove {
  @Accessor("field_187008_b")
  void setY(double paramDouble);

  @Accessor("field_187007_a")
  void setX(double paramDouble);

  @Accessor("field_187009_c")
  void setZ(double paramDouble);

  @Accessor("field_187010_d")
  void setYaw(float paramFloat);

  @Accessor("field_187011_e")
  void setPitch(float paramFloat);
}
