package com.lemonclient.client.module.modules.misc;

 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import net.minecraft.init.Items;

 @Declaration(name = "FastPlace", category = Category.Misc)
 public class FastPlace extends Module {
   BooleanSetting exp = registerBoolean("Exp", false);
   BooleanSetting crystals = registerBoolean("Crystals", false);
   BooleanSetting offhandCrystal = registerBoolean("Offhand Crystal", false);
   BooleanSetting everything = registerBoolean("Everything", false);

   public void onUpdate() {
     if ((((Boolean)this.exp.getValue()).booleanValue() && mc.field_71439_g.func_184614_ca().func_77973_b() == Items.field_151062_by) || mc.field_71439_g.func_184592_cb().func_77973_b() == Items.field_151062_by) {
       mc.field_71467_ac = 0;
     }

     if (((Boolean)this.crystals.getValue()).booleanValue() && mc.field_71439_g.func_184614_ca().func_77973_b() == Items.field_185158_cP) {
       mc.field_71467_ac = 0;
     }

     if (((Boolean)this.offhandCrystal.getValue()).booleanValue() && mc.field_71439_g.func_184592_cb().func_77973_b() == Items.field_185158_cP) {
       mc.field_71467_ac = 0;
     }

     if (((Boolean)this.everything.getValue()).booleanValue()) {
       mc.field_71467_ac = 0;
     }

     mc.field_71442_b.field_78781_i = 0;
   }
 }
