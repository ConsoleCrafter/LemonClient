package com.lemonclient.client.module.modules.dev;
 import com.lemonclient.api.event.events.PlayerMoveEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module.Declaration;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.entity.MoverType;
 import net.minecraft.util.MovementInput;
 import com.lemonclient.client.module.Module;

 @Declaration(name = "AntiPush", category = Category.Dev, priority = 1000)
 public class AntiPush extends Module {
   public AntiPush() {
     this.move = registerBoolean("Move", false);

     this.playerMoveEventListener = new Listener<>(event -> { MoverType moverType = event.getType(); if (moverType != MoverType.SELF && moverType != MoverType.PLAYER) event.cancel();  });
   }

   BooleanSetting move;
   @EventHandler
   public final Listener<PlayerMoveEvent> playerMoveEventListener;

   public void fast() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L || !((Boolean)this.move.getValue()).booleanValue())
       return;
     MovementInput input = mc.field_71439_g.field_71158_b;
     if (input.field_192832_b == 0.0D && input.field_78902_a == 0.0D) {
       mc.field_71439_g.field_70159_w = 0.0D;
       mc.field_71439_g.field_70179_y = 0.0D;
     }
   }
 }
