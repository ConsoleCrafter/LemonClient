package com.lemonclient.client.module.modules.hud;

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
 import net.minecraft.client.Minecraft;

 @Declaration(name = "Welcomer", category = Category.HUD, drawn = false)
 @HUDModule.Declaration(posX = 450, posZ = 0)
 public class Welcomer
   extends HUDModule {
   StringSetting prefix = registerString("Prefix", "Hi ");
   StringSetting suffix = registerString("Suffix", " :^)");
   ColorSetting color = registerColor("Color", new GSColor(255, 0, 0, 255));

   public void populate(ITheme theme) {
     this.component = (IFixedComponent)new ListComponent((ILabeled)new Labeled(getName(), null, () -> true), this.position, getName(), new WelcomerList(), 9, 1);
   }

   private class WelcomerList implements HUDList {
     private WelcomerList() {}

     public int getSize() {
       return 1;
     }

     public String getItem(int index) {
       return Welcomer.this.prefix.getText() + Welcomer.mc.field_71439_g.func_70005_c_() + Welcomer.this.suffix.getText();
     }

     public Color getItemColor(int index) {
       return (Color)Welcomer.this.color.getValue();
     }

     public boolean sortUp() {
       return false;
     }

     public boolean sortRight() {
       return false;
     }
   }
 }
