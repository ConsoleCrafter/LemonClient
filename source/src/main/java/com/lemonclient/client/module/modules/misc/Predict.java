package com.lemonclient.client.module.modules.misc;
 import com.lemonclient.api.event.events.RenderEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.player.PredictUtil;
 import com.lemonclient.api.util.render.RenderUtil;
 import com.lemonclient.client.module.Module.Declaration;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.EntityLivingBase;
 import net.minecraft.entity.player.EntityPlayer;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Category;

 @Declaration(name = "Predict", category = Category.Misc)
 public class Predict extends Module {
   IntegerSetting range = registerInteger("Range", 10, 0, 100);
   IntegerSetting tickPredict = registerInteger("Tick Predict", 8, 0, 30);
   BooleanSetting calculateYPredict = registerBoolean("Calculate Y Predict", true);
   IntegerSetting startDecrease = registerInteger("Start Decrease", 39, 0, 200, () -> (Boolean)this.calculateYPredict.getValue());
   IntegerSetting exponentStartDecrease = registerInteger("Exponent Start", 2, 1, 5, () -> (Boolean)this.calculateYPredict.getValue());
   IntegerSetting decreaseY = registerInteger("Decrease Y", 2, 1, 5, () -> (Boolean)this.calculateYPredict.getValue());
   IntegerSetting exponentDecreaseY = registerInteger("Exponent Decrease Y", 1, 1, 3, () -> (Boolean)this.calculateYPredict.getValue());
   BooleanSetting splitXZ = registerBoolean("Split XZ", true);
   BooleanSetting hideSelf = registerBoolean("Hide Self", false);
   IntegerSetting width = registerInteger("Line Width", 2, 1, 5);
   BooleanSetting justOnce = registerBoolean("Just Once", false);
   BooleanSetting manualOutHole = registerBoolean("Manual Out Hole", false);
   BooleanSetting aboveHoleManual = registerBoolean("Above Hole Manual", false, () -> (Boolean)this.manualOutHole.getValue());
   BooleanSetting stairPredict = registerBoolean("Stair Predict", false);
   IntegerSetting nStair = registerInteger("N Stair", 2, 1, 4, () -> (Boolean)this.stairPredict.getValue());
   DoubleSetting speedActivationStair = registerDouble("Speed Activation Stair", 0.3D, 0.0D, 1.0D, () -> (Boolean)this.stairPredict.getValue());
   ColorSetting mainColor = registerColor("Color");

   public void onWorldRender(RenderEvent event) {
     PredictUtil.PredictSettings settings = new PredictUtil.PredictSettings(((Integer)this.tickPredict.getValue()).intValue(), ((Boolean)this.calculateYPredict.getValue()).booleanValue(), ((Integer)this.startDecrease.getValue()).intValue(), ((Integer)this.exponentStartDecrease.getValue()).intValue(), ((Integer)this.decreaseY.getValue()).intValue(), ((Integer)this.exponentDecreaseY.getValue()).intValue(), ((Boolean)this.splitXZ.getValue()).booleanValue(), ((Boolean)this.manualOutHole.getValue()).booleanValue(), ((Boolean)this.aboveHoleManual.getValue()).booleanValue(), ((Boolean)this.stairPredict.getValue()).booleanValue(), ((Integer)this.nStair.getValue()).intValue(), ((Double)this.speedActivationStair.getValue()).doubleValue());
     mc.field_71441_e.field_73010_i.stream().filter(entity -> (!((Boolean)this.hideSelf.getValue()).booleanValue() || entity != mc.field_71439_g)).filter(this::rangeEntityCheck).forEach(entity -> {
           EntityPlayer clonedPlayer = PredictUtil.predictPlayer((EntityLivingBase)entity, settings);
           RenderUtil.drawBoundingBox(clonedPlayer.func_174813_aQ(), ((Integer)this.width.getValue()).intValue(), this.mainColor.getColor());
         });
     if (((Boolean)this.justOnce.getValue()).booleanValue())
       disable();
   }

   private boolean rangeEntityCheck(Entity entity) {
     return (entity.func_70032_d((Entity)mc.field_71439_g) <= ((Integer)this.range.getValue()).intValue());
   }
 }
