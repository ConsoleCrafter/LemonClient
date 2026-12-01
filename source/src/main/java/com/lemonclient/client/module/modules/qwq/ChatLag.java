package com.lemonclient.client.module.modules.qwq;
 import com.lemonclient.api.event.events.TotemPopEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.misc.Timing;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketChatMessage;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.entity.Entity;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.player.social.SocialManager;

 @Declaration(name = "ChatLag", category = Category.qwq)
 public class ChatLag extends Module {
   IntegerSetting maxPlayer;
   IntegerSetting range;
   BooleanSetting time;

   public ChatLag() {
     this.maxPlayer = registerInteger("Max Player", 1, 0, 10);
     this.range = registerInteger("Range", 16, 0, 256);
     this.time = registerBoolean("Timing", true);
     this.timingDelay = registerInteger("Timing Delay(10s)", 12, 0, 60, () -> (Boolean)this.time.getValue());
     this.timingDelay2 = registerInteger("Timing Delay(s)", 0, 0, 10, () -> (Boolean)this.time.getValue());
     this.pop = registerBoolean("After Pop", true);
     this.blank = registerInteger("Pop Blank(s)", 5, 0, 60, () -> (Boolean)this.pop.getValue());
     this.sendDelay = registerInteger("Send Delay(ms)", 0, 0, 1000, () -> (Boolean)this.pop.getValue());

     this.timing = new Timing();
     this.popTiming = new Timing();
     this.sendTiming = new Timing();

     this.totemPopEventListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null || !((Boolean)this.pop.getValue()).booleanValue() || this.popped) return;  if (event.getEntity() == null) return;  String name = event.getEntity().func_70005_c_(); if (SocialManager.isFriend(name) || name.equals(mc.field_71439_g.func_70005_c_())) return;  this.popped = true; this.popTiming.reset(); mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketChatMessage("/msg " + name + " " + "āȁ́Ё؁܁ࠁँਁଁก༁ခᄁሁጁᐁᔁᘁᜁ᠁ᤁᨁᬁᰁᴁḁἁ ℁∁⌁␁━✁⠁⤁⨁⬁Ⰱⴁ⸁⼁、㄁㈁㌁㐁㔁㘁㜁㠁㤁㨁㬁㰁㴁㸁㼁䀁䄁䈁䌁䐁䔁䘁䜁䠁䤁䨁䬁䰁䴁丁企倁儁刁匁吁唁嘁圁堁夁威嬁封崁币弁态愁戁持搁攁昁朁栁椁樁欁氁洁渁漁瀁焁爁猁琁甁瘁省码礁稁笁簁紁縁缁老脁舁茁萁蔁蘁蜁蠁褁訁謁谁贁踁輁送鄁鈁錁鐁锁阁霁頁餁騁鬁鰁鴁鸁鼁ꀁꄁꈁꌁꐁꔁꘁ꜁ꠁ꤁ꨁꬁ각괁긁꼁뀁넁눁댁됁딁똁뜁렁뤁먁묁밁봁")); });
   }

   IntegerSetting timingDelay;
   IntegerSetting timingDelay2;
   BooleanSetting pop;
   IntegerSetting blank;
   IntegerSetting sendDelay;
   boolean popped;
   int sent;
   Timing timing;
   Timing popTiming;
   Timing sendTiming;
   protected static final String LAG_MESSAGE = "āȁ́Ё؁܁ࠁँਁଁก༁ခᄁሁጁᐁᔁᘁᜁ᠁ᤁᨁᬁᰁᴁḁἁ ℁∁⌁␁━✁⠁⤁⨁⬁Ⰱⴁ⸁⼁、㄁㈁㌁㐁㔁㘁㜁㠁㤁㨁㬁㰁㴁㸁㼁䀁䄁䈁䌁䐁䔁䘁䜁䠁䤁䨁䬁䰁䴁丁企倁儁刁匁吁唁嘁圁堁夁威嬁封崁币弁态愁戁持搁攁昁朁栁椁樁欁氁洁渁漁瀁焁爁猁琁甁瘁省码礁稁笁簁紁縁缁老脁舁茁萁蔁蘁蜁蠁褁訁謁谁贁踁輁送鄁鈁錁鐁锁阁霁頁餁騁鬁鰁鴁鸁鼁ꀁꄁꈁꌁꐁꔁꘁ꜁ꠁ꤁ꨁꬁ각괁긁꼁뀁넁눁댁됁딁똁뜁렁뤁먁묁밁봁";
   @EventHandler
   private final Listener<TotemPopEvent> totemPopEventListener;

   public void onUpdate() {
     if (mc.field_71441_e == null || mc.field_71439_g == null)
       return;
     this.sent = 0;
     if (this.popped && this.popTiming.passedS(((Integer)this.blank.getValue()).intValue()))
       this.popped = false;
     if (((Boolean)this.time.getValue()).booleanValue() && this.timing.passedS((((Integer)this.timingDelay.getValue()).intValue() * 10 + ((Integer)this.timingDelay2.getValue()).intValue()))) {
       for (EntityPlayer player : mc.field_71441_e.field_73010_i) {
         if (this.sent >= ((Integer)this.maxPlayer.getValue()).intValue() && ((Integer)this.maxPlayer.getValue()).intValue() != 0)
           break;
         if (EntityUtil.basicChecksEntity(player) || (mc.field_71439_g.func_70032_d((Entity)player) > ((Integer)this.range.getValue()).intValue() && ((Integer)this.range.getValue()).intValue() != 0))
           continue;
         this.sent++;
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketChatMessage("/msg " + player.func_70005_c_() + " " + "āȁ́Ё؁܁ࠁँਁଁก༁ခᄁሁጁᐁᔁᘁᜁ᠁ᤁᨁᬁᰁᴁḁἁ ℁∁⌁␁━✁⠁⤁⨁⬁Ⰱⴁ⸁⼁、㄁㈁㌁㐁㔁㘁㜁㠁㤁㨁㬁㰁㴁㸁㼁䀁䄁䈁䌁䐁䔁䘁䜁䠁䤁䨁䬁䰁䴁丁企倁儁刁匁吁唁嘁圁堁夁威嬁封崁币弁态愁戁持搁攁昁朁栁椁樁欁氁洁渁漁瀁焁爁猁琁甁瘁省码礁稁笁簁紁縁缁老脁舁茁萁蔁蘁蜁蠁褁訁謁谁贁踁輁送鄁鈁錁鐁锁阁霁頁餁騁鬁鰁鴁鸁鼁ꀁꄁꈁꌁꐁꔁꘁ꜁ꠁ꤁ꨁꬁ각괁긁꼁뀁넁눁댁됁딁똁뜁렁뤁먁묁밁봁"));
       }
       this.timing.reset();
     }
   }
 }
