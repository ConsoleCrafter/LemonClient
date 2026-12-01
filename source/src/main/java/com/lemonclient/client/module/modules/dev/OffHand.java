package com.lemonclient.client.module.modules.dev;

 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.mojang.realmsclient.gui.ChatFormatting;
 import java.util.Arrays;
 import net.minecraft.block.Block;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.init.Blocks;
 import net.minecraft.init.Items;
 import net.minecraft.item.Item;
 import net.minecraft.item.ItemStack;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import me.zero.alpine.listener.Listener;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import java.util.Map;
 import java.util.ArrayList;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.Packet;
 import net.minecraft.item.ItemBlock;
 import net.minecraft.inventory.ClickType;
 import net.minecraft.init.MobEffects;
 import net.minecraft.entity.EntityLivingBase;
 import java.util.HashMap;
 import com.lemonclient.api.util.world.combat.DamageUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.player.PredictUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.player.InventoryUtil;
 import com.lemonclient.api.util.misc.MessageBus;

 @Declaration(name = "Offhand", category = Category.Dev)
 public class OffHand extends Module {
   public static OffHand INSTANCE;
   public boolean autoCrystal;
   ModeSetting defaultItem;
   ModeSetting nonDefaultItem;
   ModeSetting noPlayerItem;
   ModeSetting swordMode;
   ModeSetting gappleMode;
   ModeSetting pickaxeMode;
   ModeSetting shiftPickaxeMode;
   ModeSetting potionChoose;
   IntegerSetting healthSwitch;
   IntegerSetting swordHealth;
   IntegerSetting tickDelay;
   IntegerSetting fallDistance;
   IntegerSetting maxSwitchPerSecond;
   DoubleSetting biasDamage;
   DoubleSetting playerDistance;
   BooleanSetting rightGap;
   BooleanSetting shiftPot;
   BooleanSetting swordCheck;
   BooleanSetting crystalGap;
   BooleanSetting fallDistanceBol;
   BooleanSetting crystalCheck;
   IntegerSetting predict;

   public OffHand() { this.defaultItem = registerMode("Default", Arrays.asList(new String[] { "Totem", "Crystal", "Gapple", "Plates", "Obby", "EChest", "Pot", "Exp", "Bed" }), "Totem");
     this.nonDefaultItem = registerMode("Non Default", Arrays.asList(new String[] { "Totem", "Crystal", "Gapple", "Obby", "EChest", "Pot", "Exp", "Plates", "String", "Skull", "Bed" }), "Crystal");
     this.noPlayerItem = registerMode("No Player", Arrays.asList(new String[] { "Totem", "Crystal", "Gapple", "Plates", "Obby", "EChest", "Pot", "Exp", "Bed" }), "Gapple");
     this.swordMode = registerMode("Sword Switch", Arrays.asList(new String[] { "Gapple", "Crystal", "Pot", "None" }), "Gapple");
     this.gappleMode = registerMode("Gap Switch", Arrays.asList(new String[] { "Totem", "Gapple", "Crystal", "None" }), "Crystal");
     this.pickaxeMode = registerMode("Pick Switch", Arrays.asList(new String[] { "Obsidian", "EChest", "Gapple", "Crystal", "None" }), "Gapple");
     this.shiftPickaxeMode = registerMode("Shift Pick", Arrays.asList(new String[] { "Obsidian", "EChest", "Gapple", "Crystal", "None" }), "Gapple");
     this.potionChoose = registerMode("Potion", Arrays.asList(new String[] { "first", "strength", "swiftness" }), "first");
     this.healthSwitch = registerInteger("Health Switch", 14, 0, 36);
     this.swordHealth = registerInteger("Sword Health", 14, 0, 36);
     this.tickDelay = registerInteger("Tick Delay", 0, 0, 20);
     this.fallDistance = registerInteger("Fall Distance", 12, 0, 30);
     this.maxSwitchPerSecond = registerInteger("Max Switch", 6, 2, 10);
     this.biasDamage = registerDouble("Bias Damage", 1.0D, 0.0D, 3.0D);
     this.playerDistance = registerDouble("Player Distance", 0.0D, 0.0D, 30.0D);
     this.rightGap = registerBoolean("Right Click Gap", false);
     this.shiftPot = registerBoolean("Shift Pot", false);
     this.swordCheck = registerBoolean("Only Sword", true);
     this.crystalGap = registerBoolean("Crystal Gap", false);
     this.fallDistanceBol = registerBoolean("Fall Distance", true);
     this.crystalCheck = registerBoolean("Crystal Check", false);
     this.predict = registerInteger("Predict Tick", 1, 0, 20);
     this.noHotBar = registerBoolean("No HotBar", false);
     this.onlyHotBar = registerBoolean("Only HotBar", false);
     this.antiWeakness = registerBoolean("AntiWeakness", false);
     this.hotBarTotem = registerBoolean("Switch HotBar Totem", false);
     this.refill = registerBoolean("ReFill", true, () -> (Boolean)this.hotBarTotem.getValue());
     this.check = registerBoolean("Check", true, () -> Boolean.valueOf((((Boolean)this.hotBarTotem.getValue()).booleanValue() && ((Boolean)this.refill.getValue()).booleanValue())));
     this.totemSlot = registerInteger("Totem Slot", 1, 1, 9, () -> Boolean.valueOf((((Boolean)this.hotBarTotem.getValue()).booleanValue() && ((Boolean)this.refill.getValue()).booleanValue())));
     this.HudMode = registerMode("Hud Mode", Arrays.asList(new String[] { "Totem", "Offhand" }), "Offhand");
     this.debug = registerBoolean("Debug Msg", false);

     this.itemCheck = "";

     this.switchDone = new ArrayList<>();

     this.allowedItemsItem = new HashMap<String, Item>()
       {

       };

     this.allowedItemsBlock = new HashMap<String, Block>()
       {

       };

     this.postSendListener = new Listener<>(event -> { if (event.getPacket() instanceof CPacketHeldItemChange) this.nowSlot = ((CPacketHeldItemChange)event.getPacket()).func_149614_c();  });
     INSTANCE = this; } BooleanSetting noHotBar; BooleanSetting onlyHotBar; BooleanSetting antiWeakness; BooleanSetting hotBarTotem; BooleanSetting refill; BooleanSetting check; IntegerSetting totemSlot; ModeSetting HudMode; BooleanSetting debug; String ItemName; String itemCheck; int prevSlot; int tickWaited; int counts; int totems; boolean returnBack; boolean stepChanging; boolean firstChange; Item item; private final ArrayList<Long> switchDone; Map<String, Item> allowedItemsItem; Map<String, Block> allowedItemsBlock; int nowSlot; @EventHandler
   private final Listener<PacketEvent.Send> postSendListener; public void onEnable() {
     this.autoCrystal = false;
     this.firstChange = true;
     this.returnBack = false;
   } public void onDisable() {} private boolean switchItemTotemHot() {
     int slot = InventoryUtil.findTotemSlot(0, 8);

     if (slot != -1) {

       if (this.nowSlot != slot) {
         mc.field_71439_g.field_71071_by.field_70461_c = slot;
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot));
       }
       return true;
     }
     return false; } public void onTick() { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L || (mc.field_71462_r instanceof net.minecraft.client.gui.inventory.GuiContainer && !(mc.field_71462_r instanceof net.minecraft.client.gui.inventory.GuiInventory))) return;  if (((Boolean)this.hotBarTotem.getValue()).booleanValue() && ((Boolean)this.refill.getValue()).booleanValue()) { boolean hasTotem = false; int i; for (i = 0; i < 9; i++) { if (mc.field_71439_g.field_71071_by.func_70301_a(i).func_77973_b() == Items.field_190929_cY) hasTotem = true;  }  if (!hasTotem || !((Boolean)this.check.getValue()).booleanValue()) for (i = 9; i < 36; i++) { if (mc.field_71439_g.field_71071_by.func_70301_a(i).func_77973_b() == Items.field_190929_cY) { mc.field_71442_b.func_187098_a(0, i, ((Integer)this.totemSlot.getValue()).intValue() - 1, ClickType.SWAP, (EntityPlayer)mc.field_71439_g); break; }  }   }  if (this.stepChanging)
       if (this.tickWaited++ >= ((Integer)this.tickDelay.getValue()).intValue()) { this.tickWaited = 0; this.stepChanging = false; mc.field_71442_b.func_187098_a(0, 45, 0, ClickType.PICKUP, (EntityPlayer)mc.field_71439_g); this.switchDone.add(Long.valueOf(System.currentTimeMillis())); } else { return; }   this.totems = mc.field_71439_g.field_71071_by.field_70462_a.stream().filter(itemStack -> (itemStack.func_77973_b() == Items.field_190929_cY)).mapToInt(ItemStack::func_190916_E).sum(); if (this.returnBack)
       if (this.tickWaited++ >= ((Integer)this.tickDelay.getValue()).intValue()) { changeBack(); } else { return; }   this.itemCheck = getItem(false); if (offHandSame(this.itemCheck)) { if (((Boolean)this.hotBarTotem.getValue()).booleanValue() && this.itemCheck.equals("Totem"))
         this.itemCheck = getItem(switchItemTotemHot());  if (offHandSame(this.itemCheck))
         switchItemNormal(this.itemCheck);  }  GetOffhand(); }
   private void switchItemNormal(String itemCheck) { int t = getInventorySlot(itemCheck);

     if (t == -1)
       return;
     if (!itemCheck.equals("Totem") && canSwitch())
       return;
     toOffHand(t); } private void GetOffhand() { if (((String)this.HudMode.getValue()).equals("Offhand")) { this.item = mc.field_71439_g.func_184592_cb().func_77973_b(); int items = mc.field_71439_g.func_184592_cb().func_190916_E(); this.ItemName = mc.field_71439_g.func_184592_cb().func_82833_r(); this.counts = mc.field_71439_g.field_71071_by.field_70462_a.stream().filter(itemStack -> (itemStack.func_77973_b() == this.item)).mapToInt(ItemStack::func_190916_E).sum() + items; }  }
   private void changeBack() { if (this.prevSlot == -1 || !mc.field_71439_g.field_71071_by.func_70301_a(this.prevSlot).func_190926_b())
       this.prevSlot = findEmptySlot();  if (this.prevSlot != -1) { mc.field_71442_b.func_187098_a(0, (this.prevSlot < 9) ? (this.prevSlot + 36) : this.prevSlot, 0, ClickType.PICKUP, (EntityPlayer)mc.field_71439_g); }
     else if (((Boolean)this.debug.getValue()).booleanValue()) { MessageBus.printDebug("Your inventory is full.", Boolean.valueOf(true)); }
      this.returnBack = false; this.tickWaited = 0; }
   private String getItem(boolean mainTotem) { String itemCheck = "";

     boolean normalOffHand = true;

     if (!mainTotem && ((((Boolean)this.fallDistanceBol.getValue()).booleanValue() && mc.field_71439_g.field_70143_R >= ((Integer)this.fallDistance.getValue()).intValue() && mc.field_71439_g.field_70167_r != mc.field_71439_g.field_70163_u && !mc.field_71439_g.func_184613_cA()) || (((Boolean)this.crystalCheck
       .getValue()).booleanValue() && crystalDamage()))) {
       normalOffHand = false;
       itemCheck = "Totem";
     }

     Item mainHandItem = mc.field_71439_g.func_184614_ca().func_77973_b();

     if (mainHandItem instanceof net.minecraft.item.ItemSword) {
       boolean can = true;
       if (mc.field_71474_y.field_74313_G.func_151470_d() && ((Boolean)this.swordCheck.getValue()).booleanValue()) {
         if (((Boolean)this.shiftPot.getValue()).booleanValue() && mc.field_71474_y.field_74311_E.func_151470_d()) {
           can = false;
           itemCheck = "Pot";
           normalOffHand = false;
         } else if (((Boolean)this.rightGap.getValue()).booleanValue() && !((String)this.swordMode.getValue()).equals("Gapple")) {
           can = false;
           itemCheck = "Gapple";
           normalOffHand = false;
         }
       }
       if (can) {
         switch ((String)this.swordMode.getValue()) {
           case "Gapple":
             itemCheck = "Gapple";
             normalOffHand = false;
             break;
           case "Crystal":
             itemCheck = "Crystal";
             normalOffHand = false;
             break;
           case "Pot":
             itemCheck = "Pot";
             normalOffHand = false;
             break;
         }
       }
     } else if (!((Boolean)this.swordCheck.getValue()).booleanValue()) {
       if (((Boolean)this.shiftPot.getValue()).booleanValue() && mc.field_71474_y.field_74311_E.func_151470_d()) {
         itemCheck = "Pot";
         normalOffHand = false;
       } else if (((Boolean)this.rightGap.getValue()).booleanValue() && !((String)this.swordMode.getValue()).equals("Gapple")) {
         itemCheck = "Gapple";
         normalOffHand = false;
       }
     }

     if (mainHandItem == Items.field_151046_w) {
       if (!mc.field_71474_y.field_74311_E.func_151470_d() || mc.field_71474_y.field_74311_E.func_151470_d()) {
         switch ((String)this.pickaxeMode.getValue()) {
           case "Obsidian":
             itemCheck = "Obby";
             normalOffHand = false;
             break;
           case "EChest":
             itemCheck = "EChest";
             normalOffHand = false;
             break;
           case "Gapple":
             itemCheck = "Gapple";
             normalOffHand = false;
             break;
           case "Crystal":
             itemCheck = "Crystal";
             normalOffHand = false;
             break;
         }
       }
       if (mc.field_71474_y.field_74311_E.func_151470_d()) {
         switch ((String)this.shiftPickaxeMode.getValue()) {
           case "Obsidian":
             itemCheck = "Obby";
             normalOffHand = false;
             break;
           case "EChest":
             itemCheck = "EChest";
             normalOffHand = false;
             break;
           case "Gapple":
             itemCheck = "Gapple";
             normalOffHand = false;
             break;
           case "Crystal":
             itemCheck = "Crystal";
             normalOffHand = false;
             break;
         }

       }
     }
     if (mainHandItem == Items.field_151153_ao) {
       switch ((String)this.gappleMode.getValue()) {
         case "Totem":
           itemCheck = "Totem";
           normalOffHand = false;
           break;
         case "Gapple":
           itemCheck = "Gapple";
           normalOffHand = false;
           break;
         case "Crystal":
           itemCheck = "Crystal";
           normalOffHand = false;
           break;
       }

     }
     if (((Boolean)this.crystalGap.getValue()).booleanValue() && mainHandItem == Items.field_185158_cP) {
       itemCheck = "Gapple";
       normalOffHand = false;
     }

     if (normalOffHand && ((Boolean)this.antiWeakness.getValue()).booleanValue() && mc.field_71439_g.func_70644_a(MobEffects.field_76437_t)) {
       normalOffHand = false;
       itemCheck = "Crystal";
     }

     if (this.autoCrystal) {
       itemCheck = "Crystal";
       normalOffHand = false;
     }

     if (normalOffHand && !nearPlayer()) {
       itemCheck = (String)this.noPlayerItem.getValue();
     }

     itemCheck = getItemToCheck(itemCheck, mainTotem);
     return itemCheck; }

   private boolean canSwitch() {
     long now = System.currentTimeMillis();

     for (int i = 0; i < this.switchDone.size() &&
       now - ((Long)this.switchDone.get(i)).longValue() > 1000L; i++) {
       this.switchDone.remove(i);
     }

     if (this.switchDone.size() / 2 >= ((Integer)this.maxSwitchPerSecond.getValue()).intValue()) {
       return true;
     }
     this.switchDone.add(Long.valueOf(now));
     return false;
   }

   private boolean nearPlayer() {
     if (((Double)this.playerDistance.getValue()).intValue() == 0)
       return true;
     for (EntityPlayer pl : mc.field_71441_e.field_73010_i) {
       if (pl != mc.field_71439_g && mc.field_71439_g.func_70032_d((Entity)pl) < ((Double)this.playerDistance.getValue()).doubleValue())
         return true;
     }
     return false;
   }

   private boolean crystalDamage() {
     PredictUtil.PredictSettings settings = new PredictUtil.PredictSettings(((Integer)this.predict.getValue()).intValue(), true, 39, 2, 2, 1, true, true, true, true, 2, 0.15D);
     for (Entity t : mc.field_71441_e.field_72996_f) {

       if (t instanceof net.minecraft.entity.item.EntityEnderCrystal && mc.field_71439_g.func_70032_d(t) <= 12.0F && (
         DamageUtil.calculateCrystalDamage((EntityLivingBase)PredictUtil.predictPlayer((EntityLivingBase)mc.field_71439_g, settings), t.field_70165_t, t.field_70163_u, t.field_70161_v) * ((Double)this.biasDamage.getValue()).doubleValue() >= EntityUtil.getHealth((Entity)mc.field_71439_g) || (DamageUtil.calculateCrystalDamage((EntityLivingBase)mc.field_71439_g, t.field_70165_t, t.field_70163_u, t.field_70161_v) * ((Double)this.biasDamage.getValue()).doubleValue() >= EntityUtil.getHealth((Entity)mc.field_71439_g) && this.totems > 0))) {
         return true;
       }
     }

     return false;
   }

   private int findEmptySlot() {
     for (int i = 35; i > -1; i--) {

       if (mc.field_71439_g.field_71071_by.func_70301_a(i).func_190926_b()) {
         return i;
       }
     }
     return -1;
   }

   private boolean offHandSame(String itemCheck) {
     Item offHandItem = mc.field_71439_g.func_184592_cb().func_77973_b();
     if (this.allowedItemsBlock.containsKey(itemCheck)) {
       Block item = this.allowedItemsBlock.get(itemCheck);
       if (offHandItem instanceof ItemBlock)
       {
         return (((ItemBlock)offHandItem).func_179223_d() != item); }
       if (offHandItem instanceof net.minecraft.item.ItemSkull && item == Blocks.field_150465_bP)
         return true;
     } else {
       Item item = this.allowedItemsItem.get(itemCheck);
       return (item != offHandItem);
     }
     return true;
   }

   private String getItemToCheck(String str, boolean mainTotem) {
     if (mainTotem) return str.isEmpty() ? (String)this.nonDefaultItem.getValue() : str;

     if (mc.field_71439_g.func_184614_ca().func_77973_b() instanceof net.minecraft.item.ItemSword) return (PlayerUtil.getHealth() > ((Integer)this.swordHealth.getValue()).intValue()) ? (str.isEmpty() ? (String)this.nonDefaultItem.getValue() : str) : (String)this.defaultItem.getValue();
     return (PlayerUtil.getHealth() > ((Integer)this.healthSwitch.getValue()).intValue()) ? (str.isEmpty() ? (String)this.nonDefaultItem.getValue() : str) : (String)this.defaultItem.getValue();
   }

   private int getInventorySlot(String itemName) {
     Object item;
     boolean blockBool = false;
     if (this.allowedItemsItem.containsKey(itemName)) {
       item = this.allowedItemsItem.get(itemName);
     } else {
       item = this.allowedItemsBlock.get(itemName);
       blockBool = true;
     }

     if (!this.firstChange &&
       this.prevSlot != -1) {
       int res = isCorrect(this.prevSlot, blockBool, item, itemName);
       if (res != -1) return res;

     }

     for (int i = ((Boolean)this.onlyHotBar.getValue()).booleanValue() ? 8 : 35; i > (((Boolean)this.noHotBar.getValue()).booleanValue() ? 9 : -1); i--) {
       int res = isCorrect(i, blockBool, item, itemName);
       if (res != -1) return res;
     }
     return -1;
   }

   private int isCorrect(int i, boolean blockBool, Object item, String itemName) {
     Item temp = mc.field_71439_g.field_71071_by.func_70301_a(i).func_77973_b();

     if (blockBool) {

       if (temp instanceof ItemBlock)
       { if (((ItemBlock)temp).func_179223_d() == item) return i;  }
       else if (temp instanceof net.minecraft.item.ItemSkull && item == Blocks.field_150465_bP) { return i;
          }

     }
     else if (item == temp) {

       if (itemName.equals("Pot") && !((String)this.potionChoose.getValue()).equalsIgnoreCase("first") && !(mc.field_71439_g.field_71071_by.func_70301_a(i)).field_77990_d.toString().split(":")[2].contains((CharSequence)this.potionChoose.getValue()))
         return -1;
       return i;
     }

     return -1;
   }

   private void toOffHand(int t) {
     if (!mc.field_71439_g.func_184592_cb().func_190926_b())

     { if (this.firstChange)
         this.prevSlot = t;
       this.returnBack = true;
       this.firstChange = !this.firstChange; }
     else { this.prevSlot = -1; }

     mc.field_71442_b.func_187098_a(0, (t < 9) ? (t + 36) : t, 0, ClickType.PICKUP, (EntityPlayer)mc.field_71439_g);
     if (((Integer)this.tickDelay.getValue()).intValue() == 0)
     { mc.field_71442_b.func_187098_a(0, 45, 0, ClickType.PICKUP, (EntityPlayer)mc.field_71439_g);
       this.switchDone.add(Long.valueOf(System.currentTimeMillis())); }
     else { this.stepChanging = true; }
      this.tickWaited = 0;
   }

   public String getHudInfo() {
     if (((String)this.HudMode.getValue()).equals("Totem")) {
       this.counts = this.totems;
       if (mc.field_71439_g.func_184592_cb().func_77973_b() == Items.field_190929_cY) this.counts++;
       return "[" + ChatFormatting.WHITE + "Totem " + this.counts + ChatFormatting.GRAY + "]";
     }
     if (this.itemCheck.isEmpty()) return "[" + ChatFormatting.WHITE + "None" + ChatFormatting.GRAY + "]";
     return "[" + ChatFormatting.WHITE + this.itemCheck + " " + this.counts + ChatFormatting.GRAY + "]";
   }
 }
