package com.lemonclient.client.module.modules.hud;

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

 @Declaration(name = "Frames", category = Category.HUD, drawn = false)
 @HUDModule.Declaration(posX = 0, posZ = 0)
 public class Frames
   extends HUDModule {
   int frames;
   private final FrameList list = new FrameList();

   public void populate(ITheme theme) {
     this.component = (IFixedComponent)new ListComponent((ILabeled)new Labeled(getName(), null, () -> true), this.position, getName(), this.list, 9, 1);
   }

   private class FrameList implements HUDList {
     private FrameList() {}

     public int getSize() {
       return 1;
     }

     public String getItem(int index) {
       try {
         return "FPS " + Minecraft.func_175610_ah();
       } catch (Exception e) {
         return "FPS 0";
       }
     }

     public Color getItemColor(int index) {
       return Color.WHITE;
     }

     public boolean sortUp() {
       return true;
     }

     public boolean sortRight() {
       return false;
     }
   }
 }
