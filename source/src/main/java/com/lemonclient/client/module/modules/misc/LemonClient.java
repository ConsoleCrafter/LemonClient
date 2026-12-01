package com.lemonclient.client.module.modules.misc;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.client.module.Category;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.network.play.client.CPacketChatMessage;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;

 @Declaration(name = "LemonClient", category = Category.Misc)
 public class LemonClient extends Module {
   BooleanSetting commands;
   String SUFFIX;
   @EventHandler
   public Listener<PacketEvent.Send> listener;

   public LemonClient() {
     this.commands = registerBoolean("Commands", false);

     this.SUFFIX = " ⏐ ℓємℴภ";

     this.listener = new Listener<>(event -> { if (event.getPacket() instanceof CPacketChatMessage) { String s = ((CPacketChatMessage)event.getPacket()).func_149439_c(); if (s.startsWith("/") && !((Boolean)this.commands.getValue()).booleanValue()) return;  if (s.contains(this.SUFFIX) || s.isEmpty()) return;  s = s + this.SUFFIX; if (s.length() >= 256) s = s.substring(0, 256);  ((CPacketChatMessage)event.getPacket()).field_149440_a = s; }  });
   }
 }
