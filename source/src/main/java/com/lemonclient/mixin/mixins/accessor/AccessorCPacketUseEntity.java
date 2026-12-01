package com.lemonclient.mixin.mixins.accessor;

import net.minecraft.network.play.client.CPacketUseEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({CPacketUseEntity.class})
public interface AccessorCPacketUseEntity {
  @Accessor("field_149567_a")
  int getId();

  @Accessor("field_149567_a")
  void setId(int paramInt);

  @Accessor("field_149566_b")
  void setAction(CPacketUseEntity.Action paramAction);
}
