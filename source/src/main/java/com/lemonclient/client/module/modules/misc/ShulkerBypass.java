package com.lemonclient.client.module.modules.misc;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.chat.Notification;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import net.minecraft.client.Minecraft;

 @Declaration(name = "Peek", category = Category.Misc)
 public class ShulkerBypass extends Module {
   BooleanSetting notifications = registerBoolean("Notification", false);
   BooleanSetting shulker = registerBoolean("Shulker", true);
   IntegerSetting cmdDelay = registerInteger("Shulker Delay", 0, 0, 20);
   BooleanSetting map = registerBoolean("Map", true);
   BooleanSetting book = registerBoolean("Book", true);
   public static boolean notification;
   public static boolean shulkers;

   public void onEnable() {
     if ((Minecraft.func_71410_x()).field_71439_g == null)
       return;  MessageBus.sendMessage("[ShulkerBypass] To use this throw a shulker on the ground", Notification.Type.INFO, "Peek", 3, ((Boolean)this.notifications.getValue()).booleanValue());
   }
   public static boolean maps; public static boolean books; public static int delay;

   public void onUpdate() {
     notification = ((Boolean)this.notifications.getValue()).booleanValue();
     delay = ((Integer)this.cmdDelay.getValue()).intValue();
     shulkers = ((Boolean)this.shulker.getValue()).booleanValue();
     maps = ((Boolean)this.map.getValue()).booleanValue();
     books = ((Boolean)this.book.getValue()).booleanValue();
   }
 }
