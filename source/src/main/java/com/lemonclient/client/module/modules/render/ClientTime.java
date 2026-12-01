package com.lemonclient.client.module.modules.render;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module.Declaration;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import com.lemonclient.client.module.Module;

 @Declaration(name = "ClientTime", category = Category.Render)
 public class ClientTime extends Module {
   IntegerSetting time;

   public ClientTime() {
     this.time = registerInteger("Time", 1000, 0, 24000);

     this.noTimeUpdates = new Listener<>(event -> { if (event.getPacket() instanceof net.minecraft.network.play.server.SPacketTimeUpdate) event.cancel();  });
   }

   @EventHandler
   private final Listener<PacketEvent.Receive> noTimeUpdates;

   public void onUpdate() {
     mc.field_71441_e.func_72877_b(((Integer)this.time.getValue()).intValue());
   }
 }
