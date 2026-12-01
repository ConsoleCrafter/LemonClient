package com.lemonclient.client.module.modules.misc;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.util.chat.Notification;
 import com.lemonclient.api.util.misc.ColorUtil;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.api.util.player.social.SocialManager;
 import com.lemonclient.client.manager.managers.TotemPopManager;
 import com.lemonclient.client.module.Module.Declaration;
 import com.mojang.realmsclient.gui.ChatFormatting;
 import java.util.ArrayList;
 import java.util.Arrays;
 import java.util.Collections;
 import java.util.List;
 import java.util.Set;
 import java.util.WeakHashMap;
 import java.util.stream.Collectors;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.init.MobEffects;
 import net.minecraft.item.ItemStack;
 import net.minecraft.nbt.NBTTagList;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Category;

 @Declaration(name = "PvPInfo", category = Category.Misc)
 public class PvPInfo extends Module {
   BooleanSetting visualRange = registerBoolean("Visual Range", false);
   BooleanSetting coords = registerBoolean("Coords", true, () -> (Boolean)this.visualRange.getValue());
   BooleanSetting pearlAlert = registerBoolean("Pearl Alert", false);
   BooleanSetting strengthDetect = registerBoolean("Strength Detect", false);
   BooleanSetting weaknessDetect = registerBoolean("Weakness Detect", false);
   BooleanSetting popCounter = registerBoolean("Pop Counter", false);
   BooleanSetting friend = registerBoolean("My Friend", false);
   BooleanSetting sharp32 = registerBoolean("sharp32", true);
   ModeSetting type = registerMode("Visual Type", Arrays.asList(new String[] { "Friend", "Enemy", "All" }), "All");
   ModeSetting type1 = registerMode("Pearl Type", Arrays.asList(new String[] { "Friend", "Enemy", "All" }), "All");
   ModeSetting type2 = registerMode("Strength Type", Arrays.asList(new String[] { "Friend", "Enemy", "All" }), "All");
   ModeSetting type3 = registerMode("Weakness Type", Arrays.asList(new String[] { "Friend", "Enemy", "All" }), "All");
   ModeSetting type4 = registerMode("Pop Type", Arrays.asList(new String[] { "Friend", "Enemy", "All" }), "All");
   ModeSetting type5 = registerMode("32k Type", Arrays.asList(new String[] { "Friend", "Enemy", "All" }), "All");
   ModeSetting self = registerMode("Self", Arrays.asList(new String[] { "I", "Name", "Disable" }), "Name");
   ModeSetting chatColor = registerMode("Color", ColorUtil.colors, "Light Purple");
   ModeSetting nameColor = registerMode("Name Color", ColorUtil.colors, "Light Purple");
   ModeSetting friColor = registerMode("Friend Color", ColorUtil.colors, "Light Purple");
   ModeSetting numberColor = registerMode("Number Color", ColorUtil.colors, "Light Purple");

   List<Entity> knownPlayers = new ArrayList<>();
   List<Entity> antiPearlList = new ArrayList<>();
   List<Entity> players;
   List<Entity> pearls;
   private final Set<EntityPlayer> strengthPlayers = Collections.newSetFromMap(new WeakHashMap<>());
   private final Set<EntityPlayer> weaknessPlayers = Collections.newSetFromMap(new WeakHashMap<>());
   private final Set<EntityPlayer> sword = Collections.newSetFromMap(new WeakHashMap<>());

   public void onUpdate() {
     if (mc.field_71439_g == null || mc.field_71441_e == null) {
       return;
     }
     TotemPopManager.INSTANCE.sendMsgs = ((Boolean)this.popCounter.getValue()).booleanValue();
     if (((Boolean)this.popCounter.getValue()).booleanValue()) {
       TotemPopManager.INSTANCE.chatFormatting = ColorUtil.textToChatFormatting(this.chatColor);
       TotemPopManager.INSTANCE.nameFormatting = ColorUtil.textToChatFormatting(this.nameColor);
       TotemPopManager.INSTANCE.friFormatting = ColorUtil.textToChatFormatting(this.friColor);
       TotemPopManager.INSTANCE.numberFormatting = ColorUtil.textToChatFormatting(this.numberColor);
       TotemPopManager.INSTANCE.friend = ((Boolean)this.friend.getValue()).booleanValue();
       TotemPopManager.INSTANCE.self = (String)this.self.getValue();
       TotemPopManager.INSTANCE.type4 = (String)this.type4.getValue();
     }
     if (((Boolean)this.visualRange.getValue()).booleanValue()) {
       this.players = (List<Entity>)(List<?>)mc.field_71441_e.field_73010_i.stream().filter(entity -> !entity.func_70005_c_().equals(mc.field_71439_g.func_70005_c_())).collect(Collectors.toList());
       try {
         for (Entity e : this.players) {
           if (!e.func_70005_c_().equalsIgnoreCase("fakeplayer") &&
             !this.knownPlayers.contains(e)) {
             this.knownPlayers.add(e);
             String xyz = ((Boolean)this.coords.getValue()).booleanValue() ? (" at x:" + (int)e.field_70165_t + " y:" + (int)e.field_70163_u + " z:" + (int)e.field_70161_v) : "";
             String name = e.func_70005_c_();
             if (name.equals("") || name.equals(" "))
               return;  if (name.equals("I") || (SocialManager.isFriend(name) && !((String)this.type.getValue()).equals("Enemy"))) {
               MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.chatColor) + "Found (" + ColorUtil.textToChatFormatting(this.friColor) + name + ColorUtil.textToChatFormatting(this.chatColor) + ")" + xyz, Notification.Type.INFO, "VisualRange" + name, 2000);
             }
             if (!name.equals("I") && !SocialManager.isFriend(name) && !((String)this.type.getValue()).equals("Friend")) {
               MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.chatColor) + "Found (" + ColorUtil.textToChatFormatting(this.nameColor) + name + ColorUtil.textToChatFormatting(this.chatColor) + ")" + xyz, Notification.Type.INFO, "VisualRange" + name, 2000);
             }
           }
         }
       } catch (Exception exception) {}
       try {
         for (Entity e : this.knownPlayers) {
           if (!e.func_70005_c_().equalsIgnoreCase("fakeplayer") &&
             !this.players.contains(e)) {
             this.knownPlayers.remove(e);
             String xyz = ((Boolean)this.coords.getValue()).booleanValue() ? (" at x:" + (int)e.field_70165_t + " y:" + (int)e.field_70163_u + " z:" + (int)e.field_70161_v) : "";
             String name = e.func_70005_c_();
             if (name.equals("") || name.equals(" "))
               return;
             if (name.equals("I") || (SocialManager.isFriend(name) && !((String)this.type.getValue()).equals("Enemy"))) {
               MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.chatColor) + "Gone (" + ColorUtil.textToChatFormatting(this.friColor) + name + ColorUtil.textToChatFormatting(this.chatColor) + ")" + xyz, Notification.Type.INFO, "VisualRange" + name, 2000);
             }
             if (!name.equals("I") && !SocialManager.isFriend(name) && !((String)this.type.getValue()).equals("Friend")) {
               MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.chatColor) + "Gone (" + ColorUtil.textToChatFormatting(this.nameColor) + name + ColorUtil.textToChatFormatting(this.chatColor) + ")" + xyz, Notification.Type.INFO, "VisualRange" + name, 2000);
             }
           }
         }
       } catch (Exception exception) {}
     }
     if (((Boolean)this.pearlAlert.getValue()).booleanValue()) {
       this.pearls = (List<Entity>)mc.field_71441_e.field_72996_f.stream().filter(e -> e instanceof net.minecraft.entity.item.EntityEnderPearl).collect(Collectors.toList());
       try {
         for (Entity e : this.pearls) {
           if (e instanceof net.minecraft.entity.item.EntityEnderPearl &&
             !e.func_130014_f_().func_72890_a(e, 3.0D).func_70005_c_().equalsIgnoreCase("fakeplayer") &&
             !this.antiPearlList.contains(e)) {
             this.antiPearlList.add(e);
             String faceing = e.func_174811_aO().toString();
             if (faceing.equals("west")) {
               faceing = "east";
             } else if (faceing.equals("east")) {
               faceing = "west";
             }
             if (mc.field_71439_g.func_70005_c_().equals(e.func_130014_f_().func_72890_a(e, 3.0D).func_70005_c_()) && ((String)this.self.getValue()).equals("Disable")) {
               return;
             }
             String name = (e.func_130014_f_().func_72890_a(e, 3.0D).func_70005_c_().equals(mc.field_71439_g.func_70005_c_()) && ((String)this.self.getValue()).equals("I")) ? "I" : e.func_130014_f_().func_72890_a(e, 3.0D).func_70005_c_();
             if (name.equals("") || name.equals(" "))
               return;
             if (name.equals("I") || (SocialManager.isFriend(name) && !((String)this.type1.getValue()).equals("Enemy"))) {
               MessageBus.sendClientPrefixMessage(ColorUtil.textToChatFormatting(this.friColor) + name + ColorUtil.textToChatFormatting(this.chatColor) + " has just thrown a pearl! (" + faceing + ")", Notification.Type.INFO);
             }
             if (!name.equals("I") && !SocialManager.isFriend(name) && !((String)this.type1.getValue()).equals("Friend")) {
               MessageBus.sendClientPrefixMessage(ColorUtil.textToChatFormatting(this.nameColor) + name + ColorUtil.textToChatFormatting(this.chatColor) + " has just thrown a pearl! (" + faceing + ")", Notification.Type.INFO);
             }
           }

         }
       } catch (Exception exception) {}
     }
     if (((Boolean)this.strengthDetect.getValue()).booleanValue()) {
       for (EntityPlayer player : mc.field_71441_e.field_73010_i) {
         if (player.func_70005_c_().equalsIgnoreCase("fakeplayer"))
           continue;  if (player.func_70644_a(MobEffects.field_76420_g) && !this.strengthPlayers.contains(player)) {
           if (mc.field_71439_g.func_70005_c_().equals(player.func_70005_c_()) && ((String)this.self.getValue()).equals("Disable"))
             return;  String str = (player.func_70005_c_().equals(mc.field_71439_g.func_70005_c_()) && ((String)this.self.getValue()).equals("I")) ? "I" : player.func_70005_c_();
           if (str.equals("") || str.equals(" "))
             return;
           if (str.equals("I") || (SocialManager.isFriend(str) && !((String)this.type2.getValue()).equals("Enemy"))) {
             MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.friColor) + str + ColorUtil.textToChatFormatting(this.chatColor) + " has drank strength", Notification.Type.INFO, "Strength" + str, 2000);
           }
           if (!str.equals("I") && !SocialManager.isFriend(str) && !((String)this.type2.getValue()).equals("Friend")) {
             MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.nameColor) + str + ChatFormatting.RED + " has drank strength", Notification.Type.INFO, "Strength" + str, 2000);
           }
           this.strengthPlayers.add(player);
         }
         if (!this.strengthPlayers.contains(player)) {
           continue;
         }
         if (player.func_70644_a(MobEffects.field_76420_g)) {
           continue;
         }
         if (mc.field_71439_g.func_70005_c_().equals(player.func_70005_c_()) && ((String)this.self.getValue()).equals("Disable"))
           return;  String name = (player.func_70005_c_().equals(mc.field_71439_g.func_70005_c_()) && ((String)this.self.getValue()).equals("I")) ? "I" : player.func_70005_c_();
         if (name.equals("") || name.equals(" "))
           return;
         if (name.equals("I") || (SocialManager.isFriend(name) && !((String)this.type2.getValue()).equals("Enemy"))) {
           MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.friColor) + name + ColorUtil.textToChatFormatting(this.chatColor) + " no longer has strength", Notification.Type.INFO, "Strength" + name, 2000);
         }
         if (!name.equals("I") && !SocialManager.isFriend(name) && !((String)this.type2.getValue()).equals("Friend")) {
           MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.nameColor) + name + ChatFormatting.GREEN + " no longer has strength", Notification.Type.INFO, "Strength" + name, 2000);
         }
         this.strengthPlayers.remove(player);
       }
     }
     if (((Boolean)this.weaknessDetect.getValue()).booleanValue()) {
       for (EntityPlayer player : mc.field_71441_e.field_73010_i) {
         if (player.func_70005_c_().equalsIgnoreCase("FakePlayer"))
           continue;  if (player.func_70644_a(MobEffects.field_76437_t) && !this.weaknessPlayers.contains(player)) {
           if (mc.field_71439_g.func_70005_c_().equals(player.func_70005_c_()) && ((String)this.self.getValue()).equals("Disable"))
             return;  String str = (player.func_70005_c_().equals(mc.field_71439_g.func_70005_c_()) && ((String)this.self.getValue()).equals("I")) ? "I" : player.func_70005_c_();
           if (str.isEmpty() || str.equals(" "))
             return;
           if (str.equals("I") || (SocialManager.isFriend(str) && !((String)this.type3.getValue()).equals("Enemy"))) {
             MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.friColor) + str + ColorUtil.textToChatFormatting(this.chatColor) + " has drank weekness", Notification.Type.INFO, "Weakness" + str, 2000);
           }
           if (!str.equals("I") && !SocialManager.isFriend(str) && !((String)this.type3.getValue()).equals("Friend")) {
             MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.nameColor) + str + ChatFormatting.GREEN + " has drank weekness", Notification.Type.INFO, "Weakness" + str, 2000);
           }
           this.weaknessPlayers.add(player);
         }
         if (!this.weaknessPlayers.contains(player)) {
           continue;
         }
         if (player.func_70644_a(MobEffects.field_76437_t)) {
           continue;
         }
         if (mc.field_71439_g.func_70005_c_().equals(player.func_70005_c_()) && ((String)this.self.getValue()).equals("Disable"))
           return;  String name = (player.func_70005_c_().equals(mc.field_71439_g.func_70005_c_()) && ((String)this.self.getValue()).equals("I")) ? "I" : player.func_70005_c_();
         if (name.equals("") || name.equals(" "))
           return;
         if (name.equals("I") || (SocialManager.isFriend(name) && !((String)this.type3.getValue()).equals("Enemy"))) {
           MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.friColor) + name + ColorUtil.textToChatFormatting(this.chatColor) + " no longer has weekness", Notification.Type.INFO, "Weakness" + name, 2000);
         }
         if (!name.equals("I") && !SocialManager.isFriend(name) && !((String)this.type3.getValue()).equals("Friend")) {
           MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.nameColor) + name + ChatFormatting.RED + " no longer has weekness", Notification.Type.INFO, "Weakness" + name, 2000);
         }
         this.weaknessPlayers.remove(player);
       }
     }
     if (((Boolean)this.sharp32.getValue()).booleanValue()) {
       for (EntityPlayer player : mc.field_71441_e.field_73010_i) {
         if (player.func_70005_c_().equalsIgnoreCase("fakeplayer") || player.func_70005_c_().equals(mc.field_71439_g.func_70005_c_()))
           continue;  if (is32k(player.field_184831_bT) && !this.sword.contains(player)) {
           String str = player.func_70005_c_();
           if (str.equals("") || str.equals(" "))
             return;
           if (str.equals("I") || (SocialManager.isFriend(str) && !((String)this.type5.getValue()).equals("Enemy"))) {
             MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.nameColor) + str + " is " + ColorUtil.textToChatFormatting(this.chatColor) + "holding a 32k", Notification.Type.INFO, "32k" + str, 2000);
           }
           if (!str.equals("I") && !SocialManager.isFriend(str) && !((String)this.type5.getValue()).equals("Friend")) {
             MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.nameColor) + str + " is " + ChatFormatting.RED + "holding" + ColorUtil.textToChatFormatting(this.chatColor) + " a 32k", Notification.Type.INFO, "32k" + str, 2000);
           }
           this.sword.add(player);
         }
         if (!this.sword.contains(player)) {
           continue;
         }
         if (is32k(player.field_184831_bT)) {
           continue;
         }
         String name = player.func_70005_c_();
         if (name.equals("") || name.equals(" "))
           return;
         if (name.equals("I") || (SocialManager.isFriend(name) && !((String)this.type5.getValue()).equals("Enemy"))) {
           MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.friColor) + name + " is " + ColorUtil.textToChatFormatting(this.chatColor) + "no longer holding a 32k", Notification.Type.INFO, "32k" + name, 2000);
         }
         if (!name.equals("I") && !SocialManager.isFriend(name) && !((String)this.type5.getValue()).equals("Friend")) {
           MessageBus.sendClientDeleteMessage(ColorUtil.textToChatFormatting(this.nameColor) + name + " is " + ChatFormatting.GREEN + "no longer holding" + ColorUtil.textToChatFormatting(this.chatColor) + " a 32k", Notification.Type.INFO, "32k" + name, 2000);
         }
         this.sword.remove(player);
       }
     }
   }

   private boolean is32k(ItemStack stack) {
     if (stack.func_77973_b() instanceof net.minecraft.item.ItemSword) {
       NBTTagList enchants = stack.func_77986_q();
       for (int i = 0; i < enchants.func_74745_c(); i++) {
         if (enchants.func_150305_b(i).func_74765_d("lvl") >= 1000) {
           return true;
         }
       }
     }
     return false;
   }

   public void onDisable() {
     this.knownPlayers.clear();
     TotemPopManager.INSTANCE.sendMsgs = false;
   }
 }
