package com.lemonclient.api.util.font;

 import com.lemonclient.api.util.render.FontRenderer;
 import java.awt.Color;
 import net.minecraft.client.Minecraft;
 import org.lwjgl.opengl.GL11;

 public class RootFontRenderer
   implements FontRenderer {
   private final float fontsize;
   private final net.minecraft.client.gui.FontRenderer fontRenderer = (Minecraft.func_71410_x()).field_71466_p;

   public RootFontRenderer(float fontsize) {
     this.fontsize = fontsize;
   }

   public int getFontHeight() {
     return (int)((Minecraft.func_71410_x()).field_71466_p.field_78288_b * this.fontsize);
   }

   public int getStringHeight(String text) {
     return getFontHeight();
   }

   public int getStringWidth(String text) {
     return (int)(this.fontRenderer.func_78256_a(text) * this.fontsize);
   }

   public void drawString(int x, int y, String text) {
     drawString(x, y, 255, 255, 255, text);
   }

   public void drawString(int x, int y, int r, int g, int b, String text) {
     drawString(x, y, 0xFF000000 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | b & 0xFF, text);
   }

   public void drawString(int x, int y, Color color, String text) {
     drawString(x, y, color.getRGB(), text);
   }

   public void drawString(int x, int y, int colour, String text) {
     drawString(x, y, colour, text, true);
   }

   public void drawString(int x, int y, int colour, String text, boolean shadow) {
     prepare(x, y);
     (Minecraft.func_71410_x()).field_71466_p.func_175065_a(text, 0.0F, 0.0F, colour, shadow);
     pop(x, y);
   }

   public void drawStringWithShadow(int x, int y, int r, int g, int b, String text) {
     drawString(x, y, 0xFF000000 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | b & 0xFF, text, true);
   }

   private void prepare(int x, int y) {
     GL11.glEnable(3553);
     GL11.glEnable(3042);
     GL11.glTranslatef(x, y, 0.0F);
     GL11.glScalef(this.fontsize, this.fontsize, 1.0F);
     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void pop(int x, int y) {
     GL11.glScalef(1.0F / this.fontsize, 1.0F / this.fontsize, 1.0F);
     GL11.glTranslatef(-x, -y, 0.0F);
     GL11.glDisable(3553);
   }
 }
