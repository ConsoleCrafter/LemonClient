package com.lemonclient.client.module.modules.dev;
 import com.lemonclient.api.util.misc.Timing;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.event.events.OnUpdateWalkingPlayerEvent;
 import com.lemonclient.api.event.events.EntityRemovedEvent;
 import me.zero.alpine.listener.Listener;
 import me.zero.alpine.listener.EventHandler;
 import java.util.HashMap;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.world.World;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.util.math.Vec2f;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.EnumHand;
 import net.minecraft.potion.PotionUtils;
 import net.minecraft.potion.PotionEffect;
 import net.minecraft.network.play.server.SPacketEntityStatus;
 import net.minecraft.network.play.server.SPacketDestroyEntities;
 import net.minecraft.network.play.client.CPacketPlayerTryUseItem;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.Packet;
 import net.minecraft.inventory.ClickType;
 import net.minecraft.init.MobEffects;
 import net.minecraft.entity.projectile.EntityPotion;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.entity.Entity;
 import java.util.Objects;
 import java.util.List;
 import java.util.Arrays;
 import com.lemonclient.client.manager.managers.PlayerPacketManager;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.player.PlayerPacket;
 import com.lemonclient.api.util.player.InventoryUtil;
 import com.lemonclient.api.event.Phase;
 import com.lemonclient.api.util.world.BlockUtil;
 @Declaration(name = "AutoPot", category = Category.Dev, priority = 1001)
 public class AutoPot extends Module {
   ModeSetting page;
   BooleanSetting hp;
   IntegerSetting health;
   BooleanSetting equal;
   IntegerSetting healthSlot;
   IntegerSetting hpDelay;
   BooleanSetting speed;
   IntegerSetting time;
   IntegerSetting swiftnessSlot;
   IntegerSetting speedDelay;
   BooleanSetting only;
   BooleanSetting silentSwitch;
   BooleanSetting update;
   IntegerSetting delay;
   DoubleSetting factor;
   DoubleSetting range;
   IntegerSetting badSlot;
   BooleanSetting weak;
   BooleanSetting jump;
   BooleanSetting poison;
   BooleanSetting slow;
   HashMap<Integer, Long> weaknessTime;
   HashMap<Integer, Long> jumpBoostTime;
   HashMap<Integer, Long> poisonTime;
   HashMap<Integer, Long> slownessTime;
   Timing hpTimer;
   Timing speedTimer;
   Timing badPotTimer;
   int potionSlot;
   int potSlot;
   boolean working;
   @EventHandler
   private final Listener<OnUpdateWalkingPlayerEvent> onUpdateWalkingPlayerEventListener;
   @EventHandler
   private final Listener<PacketEvent.Send> sendListener;
   @EventHandler
   private final Listener<PacketEvent.PostReceive> receiveListener;
   @EventHandler
   private final Listener<EntityRemovedEvent> entityRemovedEventListener;

   public AutoPot() { this.page = registerMode("Page", Arrays.asList(new String[] { "General", "BadPot" }), "General");
     this.hp = registerBoolean("Health Potion", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.health = registerInteger("Health", 16, 0, 20, () -> Boolean.valueOf((((Boolean)this.hp.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));
     this.equal = registerBoolean("Equal", false, () -> Boolean.valueOf((((Boolean)this.hp.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));
     this.healthSlot = registerInteger("Health Slot", 1, 1, 9, () -> Boolean.valueOf((((Boolean)this.hp.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));
     this.hpDelay = registerInteger("Health Delay", 50, 0, 1000, () -> Boolean.valueOf((((Boolean)this.hp.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));
     this.speed = registerBoolean("Swiftness", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.time = registerInteger("Time Left", 5, 0, 30, () -> Boolean.valueOf((((Boolean)this.speed.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));
     this.swiftnessSlot = registerInteger("Swiftness Slot", 1, 1, 9, () -> Boolean.valueOf((((Boolean)this.speed.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));
     this.speedDelay = registerInteger("Swiftness Delay", 50, 0, 1000, () -> Boolean.valueOf((((Boolean)this.speed.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));
     this.only = registerBoolean("On GroundOnly", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.silentSwitch = registerBoolean("Packet Switch", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.update = registerBoolean("Update Controller", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));

     this.delay = registerInteger("Delay (Ticks)", 10, 0, 100, () -> Boolean.valueOf(((String)this.page.getValue()).equals("BadPot")));
     this.factor = registerDouble("Factor", 0.75D, 0.0D, 1.5D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("BadPot")));
     this.range = registerDouble("Range", 4.0D, 0.0D, 10.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("BadPot")));
     this.badSlot = registerInteger("BadPot Slot", 1, 1, 9, () -> Boolean.valueOf(((String)this.page.getValue()).equals("BadPot")));
     this.weak = registerBoolean("Weakness", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("BadPot")));
     this.jump = registerBoolean("JumpBoost", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("BadPot")));
     this.poison = registerBoolean("Poison", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("BadPot")));
     this.slow = registerBoolean("Slowness", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("BadPot")));
     this.weaknessTime = new HashMap<>();
     this.jumpBoostTime = new HashMap<>();
     this.poisonTime = new HashMap<>();
     this.slownessTime = new HashMap<>();
     this.hpTimer = new Timing();
     this.speedTimer = new Timing();
     this.badPotTimer = new Timing();

     this.working = false;

     this.onUpdateWalkingPlayerEventListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) return;  this.working = false; if (((Boolean)this.only.getValue()).booleanValue() || mc.field_71439_g.func_180799_ab() || mc.field_71439_g.func_70090_H()) { boolean inAir = true; for (Vec3d vec3d : new Vec3d[] { new Vec3d(0.3D, 0.0D, 0.3D), new Vec3d(0.3D, 0.0D, -0.3D), new Vec3d(-0.3D, 0.0D, 0.3D), new Vec3d(-0.3D, 0.0D, -0.3D) }) { BlockPos pos = (new BlockPos(mc.field_71439_g.field_70165_t + vec3d.field_72450_a, mc.field_71439_g.field_70163_u + 0.5D, mc.field_71439_g.field_70161_v + vec3d.field_72449_c)).func_177979_c(3); if (!BlockUtil.isAir(pos)) { inAir = false; break; }  }  if (inAir) for (Vec3d vec3d : new Vec3d[] { new Vec3d(0.3D, 0.0D, 0.3D), new Vec3d(0.3D, 0.0D, -0.3D), new Vec3d(-0.3D, 0.0D, 0.3D), new Vec3d(-0.3D, 0.0D, -0.3D) }) { BlockPos pos = (new BlockPos(mc.field_71439_g.field_70165_t + vec3d.field_72450_a, mc.field_71439_g.field_70163_u + 0.5D, mc.field_71439_g.field_70161_v + vec3d.field_72449_c)).func_177979_c(2); if (!BlockUtil.isAir(pos)) { inAir = false; break; }  }   if (inAir) for (Vec3d vec3d : new Vec3d[] { new Vec3d(0.3D, 0.0D, 0.3D), new Vec3d(0.3D, 0.0D, -0.3D), new Vec3d(-0.3D, 0.0D, 0.3D), new Vec3d(-0.3D, 0.0D, -0.3D) }) { BlockPos pos = (new BlockPos(mc.field_71439_g.field_70165_t + vec3d.field_72450_a, mc.field_71439_g.field_70163_u + 0.5D, mc.field_71439_g.field_70161_v + vec3d.field_72449_c)).func_177977_b(); if (!BlockUtil.isAir(pos)) { inAir = false; break; }  }   if (inAir) return;  }  if (this.potionSlot == -1) this.potionSlot = getPotion();  if (this.potSlot == -1) this.potSlot = getBadPot();  if (this.potionSlot == -1 && this.potSlot == -1) return;  this.working = true; if (this.potionSlot > 8) { if (mc.field_71462_r instanceof net.minecraft.client.gui.inventory.GuiContainer && !(mc.field_71462_r instanceof net.minecraft.client.gui.inventory.GuiInventory)) return;  int finalSlot = (this.potionSlot == InventoryUtil.getPotion("swiftness")) ? ((Integer)this.swiftnessSlot.getValue()).intValue() : ((Integer)this.healthSlot.getValue()).intValue(); mc.field_71442_b.func_187098_a(0, this.potionSlot, finalSlot - 1, ClickType.SWAP, (EntityPlayer)mc.field_71439_g); mc.field_71439_g.field_71070_bA.func_75142_b(); this.potionSlot = finalSlot - 1; }  if (this.potSlot > 8) { if (mc.field_71462_r instanceof net.minecraft.client.gui.inventory.GuiContainer && !(mc.field_71462_r instanceof net.minecraft.client.gui.inventory.GuiInventory)) return;  mc.field_71442_b.func_187098_a(0, this.potSlot, ((Integer)this.badSlot.getValue()).intValue() - 1, ClickType.SWAP, (EntityPlayer)mc.field_71439_g); mc.field_71439_g.field_71070_bA.func_75142_b(); this.potSlot = ((Integer)this.badSlot.getValue()).intValue() - 1; }  if (event.getPhase() == Phase.PRE) { PlayerPacket packet = new PlayerPacket(this, new Vec2f((PlayerPacketManager.INSTANCE.getServerSideRotation()).field_189982_i, 90.0F)); PlayerPacketManager.INSTANCE.addPacket(packet); }  if (event.getPhase() == Phase.POST && ((PlayerPacketManager.INSTANCE.getPrevServerSideRotation()).field_189983_j > 80.0F || (PlayerPacketManager.INSTANCE.getServerSideRotation()).field_189983_j > 80.0F)) { int oldslot = mc.field_71439_g.field_71071_by.field_70461_c; boolean switched = false; if (this.potionSlot != -1) { if (this.potionSlot != oldslot) { switchTo(this.potionSlot); switched = true; }  mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerTryUseItem(EnumHand.MAIN_HAND)); }  if (this.potSlot != -1) { if (this.potSlot != oldslot) { switchTo(this.potSlot); switched = true; }  mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerTryUseItem(EnumHand.MAIN_HAND)); }  if (switched) switchTo(oldslot);  this.potionSlot = this.potSlot = -1; }  });

     this.sendListener = new Listener<>(event -> { if (this.working) { if (event.getPacket() instanceof CPacketPlayer.Rotation) ((CPacketPlayer.Rotation)event.getPacket()).field_149473_f = 90.0F;  if (event.getPacket() instanceof CPacketPlayer.PositionRotation) ((CPacketPlayer.PositionRotation)event.getPacket()).field_149473_f = 90.0F;  }  });

     this.receiveListener = new Listener<>(event -> { if (event.getPacket() instanceof SPacketDestroyEntities) { Arrays.stream(((SPacketDestroyEntities)event.getPacket()).func_149098_c()).forEach(this.weaknessTime::remove); Arrays.stream(((SPacketDestroyEntities)event.getPacket()).func_149098_c()).forEach(this.jumpBoostTime::remove); Arrays.stream(((SPacketDestroyEntities)event.getPacket()).func_149098_c()).forEach(this.poisonTime::remove); Arrays.stream(((SPacketDestroyEntities)event.getPacket()).func_149098_c()).forEach(this.slownessTime::remove); }  if (event.getPacket() instanceof SPacketEntityStatus && ((SPacketEntityStatus)event.getPacket()).func_149160_c() == 35) { this.weaknessTime.remove(Integer.valueOf((((SPacketEntityStatus)event.getPacket()).func_149161_a((World)mc.field_71441_e)).field_145783_c)); this.jumpBoostTime.remove(Integer.valueOf((((SPacketEntityStatus)event.getPacket()).func_149161_a((World)mc.field_71441_e)).field_145783_c)); this.poisonTime.remove(Integer.valueOf((((SPacketEntityStatus)event.getPacket()).func_149161_a((World)mc.field_71441_e)).field_145783_c)); this.slownessTime.remove(Integer.valueOf((((SPacketEntityStatus)event.getPacket()).func_149161_a((World)mc.field_71441_e)).field_145783_c)); }  });

     this.entityRemovedEventListener = new Listener<>(event -> { if (event.getEntity() instanceof EntityPotion) { List<PotionEffect> effectList = PotionUtils.func_185189_a(((EntityPotion)event.getEntity()).func_184543_l()); PotionEffect weakness = null; PotionEffect jumpBoost = null; PotionEffect poison = null; PotionEffect slowness = null; for (PotionEffect effect : effectList) { if (effect.func_188419_a() == MobEffects.field_76437_t) weakness = effect;  if (effect.func_188419_a() == MobEffects.field_76430_j) jumpBoost = effect;  if (effect.func_188419_a() == MobEffects.field_76436_u) poison = effect;  if (effect.func_188419_a() == MobEffects.field_76421_d) slowness = effect;  }  AxisAlignedBB box = (event.getEntity()).field_70121_D.func_72314_b(4.0D, 2.0D, 4.0D); PotionEffect finalWeakness = weakness; PotionEffect finalJumpBoost = jumpBoost; PotionEffect finalPoison = poison; PotionEffect finalSlowness = slowness; mc.field_71441_e.field_73010_i.stream().filter(player -> box.func_72326_a(player.field_70121_D)).filter(EntityUtil::isAlive).filter(player -> player != mc.field_71439_g).forEach(player -> { int id = player.func_145782_y(); long now = System.currentTimeMillis(); if (finalWeakness != null) this.weaknessTime.put(Integer.valueOf(id), Long.valueOf(now + finalWeakness.func_76459_b() * 1000L)); if (finalJumpBoost != null) this.jumpBoostTime.put(Integer.valueOf(id), Long.valueOf(now + finalJumpBoost.func_76459_b() * 1000L)); if (finalPoison != null) this.poisonTime.put(Integer.valueOf(id), Long.valueOf(now + finalPoison.func_76459_b() * 1000L)); if (finalSlowness != null) this.slownessTime.put(Integer.valueOf(id), Long.valueOf(now + finalSlowness.func_76459_b() * 1000L)); }); }  }); }
   public void fast() { for (EntityPlayer player : mc.field_71441_e.field_73010_i) {
       int id = player.func_145782_y(); long time = System.currentTimeMillis(); if (this.weaknessTime.containsKey(Integer.valueOf(id)) && ((Long)this.weaknessTime.get(Integer.valueOf(id))).longValue() <= time)
         this.weaknessTime.remove(Integer.valueOf(id));  if (this.jumpBoostTime.containsKey(Integer.valueOf(id)) && ((Long)this.jumpBoostTime.get(Integer.valueOf(id))).longValue() <= time)
         this.jumpBoostTime.remove(Integer.valueOf(id));  if (this.poisonTime.containsKey(Integer.valueOf(id)) && ((Long)this.poisonTime.get(Integer.valueOf(id))).longValue() <= time)
         this.poisonTime.remove(Integer.valueOf(id));  if (this.slownessTime.containsKey(Integer.valueOf(id)) && ((Long)this.slownessTime.get(Integer.valueOf(id))).longValue() <= time)
         this.slownessTime.remove(Integer.valueOf(id));
     }  }
   private int getPotion() { if (((Boolean)this.hp.getValue()).booleanValue() && healthCheck() && this.hpTimer.passedMs(((Integer)this.hpDelay.getValue()).intValue())) {
       this.hpTimer.reset();
       int slot = InventoryUtil.getPotion("healing");
       if (slot != -1)
         return slot;
     }
     if (((Boolean)this.speed.getValue()).booleanValue() && (!mc.field_71439_g.func_70644_a(MobEffects.field_76424_c) || ((PotionEffect)Objects.requireNonNull(mc.field_71439_g.func_70660_b(MobEffects.field_76424_c))).func_76459_b() <= ((Integer)this.time.getValue()).intValue() * 20) && this.speedTimer.passedMs(((Integer)this.speedDelay.getValue()).intValue())) {
       this.speedTimer.reset();
       return InventoryUtil.getPotion("swiftness");
     }
     return -1; }
   private int getBadPot() { if (this.badPotTimer.passedTick(((Integer)this.delay.getValue()).intValue())) {
       this.badPotTimer.reset();
       for (EntityPlayer player : mc.field_71441_e.field_73010_i) {
         if (mc.field_71439_g.field_71174_a.func_175104_a(player.func_70005_c_()) == null || EntityUtil.basicChecksEntity(player) || mc.field_71439_g.func_70032_d((Entity)player) > ((Double)this.range.getValue()).doubleValue())
           continue;
         if (((Boolean)this.weak.getValue()).booleanValue() && !this.weaknessTime.containsKey(Integer.valueOf(player.func_145782_y()))) {
           int slot = InventoryUtil.getPotion("weakness");
           if (slot != -1)
             return slot;
         }
         if (((Boolean)this.jump.getValue()).booleanValue() && !this.jumpBoostTime.containsKey(Integer.valueOf(player.func_145782_y()))) {
           int slot = InventoryUtil.getPotion("leaping");
           if (slot != -1)
             return slot;
         }
         if (((Boolean)this.poison.getValue()).booleanValue() && !this.poisonTime.containsKey(Integer.valueOf(player.func_145782_y()))) {
           int slot = InventoryUtil.getPotion("poison");
           if (slot != -1)
             return slot;
         }
         if (((Boolean)this.slow.getValue()).booleanValue() && !this.slownessTime.containsKey(Integer.valueOf(player.func_145782_y())))
           return InventoryUtil.getPotion("slowness");
       }
     }
     return -1; } private boolean healthCheck() { if (((Boolean)this.equal.getValue()).booleanValue()) return (mc.field_71439_g.func_110143_aJ() <= ((Integer)this.health.getValue()).intValue());
     return (mc.field_71439_g.func_110143_aJ() < ((Integer)this.health.getValue()).intValue()); }

   private void switchTo(int slot) {
     if (((Boolean)this.silentSwitch.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); }
     else { mc.field_71439_g.field_71071_by.field_70461_c = slot; }
      if (((Boolean)this.update.getValue()).booleanValue()) mc.field_71442_b.func_78765_e();
   }
 }
