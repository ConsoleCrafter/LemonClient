package com.lemonclient.client.module.modules.gui;

 import com.lemonclient.api.setting.Setting;
 import com.lemonclient.api.setting.SettingsManager;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.Arrays;
 import java.util.Collections;
 import java.util.function.Supplier;

 @Declaration(name = "ClickGUI", category = Category.GUI, bind = 25, drawn = false)
 public class ClickGuiModule
   extends Module
 {
   public IntegerSetting scrollSpeed = registerInteger("Scroll Speed", 10, 1, 20);
   public IntegerSetting animationSpeed = registerInteger("Animation Speed", 300, 0, 1000);
   public ModeSetting scrolling = registerMode("Scrolling", Arrays.asList(new String[] { "Screen", "Container" }), "Container");
   public BooleanSetting showHUD = registerBoolean("Show HUD Panels", false);
   public BooleanSetting csgoLayout = registerBoolean("CSGO Layout", false);
   public ModeSetting theme = registerMode("Skin", Collections.singletonList("Clear"), "Clear", () -> Boolean.valueOf(false));
   public BooleanSetting gradient = registerBoolean("Gradient", true);

   public void onEnable() {
     LemonClient.INSTANCE.gameSenseGUI.enterGUI();
     disable();
   }

   public ColorSetting registerColor(String name, String configName, Supplier<Boolean> isVisible, boolean rainbow, boolean rainbowEnabled, boolean alphaEnabled, GSColor value) {
     ColorSetting setting = new ColorSetting(name, configName, this, isVisible, rainbow, rainbowEnabled, alphaEnabled, value);
     SettingsManager.addSetting((Setting)setting);
     return setting;
   }
 }
