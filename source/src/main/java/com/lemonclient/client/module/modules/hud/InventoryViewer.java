package com.lemonclient.client.module.modules.hud;

 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.client.clickgui.LemonClientGUI;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.HUDModule;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lukflug.panelstudio.base.Context;
 import com.lukflug.panelstudio.base.IInterface;
 import com.lukflug.panelstudio.component.IFixedComponent;
 import com.lukflug.panelstudio.hud.HUDComponent;
 import com.lukflug.panelstudio.setting.ILabeled;
 import com.lukflug.panelstudio.setting.Labeled;
 import com.lukflug.panelstudio.theme.ITheme;
 import java.awt.Color;
 import java.awt.Dimension;
 import java.awt.Point;
 import java.awt.Rectangle;
 import net.minecraft.client.Minecraft;
 import net.minecraft.item.ItemStack;
 import net.minecraft.util.NonNullList;

 @Declaration(name = "InventoryViewer", category = Category.HUD, drawn = false)
 @HUDModule.Declaration(posX = 0, posZ = 10)
 public class InventoryViewer extends HUDModule {
   ColorSetting fillColor = registerColor("Fill", new GSColor(0, 0, 0, 100));
   IntegerSetting fill = registerInteger("Fill Alpha", 100, 0, 255);
   ColorSetting outlineColor = registerColor("Outline", new GSColor(255, 0, 0, 255));
   IntegerSetting outline = registerInteger("Outline Alpha", 255, 0, 255);

   public void populate(ITheme theme) {
     this.component = (IFixedComponent)new InventoryViewerComponent(theme);
   }

   private class InventoryViewerComponent
     extends HUDComponent {
     public InventoryViewerComponent(ITheme theme) {
       super((ILabeled)new Labeled(InventoryViewer.this.getName(), null, () -> true), InventoryViewer.this.position, InventoryViewer.this.getName());
     }

     public void render(Context context) {
       super.render(context);

       GSColor gSColor1 = new GSColor(InventoryViewer.this.fillColor.getValue(), ((Integer)InventoryViewer.this.fill.getValue()).intValue());
       context.getInterface().fillRect(context.getRect(), (Color)gSColor1, (Color)gSColor1, (Color)gSColor1, (Color)gSColor1);

       GSColor gSColor2 = new GSColor(InventoryViewer.this.outlineColor.getValue(), ((Integer)InventoryViewer.this.outline.getValue()).intValue());
       context.getInterface().fillRect(new Rectangle(context.getPos(), new Dimension((context.getSize()).width, 1)), (Color)gSColor2, (Color)gSColor2, (Color)gSColor2, (Color)gSColor2);
       context.getInterface().fillRect(new Rectangle(context.getPos(), new Dimension(1, (context.getSize()).height)), (Color)gSColor2, (Color)gSColor2, (Color)gSColor2, (Color)gSColor2);
       context.getInterface().fillRect(new Rectangle(new Point((context.getPos()).x + (context.getSize()).width - 1, (context.getPos()).y), new Dimension(1, (context.getSize()).height)), (Color)gSColor2, (Color)gSColor2, (Color)gSColor2, (Color)gSColor2);
       context.getInterface().fillRect(new Rectangle(new Point((context.getPos()).x, (context.getPos()).y + (context.getSize()).height - 1), new Dimension((context.getSize()).width, 1)), (Color)gSColor2, (Color)gSColor2, (Color)gSColor2, (Color)gSColor2);

       NonNullList<ItemStack> items = (Minecraft.func_71410_x()).field_71439_g.field_71071_by.field_70462_a;
       for (int size = items.size(), item = 9; item < size; item++) {
         int slotX = (context.getPos()).x + item % 9 * 18;
         int slotY = (context.getPos()).y + 2 + (item / 9 - 1) * 18;
         LemonClientGUI.renderItem((ItemStack)items.get(item), new Point(slotX, slotY));
       }
     }

     public Dimension getSize(IInterface inter) {
       return new Dimension(162, 56);
     }
   }
 }
