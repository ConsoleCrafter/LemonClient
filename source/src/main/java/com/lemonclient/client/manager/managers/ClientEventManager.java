package com.lemonclient.client.manager.managers;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.event.events.PlayerJoinEvent;
 import com.lemonclient.api.event.events.Render2DEvent;
 import com.lemonclient.api.event.events.Render3DEvent;
 import com.lemonclient.api.event.events.RenderEvent;
 import com.lemonclient.api.event.events.SendMessageEvent;
 import com.lemonclient.api.util.chat.Notification;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.api.util.player.NameUtil;
 import com.lemonclient.api.util.render.RenderUtil;
 import com.lemonclient.api.util.world.TimerUtils;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.client.PeekCmd;
 import com.lemonclient.client.command.CommandManager;
 import com.lemonclient.client.manager.Manager;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.client.module.modules.dev.AntiPush;
 import com.lemonclient.client.module.modules.gui.ClickGuiModule;
 import com.lemonclient.client.module.modules.misc.ShulkerBypass;
 import com.lemonclient.mixin.mixins.accessor.AccessorCPacketCustomPayload;
 import io.netty.buffer.Unpooled;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.client.Minecraft;
 import net.minecraft.client.entity.EntityPlayerSP;
 import net.minecraft.client.gui.ScaledResolution;
 import net.minecraft.client.renderer.GlStateManager;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.item.EntityItem;
 import net.minecraft.inventory.IInventory;
 import net.minecraft.network.PacketBuffer;
 import net.minecraft.network.play.client.CPacketCustomPayload;
 import net.minecraft.network.play.server.SPacketPlayerListItem;
 import net.minecraft.util.text.ITextComponent;
 import net.minecraft.util.text.TextComponentString;
 import net.minecraftforge.client.event.ClientChatEvent;
 import net.minecraftforge.client.event.ClientChatReceivedEvent;
 import net.minecraftforge.client.event.EntityViewRenderEvent;
 import net.minecraftforge.client.event.GuiOpenEvent;
 import net.minecraftforge.client.event.InputUpdateEvent;
 import net.minecraftforge.client.event.PlayerSPPushOutOfBlocksEvent;
 import net.minecraftforge.client.event.RenderBlockOverlayEvent;
 import net.minecraftforge.client.event.RenderGameOverlayEvent;
 import net.minecraftforge.client.event.RenderWorldLastEvent;
 import net.minecraftforge.event.entity.EntityJoinWorldEvent;
 import net.minecraftforge.event.entity.living.LivingDeathEvent;
 import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
 import net.minecraftforge.event.entity.living.LivingEvent;
 import net.minecraftforge.event.entity.player.AttackEntityEvent;
 import net.minecraftforge.event.world.WorldEvent;
 import net.minecraftforge.fml.common.eventhandler.EventPriority;
 import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
 import net.minecraftforge.fml.common.gameevent.InputEvent;
 import net.minecraftforge.fml.common.gameevent.TickEvent;
 import org.lwjgl.input.Keyboard;
 import java.util.HashSet;
 import java.util.Set;
 import net.minecraft.util.text.TextFormatting;
 import net.minecraft.client.gui.GuiScreen;
 import net.minecraft.client.gui.GuiChat;
 import com.lemonclient.client.module.modules.qwq.AntiUnicdoe;
 import com.lemonclient.api.util.chat.NotificationManager;
 import org.lwjgl.input.Mouse;
 import com.mojang.realmsclient.gui.ChatFormatting;

 public enum ClientEventManager implements Manager {
   INSTANCE; @EventHandler private final Listener<PacketEvent.Receive> receiveListener; @EventHandler
   private final Listener<PacketEvent.Send> packetSend; final Set<Character> lagMessageSet; final String LAG_MESSAGE = "āȁ́Ё؁܁ࠁँਁଁก༁ခᄁሁጁᐁᔁᘁᜁ᠁ᤁᨁᬁᰁᴁḁἁ ℁∁⌁␁━✁⠁⤁⨁⬁Ⰱⴁ⸁⼁、㄁㈁㌁㐁㔁㘁㜁㠁㤁㨁㬁㰁㴁㸁㼁䀁䄁䈁䌁䐁䔁䘁䜁䠁䤁䨁䬁䰁䴁丁企倁儁刁匁吁唁嘁圁堁夁威嬁封崁币弁态愁戁持搁攁昁朁栁椁樁欁氁洁渁漁瀁焁爁猁琁甁瘁省码礁稁笁簁紁縁缁老脁舁茁萁蔁蘁蜁蠁褁訁謁谁贁踁輁送鄁鈁錁鐁锁阁霁頁餁騁鬁鰁鴁鸁鼁ꀁꄁꈁꌁꐁꔁꘁ꜁ꠁ꤁ꨁꬁ각괁긁꼁뀁넁눁댁됁딁똁뜁렁뤁먁묁밁봁"; ClientEventManager() { this.lagMessageSet = new HashSet<>();

     this.packetSend = new Listener<>(event -> { if (event.getPacket() instanceof net.minecraftforge.fml.common.network.internal.FMLProxyPacket && !Minecraft.func_71410_x().func_71356_B()) event.cancel();  if (event.getPacket() instanceof CPacketCustomPayload) { CPacketCustomPayload packet = (CPacketCustomPayload)event.getPacket(); if (packet.func_149559_c().equalsIgnoreCase("MC|Brand")) ((AccessorCPacketCustomPayload)packet).setData((new PacketBuffer(Unpooled.buffer())).func_180714_a("vanilla"));  }  });

     this.receiveListener = new Listener<>(event -> { if (event.getPacket() instanceof SPacketPlayerListItem) { SPacketPlayerListItem packet = (SPacketPlayerListItem)event.getPacket(); if (packet.func_179768_b() == SPacketPlayerListItem.Action.ADD_PLAYER) for (SPacketPlayerListItem.AddPlayerData playerData : packet.func_179767_a()) { if (playerData.func_179962_a().getId() != (getMinecraft()).field_71449_j.func_148256_e().getId()) (new Thread(() -> NameUtil.resolveName(playerData.func_179962_a().getId().toString()))).start();  }   if (packet.func_179768_b() == SPacketPlayerListItem.Action.REMOVE_PLAYER) for (SPacketPlayerListItem.AddPlayerData playerData : packet.func_179767_a()) { if (playerData.func_179962_a().getId() != (getMinecraft()).field_71449_j.func_148256_e().getId()) (new Thread(() -> NameUtil.resolveName(playerData.func_179962_a().getId().toString()))).start();  }   }  if (event.getPacket() instanceof net.minecraft.network.play.server.SPacketTimeUpdate) LemonClient.serverUtil.update();  }); }
   @SubscribeEvent(priority = EventPriority.LOW) public void onRenderGameOverlayEvent(RenderGameOverlayEvent.Text event) { if (event.getType().equals(RenderGameOverlayEvent.ElementType.TEXT)) {
       ScaledResolution resolution = new ScaledResolution(Minecraft.func_71410_x()); Render2DEvent render2DEvent = new Render2DEvent(event.getPartialTicks(), resolution); for (Module module : ModuleManager.getModules()) {
         if (!module.isEnabled())
           continue;  getProfiler().func_76320_a(module.getName()); module.onRender2D(render2DEvent);
         getProfiler().func_76319_b();
         GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
       }
     }
     LemonClient.EVENT_BUS.post(event); }
   @SubscribeEvent public void onChatReceived(ClientChatReceivedEvent event) { if (this.lagMessageSet.isEmpty())
       for (int i = 0; i < "āȁ́Ё؁܁ࠁँਁଁก༁ခᄁሁጁᐁᔁᘁᜁ᠁ᤁᨁᬁᰁᴁḁἁ ℁∁⌁␁━✁⠁⤁⨁⬁Ⰱⴁ⸁⼁、㄁㈁㌁㐁㔁㘁㜁㠁㤁㨁㬁㰁㴁㸁㼁䀁䄁䈁䌁䐁䔁䘁䜁䠁䤁䨁䬁䰁䴁丁企倁儁刁匁吁唁嘁圁堁夁威嬁封崁币弁态愁戁持搁攁昁朁栁椁樁欁氁洁渁漁瀁焁爁猁琁甁瘁省码礁稁笁簁紁縁缁老脁舁茁萁蔁蘁蜁蠁褁訁謁谁贁踁輁送鄁鈁錁鐁锁阁霁頁餁騁鬁鰁鴁鸁鼁ꀁꄁꈁꌁꐁꔁꘁ꜁ꠁ꤁ꨁꬁ각괁긁꼁뀁넁눁댁됁딁똁뜁렁뤁먁묁밁봁".length(); i++)
         this.lagMessageSet.add(Character.valueOf("āȁ́Ё؁܁ࠁँਁଁก༁ခᄁሁጁᐁᔁᘁᜁ᠁ᤁᨁᬁᰁᴁḁἁ ℁∁⌁␁━✁⠁⤁⨁⬁Ⰱⴁ⸁⼁、㄁㈁㌁㐁㔁㘁㜁㠁㤁㨁㬁㰁㴁㸁㼁䀁䄁䈁䌁䐁䔁䘁䜁䠁䤁䨁䬁䰁䴁丁企倁儁刁匁吁唁嘁圁堁夁威嬁封崁币弁态愁戁持搁攁昁朁栁椁樁欁氁洁渁漁瀁焁爁猁琁甁瘁省码礁稁笁簁紁縁缁老脁舁茁萁蔁蘁蜁蠁褁訁謁谁贁踁輁送鄁鈁錁鐁锁阁霁頁餁騁鬁鰁鴁鸁鼁ꀁꄁꈁꌁꐁꔁꘁ꜁ꠁ꤁ꨁꬁ각괁긁꼁뀁넁눁댁됁딁똁뜁렁뤁먁묁밁봁".charAt(i)));
     if (event.getMessage().func_150254_d().contains("{") || event.getMessage().func_150254_d().contains("}")) {
       event.setCanceled(true);
       TextComponentString string = new TextComponentString(event.getMessage().func_150254_d().replace("{", "").replace("}", "").replace("$", "").replace("ldap", ""));
       (Minecraft.func_71410_x()).field_71439_g.func_145747_a((ITextComponent)string);
       return;
     }
     if (ModuleManager.isModuleEnabled(AntiUnicdoe.class)) {
       int count = 0;
       String text = event.getMessage().func_150254_d();
       for (int i = 0; i < text.length(); i++) {
         if (this.lagMessageSet.contains(Character.valueOf(text.charAt(i))))
           count++;
       }
       if (count >= 25) {
         event.setCanceled(true);
         TextComponentString string = new TextComponentString("(lag message)");
         (Minecraft.func_71410_x()).field_71439_g.func_145747_a((ITextComponent)string);
         return;
       }
     }
     LemonClient.EVENT_BUS.post(event); }
   @SubscribeEvent public void onAttackEntity(AttackEntityEvent event) { LemonClient.EVENT_BUS.post(event); }
   @SubscribeEvent public void onRenderBlockOverlay(RenderBlockOverlayEvent event) { LemonClient.EVENT_BUS.post(event); }
   @SubscribeEvent public void onLivingEntityUseItemFinish(LivingEntityUseItemEvent.Finish event) { LemonClient.EVENT_BUS.post(event); }
   @SubscribeEvent public void onInputUpdate(InputUpdateEvent event) { LemonClient.EVENT_BUS.post(event); }
   @SubscribeEvent public void onLivingDeath(LivingDeathEvent event) { LemonClient.EVENT_BUS.post(event); }
   @SubscribeEvent public void onPlayerPush(PlayerSPPushOutOfBlocksEvent event) { if (ModuleManager.isModuleEnabled(AntiPush.class))
       event.setCanceled(true);
     LemonClient.EVENT_BUS.post(event); } @SubscribeEvent public void onUpdate(LivingEvent.LivingUpdateEvent event) { if ((getMinecraft()).field_71439_g == null || (getMinecraft()).field_71441_e == null)
       return;
     if ((event.getEntity().func_130014_f_()).field_72995_K && event.getEntityLiving() == getPlayer())
     { int timerSpeed = (int)TimerUtils.getTimer();
       for (Module module : ModuleManager.getModules()) {
         try {
           if (module.isEnabled()) {
             module.onUpdateTimer++;
             if (module.onUpdateTimer >= timerSpeed) {
               module.onUpdate();
               module.onUpdateTimer = 0;
             }
           }
         } catch (Exception e) {
           if (getWorld() != null && getPlayer() != null)
             MessageBus.sendClientPrefixMessage("Disabled " + module.getName() + " due to " + e, Notification.Type.ERROR);
           module.setEnabled(false);
           for (StackTraceElement stack : e.getStackTrace()) {
             System.out.println(stack.toString());
           }
         }
       }

       LemonClient.EVENT_BUS.post(event); }  }
   @SubscribeEvent public void onEntitySpawn(EntityJoinWorldEvent event) { Entity entity = event.getEntity(); if (entity instanceof EntityItem) { PeekCmd.drop = (EntityItem)entity; PeekCmd.metadataTicks = 0; }  }
   @SubscribeEvent public void onWorldLoad(WorldEvent.Load event) { LemonClient.EVENT_BUS.post(event); }
   @SubscribeEvent public void onWorldUnload(WorldEvent.Unload event) { LemonClient.EVENT_BUS.post(event); }
   @SubscribeEvent public void onGuiOpen(GuiOpenEvent event) { LemonClient.EVENT_BUS.post(event); }
   @SubscribeEvent public void onFogColor(EntityViewRenderEvent.FogColors event) { LemonClient.EVENT_BUS.post(event); }
   @SubscribeEvent public void onFogDensity(EntityViewRenderEvent.FogDensity event) { LemonClient.EVENT_BUS.post(event); } @SubscribeEvent public void onFov(EntityViewRenderEvent.FOVModifier event) { LemonClient.EVENT_BUS.post(event); } @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) { if (ModuleManager.isModuleEnabled("Peek") && ShulkerBypass.shulkers) { if (event.phase == TickEvent.Phase.END) { if (PeekCmd.guiTicks > -1) PeekCmd.guiTicks++;  if (PeekCmd.metadataTicks > -1) PeekCmd.metadataTicks++;  }  if (PeekCmd.metadataTicks >= ShulkerBypass.delay) { PeekCmd.metadataTicks = -1; if (PeekCmd.drop.func_92059_d().func_77973_b() instanceof net.minecraft.item.ItemShulkerBox) { MessageBus.sendClientDeleteMessage("New shulker found. use /peek to view its content " + TextFormatting.GREEN + "(" + PeekCmd.drop.func_92059_d().func_82833_r() + ")", Notification.Type.INFO, "Peek", 3); PeekCmd.shulker = PeekCmd.drop.func_92059_d(); }  }  if (PeekCmd.guiTicks == 20) { PeekCmd.guiTicks = -1; (Minecraft.func_71410_x()).field_71439_g.func_71007_a((IInventory)PeekCmd.toOpen); }  }  if ((getMinecraft()).field_71439_g != null && (getMinecraft()).field_71441_e != null) { int timerSpeed = (int)TimerUtils.getTimer(); for (Module module : ModuleManager.getModules()) { try { if (module.isEnabled()) { module.onTickTimer++; if (module.onTickTimer >= timerSpeed) { module.onTick(); module.onTickTimer = 0; }  }  } catch (Exception e) { if (getWorld() != null && getPlayer() != null) MessageBus.sendClientPrefixMessage("Disabled " + module.getName() + " due to " + e, Notification.Type.ERROR);  module.setEnabled(false); for (StackTraceElement stack : e.getStackTrace()) System.out.println(stack.toString());  }  }  }  LemonClient.EVENT_BUS.post(event); } @SubscribeEvent public void onWorldRender(RenderWorldLastEvent event) { if (event.isCanceled())
       return;  if ((getMinecraft()).field_71439_g == null || (getMinecraft()).field_71441_e == null)
       return;
     getProfiler().func_76320_a("lemonclient");
     getProfiler().func_76320_a("setup");
     RenderUtil.prepare();
     RenderEvent event1 = new RenderEvent(event.getPartialTicks());
     getProfiler().func_76319_b();

     for (Module module : ModuleManager.getModules()) {
       if (!module.isEnabled())
         continue;  getProfiler().func_76320_a(module.getName());
       module.onWorldRender(event1);
       getProfiler().func_76319_b();
     }

     getProfiler().func_76320_a("release");
     RenderUtil.release();

     getProfiler().func_76319_b();
     getProfiler().func_76319_b(); }

   @SubscribeEvent
   public void onRender3D(RenderWorldLastEvent event) {
     if (event.isCanceled())
       return;  if ((getMinecraft()).field_71439_g == null || (getMinecraft()).field_71441_e == null)
       return;
     getProfiler().func_76320_a("lemonclient");
     getProfiler().func_76320_a("setup");
     GlStateManager.func_179090_x();
     GlStateManager.func_179147_l();
     GlStateManager.func_179118_c();
     GlStateManager.func_179120_a(770, 771, 1, 0);
     GlStateManager.func_179103_j(7425);
     GlStateManager.func_179097_i();
     GlStateManager.func_187441_d(1.0F);
     Render3DEvent event2 = new Render3DEvent(event.getPartialTicks());
     getProfiler().func_76319_b();

     for (Module module : ModuleManager.getModules()) {
       if (!module.isEnabled())
         continue;  getProfiler().func_76320_a(module.getName());
       module.onRender3D(event2);
       getProfiler().func_76319_b();
     }

     getProfiler().func_76320_a("release");
     GlStateManager.func_187441_d(1.0F);
     GlStateManager.func_179103_j(7424);
     GlStateManager.func_179084_k();
     GlStateManager.func_179141_d();
     GlStateManager.func_179098_w();
     GlStateManager.func_179126_j();
     GlStateManager.func_179089_o();
     GlStateManager.func_179089_o();
     GlStateManager.func_179132_a(true);
     GlStateManager.func_179098_w();
     GlStateManager.func_179147_l();
     GlStateManager.func_179126_j();

     getProfiler().func_76319_b();
     getProfiler().func_76319_b();
   }

   @SubscribeEvent
   public void onRender(RenderGameOverlayEvent.Post event) {
     if ((getMinecraft()).field_71439_g == null || (getMinecraft()).field_71441_e == null)
       return;
     if (event.getType() == RenderGameOverlayEvent.ElementType.HOTBAR) {
       for (Module module : ModuleManager.getModules()) {
         if (!module.isEnabled())
           continue;  module.onRender();
         NotificationManager.draw();
       }

       LemonClient.INSTANCE.gameSenseGUI.render();
     }

     LemonClient.EVENT_BUS.post(event);
   }

   @SubscribeEvent(priority = EventPriority.NORMAL, receiveCanceled = true)
   public void onKeyInput(InputEvent.KeyInputEvent event) {
     if (!Keyboard.getEventKeyState() || Keyboard.getEventKey() == 0)
       return;
     EntityPlayerSP player = getPlayer();
     if (player != null && !player.func_70093_af()) {
       String prefix = CommandManager.getCommandPrefix();
       char typedChar = Keyboard.getEventCharacter();
       if (prefix.length() == 1 && prefix.charAt(0) == typedChar) {
         getMinecraft().func_147108_a((GuiScreen)new GuiChat(prefix));
       }
     }

     int key = Keyboard.getEventKey();

     if (key != 0) {
       for (Module module : ModuleManager.getModules()) {
         if (module.getBind() != key)
           continue;  module.toggle();
       }
       if (key == Keyboard.KEY_RSHIFT && getMinecraft().field_71462_r == null) {
         Module clickGui = ModuleManager.getModule(ClickGuiModule.class);
         if (clickGui != null) {
           clickGui.toggle();
         }
       }
     }

     LemonClient.INSTANCE.gameSenseGUI.handleKeyEvent(Keyboard.getEventKey());
   }

   @SubscribeEvent
   public void onMouseInput(InputEvent.MouseInputEvent event) {
     if (Mouse.getEventButtonState()) {
       LemonClient.EVENT_BUS.post(event);
     }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onChatSent(ClientChatEvent event) {
     if (event.getMessage().startsWith(CommandManager.getCommandPrefix())) {
       event.setCanceled(true);
       try {
         (getMinecraft()).field_71456_v.func_146158_b().func_146239_a(event.getMessage());
         CommandManager.callCommand(event.getMessage().substring(1), false);
       } catch (Exception e) {
         e.printStackTrace();
         MessageBus.sendCommandMessage(ChatFormatting.DARK_RED + "Error: " + e.getMessage(), true);
       }
     } else {
       SendMessageEvent eventNow = new SendMessageEvent(event.getMessage());
       LemonClient.EVENT_BUS.post(eventNow);
       if (eventNow.isCancelled())
         event.setCanceled(true);
     }
   }

   @SubscribeEvent
   public void init(TickEvent.ClientTickEvent event) {
     fastest();
   }
   @SubscribeEvent
   public void init(TickEvent.ServerTickEvent event) {
     fastest();
   }
   @SubscribeEvent
   public void init(TickEvent.PlayerTickEvent event) {
     fastest();
   }
   @SubscribeEvent
   public void init(TickEvent.WorldTickEvent event) {
     fastest();
   }

   public void fastest() {
     if ((getMinecraft()).field_71439_g != null && (getMinecraft()).field_71441_e != null) {
       int timerSpeed = (int)TimerUtils.getTimer();
       for (Module module : ModuleManager.getModules()) {
         try {
           if (module.isEnabled()) {
             module.fastTimer++;
             if (module.fastTimer >= timerSpeed) {
               module.fast();
               module.fastTimer = 0;
             }
           }
         } catch (Exception e) {
           if (getWorld() != null && getPlayer() != null)
             MessageBus.sendClientPrefixMessage("Disabled " + module.getName() + " due to " + e, Notification.Type.ERROR);
           module.setEnabled(false);
           for (StackTraceElement stack : e.getStackTrace())
             System.out.println(stack.toString());
         }
       }
     }
   }
 }
