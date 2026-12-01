package com.lemonclient.client.module.modules.gui;

 import com.lemonclient.api.event.events.PacketEvent;
 import net.minecraft.entity.player.EntityPlayer;
import me.zero.alpine.listener.EventHandler;
 import net.minecraft.util.text.TextFormatting;
 import net.minecraft.util.math.BlockPos;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.event.events.OnUpdateWalkingPlayerEvent;
 import com.lemonclient.api.event.events.EntityUseTotemEvent;
 import me.zero.alpine.listener.Listener;
 import java.util.HashMap;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import java.awt.Color;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import java.util.List;
 import net.minecraft.network.play.server.SPacketEntityVelocity;
 import net.minecraft.network.play.server.SPacketChat;
 import net.minecraft.network.play.server.SPacketBlockBreakAnim;
 import net.minecraft.network.play.client.CPacketPlayerDigging;
 import net.minecraft.network.play.client.CPacketEntityAction;
 import net.minecraft.network.play.client.CPacketCustomPayload;
 import net.minecraft.network.PacketBuffer;
 import net.minecraft.entity.EntityLivingBase;
 import net.minecraft.entity.Entity;
 import java.util.regex.Pattern;
 import java.util.regex.Matcher;
 import java.util.Arrays;
 import java.util.ArrayList;
 import com.lemonclient.mixin.mixins.accessor.AccessorCPacketCustomPayload;
 import com.lemonclient.client.module.modules.movement.SpeedPlus;
 import com.lemonclient.api.util.world.MotionUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.player.social.SocialManager;
 import com.lemonclient.api.util.misc.ColorUtil;
 import com.lemonclient.client.LemonClient;
 import org.lwjgl.opengl.Display;
 import io.netty.buffer.Unpooled;
 import com.lemonclient.client.module.modules.qwq.AutoEz;

 @Declaration(name = "Colors", category = Category.GUI, enabled = true, drawn = false, priority = 10000)
 public class ColorMain extends Module {
   public static ColorMain INSTANCE;
   public ColorSetting enabledColor;
   public DoubleSetting rainbowSpeed;
   public ModeSetting rainbowMode;
   public BooleanSetting customFont;
   public BooleanSetting textFont;
   public BooleanSetting highlightSelf;
   public ModeSetting selfColor;
   public ModeSetting friendColor;
   public ModeSetting enemyColor;
   public ModeSetting chatModuleColor;
   public ModeSetting chatEnableColor;
   public ModeSetting chatDisableColor;
   public ColorSetting Title;
   public ColorSetting Enabled;
   public ColorSetting Disabled;
   public ColorSetting Background;
   public ColorSetting Font;
   public ColorSetting ScrollBar;
   public ColorSetting Highlight;
   public ModeSetting colorModel;
   Color title;
   Color enable;
   Color disable;
   Color background;
   Color font;
   Color scrollBar;
   Color highlight;
   public boolean sneaking;
   public double velocityBoost;
   public List<BlockPos> breakList;
   HashMap<EntityPlayer, BlockPos> list;
   BlockPos lastBreak;
   @EventHandler
   private final Listener<PacketEvent.PostSend> postSendListener;
   @EventHandler
   private final Listener<PacketEvent.Send> packetSend;
   @EventHandler
   private final Listener<OnUpdateWalkingPlayerEvent> onUpdateWalkingPlayerEventListener;
   @EventHandler
   private final Listener<PacketEvent.Receive> receiveListener;
   @EventHandler
   public Listener<EntityUseTotemEvent> listListener;

   public ColorMain() { this.enabledColor = registerColor("Main Color", new GSColor(255, 0, 0, 255));
     this.rainbowSpeed = registerDouble("Rainbow Speed", 1.0D, 0.1D, 10.0D);
     this.rainbowMode = registerMode("Rainbow Mode", Arrays.asList(new String[] { "Normal", "Sin", "Tan", "Sec", "CoTan", "CoSec" }), "Normal");
     this.customFont = registerBoolean("Custom Font", true);
     this.textFont = registerBoolean("Custom Text", false);
     this.highlightSelf = registerBoolean("Highlight SelfName", false);
     this.selfColor = registerMode("Self Color", ColorUtil.colors, "Blue");
     this.friendColor = registerMode("Friend Color", ColorUtil.colors, "Green");
     this.enemyColor = registerMode("Enemy Color", ColorUtil.colors, "Red");
     this.chatModuleColor = registerMode("Msg Module", ColorUtil.colors, "Aqua");
     this.chatEnableColor = registerMode("Msg Enable", ColorUtil.colors, "Green");
     this.chatDisableColor = registerMode("Msg Disable", ColorUtil.colors, "Red");
     this.Title = registerColor("Title Color", new GSColor(90, 145, 240));
     this.Enabled = registerColor("Enabled Color", new GSColor(90, 145, 240));
     this.Disabled = registerColor("Disabled", new GSColor(64, 64, 64));
     this.Background = registerColor("BackGround Color", new GSColor(195, 195, 195, 150), Boolean.valueOf(true));
     this.Font = registerColor("Font Color", new GSColor(255, 255, 255));
     this.ScrollBar = registerColor("ScrollBar Color", new GSColor(90, 145, 240));
     this.Highlight = registerColor("Highlight Color", new GSColor(0, 0, 240));
     this.colorModel = registerMode("Color Model", Arrays.asList(new String[] { "RGB", "HSB" }), "HSB");

     this.breakList = new ArrayList<>();
     this.list = new HashMap<>();

     this.postSendListener = new Listener<>(event -> { if (event.getPacket() instanceof CPacketEntityAction) { if (((CPacketEntityAction)event.getPacket()).func_180764_b() == CPacketEntityAction.Action.START_SNEAKING) this.sneaking = true;  if (((CPacketEntityAction)event.getPacket()).func_180764_b() == CPacketEntityAction.Action.STOP_SNEAKING) this.sneaking = false;  }  });

     this.packetSend = new Listener<>(event -> { if (event.getPacket() instanceof net.minecraftforge.fml.common.network.internal.FMLProxyPacket && !mc.func_71356_B()) event.cancel();  if (event.getPacket() instanceof CPacketCustomPayload) { CPacketCustomPayload packet = (CPacketCustomPayload)event.getPacket(); if (packet.func_149559_c().equalsIgnoreCase("MC|Brand")) ((AccessorCPacketCustomPayload)packet).setData((new PacketBuffer(Unpooled.buffer())).func_180714_a("vanilla"));  }  if (event.getPacket() instanceof CPacketPlayerDigging) { CPacketPlayerDigging packet = (CPacketPlayerDigging)event.getPacket(); if (packet.func_180762_c() == CPacketPlayerDigging.Action.START_DESTROY_BLOCK) this.lastBreak = packet.func_179715_a();  }  });

     this.onUpdateWalkingPlayerEventListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null) return;  LemonClient.speedUtil.update(); LemonClient.positionUtil.updatePosition(); });

     this.receiveListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null || EntityUtil.isDead((Entity)mc.field_71439_g)) return;  if (event.getPacket() instanceof SPacketChat) { String message = ((SPacketChat)event.getPacket()).func_148915_c().func_150260_c(); Matcher matcher = Pattern.compile("<.*?> ").matcher(message); String username = ""; if (matcher.find()) { username = matcher.group(); username = username.substring(1, username.length() - 2); } else if (message.contains(":")) { int spaceIndex = message.indexOf(" "); if (spaceIndex != -1) username = message.substring(0, spaceIndex);  }  username = cleanColor(username); if (SocialManager.isIgnore(username)) event.cancel();  }  if (event.getPacket() instanceof SPacketBlockBreakAnim) { SPacketBlockBreakAnim packet = (SPacketBlockBreakAnim)event.getPacket(); BlockPos blockPos = packet.func_179821_b(); EntityPlayer entityPlayer = (EntityPlayer)mc.field_71441_e.func_73045_a(packet.func_148845_c()); if (entityPlayer == null) return;  this.list.put(entityPlayer, blockPos); }  if (event.getPacket() instanceof SPacketEntityVelocity) { SPacketEntityVelocity packet = (SPacketEntityVelocity)event.getPacket(); Entity entity = mc.field_71441_e.func_73045_a(packet.field_149417_a); if (entity != null && entity == mc.field_71439_g) this.velocityBoost = ((Boolean)SpeedPlus.INSTANCE.sum.getValue()).booleanValue() ? (this.velocityBoost + Math.hypot((packet.field_149415_b / 8000.0F), (packet.field_149414_d / 8000.0F))) : Math.max(this.velocityBoost, Math.hypot((packet.field_149415_b / 8000.0F), (packet.field_149414_d / 8000.0F)));  }  });

     this.listListener = new Listener<>(event -> { if (event.getEntity() == mc.field_71439_g && mc.field_71462_r instanceof net.minecraft.client.gui.inventory.GuiContainer && !(mc.field_71462_r instanceof net.minecraft.client.gui.inventory.GuiInventory)) mc.field_71439_g.func_71053_j();  }); INSTANCE = this; }
   public void onDisable() { enable(); }
   public void fast() { if (this.title != this.Title.getColor() || this.enable != this.Enabled.getColor() || this.disable != this.Disabled.getColor() || this.background != this.Background.getColor() || this.font != this.Font.getColor() || this.scrollBar != this.ScrollBar.getColor() || this.highlight != this.Highlight.getColor()) { this.title = (Color)this.Title.getColor(); this.enable = (Color)this.Enabled.getColor(); this.disable = (Color)this.Disabled.getColor(); this.background = (Color)this.Background.getColor(); this.font = (Color)this.Font.getColor(); this.scrollBar = (Color)this.ScrollBar.getColor(); this.highlight = (Color)this.Highlight.getColor(); LemonClient.INSTANCE.gameSenseGUI.refresh(); }
      if (!((Boolean)AutoEz.INSTANCE.hi.getValue()).booleanValue())
       AutoEz.INSTANCE.hi.setValue(Boolean.valueOf(true));  this.breakList = new ArrayList<>(); this.breakList.add(this.lastBreak); List<EntityPlayer> playerList = mc.field_71441_e.field_73010_i; for (EntityPlayer player : playerList) { if (this.list.containsKey(player)) {
         BlockPos pos = this.list.get(player); this.breakList.add(pos);
       }  }
      } public static String cleanColor(String input) { return input.replaceAll("(?i)\\u00A7.", ""); }
   public void onUpdate() { if (!Display.getTitle().equals("Minecraft 1.12.2 | LemonClient v0.0.9 | Cleaned by ConsoleCrafter")) { Display.setTitle("Minecraft 1.12.2 | LemonClient v0.0.9 | Cleaned by ConsoleCrafter"); LemonClient.setWindowIcon(); }  if (!SpeedPlus.INSTANCE.isEnabled() && MotionUtil.moving((EntityLivingBase)mc.field_71439_g))
       this.velocityBoost = 0.0D;  }
   public String highlight(String string) { if (string != null && isEnabled()) { String username = mc.func_110432_I().func_111285_a(); return string.replace(username, getSelfColor() + username).replace(username.toLowerCase(), getSelfColor() + username.toLowerCase()).replace(username.toUpperCase(), getSelfColor() + username.toUpperCase()); }  return string; } public TextFormatting getSelfColor() { return ColorUtil.settingToTextFormatting(this.selfColor); }

   public TextFormatting getFriendColor() {
     return ColorUtil.settingToTextFormatting(this.friendColor);
   }
   public TextFormatting getEnemyColor() {
     return ColorUtil.settingToTextFormatting(this.enemyColor);
   }
   public TextFormatting getModuleColor() {
     return ColorUtil.settingToTextFormatting(this.chatModuleColor);
   }
   public TextFormatting getEnabledColor() {
     return ColorUtil.settingToTextFormatting(this.chatEnableColor);
   }

   public TextFormatting getDisabledColor() {
     return ColorUtil.settingToTextFormatting(this.chatDisableColor);
   }
   public GSColor getFriendGSColor() {
     return new GSColor(ColorUtil.settingToColor(this.friendColor));
   }

   public GSColor getEnemyGSColor() {
     return new GSColor(ColorUtil.settingToColor(this.enemyColor));
   }
 }
