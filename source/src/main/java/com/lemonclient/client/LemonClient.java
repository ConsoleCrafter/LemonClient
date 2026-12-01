package com.lemonclient.client;

 import com.lemonclient.api.config.LoadConfig;
 import com.lemonclient.api.util.chat.notification.Notification;
 import com.lemonclient.api.util.chat.notification.NotificationType;
 import com.lemonclient.api.util.chat.notification.NotificationsManager;
 import com.lemonclient.api.util.chat.notification.notifications.BottomRightNotification;
 import com.lemonclient.api.util.font.CFontRenderer;
 import com.lemonclient.api.util.misc.IconUtil;
 import com.lemonclient.api.util.misc.ServerUtil;
 import com.lemonclient.api.util.player.PositionUtil;
 import com.lemonclient.api.util.player.SpeedUtil;
 import com.lemonclient.api.util.render.CapeUtil;
    import com.lemonclient.client.clickgui.LemonClientGUI;
 import com.lemonclient.client.command.CommandManager;
 import com.lemonclient.client.manager.ManagerLoader;
 import com.lemonclient.client.module.ModuleManager;
 import java.awt.Font;
 import java.io.InputStream;
 import java.nio.ByteBuffer;
   import me.zero.alpine.bus.EventBus;
 import me.zero.alpine.bus.EventManager;
 import net.minecraft.client.Minecraft;
 import net.minecraft.util.Util;
 import net.minecraftforge.fml.common.Mod;
 import net.minecraftforge.fml.common.Mod.EventHandler;
 import net.minecraftforge.fml.common.Mod.Instance;
 import net.minecraftforge.fml.common.event.FMLInitializationEvent;
 import org.apache.logging.log4j.LogManager;
 import org.apache.logging.log4j.Logger;
 import org.lwjgl.opengl.Display;

 @Mod(modid = "lemonclient", name = "Lemon Client", version = "v0.0.9", acceptedMinecraftVersions = "1.12.2")
 public class LemonClient
 {
   public static final String MODNAME = "Lemon Client";
   public static final String MODID = "lemonclient";
   public static final String MODVER = "v0.0.9";
   public static String Ver = "awdawdawdawd";
   public static String KEY = "vMQtVc69qr";
   public static final Logger LOGGER = LogManager.getLogger("Lemon Client");
   public static final EventBus EVENT_BUS = (EventBus)new EventManager();

   public static PositionUtil positionUtil;

   public static ServerUtil serverUtil;

   public static SpeedUtil speedUtil;

   public LemonClient() {
     INSTANCE = this;
   }

   @EventHandler
   public void init(FMLInitializationEvent event) {
      LOGGER.info("Straving childern!");
     startClient();
     LOGGER.info("Finished initialization for Lemon Client v0.0.9!");
     NotificationsManager.show((Notification)new BottomRightNotification(NotificationType.WARNING, "LemonClient", "Successfully Loaded.", 10));
     CapeUtil.init();
     Display.setTitle("Minecraft 1.12.2 | LemonClient v0.0.9 | Cleaned by ConsoleCrafter");
     setWindowIcon();
   }

   private void startClient() {
     this.cFontRenderer = new CFontRenderer(new Font("Comic Sans Ms", 0, 17), false, true);
     LoadConfig.init();
     ModuleManager.init();
     CommandManager.init();
     ManagerLoader.init();
     this.gameSenseGUI = new LemonClientGUI();
     LoadConfig.init();
     positionUtil = new PositionUtil();
     serverUtil = new ServerUtil();
     speedUtil = new SpeedUtil();
     INSTANCE.gameSenseGUI.refresh();
   }

   public static void shutdown() {}

   public static void setWindowIcon() {
     if (Util.func_110647_a() != Util.EnumOS.OSX) {
       try { InputStream inputStream16x = Minecraft.class.getResourceAsStream("/assets/lemonclient/icons/icon-16x.png");
         try { InputStream inputStream32x = Minecraft.class.getResourceAsStream("/assets/lemonclient/icons/icon-32x.png");
           try { ByteBuffer[] icons = { IconUtil.INSTANCE.readImageToBuffer(inputStream32x), IconUtil.INSTANCE.readImageToBuffer(inputStream32x) };
             Display.setIcon(icons);
             if (inputStream32x != null) inputStream32x.close();  } catch (Throwable throwable) { if (inputStream32x != null) try { inputStream32x.close(); } catch (Throwable throwable1) { throwable.addSuppressed(throwable1); }   throw throwable; }  if (inputStream16x != null) inputStream16x.close();  } catch (Throwable throwable) { if (inputStream16x != null)
             try { inputStream16x.close(); } catch (Throwable throwable1) { throwable.addSuppressed(throwable1); }   throw throwable; }  } catch (Exception exception) {}
     }
   }

    @Instance
   public static LemonClient INSTANCE;
   public CFontRenderer cFontRenderer;
   public LemonClientGUI gameSenseGUI;
 }
