package com.lemonclient.client.module.modules.combat;

 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.ArrayList;
 import java.util.Arrays;
 import net.minecraft.block.Block;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.item.ItemBlock;
 import net.minecraft.item.ItemStack;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketEntityAction;
 import net.minecraft.network.play.client.CPacketPlayerDigging;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.util.math.Vec3i;

 @Declaration(name = "AutoAnvil", category = Category.Combat)
 public class AutoAnvil
   extends Module {
   ModeSetting anvilMode = registerMode("Mode", Arrays.asList(new String[] { "Pick", "Feet", "None" }), "Pick");
   ModeSetting target = registerMode("Target", Arrays.asList(new String[] { "Nearest", "Looking" }), "Nearest");
   ModeSetting anvilPlace = registerMode("Anvil Place", Arrays.asList(new String[] { "Single", "Double", "Full" }), "Single");
   BooleanSetting trap = registerBoolean("Trap", true);
   BooleanSetting antiCrystal = registerBoolean("Anti Crystal", false);
   BooleanSetting fastAnvil = registerBoolean("Fast Anvil", true);
   BooleanSetting rotate = registerBoolean("Rotate", true);
   DoubleSetting enemyRange = registerDouble("Range", 5.9D, 0.0D, 6.0D);
   DoubleSetting decrease = registerDouble("Decrease", 2.0D, 0.0D, 6.0D);
   IntegerSetting tickDelay = registerInteger("Tick Delay", 5, 0, 10);
   IntegerSetting blocksPerTick = registerInteger("Blocks Per Tick", 4, 0, 8);
   IntegerSetting hDistance = registerInteger("H Distance", 7, 1, 10);
   IntegerSetting minH = registerInteger("Min H", 3, 1, 10);
   IntegerSetting maxH = registerInteger("Max H", 3, 1, 10);
   IntegerSetting failStop = registerInteger("Fail Stop", 2, 1, 10);
   int oldslot = -1;
   private boolean isSneaking = false;
   private boolean firstRun = false;
   private boolean noMaterials = false;
   private boolean enoughSpace = true;
   private boolean blockUp = false;
   private int noKick;
   private int anvilBlock;
   private ArrayList<Integer> anvilsPositions = new ArrayList<>();
   private int[] slot_mat = new int[] { -1, -1, -1 };
   private double[] enemyCoords;
   int[][] model = new int[][] { { 1, 1, 1 }, { -1, 1, -1 }, { -1, 1, 1 }, { 1, 1, -1 } };

   private int blocksPlaced = 0;
   private int delayTimeTicks = 0;
   private int offsetSteps = 0;
   private boolean pick_d = false;
   private BlockPos base;
   private EntityPlayer aimTarget;

   public void onEnable() {
     this.pick_d = ((String)this.anvilMode.getValue()).equalsIgnoreCase("Pick");
     this.blocksPlaced = 0;
     this.blockUp = false;
     this.firstRun = true;
     this.slot_mat = new int[] { -1, -1, -1 };
     to_place = new ArrayList<>();

     if (mc.field_71439_g == null) {
       disable();
     }
   }

   public void onDisable() {
     if (mc.field_71439_g == null) {
       return;
     }

     if (this.oldslot != -1) {
       mc.field_71439_g.field_71071_by.field_70461_c = this.oldslot;
       this.oldslot = -1;
     }
     if (this.noMaterials) { setDisabledMessage("No Materials Detected... AutoAnvil turned OFF!"); }
     else if (!this.enoughSpace) { setDisabledMessage("Not enough space... AutoAnvil turned OFF!"); }
     else if (this.blockUp) { setDisabledMessage("Enemy head blocked.. AutoAnvil turned OFF!"); }

     if (this.isSneaking) {
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.STOP_SNEAKING));
       this.isSneaking = false;
     }
     this.noMaterials = false;
     this.firstRun = true;
   }

   public void onUpdate() {
     if (mc.field_71439_g == null) {
       disable();

       return;
     }
     if (this.firstRun) {
       if (((String)this.target.getValue()).equals("Nearest")) { this.aimTarget = PlayerUtil.getNearestPlayer(((Double)this.enemyRange.getValue()).doubleValue()); }
       else if (((String)this.target.getValue()).equals("Looking")) { this.aimTarget = PlayerUtil.findLookingPlayer(((Double)this.enemyRange.getValue()).doubleValue()); }
        this.firstRun = false;
     }

     if (this.aimTarget == null) {
       return;
     }

     if (getMaterialsSlot())
     { this.enemyCoords = new double[] { this.aimTarget.field_70165_t, this.aimTarget.field_70163_u, this.aimTarget.field_70161_v };
       this.enoughSpace = createStructure(); }
     else { this.noMaterials = true; }

     if (this.noMaterials || !this.enoughSpace || this.blockUp) {
       disable();

       return;
     }
     if (this.delayTimeTicks < ((Integer)this.tickDelay.getValue()).intValue()) {
       this.delayTimeTicks++;
       return;
     }
     this.delayTimeTicks = 0;
     if (!(BlockUtil.getBlock(this.enemyCoords[0], this.enemyCoords[1] + 2.0D, this.enemyCoords[2]) instanceof net.minecraft.block.BlockAir) && !(BlockUtil.getBlock(this.enemyCoords[0], this.enemyCoords[1] + 2.0D, this.enemyCoords[2]) instanceof net.minecraft.block.BlockAnvil)) {
       this.blockUp = true;
     }

     this.blocksPlaced = 0;

     this.anvilsPositions = new ArrayList<>();
     for (Entity everyEntity : mc.field_71441_e.field_72996_f) {
       if (everyEntity instanceof net.minecraft.entity.item.EntityFallingBlock) {
         this.anvilsPositions.add(Integer.valueOf((int)everyEntity.field_70163_u));
         this.anvilsPositions.add(Integer.valueOf((int)everyEntity.field_70163_u + 1));
       }
     }

     this.noKick = 0;
     while (this.blocksPlaced <= ((Integer)this.blocksPerTick.getValue()).intValue()) {

       int maxSteps = to_place.size();

       if (this.offsetSteps >= maxSteps) {
         this.offsetSteps = 0;

         break;
       }
       BlockPos offsetPos = new BlockPos(to_place.get(this.offsetSteps));
       BlockPos targetPos = (new BlockPos(this.enemyCoords[0], this.enemyCoords[1], this.enemyCoords[2])).func_177982_a(offsetPos.func_177958_n(), offsetPos.func_177956_o(), offsetPos.func_177952_p());

       boolean tryPlacing = true;

       if (this.offsetSteps > 0 && this.offsetSteps < to_place.size() - 1) {
         for (Entity entity : mc.field_71441_e.func_72839_b(null, new AxisAlignedBB(targetPos))) {
           if (entity instanceof EntityPlayer) {
             tryPlacing = false;
             break;
           }
         }
       }
       if (tryPlacing && placeBlock(targetPos, this.offsetSteps)) {
         this.blocksPlaced++;
       }

       this.offsetSteps++;
       if (this.isSneaking) {
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.STOP_SNEAKING));
         this.isSneaking = false;
       }
       if (this.noKick == ((Integer)this.failStop.getValue()).intValue()) {
         break;
       }
     }
   }

   private boolean placeBlock(BlockPos pos, int step) {
     Block block = mc.field_71441_e.func_180495_p(pos).func_177230_c();
     EnumFacing side = BlockUtil.getPlaceableSide(pos);
     if (step == to_place.size() - 1 && block instanceof net.minecraft.block.BlockAnvil && side != null) {
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.STOP_DESTROY_BLOCK, pos, side));
       this.noKick++;
     }
     if (!(block instanceof net.minecraft.block.BlockAir) && !(block instanceof net.minecraft.block.BlockLiquid)) {
       return false;
     }
     if (side == null) {
       return false;
     }

     BlockPos neighbour = pos.func_177972_a(side);
     EnumFacing opposite = side.func_176734_d();

     if (!BlockUtil.canBeClicked(neighbour)) {
       return false;
     }

     Vec3d hitVec = (new Vec3d((Vec3i)neighbour)).func_72441_c(0.5D, 0.5D, 0.5D).func_178787_e((new Vec3d(opposite.func_176730_m())).func_186678_a(0.5D));
     Block neighbourBlock = mc.field_71441_e.func_180495_p(neighbour).func_177230_c();

     EnumHand handSwing = EnumHand.MAIN_HAND;

     int utilSlot = (step == 0 && ((String)this.anvilMode.getValue()).equalsIgnoreCase("feet")) ? 2 : ((step >= to_place.size() - this.anvilBlock) ? 1 : 0);
     if (utilSlot == 0 && BlockUtil.canBeClicked(this.base))
       return false;
     if (step == 1 && this.anvilsPositions.contains(Integer.valueOf(pos.field_177960_b))) {
       return false;
     }
     if (mc.field_71439_g.field_71071_by.func_70301_a(this.slot_mat[utilSlot]) != ItemStack.field_190927_a)
     { if (mc.field_71439_g.field_71071_by.field_70461_c != this.slot_mat[utilSlot]) {
         if (this.oldslot == -1) this.oldslot = mc.field_71439_g.field_71071_by.field_70461_c;
         mc.field_71439_g.field_71071_by.field_70461_c = this.slot_mat[utilSlot];
       }  }
     else { return false; }
      if ((!this.isSneaking && BlockUtil.blackList.contains(neighbourBlock)) || BlockUtil.shulkerList.contains(neighbourBlock)) {
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.START_SNEAKING));
       this.isSneaking = true;
     }

     if (((Boolean)this.rotate.getValue()).booleanValue()) {
       BlockUtil.faceVectorPacketInstant(hitVec, Boolean.valueOf(true));
     }

     int bef = mc.field_71467_ac;
     if (step == to_place.size() - 1 && (
       (Boolean)this.fastAnvil.getValue()).booleanValue()) {
       mc.field_71467_ac = 0;
     }

     mc.field_71442_b.func_187099_a(mc.field_71439_g, mc.field_71441_e, neighbour, opposite, hitVec, handSwing);
     mc.field_71439_g.func_184609_a(handSwing);
     if (this.oldslot != -1) {
       mc.field_71439_g.field_71071_by.field_70461_c = this.oldslot;
       this.oldslot = -1;
     }

     if (((Boolean)this.fastAnvil.getValue()).booleanValue() && step == to_place.size() - 1) {
       mc.field_71467_ac = bef;
     }

     if (this.pick_d && step == to_place.size() - 1) {
       mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND);
       mc.field_71442_b.func_180512_c(new BlockPos(this.enemyCoords[0], this.enemyCoords[1], this.enemyCoords[2]), EnumFacing.UP);
     }

     return true;
   }
   private static ArrayList<Vec3d> to_place = new ArrayList<>();

   private boolean getMaterialsSlot() {
     boolean feet = ((String)this.anvilMode.getValue()).equalsIgnoreCase("Feet");

     for (int i = 0; i < 9; i++) {
       ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(i);

       if (stack != ItemStack.field_190927_a)
       {

         if (stack.func_77973_b() instanceof ItemBlock) {

           Block block = ((ItemBlock)stack.func_77973_b()).func_179223_d();

           if (block instanceof net.minecraft.block.BlockObsidian) {
             this.slot_mat[0] = i;
           }
           else if (block instanceof net.minecraft.block.BlockAnvil) {
             this.slot_mat[1] = i;
           }
           else if (feet && (block instanceof net.minecraft.block.BlockPressurePlate || block instanceof net.minecraft.block.BlockButton)) {
             this.slot_mat[2] = i;
           }
         }  }
     }
     int count = 0;
     for (int val : this.slot_mat) {
       if (val != -1) {
         count++;
       }
     }
     return (count - (feet ? 1 : 0) == 2);
   }

   private boolean createStructure() {
     to_place = new ArrayList<>();
     if (((String)this.anvilMode.getValue()).equalsIgnoreCase("feet")) {
       to_place.add(new Vec3d(0.0D, 0.0D, 0.0D));
     }
     if (((Boolean)this.trap.getValue()).booleanValue()) {
       to_place.add(new Vec3d(1.0D, 1.0D, 0.0D));
       to_place.add(new Vec3d(-1.0D, 1.0D, 0.0D));
       to_place.add(new Vec3d(0.0D, 1.0D, 1.0D));
       to_place.add(new Vec3d(0.0D, 1.0D, -1.0D));
       to_place.add(new Vec3d(1.0D, 2.0D, 0.0D));
       to_place.add(new Vec3d(-1.0D, 2.0D, 0.0D));
       to_place.add(new Vec3d(0.0D, 2.0D, 1.0D));
       to_place.add(new Vec3d(0.0D, 2.0D, -1.0D));
     }

     int hDistanceMod = ((Integer)this.hDistance.getValue()).intValue();
     double distEnemy = mc.field_71439_g.func_70032_d((Entity)this.aimTarget);
     while (distEnemy > ((Double)this.decrease.getValue()).doubleValue()) {
       hDistanceMod--;
       distEnemy -= ((Double)this.decrease.getValue()).doubleValue();
     }
     hDistanceMod = (int)(hDistanceMod + mc.field_71439_g.field_70163_u - this.aimTarget.field_70163_u);

     double min_found = Double.MAX_VALUE;
     int cor = -1;
     int i = 0;
     BlockPos[] posList = { new BlockPos(this.enemyCoords[0] + 1.0D, this.enemyCoords[1], this.enemyCoords[2] + 1.0D), new BlockPos(this.enemyCoords[0] - 1.0D, this.enemyCoords[1], this.enemyCoords[2] - 1.0D), new BlockPos(this.enemyCoords[0] - 1.0D, this.enemyCoords[1], this.enemyCoords[2] + 1.0D), new BlockPos(this.enemyCoords[0] + 1.0D, this.enemyCoords[1], this.enemyCoords[2] - 1.0D) };

     for (BlockPos pos : posList) {
       if (BlockUtil.checkEntity(pos) || BlockUtil.checkEntity(pos.func_177984_a())) {
         i++;
       } else {

         double distance_now = mc.field_71439_g.func_174818_b(pos);
         if (distance_now < min_found) {
           min_found = distance_now;
           cor = i;
         }
         i++;
       }
     }  if (cor == -1) return false;
     if (!((Boolean)this.trap.getValue()).booleanValue()) {
       to_place.add(new Vec3d(this.model[cor][0], (this.model[cor][1] - 1), this.model[cor][2]));
       to_place.add(new Vec3d(this.model[cor][0], this.model[cor][1], this.model[cor][2]));
     }
     int incr = 1;

     while (incr != ((Integer)this.maxH.getValue()).intValue()) {
       if (BlockUtil.getBlock(this.enemyCoords[0], this.enemyCoords[1] + incr, this.enemyCoords[2]) instanceof net.minecraft.block.BlockAir && incr < hDistanceMod) {
         if (!((Boolean)this.antiCrystal.getValue()).booleanValue()) {
           to_place.add(new Vec3d(this.model[cor][0], (this.model[cor][1] + incr), this.model[cor][2]));
         } else {
           for (int ij = 0; ij < 4; ij++) {
             to_place.add(new Vec3d(this.model[ij][0], (this.model[ij][1] + incr), this.model[ij][2]));
           }
         }
         incr++; continue;
       }
       if (!(BlockUtil.getBlock(this.enemyCoords[0], this.enemyCoords[1] + incr, this.enemyCoords[2]) instanceof net.minecraft.block.BlockAir)) {
         incr--;
       }

       break;
     }

     boolean possible = (incr >= ((Integer)this.minH.getValue()).intValue() && incr <= ((Integer)this.maxH.getValue()).intValue());
     BlockPos targetPos = new BlockPos(this.enemyCoords[0], this.enemyCoords[1], this.enemyCoords[2]);
     double x = mc.field_71439_g.func_174818_b((new BlockPos((Vec3i)targetPos)).func_177982_a(this.model[cor][0], 0, 0));
     double z = mc.field_71439_g.func_174818_b((new BlockPos((Vec3i)targetPos)).func_177982_a(0, 0, this.model[cor][2]));
     Vec3d base = new Vec3d(this.model[cor][0], (this.model[cor][1] + incr - 1), 0.0D);
     if (x > z) base = new Vec3d(0.0D, (this.model[cor][1] + incr - 1), this.model[cor][2]);
     this.base = targetPos.func_177963_a(base.field_72450_a, base.field_72448_b, base.field_72449_c);
     to_place.add(base);

     double yRef = base.field_72448_b;
     this.anvilBlock = 0;
     switch ((String)this.anvilPlace.getValue()) {
       case "Full":
         to_place.add(new Vec3d(0.0D, 3.0D, 0.0D));
         this.anvilBlock++;
       case "Double":
         to_place.add(new Vec3d(0.0D, 2.0D, 0.0D));
         this.anvilBlock++;
       case "Single":
         to_place.add(new Vec3d(0.0D, yRef, 0.0D));
         this.anvilBlock++;
         break;
     }

     return possible;
   }
 }
