package com.lemonclient.client.module.modules.combat;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.entity.player.EntityPlayer;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.event.events.OnUpdateWalkingPlayerEvent;
 import com.lemonclient.api.event.events.BlockChangeEvent;
 import me.zero.alpine.listener.Listener;
 import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import java.util.ArrayList;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import java.util.List;
 import net.minecraft.util.math.Vec3i;
 import net.minecraft.util.math.Vec2f;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.EnumHand;
 import net.minecraft.network.play.client.CPacketPlayerDigging;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.play.client.CPacketEntityAction;
 import net.minecraft.network.play.client.CPacketAnimation;
 import net.minecraft.network.Packet;
 import net.minecraft.item.ItemStack;
 import net.minecraft.item.ItemBlock;
 import net.minecraft.init.Blocks;
 import net.minecraft.entity.Entity;
 import net.minecraft.block.Block;
 import org.apache.logging.log4j.Logger;
 import org.apache.logging.log4j.LogManager;
 import java.util.Arrays;
 import com.lemonclient.client.manager.managers.PlayerPacketManager;
 import com.lemonclient.api.util.world.HoleUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.player.SpoofRotationUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.player.PlayerPacket;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.api.event.Phase;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.player.RotationUtil;
 import com.mojang.realmsclient.gui.ChatFormatting;
