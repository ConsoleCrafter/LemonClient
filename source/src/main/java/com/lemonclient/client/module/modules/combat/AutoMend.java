package com.lemonclient.client.module.modules.combat;
 import com.lemonclient.api.event.Phase;
 import com.lemonclient.api.event.events.OnUpdateWalkingPlayerEvent;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.misc.Timing;
 import com.lemonclient.api.util.player.PlayerPacket;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.world.combat.DamageUtil;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.client.manager.managers.PlayerPacketManager;
 import com.lemonclient.client.module.Module.Declaration;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.item.EntityXPOrb;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.init.Items;
 import net.minecraft.inventory.ClickType;
 import net.minecraft.item.Item;
 import net.minecraft.item.ItemStack;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.network.play.client.CPacketPlayerTryUseItem;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.NonNullList;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.Vec2f;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Category;
 import net.minecraft.entity.item.EntityEnderCrystal;
 import net.minecraft.entity.EntityLivingBase;

 @Declaration(name = "AutoMend", category = Category.Combat)
 public class AutoMend extends Module {
   BooleanSetting rotate;
   BooleanSetting silentSwitch;

   public AutoMend() {
     this.rotate = registerBoolean("Rotate", true);
     this.silentSwitch = registerBoolean("Packet Switch", true);
     this.delay = registerInteger("Delay", 0, 0, 1000);
     this.minDamage = registerInteger("Min Damage", 50, 1, 100);
     this.maxHeal = registerInteger("Repair To", 90, 1, 100);
     this.takeOff = registerBoolean("TakeOff", true);
     this.takeOffDelay = registerInteger("TakeOff Delay", 0, 0, 1000);
     this.predict = registerBoolean("Predict", true);
     this.crystal = registerBoolean("Crystal Check", true);
     this.biasDamage = registerDouble("Bias Damage", 1.0D, 0.0D, 3.0D);
     this.health = registerBoolean("Health Check", true);
     this.minHealth = registerInteger("Min Health", 16, 0, 36, () -> (Boolean)this.health.getValue());
     this.player = registerBoolean("Enemy Check", true);
     this.maxSpeed = registerDouble("Max Speed", 10.0D, 0.0D, 50.0D, () -> (Boolean)this.player.getValue());

     this.timer = new Timing();
     this.takeOffTimer = new Timing();
     this.toMend = Character.MIN_VALUE;

     this.onUpdateWalkingPlayerEventListener = new Listener<>(event -> { if (!((Boolean)this.rotate.getValue()).booleanValue()) return;  if (event.getPhase() != Phase.PRE) return;  PlayerPacket packet = new PlayerPacket(this, new Vec2f((PlayerPacketManager.INSTANCE.getServerSideRotation()).field_189982_i, 90.0F)); PlayerPacketManager.INSTANCE.addPacket(packet); });

     this.sendListener = new Listener<>(event -> { if (!((Boolean)this.rotate.getValue()).booleanValue()) return;  if (event.getPacket() instanceof CPacketPlayer.Rotation) ((CPacketPlayer.Rotation)event.getPacket()).field_149476_e = (PlayerPacketManager.INSTANCE.getServerSideRotation()).field_189982_i;  if (event.getPacket() instanceof CPacketPlayer.PositionRotation) ((CPacketPlayer.PositionRotation)event.getPacket()).field_149476_e = (PlayerPacketManager.INSTANCE.getServerSideRotation()).field_189982_i;  });
   }

   IntegerSetting delay;
   IntegerSetting minDamage;
   IntegerSetting maxHeal;
   BooleanSetting takeOff;
   IntegerSetting takeOffDelay;
   BooleanSetting predict;
   BooleanSetting crystal;
   DoubleSetting biasDamage;
   BooleanSetting health;
   IntegerSetting minHealth;
   BooleanSetting player;
   DoubleSetting maxSpeed;
   int tookOff;
   Timing timer;
   Timing takeOffTimer;
   char toMend;
   @EventHandler
   private final Listener<OnUpdateWalkingPlayerEvent> onUpdateWalkingPlayerEventListener;
   @EventHandler
   private final Listener<PacketEvent.Send> sendListener;

   public void onEnable() {
     this.tookOff = 0;
   }

   public void onTick() {
     if (mc.field_71439_g == null || mc.field_71441_e == null || mc.field_71439_g.field_70128_L || mc.field_71439_g.field_70173_aa < 10) {
       disable();
       return;
     }
     if (((Boolean)this.crystal.getValue()).booleanValue() && crystalDamage()) {
       setDisabledMessage("Lethal crystal nearby");
       disable();
       return;
     }
     if (((Boolean)this.health.getValue()).booleanValue() && mc.field_71439_g.func_110143_aJ() + mc.field_71439_g.func_110139_bj() < ((Integer)this.minHealth.getValue()).intValue()) {
       setDisabledMessage("Low health");
       disable();
       return;
     }
     if (((Boolean)this.player.getValue()).booleanValue() && checkNearbyPlayers()) {
       setDisabledMessage("Players nearby");
       disable();
       return;
     }
     if (findXPSlot() == -1) {
       setDisabledMessage("No xp bottle found in hotbar");
       disable();
       return;
     }
     if (checkFinished()) {
       setDisabledMessage("Finished mending armors");
       disable();
       return;
     }
     if (!this.timer.passedMs(((Integer)this.delay.getValue()).intValue()))
       return;
     this.timer.reset();
     int sumOfDamage = 0;
     NonNullList<ItemStack> nonNullList = mc.field_71439_g.field_71071_by.field_70460_b;
     for (int i = 0; i < nonNullList.size(); i++) {
       ItemStack itemStack = nonNullList.get(i);
       if (!itemStack.field_190928_g) {
         float damageOnArmor = (itemStack.func_77958_k() - itemStack.func_77952_i());
         float damagePercent = 100.0F - 100.0F * (1.0F - damageOnArmor / itemStack.func_77958_k());
         if (damagePercent <= ((Integer)this.maxHeal.getValue()).intValue()) {
           if (damagePercent <= ((Integer)this.minDamage.getValue()).intValue())
             this.toMend = (char)(this.toMend | (char)(1 << i));
           if (((Boolean)this.predict.getValue()).booleanValue())
             sumOfDamage += (int)((itemStack.func_77958_k() * ((Integer)this.maxHeal.getValue()).intValue()) / 100.0F - (itemStack.func_77958_k() - itemStack.func_77952_i()));
         } else {
           this.toMend = (char)(this.toMend & (char)(1 << i ^ 0xFFFFFFFF));
         }
       }
     }
     if (this.toMend > '\000')
       if (((Boolean)this.predict.getValue()).booleanValue()) {
         int totalXp = mc.field_71441_e.field_72996_f.stream().filter(entity -> entity instanceof EntityXPOrb).filter(entity -> (entity.func_70068_e((Entity)mc.field_71439_g) <= 1.0D)).mapToInt(entity -> ((EntityXPOrb)entity).field_70530_e).sum();
         if (totalXp * 2 < sumOfDamage)
           mendArmor();
       } else {
         mendArmor();
       }
   }

   private void run(int slot, Runnable runnable) {
     int oldslot = mc.field_71439_g.field_71071_by.field_70461_c;
     if (slot < 0 || slot == oldslot) {
       runnable.run();
       return;
     }
     if (((Boolean)this.silentSwitch.getValue()).booleanValue()) {
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot));
     } else {
       mc.field_71439_g.field_71071_by.field_70461_c = slot;
     }
     runnable.run();
     if (((Boolean)this.silentSwitch.getValue()).booleanValue()) {
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(oldslot));
     } else {
       mc.field_71439_g.field_71071_by.field_70461_c = oldslot;
     }
   }

   private void mendArmor() {
     int newSlot = findXPSlot();
     if (newSlot == -1)
       return;
     run(newSlot, () -> mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerTryUseItem(EnumHand.MAIN_HAND)));
     if (((Boolean)this.takeOff.getValue()).booleanValue())
       takeArmorOff();
   }

   private void takeArmorOff() {
     int slot = 5;
     while (slot <= 8) {
       ItemStack item = getArmor(slot);
       double max_dam = item.func_77958_k();
       double dam_left = (item.func_77958_k() - item.func_77952_i());
       double percent = dam_left / max_dam * 100.0D;
       if (percent >= ((Integer)this.maxHeal.getValue()).intValue() && item.func_77973_b() != Items.field_190931_a) {
         if (!notInInv(Items.field_190931_a).booleanValue())
           return;
         if (!this.takeOffTimer.passedMs(((Integer)this.takeOffDelay.getValue()).intValue()))
           return;
         this.takeOffTimer.reset();
         boolean hasEmpty = false;
         for (int l_I = 0; l_I < 36; l_I++) {
           ItemStack l_Stack = mc.field_71439_g.field_71071_by.func_70301_a(l_I);
           if (l_Stack.field_190928_g) {
             hasEmpty = true;
             break;
           }
         }
         if (hasEmpty) {
           mc.field_71442_b.func_187098_a(0, slot, 0, ClickType.QUICK_MOVE, (EntityPlayer)mc.field_71439_g);
         } else {
           for (int l_l = 1; l_l < 5; l_l++) {
             if ((mc.field_71439_g.field_71069_bz.func_75139_a(l_l).func_75211_c()).field_190928_g) {
               mc.field_71442_b.func_187098_a(mc.field_71439_g.field_71069_bz.field_75152_c, slot, 0, ClickType.PICKUP, (EntityPlayer)mc.field_71439_g);
               mc.field_71442_b.func_187098_a(mc.field_71439_g.field_71069_bz.field_75152_c, l_l, 0, ClickType.PICKUP, (EntityPlayer)mc.field_71439_g);
             }
           }
         }
       }
       slot++;
     }
   }

   private ItemStack getArmor(int first) {
     return (ItemStack)mc.field_71439_g.field_71069_bz.func_75138_a().get(first);
   }

   public Boolean notInInv(Item itemOfChoice) {
     int n = 0;
     if (itemOfChoice == mc.field_71439_g.func_184592_cb().func_77973_b())
       return Boolean.valueOf(true);
     for (int i = 35; i >= 0; i--) {
       Item item = mc.field_71439_g.field_71071_by.func_70301_a(i).func_77973_b();
       if (item == itemOfChoice)
         return Boolean.valueOf(true);
       n++;
     }
     return Boolean.valueOf((n <= 35));
   }

   private int findXPSlot() {
     int slot = -1;
     for (int i = 0; i < 9; i++) {
       if (mc.field_71439_g.field_71071_by.func_70301_a(i).func_77973_b() == Items.field_151062_by) {
         slot = i;
         break;
       }
     }
     return slot;
   }

   private boolean crystalDamage() {
     for (Entity t : mc.field_71441_e.field_72996_f) {
       if (t instanceof EntityEnderCrystal && mc.field_71439_g.func_70032_d(t) <= 12.0F && DamageUtil.calculateDamage((EntityLivingBase)mc.field_71439_g, (EntityEnderCrystal)t) * ((Double)this.biasDamage.getValue()).doubleValue() >= mc.field_71439_g.func_110143_aJ())
         return true;
     }
     return false;
   }

   private boolean checkNearbyPlayers() {
     AxisAlignedBB box = new AxisAlignedBB(mc.field_71439_g.field_70165_t - 0.5D, mc.field_71439_g.field_70163_u - 0.5D, mc.field_71439_g.field_70161_v - 0.5D, mc.field_71439_g.field_70165_t + 0.5D, mc.field_71439_g.field_70163_u + 2.5D, mc.field_71439_g.field_70161_v + 0.5D);
     for (EntityPlayer entity : mc.field_71441_e.field_73010_i) {
       if (EntityUtil.basicChecksEntity(entity) || mc.field_71439_g.field_71174_a.func_175104_a(entity.func_70005_c_()) == null || LemonClient.speedUtil.getPlayerSpeed(entity) >= ((Double)this.maxSpeed.getValue()).doubleValue())
         continue;
       if (box.func_72326_a(entity.func_174813_aQ()))
         return true;
     }
     return false;
   }

   private boolean checkFinished() {
     int finished = 0;
     int slot = 5;
     while (slot <= 8) {
       ItemStack item = getArmor(slot);
       if (getItemDamage(slot) >= ((Integer)this.maxHeal.getValue()).intValue() || item == ItemStack.field_190927_a)
         finished++;
       slot++;
     }
     return (finished >= 4);
   }

   private int getItemDamage(int slot) {
     ItemStack itemStack = mc.field_71439_g.field_71069_bz.func_75139_a(slot).func_75211_c();
     float green = (itemStack.func_77958_k() - itemStack.func_77952_i()) / itemStack.func_77958_k();
     float red = 1.0F - green;
     return 100 - (int)(red * 100.0F);
   }
 }
