package com.lemonclient.client.module.modules.misc;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.event.events.RenderEntityEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import net.minecraft.network.play.server.SPacketSoundEffect;
import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.util.SoundCategory;
 import net.minecraft.network.play.server.SPacketSpawnMob;
 import net.minecraft.init.SoundEvents;

 @Declaration(name = "AntiLag", category = Category.Misc)
 public class NoLag extends Module {
   BooleanSetting particles;
   BooleanSetting effect;
   BooleanSetting soundEffect;
   BooleanSetting skulls;
   BooleanSetting tnt;
   BooleanSetting parrots;
   BooleanSetting spawn;
   @EventHandler
   private final Listener<PacketEvent.Receive> receiveListener;
   @EventHandler
   private final Listener<RenderEntityEvent> renderEntityEventListener;

   public NoLag() {
     this.particles = registerBoolean("Particles", true);
     this.effect = registerBoolean("Effect", true);
     this.soundEffect = registerBoolean("Sound Effect", true);
     this.skulls = registerBoolean("Skull", true);
     this.tnt = registerBoolean("Tnt", true);
     this.parrots = registerBoolean("Parrot", true);
     this.spawn = registerBoolean("Spawn", true);

     this.receiveListener = new Listener<>(event -> { if (event.getPacket() instanceof net.minecraft.network.play.server.SPacketParticles && ((Boolean)this.particles.getValue()).booleanValue()) event.cancel();  if (event.getPacket() instanceof net.minecraft.network.play.server.SPacketEffect && ((Boolean)this.effect.getValue()).booleanValue()) event.cancel();  if (event.getPacket() instanceof SPacketSoundEffect && ((Boolean)this.soundEffect.getValue()).booleanValue()) { SPacketSoundEffect packet = (SPacketSoundEffect)event.getPacket(); if (packet.func_186977_b() == SoundCategory.PLAYERS && packet.func_186978_a() == SoundEvents.field_187719_p) event.cancel();  if (packet.func_186977_b() == SoundCategory.WEATHER && packet.func_186978_a() == SoundEvents.field_187754_de) event.cancel();  }  if (event.getPacket() instanceof SPacketSpawnMob && ((Boolean)this.spawn.getValue()).booleanValue()) { SPacketSpawnMob packet = (SPacketSpawnMob)event.getPacket(); if (packet.func_149025_e() == 55) event.cancel();  }  });

     this.renderEntityEventListener = new Listener<>(event -> { if (((Boolean)this.skulls.getValue()).booleanValue() && event.getEntity() instanceof net.minecraft.entity.projectile.EntityWitherSkull) event.cancel();  if (((Boolean)this.tnt.getValue()).booleanValue() && event.getEntity() instanceof net.minecraft.entity.item.EntityTNTPrimed) event.cancel();  if (((Boolean)this.parrots.getValue()).booleanValue() && event.getEntity() instanceof net.minecraft.entity.passive.EntityParrot) event.cancel();  });
   }

   public void onDisable() {
     mc.field_71438_f.func_72712_a();
     super.onDisable();
   }
 }
