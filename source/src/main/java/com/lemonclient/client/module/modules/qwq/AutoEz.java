package com.lemonclient.client.module.modules.qwq;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import java.util.ArrayList;
 import java.util.List;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.EntityLivingBase;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.network.play.client.CPacketUseEntity;
 import net.minecraft.world.World;
 import net.minecraftforge.event.entity.living.LivingDeathEvent;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.StringSetting;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import java.util.Objects;
 import com.lemonclient.api.util.misc.MessageBus;

 @Declaration(name = "AutoEz", category = Category.qwq)
 public class AutoEz extends Module {
   public static AutoEz INSTANCE;
   public BooleanSetting hi;
   StringSetting msg;
   IntegerSetting delay;
   List<Target> targetedPlayers;
   int waited;
   @EventHandler
   private final Listener<PacketEvent.Send> sendListener;
   @EventHandler
   private final Listener<LivingDeathEvent> livingDeathEventListener;

   public AutoEz() {
     this.hi = registerBoolean("Use {name} for target name", true);
     this.msg = registerString("Msg", ">Ez");
     this.delay = registerInteger("Delay", 0, 0, 20);

     this.sendListener = new Listener<>(event -> { if (mc.field_71439_g != null) { if (this.targetedPlayers == null) this.targetedPlayers = new ArrayList<>();  if (this.waited > 0) return;  if (event.getPacket() instanceof CPacketUseEntity) { CPacketUseEntity cPacketUseEntity = (CPacketUseEntity)event.getPacket(); if (cPacketUseEntity.func_149565_c().equals(CPacketUseEntity.Action.ATTACK)) { Entity targetEntity = cPacketUseEntity.func_149564_a((World)mc.field_71441_e); if (targetEntity instanceof EntityPlayer) addTargetedPlayer(targetEntity.func_70005_c_());  }  }  }  });

     this.livingDeathEventListener = new Listener<>(event -> { if (mc.field_71439_g != null) { if (this.targetedPlayers == null) this.targetedPlayers = new ArrayList<>();  if (this.waited > 0) return;  EntityLivingBase entity = event.getEntityLiving(); if (entity != null && entity instanceof EntityPlayer) { EntityPlayer player = (EntityPlayer)entity; if (player.func_110143_aJ() <= 0.0F) { String name = player.func_70005_c_(); doAnnounce(name); }  }  }  });
     INSTANCE = this;
   }

   public void onEnable() {
     this.targetedPlayers = new ArrayList<>();
   }

   public void onDisable() {
     this.targetedPlayers = null;
   }

   public void onUpdate() {
     if (this.targetedPlayers == null) {
       this.targetedPlayers = new ArrayList<>();
     }
     this.waited--;
     if (this.waited > 0)
       return;
     List<String> nameList = new ArrayList<>();
     for (EntityPlayer player : mc.field_71441_e.field_73010_i) {
       String name = player.func_70005_c_();
       nameList.add(name);
       if (inList(name) &&
         player.func_110143_aJ() <= 0.0F) {
         doAnnounce(name);
       }
     }

     this.targetedPlayers.removeIf(target -> {
           if (!nameList.contains(target.name) || target.name.equals(""))
             return true;
           target.updateTime();
           return (target.time <= 0);
         });
   }
   private void doAnnounce(String name) {
     if (name.equals(mc.field_71439_g.func_70005_c_()))
       return;  boolean in = false;
     for (Target target : this.targetedPlayers) {
       if (target.name.equals(name)) {
         this.targetedPlayers.remove(target);
         in = true;
         break;
       }
     }
     if (!in)
       return;  String message = this.msg.getText();

     String messageSanitized = message.replace("{name}", name);
     if (messageSanitized.length() > 255) {
       messageSanitized = messageSanitized.substring(0, 255);
     }

     MessageBus.sendServerMessage(messageSanitized);
     this.waited = ((Integer)this.delay.getValue()).intValue();
   }

   public void addTargetedPlayer(String name) {
     if (!Objects.equals(name, mc.field_71439_g.func_70005_c_())) {
       if (this.targetedPlayers == null) this.targetedPlayers = new ArrayList<>();
       boolean added = false;
       for (Target target : this.targetedPlayers) {
         if (target.name.equals(name)) {
           target.update();
           added = true;
           break;
         }
       }
       if (!added) this.targetedPlayers.add(new Target(name));
     }
   }

   private boolean inList(String name) {
     for (Target target : this.targetedPlayers) {
       if (target.name.equals(name)) return true;
     }
     return false;
   }

   static class Target { String name;
     int time;

     public Target(String name) {
       this.name = name;
       this.time = 20;
     }

     void updateTime() {
       this.time--;
     }
     void update() {
       this.time = 20;
     } }

 }