@Declaration(name = "Elevator", category = Category.Combat)
 public class Elevator extends Module { BooleanSetting targetSection; ModeSetting target; DoubleSetting enemyRange; BooleanSetting delaySection; IntegerSetting supportDelay; IntegerSetting pistonDelay; IntegerSetting redstoneDelay; IntegerSetting blocksPerTick; IntegerSetting tickBreakRedstone; BooleanSetting clientInstaBreak; BooleanSetting clientInstaPlace; BooleanSetting pauseAfterSupport; BooleanSetting miscSection; BooleanSetting debugMode; BooleanSetting trapMode;
   BooleanSetting doubleTrap;
   BooleanSetting rotate;
   BooleanSetting forceBurrow;
   BooleanSetting noGlitchPiston;
   BooleanSetting fillHole;
   BooleanSetting addRoof;
   BooleanSetting silentSwitch;
   BooleanSetting checksSection;
   BooleanSetting checkPush;
   BooleanSetting checkAbove;
   BooleanSetting checkSurround;
   BooleanSetting checkBurrow;
   BooleanSetting stopOut;
   IntegerSetting tickOutHole;
   BooleanSetting waitRotate;
   EntityPlayer aimTarget;
   double[][] sur_block;
   double[] enemyCoordsDouble;
   int[][] disp_surblock;
   int[] slot_mat;
   int[] enemyCoordsInt;
   int[] meCoordsInt;
   int lastStage;
   int blockPlaced;
   int delayTimeTicks;
   int tickOut;
   boolean redstoneBlockMode;
   boolean enoughSpace;
   boolean isHole;
   boolean noMaterials;
   boolean redstoneAbovePiston;
   boolean isSneaking;
   boolean redstonePlaced;
   String uuid_enemy;
   structureTemp toPlace;
   @EventHandler
   private final Listener<BlockChangeEvent> blockChangeEventListener;
   Vec3d lastHitVec;
   @EventHandler
   private final Listener<OnUpdateWalkingPlayerEvent> onUpdateWalkingPlayerEventListener;
   final ArrayList<EnumFacing> exd;

   public Elevator() { this.targetSection = registerBoolean("Target Section", true);
     this.target = registerMode("Target", Arrays.asList(new String[] { "Nearest", "Looking" }), "Nearest", () -> (Boolean)this.targetSection.getValue());
     this.enemyRange = registerDouble("Range", 4.9D, 0.0D, 6.0D, () -> (Boolean)this.targetSection.getValue());
     this.delaySection = registerBoolean("Delay Section", true);
     this.supportDelay = registerInteger("Support Delay", 0, 0, 8, () -> (Boolean)this.delaySection.getValue());
     this.pistonDelay = registerInteger("Piston Delay", 0, 0, 8, () -> (Boolean)this.delaySection.getValue());
     this.redstoneDelay = registerInteger("Redstone Delay", 0, 0, 8, () -> (Boolean)this.delaySection.getValue());
     this.blocksPerTick = registerInteger("Blocks per Tick", 4, 1, 8, () -> (Boolean)this.delaySection.getValue());
     this.tickBreakRedstone = registerInteger("Tick Break Redstone", 2, 0, 10, () -> (Boolean)this.delaySection.getValue());
     this.clientInstaBreak = registerBoolean("Client Insta Break", false, () -> (Boolean)this.delaySection.getValue());
     this.clientInstaPlace = registerBoolean("Client Insta Place", false, () -> (Boolean)this.delaySection.getValue());
     this.pauseAfterSupport = registerBoolean("Pause After Support", false, () -> (Boolean)this.delaySection.getValue());
     this.miscSection = registerBoolean("Misc Section", true);
     this.debugMode = registerBoolean("Debug Mode", false, () -> (Boolean)this.miscSection.getValue());
     this.trapMode = registerBoolean("Trap Before", false, () -> (Boolean)this.miscSection.getValue());
     this.doubleTrap = registerBoolean("Double Trap", false, () -> (Boolean)this.miscSection.getValue());
     this.rotate = registerBoolean("Rotate", false, () -> (Boolean)this.miscSection.getValue());
     this.forceBurrow = registerBoolean("Force Burrow", false, () -> (Boolean)this.miscSection.getValue());
     this.noGlitchPiston = registerBoolean("No Glitch Piston", false, () -> (Boolean)this.miscSection.getValue());
     this.fillHole = registerBoolean("Fill hole", false, () -> (Boolean)this.miscSection.getValue());
     this.addRoof = registerBoolean("Add Roof", false, () -> (Boolean)this.miscSection.getValue());
     this.silentSwitch = registerBoolean("Silent Switch", false, () -> (Boolean)this.miscSection.getValue());
     this.checksSection = registerBoolean("Checks Section", true);
     this.checkPush = registerBoolean("Check Push", false, () -> (Boolean)this.checksSection.getValue());
     this.checkAbove = registerBoolean("Check Above", false, () -> (Boolean)this.checksSection.getValue());
     this.checkSurround = registerBoolean("Check Surround", true, () -> (Boolean)this.checksSection.getValue());
     this.checkBurrow = registerBoolean("Check Burrow", false, () -> (Boolean)this.checksSection.getValue());
     this.stopOut = registerBoolean("Stop Out", true, () -> (Boolean)this.checksSection.getValue());
     this.tickOutHole = registerInteger("Tick Out Hole", 0, 0, 10, () -> (Boolean)this.checksSection.getValue());
     this.waitRotate = registerBoolean("Wait Rotate", false);

     this.disp_surblock = new int[][] { { 1, 0, 0 }, { -1, 0, 0 }, { 0, 0, 1 }, { 0, 0, -1 } };

     this.blockChangeEventListener = new Listener<>(event -> { if (mc.field_71439_g == null || mc.field_71441_e == null || this.aimTarget == null) return;  if (event.getBlock() == null || event.getPosition() == null) return;  BlockPos temp; if (event.getPosition().func_177958_n() == (temp = compactBlockPos(2)).func_177958_n() && event.getPosition().func_177956_o() == temp.func_177956_o() && event.getPosition().func_177952_p() == temp.func_177952_p() && !(BlockUtil.getBlock(temp = compactBlockPos(1)) instanceof net.minecraft.block.BlockAir)) if (event.getBlock() instanceof net.minecraft.block.BlockRedstoneTorch) { if (((Integer)this.tickBreakRedstone.getValue()).intValue() == 0) { breakBlock(compactBlockPos(2)); this.lastStage = 2; } else { this.lastStage = 3; }  } else if (event.getBlock() instanceof net.minecraft.block.BlockAir) { if (((Integer)this.redstoneDelay.getValue()).intValue() == 0) { placeBlock(temp, 0.0D, 0.0D, true, false, this.slot_mat[2], -1); if (((Boolean)this.clientInstaPlace.getValue()).booleanValue()) mc.field_71441_e.func_175656_a(compactBlockPos(2), Blocks.field_150429_aA.func_176223_P());  }  }   });

     this.lastHitVec = null;
     this.onUpdateWalkingPlayerEventListener = new Listener<>(event -> { if (event.getPhase() != Phase.PRE || !((Boolean)this.rotate.getValue()).booleanValue() || this.lastHitVec == null) return;  Vec2f rotation = RotationUtil.getRotationTo(this.lastHitVec); PlayerPacket packet = new PlayerPacket(this, rotation); PlayerPacketManager.INSTANCE.addPacket(packet); });

     this.exd = new ArrayList<EnumFacing>() {  }
       ; } static class structureTemp {
     public double distance; public int supportBlock; public List<Vec3d> to_place; public float offsetX; public float offsetY; public float offsetZ; public int position; BlockPos target; public structureTemp(double distance, int supportBlock, List<Vec3d> to_place, int position) { this.distance = distance; this.supportBlock = supportBlock; this.to_place = to_place; this.position = position; } public void replaceValues(double distance, int supportBlock, List<Vec3d> to_place, float offsetX, float offsetZ, float offsetY, int position, BlockPos target) { this.distance = distance; this.supportBlock = supportBlock; this.to_place = to_place; this.offsetX = offsetX; this.offsetZ = offsetZ; this.offsetY = offsetY; this.position = position; this.target = target; } }
   private void breakBlock(BlockPos pos) { EnumFacing side = BlockUtil.getPlaceableSide(pos); if (side != null) { if (((Boolean)this.rotate.getValue()).booleanValue()) { BlockPos neighbour = pos.func_177972_a(side); EnumFacing opposite = side.func_176734_d(); Vec3d hitVec = (new Vec3d((Vec3i)neighbour)).func_72441_c(0.5D, 0.0D, 0.5D).func_178787_e((new Vec3d(opposite.func_176730_m())).func_186678_a(0.5D)); BlockUtil.faceVectorPacketInstant(hitVec, Boolean.valueOf(true)); this.lastHitVec = hitVec; }  mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND); mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.START_DESTROY_BLOCK, pos, side)); mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.STOP_DESTROY_BLOCK, pos, side)); if (((Boolean)this.clientInstaBreak.getValue()).booleanValue()) mc.field_71441_e.func_175698_g(pos);  }  }
   public void onEnable() { if (mc.field_71439_g == null || mc.field_71441_e == null) { disable(); return; }  SpoofRotationUtil.ROTATION_UTIL.onEnable(); resetValues(); if (!getAimTarget()) return;  playerChecks(); }
   public void onDisable() { if (mc.field_71439_g == null || mc.field_71441_e == null)
       return;  if (this.isSneaking) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.STOP_SNEAKING)); this.isSneaking = false; }  String output = ""; String materialsNeeded = ""; if (this.aimTarget == null) { output = "No target found..."; } else if (!this.isHole) { output = "The enemy is not in a hole..."; } else if (!this.enoughSpace) { output = "Not enough space..."; } else if (this.noMaterials) { output = "No materials detected..."; materialsNeeded = getMissingMaterials(); }  setDisabledMessage(output + "Elevator turned OFF!"); if (!materialsNeeded.equals(""))
       setDisabledMessage("Materials missing:" + materialsNeeded);  }
   boolean placeBlock(BlockPos pos, double offsetX, double offsetZ, boolean redstone, boolean piston, int slot, int position) { EnumFacing side; Block block = mc.field_71441_e.func_180495_p(pos).func_177230_c();

     if (redstone && this.redstoneAbovePiston)
     { side = BlockUtil.getPlaceableSideExlude(pos, this.exd); }
     else { side = BlockUtil.getPlaceableSide(pos); }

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

     Vec3d hitVec = (new Vec3d((Vec3i)neighbour)).func_72441_c(0.5D + offsetX, 0.5D, 0.5D + offsetZ).func_178787_e((new Vec3d(opposite.func_176730_m())).func_186678_a(0.5D));

     if (((Boolean)this.rotate.getValue()).booleanValue()) {

       BlockUtil.faceVectorPacketInstant(hitVec, Boolean.valueOf(true));
       boolean stop = (this.lastHitVec != hitVec && this.lastHitVec != null && Math.abs(this.lastHitVec.field_72450_a - hitVec.field_72450_a) > 0.7D && Math.abs(this.lastHitVec.field_72449_c - hitVec.field_72449_c) > 0.7D);
       this.lastHitVec = hitVec;
       if (((Boolean)this.waitRotate.getValue()).booleanValue() && stop) {
         return false;
       }
     }
     Block neighbourBlock = mc.field_71441_e.func_180495_p(neighbour).func_177230_c();
     int oldSlot = mc.field_71439_g.field_71071_by.field_70461_c;

     try {
       if (mc.field_71439_g.field_71071_by.func_70301_a(slot) != ItemStack.field_190927_a &&
         mc.field_71439_g.field_71071_by.field_70461_c != slot) {

         if (slot == -1) {
           this.noMaterials = true;
           return false;
         }

         if (((Boolean)this.silentSwitch.getValue()).booleanValue()) {
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot));
         } else {
           mc.field_71439_g.field_71071_by.field_70461_c = slot;
         }

       }
     } catch (Exception e) {
       MessageBus.printDebug("Fatal Error during the creation of the structure. Please, report this bug in the discord server", Boolean.valueOf(true));
       Logger LOGGER = (Logger)LogManager.getLogger("GameSense");
       LOGGER.info("[Elevator] error during the creation of the structure.");
       if (e.getMessage() != null) {
         LOGGER.info("[Elevator] error message: " + e.getClass().getName() + " " + e.getMessage());
       } else {
         LOGGER.info("[Elevator] cannot find the cause");
       }
       if ((e.getStackTrace()).length != 0) {
         LOGGER.info("[Elevator] StackTrace Start");
         for (StackTraceElement errorMess : e.getStackTrace()) {
           LOGGER.info("[Elevator] " + errorMess.toString());
         }
         LOGGER.info("[Elevator] StackTrace End");
       }
       disable();
     }

     if ((!this.isSneaking && BlockUtil.blackList.contains(neighbourBlock)) || BlockUtil.shulkerList.contains(neighbourBlock)) {
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.START_SNEAKING));
       this.isSneaking = true;

     }
     else if (piston) {
       switch (position) {
         case 0:
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Rotation(0.0F, 0.0F, mc.field_71439_g.field_70122_E));
           break;
         case 1:
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Rotation(180.0F, 0.0F, mc.field_71439_g.field_70122_E));
           break;
         case 2:
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Rotation(-90.0F, 0.0F, mc.field_71439_g.field_70122_E));
           break;
         default:
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Rotation(90.0F, 0.0F, mc.field_71439_g.field_70122_E));
           break;
       }

     }
     mc.field_71442_b.func_187099_a(mc.field_71439_g, mc.field_71441_e, neighbour, opposite, hitVec, EnumHand.MAIN_HAND);
     if (((Boolean)this.silentSwitch.getValue()).booleanValue()) {
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketAnimation(EnumHand.MAIN_HAND));
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(oldSlot));
     } else {

       mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND);
     }

     return true; }
   String getMissingMaterials() { StringBuilder output = new StringBuilder(); if (this.slot_mat[0] == -1)
       output.append(" Obsidian");  if (this.slot_mat[1] == -1)
       output.append(" Piston");  if (this.slot_mat[2] == -1)
       output.append(" Redstone");  if (this.slot_mat[3] == -1 && this.redstoneBlockMode)
       output.append(" Pick");  if (this.slot_mat[4] == -1 && ((Boolean)this.forceBurrow.getValue()).booleanValue())
       output.append(" Skull");  return output.toString(); } BlockPos getTargetPos(int idx) { BlockPos offsetPos = new BlockPos(this.toPlace.to_place.get(idx));
     return new BlockPos(this.enemyCoordsDouble[0] + offsetPos.func_177958_n(), this.enemyCoordsDouble[1] + offsetPos.func_177956_o(), this.enemyCoordsDouble[2] + offsetPos.func_177952_p()); }
   public void onUpdate() { int toWait; if (mc.field_71439_g == null || mc.field_71441_e == null) { disable(); return; }  if (this.aimTarget == null) { if (!getAimTarget()) return;  playerChecks(); }  SpoofRotationUtil.ROTATION_UTIL.shouldSpoofAngles(true); switch (this.lastStage) { case 0: toWait = ((Integer)this.supportDelay.getValue()).intValue(); break;case 1: toWait = ((Integer)this.pistonDelay.getValue()).intValue(); break;case 2: toWait = ((Integer)this.redstoneDelay.getValue()).intValue(); break;case 3: toWait = ((Integer)this.tickBreakRedstone.getValue()).intValue(); break;default: toWait = 0; break; }  if (this.delayTimeTicks < toWait) { this.delayTimeTicks++; return; }  if (this.enemyCoordsDouble == null) { disable(); return; }  BlockPos pos = new BlockPos(0, -100, 0); for (int i = 0; i < mc.field_71441_e.field_73010_i.size(); i++) { if (((EntityPlayer)mc.field_71441_e.field_73010_i.get(i)).func_146103_bH().getId().toString().equals(this.uuid_enemy)) { pos = ((EntityPlayer)mc.field_71441_e.field_73010_i.get(i)).func_180425_c(); break; }  }  if (pos.func_177956_o() == -100) { disable(); return; }  if (checkVariable())
       return;  if (((Boolean)this.stopOut.getValue()).booleanValue() && pos.func_177956_o() != this.enemyCoordsInt[1] && (pos.func_177958_n() != this.enemyCoordsInt[0] || pos.func_177952_p() != this.enemyCoordsInt[2])) { if (this.tickOut++ >= ((Integer)this.tickOutHole.getValue()).intValue()) { MessageBus.printDebug("Enemy pushed out of the hole.", Boolean.valueOf(false)); if (((Boolean)this.trapMode.getValue()).booleanValue()) { MessageBus.printDebug("Finished trapping him", Boolean.valueOf(false)); placeBlock(new BlockPos(this.enemyCoordsDouble[0], this.enemyCoordsDouble[1] + 2.0D, this.enemyCoordsDouble[2]), 0.0D, 0.0D, false, false, this.slot_mat[0], -1); }  if (((Boolean)this.fillHole.getValue()).booleanValue()) { MessageBus.printDebug("Filling the hole", Boolean.valueOf(false)); placeBlock(new BlockPos(this.enemyCoordsDouble[0], this.enemyCoordsDouble[1], this.enemyCoordsDouble[2]), 0.0D, 0.0D, false, false, this.slot_mat[0], -1); }  breakBlock(compactBlockPos(2)); disable(); return; }  } else if (this.tickOut != 0) { this.tickOut = 0; }  this.blockPlaced = 0; if (placeSupport()) { BlockPos temp; if (BlockUtil.getBlock(temp = compactBlockPos(1)) instanceof net.minecraft.block.BlockAir) { placeBlock(temp, this.toPlace.offsetX, this.toPlace.offsetZ, false, true, this.slot_mat[1], this.toPlace.position); if (((Boolean)this.noGlitchPiston.getValue()).booleanValue())
           mc.field_71441_e.func_175698_g(temp);  if (continueBlock())
           this.lastStage = 1;  }  if (BlockUtil.getBlock(temp = compactBlockPos(2)) instanceof net.minecraft.block.BlockAir) { placeBlock(temp, 0.0D, 0.0D, true, false, this.slot_mat[2], -1); this.lastStage = 3; } else { breakBlock(compactBlockPos(2)); this.lastStage = 2; }  }  }
   boolean continueBlock() { return (++this.blockPlaced == ((Integer)this.blocksPerTick.getValue()).intValue()); }
   boolean placeSupport() { if (this.toPlace.supportBlock > 0)
       for (int i = 0; i < this.toPlace.supportBlock; i++) { BlockPos targetPos = getTargetPos(i); if (BlockUtil.getBlock(targetPos) instanceof net.minecraft.block.BlockAir) { boolean placed; if (((Boolean)this.forceBurrow.getValue()).booleanValue() && i == 0) { boolean temp = this.redstoneAbovePiston; this.redstoneAbovePiston = true; placed = placeBlock(targetPos, 0.0D, 0.0D, true, false, this.slot_mat[4], -1); this.redstoneAbovePiston = temp; } else { placed = placeBlock(targetPos, 0.0D, 0.0D, false, false, this.slot_mat[0], -1); }  if (placed && continueBlock()) { this.lastStage = 0; return false; }  }  }   return (this.blockPlaced <= 0 || !((Boolean)this.pauseAfterSupport.getValue()).booleanValue()); } public BlockPos compactBlockPos(int step) { try { BlockPos offsetPos = new BlockPos(this.toPlace.to_place.get(this.toPlace.supportBlock + step - 1));

       return new BlockPos(this.enemyCoordsDouble[0] + offsetPos.func_177958_n(), this.enemyCoordsDouble[1] + offsetPos.func_177956_o(), this.enemyCoordsDouble[2] + offsetPos.func_177952_p()); }
     catch (NullPointerException e)
     { MessageBus.printDebug("Crash!", Boolean.valueOf(false));
       disable();
       return new BlockPos(this.enemyCoordsDouble[0], this.enemyCoordsDouble[1], this.enemyCoordsDouble[2]); }
      }

   boolean checkVariable() {
     if (this.noMaterials || !this.isHole || !this.enoughSpace) {
       disable();
       return true;
     }
     return false;
   }

   void resetValues() {
     this.lastHitVec = null;
     this.sur_block = new double[4][3];
     this.slot_mat = new int[] { -1, -1, -1, -1, -1 };

     this.enemyCoordsDouble = new double[3];
     this.toPlace = new structureTemp(0.0D, 0, null, -1);

     this.redstoneBlockMode = this.noMaterials = this.redstonePlaced = false;

     this.isHole = true;

     this.aimTarget = null;

     this.lastStage = -1;

     this.delayTimeTicks = this.tickOut = 0;
   }

   boolean getMaterialsSlot() {
     for (int i = 0; i < 9; i++) {
       ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(i);

       if (stack != ItemStack.field_190927_a) {

         if (((Boolean)this.forceBurrow.getValue()).booleanValue() && stack.func_77973_b() instanceof net.minecraft.item.ItemSkull) {
           this.slot_mat[4] = i;
         }
         if (stack.func_77973_b() instanceof ItemBlock) {

           Block block = ((ItemBlock)stack.func_77973_b()).func_179223_d();

           if (block instanceof net.minecraft.block.BlockObsidian) {
             this.slot_mat[0] = i;

           }
           else if (block instanceof net.minecraft.block.BlockPistonBase) {
             this.slot_mat[1] = i;

           }
           else if (block instanceof net.minecraft.block.BlockRedstoneTorch) {
             this.slot_mat[2] = i;
             this.redstoneBlockMode = false;
           }
         }
       }
     }

     int count = 0;
     for (int val : this.slot_mat) {
       if (val != -1) {
         count++;
       }
     }
     if (((Boolean)this.debugMode.getValue()).booleanValue()) {
       MessageBus.printDebug(String.format("%d %d %d %d", new Object[] { Integer.valueOf(this.slot_mat[0]), Integer.valueOf(this.slot_mat[1]), Integer.valueOf(this.slot_mat[2]), Integer.valueOf(this.slot_mat[3]) }), Boolean.valueOf(false));
     }

     return (count >= 3 + (((Boolean)this.forceBurrow.getValue()).booleanValue() ? 1 : 0));
   }

   boolean getAimTarget() {
     if (((String)this.target.getValue()).equals("Nearest")) {
       this.aimTarget = PlayerUtil.getNearestPlayer(((Double)this.enemyRange.getValue()).doubleValue());
     } else {

       this.aimTarget = PlayerUtil.findLookingPlayer(((Double)this.enemyRange.getValue()).doubleValue());
     }

     if (this.aimTarget == null)
     { if (!((String)this.target.getValue()).equals("Looking"))
         disable();  }
     else { this.uuid_enemy = this.aimTarget.func_146103_bH().getId().toString(); }
      return (this.aimTarget != null);
   }

   void playerChecks() {
     if (getMaterialsSlot()) {

       if (is_in_hole()) {

         this.enemyCoordsDouble = new double[] { this.aimTarget.field_70165_t, this.aimTarget.field_70163_u, this.aimTarget.field_70161_v };
         this.enemyCoordsInt = new int[] { (int)this.aimTarget.field_70165_t, this.aimTarget.func_180425_c().func_177956_o(), (int)this.aimTarget.field_70161_v };

         this.meCoordsInt = new int[] { (int)mc.field_71439_g.field_70165_t, (int)mc.field_71439_g.field_70163_u, (int)mc.field_71439_g.field_70161_v };

         this.enoughSpace = createStructure();
       } else {

         this.isHole = false;
       }
     } else {
       this.noMaterials = true;
     }
   }
   boolean is_in_hole() {
     this.sur_block = new double[][] { { this.aimTarget.field_70165_t + 1.0D, this.aimTarget.field_70163_u, this.aimTarget.field_70161_v }, { this.aimTarget.field_70165_t - 1.0D, this.aimTarget.field_70163_u, this.aimTarget.field_70161_v }, { this.aimTarget.field_70165_t, this.aimTarget.field_70163_u, this.aimTarget.field_70161_v + 1.0D }, { this.aimTarget.field_70165_t, this.aimTarget.field_70163_u, this.aimTarget.field_70161_v - 1.0D } };

     return ((!((Boolean)this.checkSurround.getValue()).booleanValue() || HoleUtil.isHole(EntityUtil.getPosition((Entity)this.aimTarget), true, true, false).getType() != HoleUtil.HoleType.NONE) && (
       !((Boolean)this.checkBurrow.getValue()).booleanValue() || !(BlockUtil.getBlock(EntityUtil.getPosition((Entity)this.aimTarget)) instanceof net.minecraft.block.BlockAir)));
   }

   boolean createStructure() {
     structureTemp addedStructure = new structureTemp(Double.MAX_VALUE, 0, null, -1);

     try {
       if (((Boolean)this.checkAbove.getValue()).booleanValue() &&
         !(BlockUtil.getBlock(this.enemyCoordsDouble[0], this.enemyCoordsDouble[1] + 1.0D, this.enemyCoordsDouble[2]) instanceof net.minecraft.block.BlockAir)) {
         return false;
       }

       for (int i = 0; i < 4; i++) {
         float offsetX, offsetZ;

         int position;

         double[] pistonCoordsAbs = { this.sur_block[i][0], this.sur_block[i][1] + 1.0D, this.sur_block[i][2] };
         int[] pistonCoordsRel = { this.disp_surblock[i][0], this.disp_surblock[i][1] + 1, this.disp_surblock[i][2] };

         double distanceNowCrystal;

         if ((distanceNowCrystal = mc.field_71439_g.func_70011_f(pistonCoordsAbs[0], pistonCoordsAbs[1], pistonCoordsAbs[2])) >= addedStructure.distance) {
           continue;
         }

         if (!(BlockUtil.getBlock(pistonCoordsAbs[0], pistonCoordsAbs[1], pistonCoordsAbs[2]) instanceof net.minecraft.block.BlockAir) && !(BlockUtil.getBlock(pistonCoordsAbs[0], pistonCoordsAbs[1], pistonCoordsAbs[2]) instanceof net.minecraft.block.BlockPistonBase)) {
           continue;
         }

         if (someoneInCoords(pistonCoordsAbs[0], pistonCoordsAbs[1], pistonCoordsAbs[2])) {
           continue;
         }
         BlockPos startTrap = new BlockPos(pistonCoordsAbs[0] - (this.disp_surblock[i][0] * 2), pistonCoordsAbs[1], pistonCoordsAbs[2] - (this.disp_surblock[i][2] * 2));

         if (((Boolean)this.checkPush.getValue()).booleanValue() && (
           !(BlockUtil.getBlock(startTrap) instanceof net.minecraft.block.BlockAir) ||
           !(BlockUtil.getBlock(startTrap.func_177958_n(), (startTrap.func_177956_o() + 1), startTrap.func_177952_p()) instanceof net.minecraft.block.BlockAir))) {
           continue;
         }

         if (((Boolean)this.rotate.getValue()).booleanValue()) {
           int[] pistonCordInt = { (int)pistonCoordsAbs[0], (int)pistonCoordsAbs[1], (int)pistonCoordsAbs[2] };

           boolean behindBol = false;

           if (Math.abs(this.meCoordsInt[0] - this.enemyCoordsInt[0]) != 1 || Math.abs(this.meCoordsInt[2] - this.enemyCoordsInt[2]) != 1) {

             behindBol = true;
             if (this.meCoordsInt[0] == this.enemyCoordsInt[0] && this.enemyCoordsInt[0] == pistonCordInt[0]) {
               if (((this.meCoordsInt[2] > this.enemyCoordsInt[2]) ? true : false) == ((this.enemyCoordsInt[2] > pistonCordInt[2]) ? true : false)) {
                 behindBol = false;
               }
             } else if (this.meCoordsInt[2] == this.enemyCoordsInt[2] && this.enemyCoordsInt[2] == pistonCordInt[2]) {
               if (((this.meCoordsInt[0] > this.enemyCoordsInt[0]) ? true : false) == ((this.enemyCoordsInt[0] > pistonCordInt[0]) ? true : false)) {
                 behindBol = false;
               }
             }
           }

           if (behindBol) {
             continue;
           }
         }

         double[] redstoneCoordsAbs = new double[3];
         int[] redstoneCoordsRel = new int[3];
         double minFound = 1000.0D;

         boolean foundOne = false;

         for (int[] pos : this.disp_surblock) {

           double[] torchCoords = { pistonCoordsAbs[0] + pos[0], pistonCoordsAbs[1], pistonCoordsAbs[2] + pos[2] };
           double minNow;
           if ((minNow = mc.field_71439_g.func_70011_f(torchCoords[0], torchCoords[1], torchCoords[2])) <= minFound)
           {

             if (!someoneInCoords(torchCoords[0], torchCoords[1], torchCoords[2]) && (
               BlockUtil.getBlock(torchCoords[0], torchCoords[1], torchCoords[2]) instanceof net.minecraft.block.BlockRedstoneTorch ||
               BlockUtil.getBlock(torchCoords[0], torchCoords[1], torchCoords[2]) instanceof net.minecraft.block.BlockAir)) {

               redstoneCoordsAbs = new double[] { torchCoords[0], torchCoords[1], torchCoords[2] };
               redstoneCoordsRel = new int[] { pistonCoordsRel[0] + pos[0], pistonCoordsRel[1], pistonCoordsRel[2] + pos[2] };
               foundOne = true;
               minFound = minNow;
             }  }
         }
         this.redstoneAbovePiston = false;
         if (!foundOne) {

           if (!this.redstoneBlockMode && BlockUtil.getBlock(pistonCoordsAbs[0], pistonCoordsAbs[1] + 1.0D, pistonCoordsAbs[2]) instanceof net.minecraft.block.BlockAir) {
             redstoneCoordsAbs = new double[] { pistonCoordsAbs[0], pistonCoordsAbs[1] + 1.0D, pistonCoordsAbs[2] };
             redstoneCoordsRel = new int[] { pistonCoordsRel[0], pistonCoordsRel[1] + 1, pistonCoordsRel[2] };
             this.redstoneAbovePiston = true;
           }
           if (!this.redstoneAbovePiston) {
             continue;
           }
         }

         List<Vec3d> toPlaceTemp = new ArrayList<>();
         int supportBlock = 0;

         if (((Boolean)this.forceBurrow.getValue()).booleanValue()) {
           toPlaceTemp.add(new Vec3d(0.0D, 0.0D, 0.0D));
           supportBlock++;
         }

         if (!this.redstoneBlockMode)
         {
           if (this.redstoneAbovePiston) {

             for (int hight = -1; hight < 2; hight++) {

               if (!someoneInCoords(pistonCoordsAbs[0] + pistonCoordsRel[0], pistonCoordsAbs[1], pistonCoordsAbs[2] + pistonCoordsRel[0]) &&
                 BlockUtil.getBlock(pistonCoordsAbs[0] + pistonCoordsRel[0], pistonCoordsAbs[1] + hight, (pistonCoordsRel[2] + pistonCoordsRel[2])) instanceof net.minecraft.block.BlockAir)

               {
                 toPlaceTemp.add(new Vec3d((pistonCoordsRel[0] * 2), (pistonCoordsRel[1] + hight), (pistonCoordsRel[2] * 2)));
                 supportBlock++; }
             }
           } else if (BlockUtil.getBlock(redstoneCoordsAbs[0], redstoneCoordsAbs[1] - 1.0D, redstoneCoordsAbs[2]) instanceof net.minecraft.block.BlockAir) {

             toPlaceTemp.add(new Vec3d(redstoneCoordsRel[0], (redstoneCoordsRel[1] - 1), redstoneCoordsRel[2]));
             supportBlock++;
           }
         }

         if (((Boolean)this.trapMode.getValue()).booleanValue() && !((Boolean)this.doubleTrap.getValue()).booleanValue()) {

           for (Vec3d var : new Vec3d[] { new Vec3d(0.0D, 0.0D, 1.0D), new Vec3d(1.0D, 0.0D, 1.0D), new Vec3d(1.0D, 1.0D, 1.0D), new Vec3d(1.0D, 2.0D, -1.0D), new Vec3d(1.0D, 2.0D, 0.0D), new Vec3d(1.0D, 2.0D, 1.0D), new Vec3d(0.0D, 2.0D, 1.0D), new Vec3d(-1.0D, 2.0D, 1.0D), new Vec3d(-1.0D, 2.0D, -1.0D), new Vec3d(-1.0D, 2.0D, 0.0D), new Vec3d(0.0D, 2.0D, -1.0D) }) {

             if ((int)var.field_72450_a != this.disp_surblock[i][0] || (int)var.field_72449_c != this.disp_surblock[i][2]) {

               toPlaceTemp.add(new Vec3d(((int)var.field_72450_a - this.disp_surblock[i][0]), var.field_72448_b, ((int)var.field_72449_c - this.disp_surblock[i][2])));
               supportBlock++;
             }
           }

           if (((Boolean)this.addRoof.getValue()).booleanValue())
           {
             for (Vec3d var : new Vec3d[] { new Vec3d(0.0D, 3.0D, -1.0D), new Vec3d(1.0D, 3.0D, -1.0D) })
             {

               toPlaceTemp.add(new Vec3d(((int)var.field_72450_a - this.disp_surblock[i][0]), var.field_72448_b, ((int)var.field_72449_c - this.disp_surblock[i][2])));
               supportBlock++;
             }

           }
         } else if (((Boolean)this.doubleTrap.getValue()).booleanValue()) {

           for (Vec3d var : new Vec3d[] { new Vec3d(0.0D, 0.0D, 1.0D), new Vec3d(1.0D, 0.0D, 1.0D), new Vec3d(1.0D, 1.0D, 1.0D), new Vec3d(1.0D, 2.0D, -1.0D), new Vec3d(1.0D, 2.0D, 0.0D), new Vec3d(1.0D, 2.0D, 1.0D), new Vec3d(0.0D, 2.0D, 1.0D), new Vec3d(-1.0D, 2.0D, 1.0D), new Vec3d(-1.0D, 2.0D, -1.0D), new Vec3d(-1.0D, 2.0D, 0.0D), new Vec3d(0.0D, 2.0D, -1.0D) }) {

             if ((int)var.field_72450_a != this.disp_surblock[i][0] || (int)var.field_72449_c != this.disp_surblock[i][2]) {
               toPlaceTemp.add(new Vec3d(((int)var.field_72450_a - this.disp_surblock[i][0]), var.field_72448_b, ((int)var.field_72449_c - this.disp_surblock[i][2])));
               supportBlock++;
             }
           }

           toPlaceTemp.add(new Vec3d(this.disp_surblock[i][0], 2.0D, this.disp_surblock[i][2]));
           supportBlock++;

           if (((Boolean)this.addRoof.getValue()).booleanValue()) {

             for (Vec3d var : new Vec3d[] { new Vec3d(0.0D, 3.0D, -1.0D), new Vec3d(0.0D, 3.0D, 0.0D) }) {

               toPlaceTemp.add(new Vec3d(((int)var.field_72450_a - this.disp_surblock[i][0]), var.field_72448_b, ((int)var.field_72449_c - this.disp_surblock[i][2])));
               supportBlock++;
             }
             toPlaceTemp.add(new Vec3d(0.0D, 3.0D, 0.0D));
             supportBlock++;
           }
         }

         toPlaceTemp.add(new Vec3d(pistonCoordsRel[0], pistonCoordsRel[1], pistonCoordsRel[2]));

         toPlaceTemp.add(new Vec3d(redstoneCoordsRel[0], redstoneCoordsRel[1], redstoneCoordsRel[2]));

         if (this.disp_surblock[i][0] == 0)
         { if (this.disp_surblock[i][2] == 1)
           { position = 0; }
           else { position = 1; }
            }
         else if (this.disp_surblock[i][0] == 1)
         { position = 2; }
         else { position = 3; }

         if (this.disp_surblock[i][0] != 0) {
           offsetX = this.disp_surblock[i][0] / 2.0F;

           if (mc.field_71439_g.func_70092_e(pistonCoordsAbs[0], pistonCoordsAbs[1], pistonCoordsAbs[2] + 0.5D) > mc.field_71439_g.func_70092_e(pistonCoordsAbs[0], pistonCoordsAbs[1], pistonCoordsAbs[2] - 0.5D)) {
             offsetZ = -0.5F;
           } else {
             offsetZ = 0.5F;
           }
         } else {
           offsetZ = this.disp_surblock[i][2] / 2.0F;

           if (mc.field_71439_g.func_70092_e(pistonCoordsAbs[0] + 0.5D, pistonCoordsAbs[1], pistonCoordsAbs[2]) > mc.field_71439_g.func_70092_e(pistonCoordsAbs[0] - 0.5D, pistonCoordsAbs[1], pistonCoordsAbs[2])) {
             offsetX = -0.5F;
           } else {
             offsetX = 0.5F;
           }
         }

         float offsetY = (this.meCoordsInt[1] - this.enemyCoordsInt[1] == -1) ? 0.0F : 1.0F;

         addedStructure.replaceValues(distanceNowCrystal, supportBlock, toPlaceTemp, offsetX, offsetZ, offsetY, position, startTrap);

         this.toPlace = addedStructure;

         continue;
       }
     } catch (Exception e) {
       MessageBus.printDebug("Fatal Error during the creation of the structure. Please, report this bug in the discord's server", Boolean.valueOf(true));
       Logger LOGGER = (Logger)LogManager.getLogger("GameSense");
       LOGGER.info("[Elevator] error during the creation of the structure.");
       if (e.getMessage() != null) {
         LOGGER.info("[Elevator] error message: " + e.getClass().getName() + " " + e.getMessage());
       } else {
         LOGGER.info("[Elevator] cannot find the cause");
       }  int i5 = 0;

       if ((e.getStackTrace()).length != 0) {
         LOGGER.info("[Elevator] StackTrace Start");
         for (StackTraceElement errorMess : e.getStackTrace()) {
           LOGGER.info("[Elevator] " + errorMess.toString());
         }
         LOGGER.info("[Elevator] StackTrace End");
       }

       if (this.aimTarget != null)
       { LOGGER.info("[Elevator] closest target is not null"); }
       else { LOGGER.info("[Elevator] closest target is null somehow"); }
        for (double[] cord_b : this.sur_block) {
         if (cord_b != null) {
           LOGGER.info("[Elevator] " + i5 + " is not null");
         } else {
           LOGGER.info("[Elevator] " + i5 + " is null");
         }
         i5++;
       }
     }

     if (((Boolean)this.debugMode.getValue()).booleanValue() && addedStructure.to_place != null) {
       MessageBus.printDebug("Skeleton structure:", Boolean.valueOf(false));
       for (Vec3d parte : addedStructure.to_place) {
         MessageBus.printDebug(String.format("%f %f %f", new Object[] { Double.valueOf(parte.field_72450_a), Double.valueOf(parte.field_72448_b), Double.valueOf(parte.field_72449_c) }), Boolean.valueOf(false));
       }
       MessageBus.printDebug(String.format("X: %f Y: %f Z: %f", new Object[] { Float.valueOf(this.toPlace.offsetX), Float.valueOf(this.toPlace.offsetY), Float.valueOf(this.toPlace.offsetZ) }), Boolean.valueOf(false));
     }

     return (addedStructure.to_place != null);
   }

   public String getHudInfo() {
     String temp;
     if (this.aimTarget != null && !(temp = this.aimTarget.func_146103_bH().getName()).equalsIgnoreCase(""))
       return "[" + ChatFormatting.WHITE + temp + ChatFormatting.GRAY + "]";
     return "";
   }

   public static boolean someoneInCoords(double x, double y, double z) {
     return mc.field_71441_e.func_72839_b(null, new AxisAlignedBB(new BlockPos(x, y, z))).stream().anyMatch(entity -> entity instanceof EntityPlayer);
   } }
