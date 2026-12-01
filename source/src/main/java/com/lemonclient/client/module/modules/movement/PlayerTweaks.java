package com.lemonclient.client.module.modules.movement;
 import com.lemonclient.api.event.events.EntityCollisionEvent;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.event.events.WaterPushEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraftforge.client.event.InputUpdateEvent;
 import org.lwjgl.input.Keyboard;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.network.play.server.SPacketEntityVelocity;

 @Declaration(name = "PlayerTweaks", category = Category.Movement)
 public class PlayerTweaks extends Module {
   public BooleanSetting guiMove;
   BooleanSetting noPush;
   BooleanSetting noFall;
   public BooleanSetting noSlow;
   BooleanSetting antiKnockBack;

   public PlayerTweaks() {
     this.guiMove = registerBoolean("Gui Move", false);
     this.noPush = registerBoolean("No Push", false);
     this.noFall = registerBoolean("No Fall", false);
     this.noSlow = registerBoolean("No Slow", false);
     this.antiKnockBack = registerBoolean("Velocity", false);

     this.eventListener = new Listener<>(event -> { if (((Boolean)this.noSlow.getValue()).booleanValue() && mc.field_71439_g.func_184587_cr() && !mc.field_71439_g.func_184218_aH()) { (event.getMovementInput()).field_78902_a *= 5.0F; (event.getMovementInput()).field_192832_b *= 5.0F; }  });

     this.entityCollisionEventListener = new Listener<>(event -> { if (((Boolean)this.noPush.getValue()).booleanValue()) event.cancel();  });

     this.receiveListener = new Listener<>(event -> { if (((Boolean)this.antiKnockBack.getValue()).booleanValue()) { if (event.getPacket() instanceof SPacketEntityVelocity && ((SPacketEntityVelocity)event.getPacket()).func_149412_c() == mc.field_71439_g.func_145782_y()) event.cancel();  if (event.getPacket() instanceof net.minecraft.network.play.server.SPacketExplosion) event.cancel();  }  });

     this.sendListener = new Listener<>(event -> { if (((Boolean)this.noFall.getValue()).booleanValue() && event.getPacket() instanceof CPacketPlayer && mc.field_71439_g.field_70143_R >= 3.0D) { CPacketPlayer packet = (CPacketPlayer)event.getPacket(); packet.field_149474_g = true; }  });

     this.waterPushEventListener = new Listener<>(event -> { if (((Boolean)this.noPush.getValue()).booleanValue()) event.cancel();  });
   }

   @EventHandler
   private final Listener<InputUpdateEvent> eventListener;
   @EventHandler
   private final Listener<EntityCollisionEvent> entityCollisionEventListener;
   @EventHandler
   private final Listener<PacketEvent.Receive> receiveListener;
   @EventHandler
   private final Listener<PacketEvent.Send> sendListener;
   @EventHandler
   private final Listener<WaterPushEvent> waterPushEventListener;

   public void onUpdate() {
     if (((Boolean)this.guiMove.getValue()).booleanValue() && mc.field_71462_r != null && !(mc.field_71462_r instanceof net.minecraft.client.gui.GuiChat)) {
       if (Keyboard.isKeyDown(200))
         mc.field_71439_g.field_70125_A -= 5.0F;
       if (Keyboard.isKeyDown(208))
         mc.field_71439_g.field_70125_A += 5.0F;
       if (Keyboard.isKeyDown(205))
         mc.field_71439_g.field_70177_z += 5.0F;
       if (Keyboard.isKeyDown(203))
         mc.field_71439_g.field_70177_z -= 5.0F;
       if (mc.field_71439_g.field_70125_A > 90.0F)
         mc.field_71439_g.field_70125_A = 90.0F;
       if (mc.field_71439_g.field_70125_A < -90.0F)
         mc.field_71439_g.field_70125_A = -90.0F;
     }
   }
 }
