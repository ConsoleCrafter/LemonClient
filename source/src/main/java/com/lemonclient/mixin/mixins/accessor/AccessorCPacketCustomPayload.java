package com.lemonclient.mixin.mixins.accessor;

import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.CPacketCustomPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({CPacketCustomPayload.class})
public interface AccessorCPacketCustomPayload {
  @Accessor("field_149561_c")
  void setData(PacketBuffer paramPacketBuffer);
}
