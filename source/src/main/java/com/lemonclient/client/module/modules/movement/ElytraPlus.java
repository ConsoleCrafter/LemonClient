package com.lemonclient.client.module.modules.movement;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.Arrays;
 import net.minecraft.entity.Entity;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketEntityAction;
 import net.minecraft.util.math.MathHelper;

 @Declaration(name = "Elytra+", category = Category.Movement)
 public class ElytraPlus extends Module {
   ModeSetting mode = registerMode("Mode", Arrays.asList(new String[] { "Boost", "Fly" }), "Fly");

   public void onUpdate() {
     float yaw;
     if (!mc.field_71439_g.func_184613_cA()) {
       return;
     }
     switch ((String)this.mode.getValue()) {
       case "Boost":
         if (mc.field_71439_g.func_70090_H()) {
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.START_FALL_FLYING));
           return;
         }
         if (mc.field_71474_y.field_74314_A.func_151470_d()) {
           mc.field_71439_g.field_70181_x += 0.08D;
         } else if (mc.field_71474_y.field_74311_E.func_151470_d()) {
           mc.field_71439_g.field_70181_x -= 0.04D;
         }
         if (mc.field_71474_y.field_74351_w.func_151470_d()) {
           float f = (float)Math.toRadians(mc.field_71439_g.field_70177_z);
           mc.field_71439_g.field_70159_w -= (MathHelper.func_76126_a(f) * 0.05F);
           mc.field_71439_g.field_70179_y += (MathHelper.func_76134_b(f) * 0.05F);
           break;
         }
         if (!mc.field_71474_y.field_74368_y.func_151470_d())
           break;  yaw = (float)Math.toRadians(mc.field_71439_g.field_70177_z);
         mc.field_71439_g.field_70159_w += (MathHelper.func_76126_a(yaw) * 0.05F);
         mc.field_71439_g.field_70179_y -= (MathHelper.func_76134_b(yaw) * 0.05F);
         break;

       case "Fly":
         mc.field_71439_g.field_71075_bZ.field_75100_b = true;
         break;
     }
   }

   protected void onDisable() {
     if (mc.field_71439_g.field_71075_bZ.field_75098_d) {
       return;
     }
     mc.field_71439_g.field_71075_bZ.field_75100_b = false;
   }
 }
