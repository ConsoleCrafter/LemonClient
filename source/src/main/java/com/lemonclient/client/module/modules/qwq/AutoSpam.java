package com.lemonclient.client.module.modules.qwq;
 import com.lemonclient.api.event.events.PacketEvent;
 import java.util.Random;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import me.zero.alpine.listener.Listener;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.StringSetting;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.network.play.server.SPacketChat;
 import java.util.regex.Pattern;
 import java.util.regex.Matcher;
 import com.lemonclient.client.module.modules.gui.ColorMain;
 import com.lemonclient.api.util.misc.MessageBus;

 @Declaration(name = "AutoSpam", category = Category.qwq)
 public class AutoSpam extends Module {
   StringSetting string;
   IntegerSetting delay;
   BooleanSetting hide;
   BooleanSetting randomThing;
   BooleanSetting letter;
   BooleanSetting number;
   IntegerSetting character;
   BooleanSetting antiSpam;
   String sent;
   int waited;
   @EventHandler
   private final Listener<PacketEvent.Receive> receiveListener;

   public AutoSpam() {
     this.string = registerString("Message", "/msg _yonkie_ gay");
     this.delay = registerInteger("Delay", 1, 0, 200);
     this.hide = registerBoolean("Hide", true);
     this.randomThing = registerBoolean("Random Thing", false);
     this.letter = registerBoolean("Letter", true, () -> (Boolean)this.randomThing.getValue());
     this.number = registerBoolean("Number", true, () -> (Boolean)this.randomThing.getValue());
     this.character = registerInteger("Character", 20, 0, 256, () -> (Boolean)this.randomThing.getValue());
     this.antiSpam = registerBoolean("AntiSpam", true);

     this.receiveListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null || !((Boolean)this.hide.getValue()).booleanValue()) return;  if (event.getPacket() instanceof SPacketChat) { String message = ((SPacketChat)event.getPacket()).func_148915_c().func_150260_c(); Matcher matcher = Pattern.compile("<.*?> ").matcher(message); String username = ""; if (matcher.find()) { username = matcher.group(); username = username.substring(1, username.length() - 2); } else if (message.contains(":")) { int spaceIndex = message.indexOf(" "); if (spaceIndex != -1) username = message.substring(0, spaceIndex);  }  username = ColorMain.cleanColor(username); if ((message.toLowerCase().contains("to") && message.contains(":")) || username.equals(mc.field_71439_g.func_70005_c_())) { event.cancel(); MessageBus.sendDeleteMessage("Spamming", "AutoSpam", 14); }  }  });
   }

   public void onTick() {
     if (mc.field_71441_e == null || mc.field_71439_g == null)
       return;
     if (this.waited++ < ((Integer)this.delay.getValue()).intValue())
       return;
     this.waited = 0;
     StringBuilder phrase = new StringBuilder(this.string.getText());
     if (((Boolean)this.randomThing.getValue()).booleanValue()) {
       String characters = (((Boolean)this.letter.getValue()).booleanValue() ? "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz" : "") + (((Boolean)this.number.getValue()).booleanValue() ? "0123456789" : "");
       Random random = new Random();
       for (int i = 0; i < ((Integer)this.character.getValue()).intValue(); i++) {
         int index = random.nextInt(characters.length());
         phrase.append(characters.charAt(index));
       }
     }
     if (((Boolean)this.antiSpam.getValue()).booleanValue()) {
       Random random = new Random();
       int nextInt = random.nextInt(16777216);
       String hex = String.format("#%06x", new Object[] { Integer.valueOf(nextInt) });
       phrase.append(" [").append(hex).append("]");
     }
     this.sent = phrase.toString();
     MessageBus.sendServerMessage(this.sent);
   }
 }
