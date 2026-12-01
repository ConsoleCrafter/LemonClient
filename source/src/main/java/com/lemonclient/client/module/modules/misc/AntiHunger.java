package com.lemonclient.client.module.modules.misc;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.network.play.client.CPacketEntityAction;
 import net.minecraft.network.play.client.CPacketPlayer;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;

 @Declaration(name = "AntiHunger", category = Category.Misc, priority = 999)
 public class AntiHunger extends Module {
   BooleanSetting cancelMove;
   @EventHandler
   private final Listener<PacketEvent.Send> sendListener;

   public AntiHunger() {
     this.cancelMove = registerBoolean("Cancel Spring", false);

     this.sendListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null) return;  if (event.getPacket() instanceof CPacketPlayer.Position) onPacket((CPacketPlayer)event.getPacket());  if (event.getPacket() instanceof CPacketEntityAction && ((Boolean)this.cancelMove.getValue()).booleanValue()) { CPacketEntityAction packet = (CPacketEntityAction)event.getPacket(); if (packet.func_180764_b() == CPacketEntityAction.Action.START_SPRINTING || packet.func_180764_b() == CPacketEntityAction.Action.STOP_SPRINTING) event.cancel();  }  });
   }

   private void onPacket(CPacketPlayer packet) {
     packet.field_149474_g = ((mc.field_71439_g.field_70143_R <= 0.0F || mc.field_71442_b.field_78778_j) && mc.field_71439_g.func_184613_cA());
   }
 }
