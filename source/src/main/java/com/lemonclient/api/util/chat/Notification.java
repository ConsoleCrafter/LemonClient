package com.lemonclient.api.util.chat;

 import com.lemonclient.api.util.font.FontUtil;
 import com.lemonclient.api.util.misc.Wrapper;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.api.util.render.RenderUtil;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.client.module.modules.gui.ColorMain;
 import com.lemonclient.client.module.modules.hud.Notifications;
 import java.awt.Color;
 import net.minecraft.client.gui.ScaledResolution;
 import net.minecraft.util.text.TextFormatting;

 public class Notification
 {
   public String text;
   public double width;
   public double height = 30.0D;

   public float x;

   public String mark;
   Type type;
   AnimationUtil animationUtils = new AnimationUtil(); public float y; public float position; public boolean in = true;
   AnimationUtil yAnimationUtils = new AnimationUtil();

   public Notification(String text, Type type) {
     String mark = "";
     this.type = type;
     if (((Boolean)((Notifications)ModuleManager.getModule(Notifications.class)).mark.getValue()).booleanValue()) {
       switch (this.type) {
         case ERROR:
           mark = TextFormatting.DARK_RED + ICON_NOTIFY_ERROR + " ";
           break;

         case INFO:
           mark = TextFormatting.YELLOW + ICON_NOTIFY_INFO + " ";
           break;

         case SUCCESS:
           mark = TextFormatting.GREEN + ICON_NOTIFY_SUCCESS + " ";
           break;

         case WARNING:
           mark = TextFormatting.RED + ICON_NOTIFY_WARN + " ";
           break;

         case DISABLE:
           mark = TextFormatting.RED + ICON_NOTIFY_DISABLED + " ";
           break;
       }

     }
     this.text = text;
     this.mark = mark;
     ColorMain colorMain = (ColorMain)ModuleManager.getModule(ColorMain.class);
     this.width = (FontUtil.getStringWidth(((Boolean)colorMain.customFont.getValue()).booleanValue(), this.text) + 25);
     this.x = (float)this.width;
   }

   public void onRender() {
     int i = 0;
     for (Notification notification1 : NotificationManager.notifications) {
       if (notification1 == this)
         break;  i++;
     }

     Notifications notification = (Notifications)ModuleManager.getModule(Notifications.class);
     this.y = this.yAnimationUtils.animate((float)(i * (this.height + 5.0D)), this.y, ((Double)notification.ySpeed.getValue()).floatValue());
     ScaledResolution sr = new ScaledResolution(Wrapper.getMinecraft());
     ColorMain colorMain = (ColorMain)ModuleManager.getModule(ColorMain.class);
     int color = getColor(notification.backGround.getValue());
     Color outlineColor = getOutColor(notification.backGround.getValue());

     switch (this.type) {
       case ERROR:
         color = getColor(notification.errorBackGround.getValue());
         outlineColor = getOutColor(notification.errorBackGround.getValue());
         break;

       case SUCCESS:
         color = getColor(notification.successBackGround.getValue());
         outlineColor = getOutColor(notification.successBackGround.getValue());
         break;

       case WARNING:
         color = getColor(notification.warningBackGround.getValue());
         outlineColor = getOutColor(notification.warningBackGround.getValue());
         break;

       case DISABLE:
         color = getColor(notification.disableBackGround.getValue());
         outlineColor = getOutColor(notification.disableBackGround.getValue());
         break;
     }

     RenderUtil.drawRectS((sr.func_78326_a() + this.x) - this.width, ((sr
         .func_78328_b() - 50) - this.y) - this.height, sr
         .func_78326_a() + this.x, (sr
         .func_78328_b() - 50) - this.y, color);

     if (((Boolean)notification.outline.getValue()).booleanValue()) {
       RenderUtil.drawRectSOutline((sr.func_78326_a() + this.x) - this.width, ((sr
           .func_78328_b() - 50) - this.y) - this.height, (sr
           .func_78326_a() + this.x), ((sr
           .func_78328_b() - 50) - this.y), outlineColor);
     }

     FontUtil.drawStringWithShadow(((Boolean)colorMain.customFont.getValue()).booleanValue(), this.text, this.mark, (int)((sr.func_78326_a() + this.x) - this.width + 10.0D), (int)(sr.func_78328_b() - 50.0F - this.y - 18.0F), new GSColor(204, 204, 204, 232));
   }
   private int getColor(GSColor color) {
     Notifications notifications = (Notifications)ModuleManager.getModule(Notifications.class);
     return (new Color(color.getRed(), color.getGreen(), color.getBlue(), ((Integer)notifications.alpha.getValue()).intValue())).getRGB();
   }

   private Color getOutColor(GSColor color) {
     Notifications notifications = (Notifications)ModuleManager.getModule(Notifications.class);
     return new Color(color.getRed(), color.getGreen(), color.getBlue(), ((Integer)notifications.outlineAlpha.getValue()).intValue());
   }

   public static String ICON_NOTIFY_INFO = "ℹ";
   public static String ICON_NOTIFY_SUCCESS = "✓";
   public static String ICON_NOTIFY_WARN = "⚠";
   public static String ICON_NOTIFY_ERROR = "⚠";
   public static String ICON_NOTIFY_DISABLED = "✗";

   public enum Type
   {
     SUCCESS,
     INFO,
     WARNING,
     ERROR,
     DISABLE;
   }
 }
