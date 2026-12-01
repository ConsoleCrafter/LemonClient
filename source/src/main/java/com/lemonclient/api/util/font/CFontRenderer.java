package com.lemonclient.api.util.font;

 import com.lemonclient.api.util.render.GSColor;
 import java.awt.Color;
 import java.awt.Font;
 import java.util.ArrayList;
 import java.util.List;
 import net.minecraft.client.renderer.GlStateManager;
 import net.minecraft.client.renderer.texture.DynamicTexture;
 import org.lwjgl.opengl.GL11;

 public class CFontRenderer
   extends CFont {
   protected CFont.CharData[] boldChars = new CFont.CharData[256];
   protected CFont.CharData[] italicChars = new CFont.CharData[256];
   protected CFont.CharData[] boldItalicChars = new CFont.CharData[256];

   private final int[] colorCode = new int[32]; String fontName; int fontSize; boolean noAlias; boolean metrics;
   private final String colorcodeIdentifiers = "0123456789abcdefklmnor"; protected DynamicTexture texBold; protected DynamicTexture texItalic; protected DynamicTexture texItalicBold;

   public CFontRenderer(Font font, boolean antiAlias, boolean fractionalMetrics) {
     super(font, antiAlias, fractionalMetrics);

     this.fontName = "Arial";
     this.fontSize = 18;
     this.noAlias = false;
     this.metrics = true;
     setupMinecraftColorcodes();
     setupBoldItalicIDs(); } public String getFontName() {
     return this.fontName;
   }

   public int getFontSize() {
     return this.fontSize;
   }

   public void setFontName(String newName) {
     this.fontName = newName;
   }

   public void setFontSize(int newSize) {
     this.fontSize = newSize;
   }

   public float drawStringWithShadow(String text, double x, double y, GSColor color) {
     float shadowWidth = drawString(text, x + 1.0D, y + 1.0D, color, true);
     return Math.max(shadowWidth, drawString(text, x, y, color, false));
   }

   public float drawString(String text, float x, float y, GSColor color) {
     return drawString(text, x, y, color, false);
   }

   public float drawCenteredStringWithShadow(String text, float x, float y, GSColor color) {
     return drawStringWithShadow(text, (x - (getStringWidth(text) / 2)), y, color);
   }

   public float drawCenteredString(String text, float x, float y, GSColor color) {
     return drawString(text, x - (getStringWidth(text) / 2), y, color);
   }

   public float drawString(String text, double x, double y, GSColor gsColor, boolean shadow) {
     x--;
     y -= 2.0D;
     GSColor color = new GSColor((Color)gsColor);
     if (text == null) return 0.0F;
     if (color.getRed() == 255 && color.getGreen() == 255 && color.getBlue() == 255 && color.getAlpha() == 32)
       color = new GSColor(255, 255, 255);
     if (color.getAlpha() < 4) color = new GSColor(color, 255);
     if (shadow) {
       color = new GSColor(color.getRed() / 4, color.getGreen() / 4, color.getBlue() / 4, color.getAlpha());
     }
     CFont.CharData[] currentData = this.charData;
     boolean randomCase = false;
     boolean bold = false;
     boolean italic = false;
     boolean strikethrough = false;
     boolean underline = false;
     boolean render = true;
     x *= 2.0D;
     y *= 2.0D;
     if (render) {
       GlStateManager.func_179094_E();
       GlStateManager.func_179139_a(0.5D, 0.5D, 0.5D);
       GlStateManager.func_179147_l();
       GlStateManager.func_179112_b(770, 771);
       GlStateManager.func_179131_c(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
       int size = text.length();
       GlStateManager.func_179098_w();
       GlStateManager.func_179144_i(this.tex.func_110552_b());

       for (int i = 0; i < size; i++) {
         char character = text.charAt(i);
         if (character == '§' && i < size) {
           int colorIndex = 21;
           try {
             colorIndex = "0123456789abcdefklmnor".indexOf(text.charAt(i + 1));
           } catch (Exception exception) {}

           if (colorIndex < 16) {
             bold = false;
             italic = false;
             randomCase = false;
             underline = false;
             strikethrough = false;
             GlStateManager.func_179144_i(this.tex.func_110552_b());

             currentData = this.charData;
             if (colorIndex < 0 || colorIndex > 15) colorIndex = 15;
             if (shadow) colorIndex += 16;
             int colorcode = this.colorCode[colorIndex];
             GlStateManager.func_179131_c((colorcode >> 16 & 0xFF) / 255.0F, (colorcode >> 8 & 0xFF) / 255.0F, (colorcode & 0xFF) / 255.0F, color.getAlpha());
           } else if (colorIndex == 16) {
             randomCase = true;
           } else if (colorIndex == 17) {
             bold = true;
             if (italic) {
               GlStateManager.func_179144_i(this.texItalicBold.func_110552_b());

               currentData = this.boldItalicChars;
             } else {
               GlStateManager.func_179144_i(this.texBold.func_110552_b());

               currentData = this.boldChars;
             }
           } else if (colorIndex == 18) {
             strikethrough = true;
           } else if (colorIndex == 19) {
             underline = true;
           } else if (colorIndex == 20) {
             italic = true;
             if (bold) {
               GlStateManager.func_179144_i(this.texItalicBold.func_110552_b());

               currentData = this.boldItalicChars;
             } else {
               GlStateManager.func_179144_i(this.texItalic.func_110552_b());

               currentData = this.italicChars;
             }
           } else if (colorIndex == 21) {
             bold = false;
             italic = false;
             randomCase = false;
             underline = false;
             strikethrough = false;
             GlStateManager.func_179131_c(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
             GlStateManager.func_179144_i(this.tex.func_110552_b());

             currentData = this.charData;
           }
           i++;
         } else if (character < currentData.length && character >= '\000') {
           GlStateManager.func_187447_r(4);
           drawChar(currentData, character, (float)x, (float)y);
           GlStateManager.func_187437_J();
           if (strikethrough)
             drawLine(x, y + ((currentData[character]).height / 2), x + (currentData[character]).width - 8.0D, y + ((currentData[character]).height / 2), 1.0F);
           if (underline)
             drawLine(x, y + (currentData[character]).height - 2.0D, x + (currentData[character]).width - 8.0D, y + (currentData[character]).height - 2.0D, 1.0F);
           x += ((currentData[character]).width - 8 + this.charOffset);
         }
       }
       GL11.glHint(3155, 4352);
       GlStateManager.func_179121_F();
     }
     return (float)x / 2.0F;
   }

   public int getStringWidth(String text) {
     if (text == null) {
       return 0;
     }
     int width = 0;
     CFont.CharData[] currentData = this.charData;
     boolean bold = false;
     boolean italic = false;
     int size = text.length();

     for (int i = 0; i < size; i++) {
       char character = text.charAt(i);
       if (character == '§' && i < size) {
         int colorIndex = "0123456789abcdefklmnor".indexOf(character);
         if (colorIndex < 16) {
           bold = false;
           italic = false;
         } else if (colorIndex == 17) {
           bold = true;
           if (italic) {
             currentData = this.boldItalicChars;
           } else {
             currentData = this.boldChars;
           }
         } else if (colorIndex == 20) {
           italic = true;
           if (bold) {
             currentData = this.boldItalicChars;
           } else {
             currentData = this.italicChars;
           }
         } else if (colorIndex == 21) {
           bold = false;
           italic = false;
           currentData = this.charData;
         }
         i++;
       } else if (character < currentData.length && character >= '\000') {
         width += (currentData[character]).width - 8 + this.charOffset;
       }
     }
     return width / 2;
   }

   public void setFont(Font font) {
     super.setFont(font);
     setupBoldItalicIDs();
   }

   public boolean getAntiAlias() {
     return this.noAlias;
   }

   public boolean getFractionalMetrics() {
     return this.metrics;
   }

   public void setAntiAlias(boolean antiAlias) {
     this.noAlias = antiAlias;
     super.setAntiAlias(antiAlias);
     setupBoldItalicIDs();
   }

   public void setFractionalMetrics(boolean fractionalMetrics) {
     this.metrics = fractionalMetrics;
     super.setFractionalMetrics(fractionalMetrics);
     setupBoldItalicIDs();
   }

   private void setupBoldItalicIDs() {
     this.texBold = setupTexture(this.font.deriveFont(1), this.antiAlias, this.fractionalMetrics, this.boldChars);
     this.texItalic = setupTexture(this.font.deriveFont(2), this.antiAlias, this.fractionalMetrics, this.italicChars);
     this.texItalicBold = setupTexture(this.font.deriveFont(3), this.antiAlias, this.fractionalMetrics, this.boldItalicChars);
   }

   private void drawLine(double x, double y, double x1, double y1, float width) {
     GlStateManager.func_179090_x();
     GlStateManager.func_187441_d(width);
     GlStateManager.func_187447_r(1);
     GL11.glVertex2d(x, y);
     GL11.glVertex2d(x1, y1);
     GlStateManager.func_187437_J();
     GlStateManager.func_179098_w();
   }

   public List<String> wrapWords(String text, double width) {
     List<String> finalWords = new ArrayList();
     if (getStringWidth(text) > width) {
       String[] words = text.split(" ");
       String currentWord = "";
       char lastColorCode = Character.MAX_VALUE;

       for (String word : words) {
         for (int i = 0; i < (word.toCharArray()).length; i++) {
           char c = word.toCharArray()[i];

           if (c == '§' && i < (word.toCharArray()).length - 1) {
             lastColorCode = word.toCharArray()[i + 1];
           }
         }
         if (getStringWidth(currentWord + word + " ") < width) {
           currentWord = currentWord + word + " ";
         } else {
           finalWords.add(currentWord);
           currentWord = "§" + lastColorCode + word + " ";
         }
       }
       if (currentWord.length() > 0) if (getStringWidth(currentWord) < width) {
           finalWords.add("§" + lastColorCode + currentWord + " ");
           currentWord = "";
         } else {
           for (String s : formatString(currentWord, width)) {
             finalWords.add(s);
           }
         }
     } else {
       finalWords.add(text);
     }
     return finalWords;
   }

   public List<String> formatString(String string, double width) {
     List<String> finalWords = new ArrayList();
     String currentWord = "";
     char lastColorCode = Character.MAX_VALUE;
     char[] chars = string.toCharArray();
     for (int i = 0; i < chars.length; i++) {
       char c = chars[i];

       if (c == '§' && i < chars.length - 1) {
         lastColorCode = chars[i + 1];
       }

       if (getStringWidth(currentWord + c) < width) {
         currentWord = currentWord + c;
       } else {
         finalWords.add(currentWord);
         currentWord = "§" + lastColorCode + c;
       }
     }

     if (currentWord.length() > 0) {
       finalWords.add(currentWord);
     }
     return finalWords;
   }

   private void setupMinecraftColorcodes() {
     for (int index = 0; index < 32; index++) {
       int noClue = (index >> 3 & 0x1) * 85;
       int red = (index >> 2 & 0x1) * 170 + noClue;
       int green = (index >> 1 & 0x1) * 170 + noClue;
       int blue = (index >> 0 & 0x1) * 170 + noClue;

       if (index == 6) {
         red += 85;
       }
       if (index >= 16) {
         red /= 4;
         green /= 4;
         blue /= 4;
       }
       this.colorCode[index] = (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
     }
   }
 }
