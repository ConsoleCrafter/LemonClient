package com.lemonclient.client.module.modules.dev;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.misc.Timing;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.ArrayList;
 import java.util.Comparator;
 import java.util.HashMap;
 import java.util.List;
 import java.util.Map;
 import net.minecraft.block.BlockEnderChest;
 import net.minecraft.block.BlockObsidian;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3d;

 @Declaration(name = "BetterTrap", category = Category.Dev)
 public class AutoTrap extends Module {
   DoubleSetting range = registerDouble("Range", 5.0D, 0.0D, 10.0D);
   IntegerSetting delay = registerInteger("Delay", 50, 0, 500);
   IntegerSetting retryDelay = registerInteger("RetryDelay", 50, 0, 500);
   IntegerSetting blocksPerPlace = registerInteger("BlocksPerTick", 8, 1, 30);
   BooleanSetting chest = registerBoolean("EnderChest", true);
   BooleanSetting helpBlocks = registerBoolean("HelpBlocks", false);
   BooleanSetting only = registerBoolean("OnlyUntrapped", true);
   BooleanSetting strict = registerBoolean("Strict", true);
   BooleanSetting rotate = registerBoolean("Rotate", true);
   BooleanSetting raytrace = registerBoolean("Raytrace", false);
   BooleanSetting antiScaffold = registerBoolean("AntiScaffold", false);
   BooleanSetting antiStep = registerBoolean("AntiStep", false);
   BooleanSetting noGhost = registerBoolean("Packet", false);
   BooleanSetting swing = registerBoolean("Swing", false);
   BooleanSetting check = registerBoolean("SwitchCheck", false);
   BooleanSetting packet = registerBoolean("PacketSwitch", false);
   private final Timing timer = new Timing();
   private final Map<BlockPos, Integer> retries = new HashMap<>();
   private final Timing retryTimer = new Timing();
   public EntityPlayer target;
   private boolean didPlace = false;
   private int lastHotbarSlot;
   private int placements = 0;

   List<BlockPos> posList;

   public void onEnable() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) {
       return;
     }
     this.lastHotbarSlot = mc.field_71439_g.field_71071_by.field_70461_c;
     this.retries.clear();
   }

   public void onTick() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L)
       return;
     doTrap();
   }

   private void doTrap() {
     if (check())
       return;
     doStaticTrap();
     if (this.didPlace)
       this.timer.reset();
   }

   private void doStaticTrap() {
     int obbySlot = BurrowUtil.findHotbarBlock(BlockObsidian.class);
     int eChestSlot = BurrowUtil.findHotbarBlock(BlockEnderChest.class);
     int slot = ((Boolean)this.chest.getValue()).booleanValue() ? eChestSlot : ((obbySlot == -1) ? eChestSlot : obbySlot);
     if (slot == -1)
       return;  int originalSlot = mc.field_71439_g.field_71071_by.field_70461_c;

     Vec3d[] sides = { new Vec3d(0.3D, 0.5D, 0.3D), new Vec3d(-0.3D, 0.5D, 0.3D), new Vec3d(0.3D, 0.5D, -0.3D), new Vec3d(-0.3D, 0.5D, -0.3D) };

     List<Vec3d> placeTargets = new ArrayList<>();
     for (Vec3d vec3d : sides) {
       placeTargets.addAll(EntityUtil.targets(this.target.func_174791_d().func_178787_e(vec3d), ((Boolean)this.antiScaffold.getValue()).booleanValue(), ((Boolean)this.antiStep.getValue()).booleanValue(), false, false, false, ((Boolean)this.raytrace.getValue()).booleanValue()));
     }
     this.posList = placeList(placeTargets, this.target);

     if (!this.posList.isEmpty()) {
       switchTo(slot);
       for (BlockPos pos : this.posList) placeBlock(pos);
       switchTo(originalSlot);
     }
   }

   private List<BlockPos> placeList(List<Vec3d> list, EntityPlayer target) {
     list.sort((vec3d, vec3d2) -> Double.compare(mc.field_71439_g.func_70092_e(vec3d2.field_72450_a, vec3d2.field_72448_b, vec3d2.field_72449_c), mc.field_71439_g.func_70092_e(vec3d.field_72450_a, vec3d.field_72448_b, vec3d.field_72449_c)));

     List<BlockPos> posList = new ArrayList<>();
     for (Vec3d vec3d3 : list) {
       BlockPos position = new BlockPos(vec3d3);
       if (intersectsWithEntity(position) || !BlockUtil.isAir(position))
         continue;  int placeability = BlockUtil.isPositionPlaceable(position, ((Boolean)this.raytrace.getValue()).booleanValue());
       if (placeability == 1 && (this.retries.get(position) == null || ((Integer)this.retries.get(position)).intValue() < 4)) {
         posList.add(position);
         this.retries.put(position, Integer.valueOf((this.retries.get(position) == null) ? 1 : (((Integer)this.retries.get(position)).intValue() + 1)));
         this.retryTimer.reset();
         continue;
       }
       if (placeability != 3 && (
         (Boolean)this.helpBlocks.getValue()).booleanValue() && position.func_177956_o() == Math.round(target.field_70163_u) + 1L) posList.add(position.func_177977_b());

       posList.add(position);
     }
     posList.sort(Comparator.comparingDouble(pos -> pos.field_177960_b));
     return posList;
   }

   private void switchTo(int slot) {
     if (slot > -1 && slot < 9 && (
       !((Boolean)this.check.getValue()).booleanValue() || mc.field_71439_g.field_71071_by.field_70461_c != slot)) {
       if (((Boolean)this.packet.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); }
       else
       { mc.field_71439_g.field_71071_by.field_70461_c = slot;
         mc.field_71442_b.func_78765_e(); }

     }
   }

   private boolean check() {
     this.didPlace = false;
     this.placements = 0;
     int obbySlot = BurrowUtil.findHotbarBlock(BlockObsidian.class);
     int eChestSlot = BurrowUtil.findHotbarBlock(BlockEnderChest.class);
     int slot = ((Boolean)this.chest.getValue()).booleanValue() ? eChestSlot : ((obbySlot == -1) ? eChestSlot : obbySlot);
     if (this.retryTimer.passedMs(((Integer)this.retryDelay.getValue()).intValue())) {
       this.retries.clear();
       this.retryTimer.reset();
     }
     if (slot == -1) {
       return true;
     }
     if (mc.field_71439_g.field_71071_by.field_70461_c != this.lastHotbarSlot && mc.field_71439_g.field_71071_by.field_70461_c != obbySlot) {
       this.lastHotbarSlot = mc.field_71439_g.field_71071_by.field_70461_c;
     }
     this.target = getTarget(((Double)this.range.getValue()).doubleValue(), ((Boolean)this.only.getValue()).booleanValue());
     return (this.target == null || !this.timer.passedMs(((Integer)this.delay.getValue()).intValue()));
   }

   private EntityPlayer getTarget(double range, boolean trapped) {
     EntityPlayer target = null;
     double distance = Math.pow(range, 2.0D) + 1.0D;
     for (EntityPlayer player : mc.field_71441_e.field_73010_i) {
       if (!EntityUtil.isPlayerValid(player, (float)range) || (trapped && EntityUtil.isTrapped(player, ((Boolean)this.antiScaffold.getValue()).booleanValue(), ((Boolean)this.antiStep.getValue()).booleanValue(), false, false, false)) || LemonClient.speedUtil.getPlayerSpeed(player) > 15.0D)
         continue;
       if (target == null) {
         target = player;
         distance = mc.field_71439_g.func_70068_e((Entity)player);
         continue;
       }
       if (mc.field_71439_g.func_70068_e((Entity)player) >= distance)
         continue;  target = player;
       distance = mc.field_71439_g.func_70068_e((Entity)player);
     }
     return target;
   }

   private boolean intersectsWithEntity(BlockPos pos) {
     for (Entity entity : mc.field_71441_e.field_72996_f) {
       if (!entity.field_70128_L && !(entity instanceof net.minecraft.entity.item.EntityItem) && !(entity instanceof net.minecraft.entity.item.EntityXPOrb) && !(entity instanceof net.minecraft.entity.item.EntityExpBottle) && !(entity instanceof net.minecraft.entity.projectile.EntityArrow) && (
         new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ()))
         return true;
     }
     return false;
   }

   private void placeBlock(BlockPos pos) {
     if (this.placements < ((Integer)this.blocksPerPlace.getValue()).intValue()) {
       BlockUtil.placeBlock(pos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.noGhost.getValue()).booleanValue(), ((Boolean)this.strict.getValue()).booleanValue(), ((Boolean)this.raytrace.getValue()).booleanValue(), ((Boolean)this.swing.getValue()).booleanValue());
       this.didPlace = true;
       this.placements++;
     }
   }
 }
