package com.lemonclient.client.module.modules.movement;

 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import net.minecraft.util.math.BlockPos;

 @Declaration(name = "FastFall", category = Category.Movement)
 public class FastFall extends Module {
   DoubleSetting dist = registerDouble("Min Distance", 3.0D, 0.0D, 25.0D);
   DoubleSetting speed = registerDouble("Multiplier", 3.0D, 0.0D, 10.0D);

   public void onUpdate() {
     if (mc.field_71441_e.func_175623_d(new BlockPos(mc.field_71439_g.func_174791_d())) &&
       mc.field_71439_g.field_70122_E && (
       !mc.field_71439_g.func_184613_cA() || mc.field_71439_g.field_70143_R < ((Double)this.dist
       .getValue()).doubleValue() || !mc.field_71439_g.field_71075_bZ.field_75100_b))
     {
       mc.field_71439_g.field_70181_x -= ((Double)this.speed.getValue()).doubleValue();
     }
   }
 }
