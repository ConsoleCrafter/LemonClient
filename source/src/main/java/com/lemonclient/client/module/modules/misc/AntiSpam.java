package com.lemonclient.client.module.modules.misc;
 import java.util.concurrent.ConcurrentHashMap;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import java.util.Map;
 import me.zero.alpine.listener.Listener;
 import me.zero.alpine.listener.EventHandler;
 import java.util.regex.Pattern;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import java.util.List;
 import net.minecraft.network.play.server.SPacketChat;
 import java.util.regex.Matcher;
 import java.util.TimerTask;
 import java.util.ArrayList;
 import com.lemonclient.api.util.player.social.SocialManager;
 import com.lemonclient.api.util.misc.Timer;
 import com.lemonclient.api.util.misc.MultiThreading;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.api.util.chat.Notification;
 import com.mojang.realmsclient.gui.ChatFormatting;
@Declaration(name = "AntiSpam", category = Category.Misc)
 public class AntiSpam extends Module { BooleanSetting greenText; BooleanSetting discordLinks; BooleanSetting webLinks; BooleanSetting announcers; BooleanSetting spammers; BooleanSetting insulter; BooleanSetting greeters;
   BooleanSetting tradeChat;
   BooleanSetting ips;
   BooleanSetting ipsAgr;
   BooleanSetting numberSuffix;
   BooleanSetting duplicates;
   IntegerSetting duplicatesTimeout;
   BooleanSetting filterFriend;
   BooleanSetting showBlocked;
   BooleanSetting autoIgnore;
   IntegerSetting ignoreDuration;
   IntegerSetting violations;
   private final Pattern CHAT_PATTERN;
   private ConcurrentHashMap<String, Long> messageHistory;
   public List<String> ignoredBySpamCheck;
   public Map<String, Integer> violate;
   public List<String> ignoredList;
   @EventHandler
   private final Listener<PacketEvent.Receive> receiveListener;

   public AntiSpam() {
     this.greenText = registerBoolean("Green Text", true);
     this.discordLinks = registerBoolean("Discord Link", true);
     this.webLinks = registerBoolean("Web Link", true);
     this.announcers = registerBoolean("Announcer", true);
     this.spammers = registerBoolean("Spammer", true);
     this.insulter = registerBoolean("Insulter", true);
     this.greeters = registerBoolean("Greeter", true);
     this.tradeChat = registerBoolean("Trade Chat", true);
     this.ips = registerBoolean("Server Ip", true);
     this.ipsAgr = registerBoolean("Ip Aggressive", true);
     this.numberSuffix = registerBoolean("Number Suffix", true);
     this.duplicates = registerBoolean("Duplicates", true);
     this.duplicatesTimeout = registerInteger("Duplicates Timeout", 30, 1, 600, () -> (Boolean)this.duplicates.getValue());
     this.filterFriend = registerBoolean("Filter Friend", false);
     this.showBlocked = registerBoolean("Show Blocked", false);
     this.autoIgnore = registerBoolean("Auto Ignore", true);
     this.ignoreDuration = registerInteger("Ignore Duration", 120, 0, 43200, () -> (Boolean)this.autoIgnore.getValue());
     this.violations = registerInteger("Violations", 3, 1, 100, () -> (Boolean)this.autoIgnore.getValue());
     this.CHAT_PATTERN = Pattern.compile("<.*?> ");

     this.ignoredBySpamCheck = new ArrayList<>();
     this.violate = new ConcurrentHashMap<>();
     this.ignoredList = new ArrayList<>();
     this.receiveListener = new Listener<>(event -> { if (mc.field_71439_g == null || !isEnabled()) return;  if (!(event.getPacket() instanceof SPacketChat)) return;  String s = ((SPacketChat)event.getPacket()).func_148915_c().func_150260_c(); Matcher matcher = this.CHAT_PATTERN.matcher(s); String username = "null"; if (matcher.find()) { username = matcher.group(); username = username.substring(1, username.length() - 2); } else if (s.contains(":")) { int spaceIndex = s.indexOf(" "); if (spaceIndex != -1) username = s.substring(0, spaceIndex);  }  username = cleanColor(username); if (username.equals("null") || mc.field_71439_g.field_71174_a.func_175104_a(username) == null || SocialManager.isIgnore(username) || (((Boolean)this.filterFriend.getValue()).booleanValue() && SocialManager.isOnFriendList(username))) return;  SPacketChat sPacketChat = (SPacketChat)event.getPacket(); if (detectSpam(sPacketChat.func_148915_c().func_150260_c()) && !username.equalsIgnoreCase(mc.field_71439_g.func_70005_c_())) { if (((Boolean)this.autoIgnore.getValue()).booleanValue()) if ((this.violate.get(username) != null && ((Integer)this.violate.get(username)).intValue() >= ((Integer)this.violations.getValue()).intValue()) || ((Integer)this.violations.getValue()).intValue() == 0) { if (!SocialManager.isIgnore(username)) { MessageBus.sendMessage(ChatFormatting.RED + username + " has exceeded the limitation of spam violation, ignoring.", Notification.Type.INFO, "AntiSpam", 13, false); String finalUsername = username; MultiThreading.runAsync(() -> SocialManager.addIgnore(finalUsername)); this.violate.remove(username); }  } else if (this.violate.get(username) == null) { this.violate.put(username, Integer.valueOf(1)); } else { this.violate.put(username, Integer.valueOf(((Integer)this.violate.get(username)).intValue() + 1)); }   event.cancel(); }  });
   }

   public static String cleanColor(String input) {
     return input.replaceAll("(?i)\\u00A7.", "");
   }

   public void startIgnore(final String finalUsername) {
     if (mc.field_71439_g.func_70005_c_().equalsIgnoreCase(finalUsername)) {
       return;
     }
     if (SocialManager.isIgnore(finalUsername)) {
       return;
     }
     SocialManager.addIgnore(finalUsername);
     this.ignoredBySpamCheck.add(finalUsername);
     this.ignoredList.add(finalUsername);
     MessageBus.sendMessage(ChatFormatting.RED + finalUsername + " has been auto ignored by AntiSpam for " + this.ignoreDuration.getValue() + ((((Integer)this.ignoreDuration.getValue()).intValue() > 1) ? " seconds" : " second"), Notification.Type.INFO, "AntiSpam", 13, false);
     (new java.util.Timer()).schedule(new TimerTask()
         {
           public void run() {
             AntiSpam.this.ignoredList.remove(finalUsername);
             if (!SocialManager.isIgnore(finalUsername)) {
               return;
             }
             SocialManager.delIgnore(finalUsername);
           }
         },  (((Integer)this.ignoreDuration.getValue()).intValue() * 1000));
   }

   public void onEnable() {
     this.messageHistory = new ConcurrentHashMap<>();
   }

   public void onDisable() {
     this.messageHistory = null;
   }
   private boolean detectSpam(String message) {
     if (((Boolean)this.greenText.getValue()).booleanValue() && findPatterns(FilterPatterns.GREEN_TEXT, message)) {
       if (((Boolean)this.showBlocked.getValue()).booleanValue()) {
         MessageBus.sendMessage("[AntiSpam] Green Text: " + message, Notification.Type.INFO, "AntiSpam", 13, false);
       }
       return true;
     }
     if (((Boolean)this.discordLinks.getValue()).booleanValue() && findPatterns(FilterPatterns.DISCORD, message)) {
       if (((Boolean)this.showBlocked.getValue()).booleanValue()) {
         MessageBus.sendMessage("[AntiSpam] Discord Link: " + message, Notification.Type.INFO, "AntiSpam", 13, false);
       }
       return true;
     }
     if (((Boolean)this.webLinks.getValue()).booleanValue() && findPatterns(FilterPatterns.WEB_LINK, message)) {
       if (((Boolean)this.showBlocked.getValue()).booleanValue()) {
         MessageBus.sendMessage("[AntiSpam] Web Link: " + message, Notification.Type.INFO, "AntiSpam", 13, false);
       }
       return true;
     }
     if (((Boolean)this.ips.getValue()).booleanValue() && findPatterns(FilterPatterns.IP_ADDR, message)) {
       if (((Boolean)this.showBlocked.getValue()).booleanValue()) {
         MessageBus.sendMessage("[AntiSpam] IP Address: " + message, Notification.Type.INFO, "AntiSpam", 13, false);
       }
       return true;
     }
     if (((Boolean)this.ipsAgr.getValue()).booleanValue() && findPatterns(FilterPatterns.IP_ADDR_AGR, message)) {
       if (((Boolean)this.showBlocked.getValue()).booleanValue()) {
         MessageBus.sendMessage("[AntiSpam] IP Aggressive: " + message, Notification.Type.INFO, "AntiSpam", 13, false);
       }
       return true;
     }
     if (((Boolean)this.tradeChat.getValue()).booleanValue() && findPatterns(FilterPatterns.TRADE_CHAT, message)) {
       if (((Boolean)this.showBlocked.getValue()).booleanValue()) {
         MessageBus.sendMessage("[AntiSpam] Trade Chat: " + message, Notification.Type.INFO, "AntiSpam", 13, false);
       }
       return true;
     }
     if (((Boolean)this.numberSuffix.getValue()).booleanValue() && findPatterns(FilterPatterns.NUMBER_SUFFIX, message)) {
       if (((Boolean)this.showBlocked.getValue()).booleanValue()) {
         MessageBus.sendMessage("[AntiSpam] Number Suffix: " + message, Notification.Type.INFO, "AntiSpam", 13, false);
       }
       return true;
     }
     if (((Boolean)this.announcers.getValue()).booleanValue() && findPatterns(FilterPatterns.ANNOUNCER, message)) {
       if (((Boolean)this.showBlocked.getValue()).booleanValue()) {
         MessageBus.sendMessage("[AntiSpam] Announcer: " + message, Notification.Type.INFO, "AntiSpam", 13, false);
       }
       return true;
     }
     if (((Boolean)this.spammers.getValue()).booleanValue() && findPatterns(FilterPatterns.SPAMMER, message)) {
       if (((Boolean)this.showBlocked.getValue()).booleanValue()) {
         MessageBus.sendMessage("[AntiSpam] Spammers: " + message, Notification.Type.INFO, "AntiSpam", 13, false);
       }
       return true;
     }
     if (((Boolean)this.insulter.getValue()).booleanValue() && findPatterns(FilterPatterns.INSULTER, message)) {
       if (((Boolean)this.showBlocked.getValue()).booleanValue()) {
         MessageBus.sendMessage("[AntiSpam] Insulter: " + message, Notification.Type.INFO, "AntiSpam", 13, false);
       }
       return true;
     }
     if (((Boolean)this.greeters.getValue()).booleanValue() && findPatterns(FilterPatterns.GREETER, message)) {
       if (((Boolean)this.showBlocked.getValue()).booleanValue()) {
         MessageBus.sendMessage("[AntiSpam] Greeter: " + message, Notification.Type.INFO, "AntiSpam", 13, false);
       }
       return true;
     }
     if (((Boolean)this.duplicates.getValue()).booleanValue()) {
       if (this.messageHistory == null) {
         this.messageHistory = new ConcurrentHashMap<>();
       }
       boolean isDuplicate = (this.messageHistory.containsKey(message) && (System.currentTimeMillis() - ((Long)this.messageHistory.get(message)).longValue()) / 1000L < ((Integer)this.duplicatesTimeout.getValue()).intValue());
       this.messageHistory.put(message, Long.valueOf(System.currentTimeMillis()));
       if (isDuplicate) {
         if (((Boolean)this.showBlocked.getValue()).booleanValue()) {
           MessageBus.sendMessage("[AntiSpam] Duplicate: " + message, Notification.Type.INFO, "AntiSpam", 13, false);
         }
         return true;
       }
     }
     return false;
   }

   private boolean findPatterns(String[] patterns, String string) {
     for (String pattern : patterns) {
       if (Pattern.compile(pattern).matcher(string).find()) {
         return true;
       }
     }
     return false;
   }

   private static class FilterPatterns
   {
     private static final String[] ANNOUNCER = new String[] { "I just walked .+ feet!", "I just placed a .+!", "I just attacked .+ with a .+!", "I just dropped a .+!", "I just opened chat!", "I just opened my console!", "I just opened my GUI!", "I just went into full screen mode!", "I just paused my game!", "I just opened my inventory!", "I just looked at the player list!", "I just took a screen shot!", "I just swaped hands!", "I just ducked!", "I just changed perspectives!", "I just jumped!", "I just ate a .+!", "I just crafted .+ .+!", "I just picked up a .+!", "I just smelted .+ .+!", "I just respawned!", "I just attacked .+ with my hands", "I just broke a .+!", "I recently walked .+ blocks", "I just droped a .+ called, .+!", "I just placed a block called, .+!", "Im currently breaking a block called, .+!", "I just broke a block called, .+!", "I just opened chat!", "I just opened chat and typed a slash!", "I just paused my game!", "I just opened my inventory!", "I just looked at the player list!", "I just changed perspectives, now im in .+!", "I just crouched!", "I just jumped!", "I just attacked a entity called, .+ with a .+", "Im currently eatting a peice of food called, .+!", "Im currently using a item called, .+!", "I just toggled full screen mode!", "I just took a screen shot!", "I just swaped hands and now theres a .+ in my main hand and a .+ in my off hand!", "I just used pick block on a block called, .+!", "Ra just completed his blazing ark", "Its a new day yes it is", "I just placed .+ thanks to (http:\\/\\/)?DotGod\\.CC!", "I just flew .+ meters like a butterfly thanks to (http:\\/\\/)?DotGod\\.CC!" };
     private static final String[] SPAMMER = new String[] { "WWE Client's spammer", "Lol get gud", "Future client is bad", "WWE > Future", "WWE > Impact", "Default Message", "IKnowImEZ is a god", "THEREALWWEFAN231 is a god", "WWE Client made by IKnowImEZ/THEREALWWEFAN231", "WWE Client was the first public client to have Path Finder/New Chunks", "WWE Client was the first public client to have color signs", "WWE Client was the first client to have Teleport Finder", "WWE Client was the first client to have Tunneller & Tunneller Back Fill" };
     private static final String[] INSULTER = new String[] { ".+ Download WWE utility mod, Its free!", ".+ 4b4t is da best mintscreft serber", ".+ dont abouse", ".+ you cuck", ".+ https://www.youtube.com/channel/UCJGCNPEjvsCn0FKw3zso0TA", ".+ is my step dad", ".+ again daddy!", "dont worry .+ it happens to every one", ".+ dont buy future it's crap, compared to WWE!", "What are you, fucking gay, .+?", "Did you know? .+ hates you, .+", "You are literally 10, .+", ".+ finally lost their virginity, sadly they lost it to .+... yeah, that's unfortunate.", ".+, don't be upset, it's not like anyone cares about you, fag.", ".+, see that rubbish bin over there? Get your ass in it, or I'll get .+ to whoop your ass.", ".+, may I borrow that dirt block? that guy named .+ needs it...", "Yo, .+, btfo you virgin", "Hey .+ want to play some High School RP with me and .+?", ".+ is an Archon player. Why is he on here? Fucking factions player.", "Did you know? .+ just joined The Vortex Coalition!", ".+ has successfully conducted the cactus dupe and duped a itemhand!", ".+, are you even human? You act like my dog, holy shit.", ".+, you were never loved by your family.", "Come on .+, you hurt .+'s feelings. You meany.", "Stop trying to meme .+, you can't do that. kek", ".+, .+ is gay. Don't go near him.", "Whoa .+ didn't mean to offend you, .+.", ".+ im not pvping .+, im WWE'ing .+.", "Did you know? .+ just joined The Vortex Coalition!", ".+, are you even human? You act like my dog, holy shit." };
     private static final String[] GREETER = new String[] { "Bye, Bye .+", "Farwell, .+" };
     private static final String[] DISCORD = new String[] { "discord.gg", "discordapp.com", "discord.io", "invite.gg" };
     private static final String[] NUMBER_SUFFIX = new String[] { ".+\\d{3,}$" };
     private static final String[] GREEN_TEXT = new String[] { "^<.+> >" };
     private static final String[] TRADE_CHAT = new String[] { "buy", "sell" };
     private static final String[] WEB_LINK = new String[] { "http:\\/\\/", "https:\\/\\/", "www." };
     private static final String[] IP_ADDR = new String[] { "\\b\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\:\\d{1,5}\\b", "\\b\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}", "^(?:http(?:s)?:\\/\\/)?(?:[^\\.]+\\.)?.*\\..*\\..*$", ".*\\..*\\:\\d{1,5}$" };
     private static final String[] IP_ADDR_AGR = new String[] { ".*\\..*$" };
   } }
