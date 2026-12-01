package com.lemonclient.client.module.modules.misc;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.client.command.CommandManager;
 import com.mojang.realmsclient.gui.ChatFormatting;
 import java.text.SimpleDateFormat;
 import java.util.Arrays;
 import java.util.Date;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.network.play.client.CPacketChatMessage;
 import net.minecraft.util.text.TextComponentString;
 import net.minecraftforge.client.event.ClientChatReceivedEvent;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.util.misc.Pair;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.api.util.misc.ColorUtil;

 @Declaration(name = "ChatModifier", category = Category.Misc)
 public class ChatModifier extends Module {
   public BooleanSetting clearBkg;
   public Pair<Object, Object> watermarkSpecial;
   BooleanSetting greenText;
   BooleanSetting chatTimeStamps;
   ModeSetting format;

   public ChatModifier() {
     this.clearBkg = registerBoolean("Clear Chat", false);

     this.greenText = registerBoolean("Green Text", false);
     this.chatTimeStamps = registerBoolean("Chat Time Stamps", false);
     this.format = registerMode("Format", Arrays.asList(new String[] { "H24:mm", "H12:mm", "H12:mm a", "H24:mm:ss", "H12:mm:ss", "H12:mm:ss a" }), "H24:mm");
     this.decoration = registerMode("Deco", Arrays.asList(new String[] { "< >", "[ ]", "{ }", " " }), "[ ]");
     this.color = registerMode("Color", ColorUtil.colors, ChatFormatting.GRAY.getName());
     this.space = registerBoolean("Space", false);

     this.chatReceivedEventListener = new Listener<>(event -> { if (((Boolean)this.chatTimeStamps.getValue()).booleanValue()) { String decoLeft = ((String)this.decoration.getValue()).equalsIgnoreCase(" ") ? "" : ((String)this.decoration.getValue()).split(" ")[0]; String decoRight = ((String)this.decoration.getValue()).equalsIgnoreCase(" ") ? "" : ((String)this.decoration.getValue()).split(" ")[1]; if (((Boolean)this.space.getValue()).booleanValue()) decoRight = decoRight + " ";  String dateFormat = ((String)this.format.getValue()).replace("H24", "k").replace("H12", "h"); String date = (new SimpleDateFormat(dateFormat)).format(new Date()); TextComponentString time = new TextComponentString(ChatFormatting.getByName((String)this.color.getValue()) + decoLeft + date + decoRight + ChatFormatting.RESET); event.setMessage(time.func_150257_a(event.getMessage())); }  });

     this.listener = new Listener<>(event -> { if (((Boolean)this.greenText.getValue()).booleanValue() && event.getPacket() instanceof CPacketChatMessage) { if (((CPacketChatMessage)event.getPacket()).func_149439_c().startsWith("/") || ((CPacketChatMessage)event.getPacket()).func_149439_c().startsWith(CommandManager.getCommandPrefix())) return;  String message = ((CPacketChatMessage)event.getPacket()).func_149439_c(); String prefix = ""; prefix = ">"; String s = prefix + message; if (s.length() > 255) return;  ((CPacketChatMessage)event.getPacket()).field_149440_a = s; }  });
   }

   ModeSetting decoration;
   ModeSetting color;
   BooleanSetting space;
   @EventHandler
   private final Listener<ClientChatReceivedEvent> chatReceivedEventListener;
   @EventHandler
   private final Listener<PacketEvent.Send> listener;
 }
