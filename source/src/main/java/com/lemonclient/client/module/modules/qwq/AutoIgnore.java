package com.lemonclient.client.module.modules.qwq;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.util.chat.Notification;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.api.util.player.social.SocialManager;
 import java.util.HashMap;
 import java.util.TimerTask;
 import java.util.regex.Matcher;
 import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.network.play.server.SPacketChat;
 import java.util.regex.Pattern;
 import com.lemonclient.client.module.modules.gui.ColorMain;
 import com.lemonclient.api.util.misc.Timer;

 @Declaration(name = "AutoIgnore", category = Category.qwq)
 public class AutoIgnore extends Module {
   BooleanSetting filterFriend;
   BooleanSetting ignoreAll;
   BooleanSetting playerCheck;
   IntegerSetting times;
   IntegerSetting life;
   HashMap<String, Integer> messageTimes;
   @EventHandler
   private final Listener<PacketEvent.Receive> receiveListener;

   public AutoIgnore() {
     this.filterFriend = registerBoolean("Filter Friend", false);
     this.ignoreAll = registerBoolean("AllWhisper", false);
     this.playerCheck = registerBoolean("PlayerCheck", true);
     this.times = registerInteger("Times", 10, 0, 30);
     this.life = registerInteger("LifeTime", 600, 0, 3000);
     this.messageTimes = new HashMap<>();

     this.receiveListener = new Listener<>(event -> { if (mc.field_71439_g == null) return;  if (!(event.getPacket() instanceof SPacketChat)) return;  String message = ((SPacketChat)event.getPacket()).func_148915_c().func_150260_c(); if (((Boolean)this.ignoreAll.getValue()).booleanValue() && message.contains(":")) { String username = ""; int spaceIndex = message.indexOf(" "); if (spaceIndex != -1) username = message.substring(0, spaceIndex);  if ((!username.isEmpty() && !SocialManager.isOnIgnoreList(username) && !SocialManager.isOnFriendList(username)) || !((Boolean)this.filterFriend.getValue()).booleanValue()) { SocialManager.addIgnore(username); MessageBus.sendClientDeleteMessage(username + " has been added to ignore list", Notification.Type.INFO, "AutoIgnore", 13); }  }  String s = message.replaceAll("\\[.*?]|<.*?>|\\d+", ""); addToList(s); if (((Integer)this.messageTimes.get(s)).intValue() > ((Integer)this.times.getValue()).intValue()) { Matcher matcher = Pattern.compile("<.*?> ").matcher(message); String username = ""; if (matcher.find()) { username = matcher.group(); username = username.substring(1, username.length() - 2); } else if (message.contains(":")) { int spaceIndex = message.indexOf(" "); if (spaceIndex != -1) username = message.substring(0, spaceIndex);  }  username = ColorMain.cleanColor(username); if (username.equals(mc.field_71439_g.func_70005_c_()) || (((Boolean)this.playerCheck.getValue()).booleanValue() && mc.field_71439_g.field_71174_a.func_175104_a(username) == null)) return;  if ((!username.isEmpty() && !SocialManager.isOnIgnoreList(username) && !SocialManager.isOnFriendList(username)) || !((Boolean)this.filterFriend.getValue()).booleanValue()) { SocialManager.addIgnore(username); MessageBus.sendClientDeleteMessage(username + " has been added to ignore list", Notification.Type.INFO, "AutoIgnore", 13); }  event.cancel(); }  });
   }

   public void addToList(final String string) {
     int time = 1;
     if (this.messageTimes.containsKey(string)) time += ((Integer)this.messageTimes.get(string)).intValue();
     this.messageTimes.put(string, Integer.valueOf(time));
     (new java.util.Timer()).schedule(new TimerTask()
         {
           public void run() {
             AutoIgnore.this.messageTimes.put(string, Integer.valueOf(((Integer)AutoIgnore.this.messageTimes.get(string)).intValue() - 1));
           }
         }, (((Integer)this.life.getValue()).intValue() * 1000));
   }
 }
