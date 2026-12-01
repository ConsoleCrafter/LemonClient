package com.lemonclient.client.module.modules.combat;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.util.misc.Timing;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.player.InventoryUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.player.PredictUtil;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.world.HoleUtil;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.client.module.modules.exploits.PacketMine;
 import com.lemonclient.client.module.modules.gui.ColorMain;
 import java.util.ArrayList;
 import java.util.Arrays;
 import java.util.List;
 import net.minecraft.block.BlockEnderChest;
 import net.minecraft.block.BlockObsidian;
 import net.minecraft.block.BlockSlab;
 import net.minecraft.block.BlockTrapDoor;
 import net.minecraft.block.BlockWeb;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketEntityAction;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.util.math.Vec3i;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.event.events.RenderEvent;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.network.play.client.CPacketUseEntity;
 import net.minecraft.network.play.client.CPacketAnimation;
 import net.minecraft.init.Blocks;
 import net.minecraft.entity.EntityLivingBase;
 import java.util.stream.Collectors;
 import java.util.Comparator;
 import com.lemonclient.api.util.render.RenderUtil;

 @Declaration(name = "HoleFill", category = Category.Combat, priority = 999)
 public class HoleFill extends Module {
   BooleanSetting test = registerBoolean("Test", false);
   ModeSetting page = registerMode("Page", Arrays.asList(new String[] { "Target", "Place", "HoleFill", "SelfFill" }), "Target");
   ModeSetting target = registerMode("Target", Arrays.asList(new String[] { "Normal", "Predict", "Both" }), "Predict", () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
   IntegerSetting maxTarget = registerInteger("Max Target", 10, 1, 50, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
   IntegerSetting tickPredict = registerInteger("Tick Predict", 8, 0, 30, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
   BooleanSetting doublePredict = registerBoolean("Double Predict", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
   BooleanSetting calculateYPredict = registerBoolean("Calculate Y Predict", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
   IntegerSetting startDecrease = registerInteger("Start Decrease", 39, 0, 200, () -> Boolean.valueOf((((Boolean)this.calculateYPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Target"))));
   IntegerSetting exponentStartDecrease = registerInteger("Exponent Start", 2, 1, 5, () -> Boolean.valueOf((((Boolean)this.calculateYPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Target"))));
   IntegerSetting decreaseY = registerInteger("Decrease Y", 2, 1, 5, () -> Boolean.valueOf((((Boolean)this.calculateYPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Target"))));
   IntegerSetting exponentDecreaseY = registerInteger("Exponent Decrease Y", 1, 1, 3, () -> Boolean.valueOf((((Boolean)this.calculateYPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Target"))));
   BooleanSetting splitXZ = registerBoolean("Split XZ", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
   BooleanSetting manualOutHole = registerBoolean("Manual Out Hole", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
   BooleanSetting aboveHoleManual = registerBoolean("Above Hole Manual", false, () -> Boolean.valueOf((((Boolean)this.manualOutHole.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Target"))));
   BooleanSetting stairPredict = registerBoolean("Stair Predict", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
   IntegerSetting nStair = registerInteger("N Stair", 2, 1, 4, () -> Boolean.valueOf((((Boolean)this.stairPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Target"))));
   DoubleSetting speedActivationStair = registerDouble("Speed Activation Stair", 0.3D, 0.0D, 1.0D, () -> Boolean.valueOf((((Boolean)this.stairPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Target"))));

   IntegerSetting delay = registerInteger("Calc Delay", 0, 0, 1000, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting upPlate = registerBoolean("Up Slab", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting selfFill = registerBoolean("Self Fill", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting mine = registerBoolean("Mine SelfFill", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Place") && ((Boolean)this.selfFill.getValue()).booleanValue())));
   BooleanSetting selfTrap = registerBoolean("Self Trap", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting yCheck = registerBoolean("Y Check", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting only = registerBoolean("SelfFill/Trap Only", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Place") && ((Boolean)this.yCheck.getValue()).booleanValue() && ((Boolean)this.selfFill.getValue()).booleanValue())));
   BooleanSetting smart = registerBoolean("Stuck Check", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Place") && ((Boolean)this.yCheck.getValue()).booleanValue())));
   BooleanSetting holeCheck = registerBoolean("InHole Check", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   IntegerSetting placeDelay = registerInteger("Place Delay", 50, 0, 1000, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   IntegerSetting bpc = registerInteger("Block pre Tick", 6, 1, 20, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   DoubleSetting range = registerDouble("Range", 6.0D, 0.0D, 10.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   DoubleSetting yRange = registerDouble("Y Range", 2.5D, 0.0D, 6.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   DoubleSetting playerRange = registerDouble("Enemy Range", 3.0D, 0.0D, 6.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   DoubleSetting playerYRange = registerDouble("Enemy YRange", 3.0D, 0.0D, 10.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   DoubleSetting safety = registerDouble("Safety Range", 3.0D, 0.0D, 6.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting rotate = registerBoolean("Rotate", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting strict = registerBoolean("Strict", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting raytrace = registerBoolean("RayTrace", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting onGround = registerBoolean("OnGround", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting packet = registerBoolean("Packet Place", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting swing = registerBoolean("Swing", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting packetSwitch = registerBoolean("Packet Switch", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting doubleHole = registerBoolean("Double Hole", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting customHole = registerBoolean("Custom Hole", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting fourHole = registerBoolean("FourBlocks Hole", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));

   BooleanSetting render = registerBoolean("Render", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
   BooleanSetting box = registerBoolean("Box", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Place") && ((Boolean)this.render.getValue()).booleanValue())));
   BooleanSetting outline = registerBoolean("Outline", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Place") && ((Boolean)this.render.getValue()).booleanValue())));
   IntegerSetting width = registerInteger("Width", 1, 1, 5, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Place") && ((Boolean)this.render.getValue()).booleanValue() && ((Boolean)this.outline.getValue()).booleanValue())));
   ColorSetting color = registerColor("Color", new GSColor(255, 0, 0), () -> Boolean.valueOf((((String)this.page.getValue()).equals("Place") && ((Boolean)this.render.getValue()).booleanValue())));
   IntegerSetting alpha = registerInteger("Alpha", 75, 0, 255, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Place") && ((Boolean)this.render.getValue()).booleanValue() && ((Boolean)this.box.getValue()).booleanValue())));
   IntegerSetting outAlpha = registerInteger("Outline Alpha", 125, 0, 255, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Place") && ((Boolean)this.render.getValue()).booleanValue() && ((Boolean)this.outline.getValue()).booleanValue())));
   BooleanSetting animate = registerBoolean("Animate", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Place") && ((Boolean)this.render.getValue()).booleanValue())));
   IntegerSetting time = registerInteger("Life Time", 1000, 0, 2500, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Place") && ((Boolean)this.render.getValue()).booleanValue())));

   BooleanSetting hObby = registerBoolean("H-Obby", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("HoleFill")));
   BooleanSetting hEChest = registerBoolean("H-EChest", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("HoleFill")));
   BooleanSetting hWeb = registerBoolean("H-Web", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("HoleFill")));
   BooleanSetting hSlab = registerBoolean("H-Slab", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("HoleFill")));
   BooleanSetting hSkull = registerBoolean("H-Skull", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("HoleFill")));
   BooleanSetting hTrap = registerBoolean("H-Trapdoor", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("HoleFill")));

   BooleanSetting sObby = registerBoolean("S-Obby", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("SelfFill")));
   BooleanSetting sEChest = registerBoolean("S-EChest", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("SelfFill")));
   BooleanSetting sWeb = registerBoolean("S-Web", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("SelfFill")));
   BooleanSetting sSlab = registerBoolean("S-Slab", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("SelfFill")));
   BooleanSetting sSkull = registerBoolean("S-Skull", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("SelfFill")));
   BooleanSetting sTrap = registerBoolean("S-Trapdoor", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("SelfFill")));
   ModeSetting jumpMode = registerMode("JumpMode", Arrays.asList(new String[] { "Normal", "Future", "Strict" }), "Normal", () -> Boolean.valueOf(((String)this.page.getValue()).equals("SelfFill")));
   ModeSetting rubberBand = registerMode("RubberBand", Arrays.asList(new String[] { "Cn", "Strict", "Future", "FutureStrict", "Troll", "Void", "Auto", "Test", "Custom" }), "Cn", () -> Boolean.valueOf(((String)this.page.getValue()).equals("SelfFill")));
   managerClassRenderBlocks managerRenderBlocks = new managerClassRenderBlocks();
   List<BlockPos> posList = new ArrayList<>();
   Timing timer = new Timing();
   Timing placeTimer = new Timing(); boolean trapdoor; boolean mined;
   boolean self;
   boolean placedSelf;
   int placed;
   BlockPos savePos;
   BlockPos[] sides = new BlockPos[] { new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, 1), new BlockPos(0, 0, -1) };

   public void fast() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || (!mc.field_71439_g.field_70122_E && ((Boolean)this.onGround.getValue()).booleanValue()))
       return;
     this.managerRenderBlocks.update(((Integer)this.time.getValue()).intValue());
     if (this.timer.passedMs(((Integer)this.delay.getValue()).intValue())) {
       this.posList = calc();
       this.timer.reset();
     }
     if (((Boolean)this.mine.getValue()).booleanValue() && !this.self && this.placedSelf) {
       if (this.mined) {
         if (mc.field_71441_e.func_175623_d(PlayerUtil.getPlayerPos())) {
           if (this.savePos != null) { mc.field_71442_b.func_180512_c(this.savePos, EnumFacing.UP); }

           else if (ModuleManager.isModuleEnabled(PacketMine.class))
           { PacketMine.INSTANCE.lastBlock = null; }

           this.mined = false;
           this.placedSelf = false;
         }
       } else if (!mc.field_71441_e.func_175623_d(PlayerUtil.getPlayerPos())) {
         BlockPos instantPos = null;
         if (ModuleManager.isModuleEnabled(PacketMine.class)) {
           instantPos = PacketMine.INSTANCE.packetPos;
         }
         this.savePos = instantPos;
         mc.field_71442_b.func_180512_c(PlayerUtil.getPlayerPos(), EnumFacing.UP);
         this.mined = true;
       }
     }
     if (this.placeTimer.passedMs(((Integer)this.placeDelay.getValue()).intValue())) {
       for (BlockPos pos : this.posList) {
         if (this.placed >= ((Integer)this.bpc.getValue()).intValue())
           break;  placeBlock(pos);
       }
       this.placeTimer.reset();
     }
   }

   private boolean isPos2(BlockPos pos1, BlockPos pos2) {
     if (pos1 == null || pos2 == null)
       return false;
     return (pos1.field_177962_a == pos2.field_177962_a && pos1.field_177960_b == pos2.field_177960_b && pos1.field_177961_c == pos2.field_177961_c);
   }

   private List<BlockPos> calc() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L)
       return new ArrayList<>();
     this.placed = 0;
     List<BlockPos> holePos = new ArrayList<>();
     List<EntityPlayer> targets = PlayerUtil.getNearPlayers(((Double)this.range.getValue()).doubleValue() + ((Double)this.playerRange.getValue()).doubleValue(), this.maxTarget.getMax());
     targets.removeIf(player -> (EntityUtil.basicChecksEntity(player) || mc.field_71439_g.func_70032_d((Entity)player) > ((Double)this.range.getValue()).doubleValue() + ((Double)this.playerRange.getValue()).doubleValue() || (((Boolean)this.holeCheck.getValue()).booleanValue() && inHole(player))));
     if (((Boolean)this.test.getValue()).booleanValue()) targets.add(mc.field_71439_g);
     List<EntityPlayer> listPlayer = new ArrayList<>();
     if (!((String)this.target.getValue()).equals("Predict")) listPlayer.addAll(targets);
     if (!((String)this.target.getValue()).equals("Normal"))
       for (EntityPlayer player : targets) {
         listPlayer.add(PredictUtil.predictPlayer((EntityLivingBase)player, new PredictUtil.PredictSettings(((Integer)this.tickPredict.getValue()).intValue(), ((Boolean)this.calculateYPredict.getValue()).booleanValue(), ((Integer)this.startDecrease.getValue()).intValue(), ((Integer)this.exponentStartDecrease.getValue()).intValue(), ((Integer)this.decreaseY.getValue()).intValue(), ((Integer)this.exponentDecreaseY.getValue()).intValue(), ((Boolean)this.splitXZ.getValue()).booleanValue(), ((Boolean)this.manualOutHole.getValue()).booleanValue(), ((Boolean)this.aboveHoleManual.getValue()).booleanValue(), ((Boolean)this.stairPredict.getValue()).booleanValue(), ((Integer)this.nStair.getValue()).intValue(), ((Double)this.speedActivationStair.getValue()).doubleValue())));
         if (((Boolean)this.doublePredict.getValue()).booleanValue()) listPlayer.add(PredictUtil.predictPlayer((EntityLivingBase)player, new PredictUtil.PredictSettings(((Integer)this.tickPredict.getValue()).intValue() * 2, ((Boolean)this.calculateYPredict.getValue()).booleanValue(), ((Integer)this.startDecrease.getValue()).intValue(), ((Integer)this.exponentStartDecrease.getValue()).intValue(), ((Integer)this.decreaseY.getValue()).intValue(), ((Integer)this.exponentDecreaseY.getValue()).intValue(), ((Boolean)this.splitXZ.getValue()).booleanValue(), ((Boolean)this.manualOutHole.getValue()).booleanValue(), ((Boolean)this.aboveHoleManual.getValue()).booleanValue(), ((Boolean)this.stairPredict.getValue()).booleanValue(), ((Integer)this.nStair.getValue()).intValue(), ((Double)this.speedActivationStair.getValue()).doubleValue())));

       }
     boolean fill = false;
     for (EntityPlayer target : listPlayer) {
       for (BlockPos pos : EntityUtil.getSphere(new BlockPos(target.field_70165_t, target.field_70163_u, target.field_70161_v), Double.valueOf(((Double)this.playerRange.getValue()).doubleValue() + 1.0D), Double.valueOf(((Double)this.playerYRange.getValue()).doubleValue() + 1.0D), false, false, 0)) {
         if (isPos2(PlayerUtil.getPlayerPos(), pos))
           fill = true;
         if (!checkInRange(target, pos))
           continue;  HoleUtil.HoleInfo holeInfo = HoleUtil.isHole(pos, false, true, false);
         HoleUtil.HoleType holeType = holeInfo.getType();
         if (holeType == HoleUtil.HoleType.NONE ||
           mc.field_71439_g.func_174818_b(pos) > ((Double)this.range.getValue()).doubleValue() * ((Double)this.range.getValue()).doubleValue())
           continue;
         if (!BlockUtil.canReplace(pos) || !BlockUtil.canReplace(pos.func_177984_a()) || !BlockUtil.canReplace(pos.func_177981_b(2)))
           continue;
         if (((Boolean)this.yCheck.getValue()).booleanValue() && target.field_70163_u <= pos.field_177960_b && (
           !((Boolean)this.only.getValue()).booleanValue() || isPlayer(pos)))
           continue;
         boolean cant = false;
         if (((Boolean)this.smart.getValue()).booleanValue())
           for (int high = 0; high < target.field_70163_u - pos.field_177960_b; high++) {
             if (high != 0) {
               if (mc.field_71439_g.field_70163_u > pos.field_177960_b &&
                 !BlockUtil.canReplace(new BlockPos(pos.field_177962_a, pos.field_177960_b + high, pos.field_177961_c))) {
                 cant = true;
               }
               if (mc.field_71439_g.field_70163_u < pos.field_177960_b) {
                 BlockPos newPos = new BlockPos(pos.field_177962_a, pos.field_177960_b + high, pos.field_177961_c);
                 if (BlockUtil.canReplace(newPos) && (BlockUtil.canReplace(newPos.func_177977_b()) || BlockUtil.canReplace(newPos.func_177984_a())))
                   cant = true;
               }
             }
           }
         if (cant) {
           continue;
         }
         if (holeType == HoleUtil.HoleType.SINGLE) {
           holePos.add(pos);
         }
         if (((Boolean)this.doubleHole.getValue()).booleanValue() && holeType == HoleUtil.HoleType.DOUBLE) {
           holePos.add(pos);
         }
         if (((Boolean)this.customHole.getValue()).booleanValue() && holeType == HoleUtil.HoleType.CUSTOM) {
           holePos.add(pos);
         }
         if (((Boolean)this.fourHole.getValue()).booleanValue() && holeType == HoleUtil.HoleType.FOUR) {
           holePos.add(pos);
         }
       }
     }

     this.self = fill;
     List<BlockPos> self = EntityUtil.getSphere(PlayerUtil.getPlayerPos(), (Double)this.safety.getValue(), (Double)this.safety.getValue(), false, false, 0);
     holePos.removeIf(pos -> ((self.contains(pos) && !isPlayer(pos)) || !checkPlaceRange(pos)));
     return holePos;
   }

   private boolean checkInRange(EntityPlayer player, BlockPos pos) {
     BlockPos targetPos = new BlockPos(Math.floor(player.field_70165_t), Math.floor(player.field_70163_u), Math.floor(player.field_70161_v));
     double x = targetPos.field_177962_a - pos.field_177962_a + 0.5D;
     double y = (targetPos.field_177960_b - pos.field_177960_b + 1);
     double z = targetPos.field_177961_c - pos.field_177961_c + 0.5D;
     if (!((Boolean)this.yCheck.getValue()).booleanValue()) {
       double y2 = targetPos.field_177960_b - pos.field_177960_b + 0.5D;
       if (y2 * y2 > ((Double)this.playerYRange.getValue()).doubleValue() * ((Double)this.playerYRange.getValue()).doubleValue())
         return false;
     }
     return (x * x <= ((Double)this.playerRange.getValue()).doubleValue() * ((Double)this.playerRange.getValue()).doubleValue() && y * y <= ((Double)this.playerYRange.getValue()).doubleValue() * ((Double)this.playerYRange.getValue()).doubleValue() && z * z <= ((Double)this.playerRange.getValue()).doubleValue() * ((Double)this.playerRange.getValue()).doubleValue());
   }

   private boolean checkPlaceRange(BlockPos pos) {
     BlockPos playerPos = new BlockPos(Math.floor(mc.field_71439_g.field_70165_t), Math.floor(mc.field_71439_g.field_70163_u), Math.floor(mc.field_71439_g.field_70161_v));
     double x = playerPos.field_177962_a - pos.field_177962_a + 0.5D;
     double y = playerPos.field_177960_b - pos.field_177960_b + 0.5D;
     double z = playerPos.field_177961_c - pos.field_177961_c + 0.5D;
     return (x * x <= ((Double)this.range.getValue()).doubleValue() * ((Double)this.range.getValue()).doubleValue() && y * y <= ((Double)this.yRange.getValue()).doubleValue() * ((Double)this.yRange.getValue()).doubleValue() && z * z <= ((Double)this.range.getValue()).doubleValue() * ((Double)this.range.getValue()).doubleValue());
   }
   public boolean inHole(EntityPlayer aimTarget) {
     HoleUtil.HoleInfo holeInfo = HoleUtil.isHole(EntityUtil.getEntityPos((Entity)aimTarget), false, false, false);
     HoleUtil.HoleType holeType = holeInfo.getType();
     return (holeType != HoleUtil.HoleType.NONE);
   }

   private boolean intersectsWithEntity(BlockPos pos) {
     for (Entity entity : mc.field_71441_e.field_72996_f) {
       if (!(entity instanceof net.minecraft.entity.item.EntityItem) && (
         new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ()))
         return true;
     }
     return false;
   }

   private boolean isPlayer(BlockPos pos) {
     for (EntityPlayer entity : mc.field_71441_e.field_73010_i) {
       if (entity == mc.field_71439_g && (
         new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ()))
         return true;
     }
     return false;
   }

   private void placeBlock(BlockPos pos) {
     if (pos == null)
       return;  boolean isPlayer = isPlayer(pos);
     if (isPlayer && ((Boolean)this.selfTrap.getValue()).booleanValue() && BlockUtil.canReplace(pos)) {
       int obby = BurrowUtil.findHotbarBlock(BlockObsidian.class);
       if (obby != -1) {
         switchTo(obby, () -> {
               BlockPos ori = pos.func_177984_a();
               if (BurrowUtil.getFirstFacing(pos.func_177981_b(2)) == null) {
                 BlockPos e = null;
                 boolean isNull = true;
                 for (BlockPos side : this.sides) {
                   BlockPos added = ori.func_177984_a().func_177971_a((Vec3i)side);
                   if (!intersectsWithEntity(added) && BurrowUtil.getFirstFacing(added) != null) {
                     e = added;
                     isNull = false;
                     break;
                   }
                 }
                 if (isNull) {
                   for (BlockPos side : this.sides) {
                     BlockPos added = ori.func_177971_a((Vec3i)side);
                     if (!intersectsWithEntity(added) && !intersectsWithEntity(added.func_177984_a())) {
                       placeTrapBlock(added);
                       e = added.func_177984_a();
                       break;
                     }
                   }
                 }
                 placeTrapBlock(e);
               }
               placeTrapBlock(pos.func_177981_b(2));
             });
       }
     }
     if (ColorMain.INSTANCE.breakList.contains(pos))
       return;  if ((isPlayer && !((Boolean)this.selfFill.getValue()).booleanValue()) || (intersectsWithEntity(pos) && !isPlayer) || !BlockUtil.canReplace(pos))
       return;  int slot = findRightBlock(isPlayer);
     if (slot == -1)
       return;  this.trapdoor = (slot == InventoryUtil.findFirstBlockSlot(BlockTrapDoor.class, 0, 8) || (((Boolean)this.upPlate.getValue()).booleanValue() && slot == BurrowUtil.findHotbarBlock(BlockSlab.class)));
     boolean jump = (slot == BurrowUtil.findHotbarBlock(BlockEnderChest.class) || slot == BurrowUtil.findHotbarBlock(BlockObsidian.class));
     EnumFacing side = this.trapdoor ? BurrowUtil.getTrapdoorFacing(pos) : BlockUtil.getFirstFacing(pos, ((Boolean)this.strict.getValue()).booleanValue(), ((Boolean)this.raytrace.getValue()).booleanValue());
     if (side == null)
       return;  BlockPos neighbour = pos.func_177972_a(side);
     EnumFacing opposite = side.func_176734_d();
     Vec3d hitVec = (new Vec3d((Vec3i)neighbour)).func_72441_c(0.5D, this.trapdoor ? 0.8D : 0.5D, 0.5D).func_178787_e((new Vec3d(opposite.func_176730_m())).func_186678_a(0.5D));

     if ((BlockUtil.blackList.contains(mc.field_71441_e.func_180495_p(neighbour).func_177230_c()) || BlockUtil.shulkerList.contains(mc.field_71441_e.func_180495_p(neighbour).func_177230_c())) && !mc.field_71439_g.func_70093_af()) {
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.START_SNEAKING));
       mc.field_71439_g.func_70095_a(true);
     }

     if (isPlayer) {
       this.placedSelf = true;
       if (this.trapdoor) {
         double x = mc.field_71439_g.field_70165_t;
         double y = (int)mc.field_71439_g.field_70163_u;
         double z = mc.field_71439_g.field_70161_v;
         if (slot == InventoryUtil.findFirstBlockSlot(BlockTrapDoor.class, 0, 8)) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(x, y + 0.20000000298023224D, z, mc.field_71439_g.field_70122_E)); }
         else { jump(); }

         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot));
         BurrowUtil.rightClickBlock(neighbour, opposite, new Vec3d(0.5D, 0.8D, 0.5D), true, ((Boolean)this.swing.getValue()).booleanValue());
         if (slot == InventoryUtil.findFirstBlockSlot(BlockTrapDoor.class, 0, 8)) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(x, y, z, mc.field_71439_g.field_70122_E)); }
         else { rubberBand(); }
          mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(mc.field_71439_g.field_71071_by.field_70461_c)); return;
       }
       if (jump) jump();
     }
     if (((Boolean)this.rotate.getValue()).booleanValue()) BurrowUtil.faceVector(hitVec, true);
     switchTo(slot, () -> BurrowUtil.rightClickBlock(neighbour, hitVec, EnumHand.MAIN_HAND, opposite, ((Boolean)this.packet.getValue()).booleanValue(), ((Boolean)this.swing.getValue()).booleanValue()));
     if (isPlayer) rubberBand();
     this.managerRenderBlocks.addRender(pos);
     this.placed++;
   }

   private void switchTo(int slot, Runnable runnable) {
     int oldslot = mc.field_71439_g.field_71071_by.field_70461_c;
     if (slot < 0 || slot == oldslot) {
       runnable.run();
       return;
     }
     if (slot < 9) {
       boolean packetSwitch = ((Boolean)this.packetSwitch.getValue()).booleanValue();
       if (packetSwitch) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); }
       else { mc.field_71439_g.field_71071_by.field_70461_c = slot; }
        runnable.run();
       if (packetSwitch) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(oldslot)); }
       else { mc.field_71439_g.field_71071_by.field_70461_c = oldslot; }

     }
   }
   public static BlockPos getFlooredPosition(Entity entity) {
     return new BlockPos(Math.floor(entity.field_70165_t), Math.round(entity.field_70163_u), Math.floor(entity.field_70161_v));
   }
   private void placeTrapBlock(BlockPos pos) {
     if (ColorMain.INSTANCE.breakList.contains(pos))
       return;  BurrowUtil.placeBlock(pos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
   }

   private int findRightBlock(boolean selfFill) {
     int slot = -1;
     if (selfFill) {
       if (((Boolean)this.sTrap.getValue()).booleanValue()) slot = InventoryUtil.findFirstBlockSlot(BlockTrapDoor.class, 0, 8);
       if (((Boolean)this.sSkull.getValue()).booleanValue() && slot == -1) slot = InventoryUtil.findSkullSlot();
       if (((Boolean)this.sWeb.getValue()).booleanValue() && slot == -1) slot = InventoryUtil.findFirstBlockSlot(BlockWeb.class, 0, 8);
       if (((Boolean)this.sSlab.getValue()).booleanValue() && slot == -1) slot = BurrowUtil.findHotbarBlock(BlockSlab.class);
       if (((Boolean)this.sEChest.getValue()).booleanValue() && slot == -1) slot = BurrowUtil.findHotbarBlock(BlockEnderChest.class);
       if (((Boolean)this.sObby.getValue()).booleanValue() && slot == -1) slot = BurrowUtil.findHotbarBlock(BlockObsidian.class);
     } else {
       if (((Boolean)this.hObby.getValue()).booleanValue()) slot = BurrowUtil.findHotbarBlock(BlockObsidian.class);
       if (((Boolean)this.hEChest.getValue()).booleanValue() && slot == -1) slot = BurrowUtil.findHotbarBlock(BlockEnderChest.class);
       if (((Boolean)this.hSlab.getValue()).booleanValue() && slot == -1) slot = BurrowUtil.findHotbarBlock(BlockSlab.class);
       if (((Boolean)this.hWeb.getValue()).booleanValue() && slot == -1) slot = InventoryUtil.findFirstBlockSlot(BlockWeb.class, 0, 8);
       if (((Boolean)this.hSkull.getValue()).booleanValue() && slot == -1) slot = InventoryUtil.findSkullSlot();
       if (((Boolean)this.hTrap.getValue()).booleanValue()) slot = InventoryUtil.findFirstBlockSlot(BlockTrapDoor.class, 0, 8);
     }
     return slot;
   }

   public void onWorldRender(RenderEvent event) {
     this.managerRenderBlocks.render();
   }

   class managerClassRenderBlocks {
     ArrayList<HoleFill.renderBlock> blocks = new ArrayList<>();
     void update(int time) {
       this.blocks.removeIf(e -> (System.currentTimeMillis() - e.start > time));
     }

     void render() {
       this.blocks.forEach(HoleFill.renderBlock::render);
     }

     void addRender(BlockPos pos) {
       boolean render = true;
       for (HoleFill.renderBlock block : this.blocks) {
         if (HoleFill.this.sameBlockPos(block.pos, pos)) {
           render = false;
           block.resetTime(); break;
         }
       }
       if (render)
         this.blocks.add(new HoleFill.renderBlock(pos));
     } }

   boolean sameBlockPos(BlockPos first, BlockPos second) {
     if (first == null || second == null)
       return false;
     return (first.func_177958_n() == second.func_177958_n() && first.func_177956_o() == second.func_177956_o() && first.func_177952_p() == second.func_177952_p());
   }

   class renderBlock {
     private final BlockPos pos;
     private long start;

     public renderBlock(BlockPos pos) {
       this.start = System.currentTimeMillis();
       this.pos = pos;
     }

     void resetTime() {
       this.start = System.currentTimeMillis();
     }

     void render() {
       AxisAlignedBB alignedBB = new AxisAlignedBB(this.pos);
       if (((Boolean)HoleFill.this.animate.getValue()).booleanValue()) alignedBB = alignedBB.func_186662_g(delta() * delta() * delta() / 2.0D - 1.0D);
       if (((Boolean)HoleFill.this.box.getValue()).booleanValue()) RenderUtil.drawBox(alignedBB, true, 1.0D, new GSColor(HoleFill.this.color.getColor(), returnGradient()), 63);
       if (((Boolean)HoleFill.this.outline.getValue()).booleanValue()) RenderUtil.drawBoundingBox(alignedBB, ((Integer)HoleFill.this.width.getValue()).intValue(), new GSColor(HoleFill.this.color.getColor(), returnOutGradient()));

     }

     public double delta() {
       long end = this.start + ((Integer)HoleFill.this.time.getValue()).intValue();
       double result = (end - System.currentTimeMillis()) / (end - this.start);
       if (result < 0.0D) result = 0.0D;
       if (result > 1.0D) result = 1.0D;
       return 1.0D - result;
     }

     public int returnGradient() {
       return (int)(((Integer)HoleFill.this.alpha.getValue()).intValue() * delta());
     }

     public int returnOutGradient() {
       return (int)(((Integer)HoleFill.this.outAlpha.getValue()).intValue() * delta());
     }
   }

   public static void back() {
     for (Entity crystal : mc.field_71441_e.field_72996_f.stream().filter(e -> (e instanceof net.minecraft.entity.item.EntityEnderCrystal && !e.field_70128_L)).sorted(Comparator.comparing(e -> Float.valueOf(mc.field_71439_g.func_70032_d(e)))).collect(Collectors.toList())) {
       if (crystal instanceof net.minecraft.entity.item.EntityEnderCrystal) {
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketUseEntity(crystal));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketAnimation(EnumHand.OFF_HAND));
       }
     }
   }

   private boolean canGoTo(BlockPos pos) {
     return (isAir(pos) && isAir(pos.func_177984_a()));
   }

   public static boolean isAir(Vec3d vec3d) {
     return isAir(new BlockPos(vec3d));
   }
   public static boolean isAir(BlockPos pos) {
     return BlockUtil.canReplace(pos);
   }

   public static Vec3d getEyesPos() {
     return new Vec3d(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + mc.field_71439_g.func_70047_e(), mc.field_71439_g.field_70161_v);
   }

   private void jump() {
     switch ((String)this.jumpMode.getValue()) {
       case "Normal":
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.419999986886978D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.7531999805212015D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.001335979112147D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.166109260938214D, mc.field_71439_g.field_70161_v, false));
         break;

       case "Future":
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.419997486886978D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.7500025D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.999995D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.170005001788139D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.2426050013947485D, mc.field_71439_g.field_70161_v, false));
         break;

       case "Strict":
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.419998586886978D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.7500014D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.9999972D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.170002801788139D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.170009801788139D, mc.field_71439_g.field_70161_v, false));
         break;
     }  } private void rubberBand() {
     double distance;
     BlockPos bestPos;
     int i;
     int j;
     switch ((String)this.rubberBand.getValue()) {
       case "Cn":
         distance = 0.0D;
         bestPos = null;
         for (BlockPos pos : BlockUtil.getBox(6.0F)) {
           if (!canGoTo(pos) ||
             mc.field_71439_g.func_70011_f(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D) <= 3.0D) {
             continue;
           }
           if (bestPos != null && mc.field_71439_g.func_70011_f(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D) >= distance) {
             continue;
           }
           bestPos = pos;
           distance = mc.field_71439_g.func_70011_f(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D);
         }

         if (bestPos != null) {
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(bestPos.func_177958_n() + 0.5D, bestPos.func_177956_o(), bestPos.func_177952_p() + 0.5D, false)); break;
         }
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, -7.0D, mc.field_71439_g.field_70161_v, false));
         break;

       case "Future":
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.242609801394749D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 2.340028003576279D, mc.field_71439_g.field_70161_v, false));
         break;

       case "FutureStrict":
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.315205001001358D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.315205001001358D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 2.485225002789497D, mc.field_71439_g.field_70161_v, false));
         break;

       case "Troll":
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 3.3400880035762786D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u - 1.0D, mc.field_71439_g.field_70161_v, false));
         break;

       case "Strict":
         distance = 0.0D;
         bestPos = null;
         for (i = 0; i < 20; i++) {
           BlockPos pos = new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.5D + i, mc.field_71439_g.field_70161_v);
           if (canGoTo(pos) &&
             mc.field_71439_g.func_70011_f(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D) > 5.0D && (
             bestPos == null || mc.field_71439_g.func_70011_f(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D) < distance)) {
             bestPos = pos;
             distance = mc.field_71439_g.func_70011_f(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D);
           }
         }

         if (bestPos != null) {
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(bestPos.func_177958_n() + 0.5D, bestPos.func_177956_o(), bestPos.func_177952_p() + 0.5D, false)); break;
         }
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, -7.0D, mc.field_71439_g.field_70161_v, false));
         break;

       case "Void":
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, -7.0D, mc.field_71439_g.field_70161_v, false));
         break;

       case "Auto":
         for (j = -10; j < 10; j++) {
           if (j == -1)
             j = 4;
           if (mc.field_71441_e.func_180495_p(getFlooredPosition((Entity)mc.field_71439_g).func_177982_a(0, j, 0)).func_177230_c().equals(Blocks.field_150350_a) && mc.field_71441_e.func_180495_p(getFlooredPosition((Entity)mc.field_71439_g).func_177982_a(0, j + 1, 0)).func_177230_c().equals(Blocks.field_150350_a)) {
             BlockPos pos = getFlooredPosition((Entity)mc.field_71439_g).func_177982_a(0, j, 0);
             mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(pos.func_177958_n() + 0.3D, pos.func_177956_o(), pos.func_177952_p() + 0.3D, false));
             break;
           }
         }
         break;
     }
   }
 }
