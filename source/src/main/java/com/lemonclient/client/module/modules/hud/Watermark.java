package com.lemonclient.client.module.modules.hud;

 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.setting.values.StringSetting;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.HUDModule;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lukflug.panelstudio.component.IFixedComponent;
 import com.lukflug.panelstudio.hud.HUDList;
 import com.lukflug.panelstudio.hud.ListComponent;
 import com.lukflug.panelstudio.setting.ILabeled;
 import com.lukflug.panelstudio.setting.Labeled;
 import com.lukflug.panelstudio.theme.ITheme;
 import java.awt.Color;

 @Declaration(name = "Watermark", category = Category.HUD, drawn = false)
 @HUDModule.Declaration(posX = 0, posZ = 0)
 public class Watermark extends HUDModule {
   BooleanSetting custom = registerBoolean("Custom", false);
   StringSetting text = registerString("Text", "");
   ColorSetting color = registerColor("Color", new GSColor(255, 0, 0, 255));

   public void populate(ITheme theme) {
     this.component = (IFixedComponent)new ListComponent((ILabeled)new Labeled(getName(), null, () -> true), this.position, getName(), new WatermarkList(), 9, 1);
   }

   private class WatermarkList implements HUDList {
     private WatermarkList() {}

     public int getSize() {
       return 1;
     }

     public String getItem(int index) {
       if (((Boolean)Watermark.this.custom.getValue()).booleanValue()) return Watermark.this.text.getText();
       return "LemonClient v0.0.9 | Cleaned by ConsoleCrafter";
     }

     public Color getItemColor(int index) {
       return (Color)Watermark.this.color.getValue();
     }

     public boolean sortUp() {
       return false;
     }

     public boolean sortRight() {
       return false;
     }
   }
 }
