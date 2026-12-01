package com.lemonclient.client.module.modules.misc;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.monster.EntitySlime;
 import net.minecraft.init.SoundEvents;
 import net.minecraft.network.play.server.SPacketSoundEffect;

 @Declaration(name = "NoKick", category = Category.Misc)
 public class NoKick extends Module {
   public BooleanSetting noPacketKick;
   BooleanSetting noSlimeCrash;

   public NoKick() {
     this.noPacketKick = registerBoolean("Packet", true);
     this.noSlimeCrash = registerBoolean("Slime", false);
     this.noOffhandCrash = registerBoolean("Offhand", false);

     this.receiveListener = new Listener<>(event -> { if (((Boolean)this.noOffhandCrash.getValue()).booleanValue() && event.getPacket() instanceof SPacketSoundEffect && ((SPacketSoundEffect)event.getPacket()).func_186978_a() == SoundEvents.field_187719_p) event.cancel();  });
   }

   BooleanSetting noOffhandCrash;
   @EventHandler
   private final Listener<PacketEvent.Receive> receiveListener;

   public void onUpdate() {
     if (mc.field_71441_e != null && ((Boolean)this.noSlimeCrash.getValue()).booleanValue())
       mc.field_71441_e.field_72996_f.forEach(entity -> {
             if (entity instanceof EntitySlime) {
               EntitySlime slime = (EntitySlime)entity;
               if (slime.func_70809_q() > 4)
                 mc.field_71441_e.func_72900_e(entity);
             }
           });
   }
 }
