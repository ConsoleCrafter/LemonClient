package com.lemonclient.client.module.modules.misc;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.client.module.Module.Declaration;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketClientStatus;
 import net.minecraft.util.math.BlockPos;
 import net.minecraftforge.client.event.GuiOpenEvent;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.api.setting.values.StringSetting;
 import net.minecraft.network.play.client.CPacketChatMessage;

 @Declaration(name = "AutoRespawn", category = Category.Misc)
 public class AutoRespawn extends Module {
   BooleanSetting respawn;
   BooleanSetting coords;
   BooleanSetting respawnMessage;
   StringSetting message;
   IntegerSetting respawnMessageDelay;

   public AutoRespawn() {
     this.respawn = registerBoolean("Respawn", false);
     this.coords = registerBoolean("Death Coords", false);
     this.respawnMessage = registerBoolean("Respawn Message", false);
     this.message = registerString("Message", "/kit name");
     this.respawnMessageDelay = registerInteger("Msg Delay(ms)", 0, 0, 5000);

     this.sentRespawnMessage = true;

     this.livingDeathEventListener = new Listener<>(event -> { if (!isEnabled()) return;  if (event.getGui() instanceof net.minecraft.client.gui.GuiGameOver) { this.isDead = true; this.deathPos = PlayerUtil.getPlayerPos(); this.sentRespawnMessage = true; if (((Boolean)this.respawn.getValue()).booleanValue()) { event.setCanceled(true); mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketClientStatus(CPacketClientStatus.State.PERFORM_RESPAWN)); }  }  });
   }

   private boolean isDead;

   private boolean sentRespawnMessage;

   long timeSinceRespawn;

   BlockPos deathPos;

   @EventHandler
   private final Listener<GuiOpenEvent> livingDeathEventListener;

   public void onUpdate() {
     if (mc.field_71439_g == null) {
       return;
     }
     if (this.isDead && mc.field_71439_g.func_70089_S()) {
       if (((Boolean)this.coords.getValue()).booleanValue()) {
         MessageBus.sendMessage("You died at X:" + this.deathPos.func_177958_n() + ", Y:" + this.deathPos.func_177956_o() + ", Z:" + this.deathPos.func_177952_p() + ".", false);
       }
       if (((Boolean)this.respawnMessage.getValue()).booleanValue()) {
         this.sentRespawnMessage = false;
         this.timeSinceRespawn = System.currentTimeMillis();
       }
       this.isDead = false;
     }

     if (!this.sentRespawnMessage &&
       System.currentTimeMillis() - this.timeSinceRespawn > ((Integer)this.respawnMessageDelay.getValue()).intValue()) {
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketChatMessage(this.message.getText()));
       this.sentRespawnMessage = true;
     }
   }
 }
