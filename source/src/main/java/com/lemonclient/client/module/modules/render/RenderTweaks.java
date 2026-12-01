package com.lemonclient.client.module.modules.render;

 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import net.minecraft.client.renderer.ItemRenderer;

 @Declaration(name = "RenderTweaks", category = Category.Render)
 public class RenderTweaks
   extends Module {
   public BooleanSetting viewClip = registerBoolean("View Clip", false);
   BooleanSetting nekoAnimation = registerBoolean("Neko Animation", false);
   BooleanSetting lowOffhand = registerBoolean("Low Offhand", false);
   DoubleSetting lowOffhandSlider = registerDouble("Offhand Height", 1.0D, 0.1D, 1.0D);
   BooleanSetting fovChanger = registerBoolean("FOV", false);
   IntegerSetting fovChangerSlider = registerInteger("FOV Slider", 90, 70, 200);

   ItemRenderer itemRenderer = mc.field_71460_t.field_78516_c;

   private float oldFOV;

   public void onUpdate() {
     if (((Boolean)this.nekoAnimation.getValue()).booleanValue() &&
       mc.field_71439_g.func_184614_ca().func_77973_b() instanceof net.minecraft.item.ItemSword && mc.field_71460_t.field_78516_c.field_187470_g >= 0.9D) {
       mc.field_71460_t.field_78516_c.field_187469_f = 1.0F;
       mc.field_71460_t.field_78516_c.field_187467_d = mc.field_71439_g.func_184614_ca();
     }

     if (((Boolean)this.lowOffhand.getValue()).booleanValue()) {
       this.itemRenderer.field_187471_h = ((Double)this.lowOffhandSlider.getValue()).floatValue();
     }
     if (((Boolean)this.fovChanger.getValue()).booleanValue()) {
       mc.field_71474_y.field_74334_X = ((Integer)this.fovChangerSlider.getValue()).intValue();
     }
     if (!((Boolean)this.fovChanger.getValue()).booleanValue()) {
       mc.field_71474_y.field_74334_X = this.oldFOV;
     }
   }

   public void onEnable() {
     this.oldFOV = mc.field_71474_y.field_74334_X;
   }

   public void onDisable() {
     mc.field_71474_y.field_74334_X = this.oldFOV;
   }
 }
