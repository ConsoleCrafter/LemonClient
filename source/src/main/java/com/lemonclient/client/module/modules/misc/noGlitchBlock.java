package com.lemonclient.client.module.modules.misc;

 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;

 @Declaration(name = "NoGlitchBlock", category = Category.Misc)
 public class noGlitchBlock extends Module {
   public BooleanSetting breakBlock = registerBoolean("Break", true);
   public BooleanSetting placeBlock = registerBoolean("Place", true);
 }
