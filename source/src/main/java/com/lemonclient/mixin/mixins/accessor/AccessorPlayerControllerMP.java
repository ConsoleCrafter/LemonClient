package com.lemonclient.mixin.mixins.accessor;

import net.minecraft.client.multiplayer.PlayerControllerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({PlayerControllerMP.class})
public interface AccessorPlayerControllerMP {
  @Accessor("field_78781_i")
  int getBlockHitDelay();

  @Accessor("field_78781_i")
  void setBlockHitDelay(int paramInt);

  @Accessor("field_78778_j")
  void setIsHittingBlock(boolean paramBoolean);

  @Accessor("field_78777_l")
  int getCurrentPlayerItem();

  @Invoker("func_78750_j")
  void invokeSyncCurrentPlayItem();
}
