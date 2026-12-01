package com.lemonclient.client.module.modules.combat;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.util.misc.Timing;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.player.PredictUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.world.HoleUtil;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.Arrays;
 import net.minecraft.block.BlockWeb;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.EntityLivingBase;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.init.Blocks;

 @Declaration(name = "AutoWeb", category = Category.Combat)
 public class AutoWeb extends Module {
   ModeSetting page = registerMode("Page", Arrays.asList(new String[] { "Settings", "Predict" }), "Settings");
   BooleanSetting silentSwitch = registerBoolean("Packet Switch", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   BooleanSetting check = registerBoolean("Switch Check", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   BooleanSetting rotate = registerBoolean("Rotate", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   BooleanSetting packet = registerBoolean("Packet", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   BooleanSetting swing = registerBoolean("Swing", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   IntegerSetting delay = registerInteger("Delay", 50, 0, 2000, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   IntegerSetting multiPlace = registerInteger("MultiPlace", 1, 1, 8, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   BooleanSetting strict = registerBoolean("Strict", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   BooleanSetting raytrace = registerBoolean("Raytrace", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   BooleanSetting noInWeb = registerBoolean("NoInWeb", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   BooleanSetting checkSelf = registerBoolean("CheckSelf", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   BooleanSetting onlyGround = registerBoolean("SelfGround", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   BooleanSetting down = registerBoolean("Down", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   BooleanSetting face = registerBoolean("Face", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   BooleanSetting feet = registerBoolean("Feet", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   BooleanSetting onlyAir = registerBoolean("OnlyAir", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   BooleanSetting air = registerBoolean("Air", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   DoubleSetting minTargetSpeed = registerDouble("MinTargetSpeed", 10.0D, 0.0D, 50.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   DoubleSetting range = registerDouble("Range", 5.0D, 1.0D, 6.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Settings")));
   IntegerSetting tickPredict = registerInteger("Tick Predict", 8, 0, 30, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Predict")));
   BooleanSetting calculateYPredict = registerBoolean("Calculate Y Predict", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Predict")));
   IntegerSetting startDecrease = registerInteger("Start Decrease", 39, 0, 200, () -> Boolean.valueOf((((Boolean)this.calculateYPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Predict"))));
   IntegerSetting exponentStartDecrease = registerInteger("Exponent Start", 2, 1, 5, () -> Boolean.valueOf((((Boolean)this.calculateYPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Predict"))));
   IntegerSetting decreaseY = registerInteger("Decrease Y", 2, 1, 5, () -> Boolean.valueOf((((Boolean)this.calculateYPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Predict"))));
   IntegerSetting exponentDecreaseY = registerInteger("Exponent Decrease Y", 1, 1, 3, () -> Boolean.valueOf((((Boolean)this.calculateYPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Predict"))));
   BooleanSetting splitXZ = registerBoolean("Split XZ", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Predict")));
   BooleanSetting manualOutHole = registerBoolean("Manual Out Hole", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Predict")));
   BooleanSetting aboveHoleManual = registerBoolean("Above Hole Manual", false, () -> Boolean.valueOf((((Boolean)this.manualOutHole.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Predict"))));
   BooleanSetting stairPredict = registerBoolean("Stair Predict", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Predict")));
   IntegerSetting nStair = registerInteger("N Stair", 2, 1, 4, () -> Boolean.valueOf((((Boolean)this.stairPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Predict"))));
   DoubleSetting speedActivationStair = registerDouble("Speed Activation Stair", 0.3D, 0.0D, 1.0D, () -> Boolean.valueOf((((Boolean)this.stairPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Predict"))));
   private final Timing timer = new Timing();
   private int progress = 0;

   public void onTick() {
     if (!this.timer.passedMs(((Integer)this.delay.getValue()).intValue())) {
       return;
     }

     if (((Boolean)this.onlyGround.getValue()).booleanValue() && !mc.field_71439_g.field_70122_E) {
       return;
     }
     this.progress = 0;
     PredictUtil.PredictSettings settings = new PredictUtil.PredictSettings(((Integer)this.tickPredict.getValue()).intValue(), ((Boolean)this.calculateYPredict.getValue()).booleanValue(), ((Integer)this.startDecrease.getValue()).intValue(), ((Integer)this.exponentStartDecrease.getValue()).intValue(), ((Integer)this.decreaseY.getValue()).intValue(), ((Integer)this.exponentDecreaseY.getValue()).intValue(), ((Boolean)this.splitXZ.getValue()).booleanValue(), ((Boolean)this.manualOutHole.getValue()).booleanValue(), ((Boolean)this.aboveHoleManual.getValue()).booleanValue(), ((Boolean)this.stairPredict.getValue()).booleanValue(), ((Integer)this.nStair.getValue()).intValue(), ((Double)this.speedActivationStair.getValue()).doubleValue());
     for (EntityPlayer player : mc.field_71441_e.field_73010_i) {
       EntityPlayer target = PredictUtil.predictPlayer((EntityLivingBase)player, settings);
       if (EntityUtil.invalid((Entity)target, ((Double)this.range.getValue()).doubleValue() + 3.0D) || (isInWeb(player) && ((Boolean)this.noInWeb.getValue()).booleanValue()) ||
         LemonClient.speedUtil.getPlayerSpeed(player) < ((Double)this.minTargetSpeed.getValue()).doubleValue() || ((
         (Boolean)this.onlyAir.getValue()).booleanValue() && player.field_70122_E))
         continue;  if (((Boolean)this.down.getValue()).booleanValue()) {
         placeWeb(new BlockPos(target.field_70165_t, target.field_70163_u - 0.3D, target.field_70161_v));
         placeWeb(new BlockPos(target.field_70165_t + 0.1D, target.field_70163_u - 0.3D, target.field_70161_v + 0.1D));
         placeWeb(new BlockPos(target.field_70165_t - 0.1D, target.field_70163_u - 0.3D, target.field_70161_v + 0.1D));
         placeWeb(new BlockPos(target.field_70165_t - 0.1D, target.field_70163_u - 0.3D, target.field_70161_v - 0.1D));
         placeWeb(new BlockPos(target.field_70165_t + 0.1D, target.field_70163_u - 0.3D, target.field_70161_v - 0.1D));
       }
       if (((Boolean)this.face.getValue()).booleanValue()) {
         placeWeb(new BlockPos(target.field_70165_t + 0.2D, target.field_70163_u + 1.5D, target.field_70161_v + 0.2D));
         placeWeb(new BlockPos(target.field_70165_t - 0.2D, target.field_70163_u + 1.5D, target.field_70161_v + 0.2D));
         placeWeb(new BlockPos(target.field_70165_t - 0.2D, target.field_70163_u + 1.5D, target.field_70161_v - 0.2D));
         placeWeb(new BlockPos(target.field_70165_t + 0.2D, target.field_70163_u + 1.5D, target.field_70161_v - 0.2D));
       }
       if (!((Boolean)this.air.getValue()).booleanValue() || player.field_70122_E || !((Boolean)this.feet.getValue()).booleanValue() || HoleUtil.isHoleBlock(EntityUtil.getEntityPos((Entity)target), true, false, false))
         continue;  placeWeb(new BlockPos(target.field_70165_t + 0.2D, target.field_70163_u + 0.5D, target.field_70161_v + 0.2D));
       placeWeb(new BlockPos(target.field_70165_t - 0.2D, target.field_70163_u + 0.5D, target.field_70161_v + 0.2D));
       placeWeb(new BlockPos(target.field_70165_t - 0.2D, target.field_70163_u + 0.5D, target.field_70161_v - 0.2D));
       placeWeb(new BlockPos(target.field_70165_t + 0.2D, target.field_70163_u + 0.5D, target.field_70161_v - 0.2D));
     }
   }

   public static boolean isInWeb(EntityPlayer player) {
     if (isWeb(new BlockPos(player.field_70165_t + 0.3D, player.field_70163_u + 1.5D, player.field_70161_v + 0.3D))) {
       return true;
     }
     if (isWeb(new BlockPos(player.field_70165_t - 0.3D, player.field_70163_u + 1.5D, player.field_70161_v + 0.3D))) {
       return true;
     }
     if (isWeb(new BlockPos(player.field_70165_t - 0.3D, player.field_70163_u + 1.5D, player.field_70161_v - 0.3D))) {
       return true;
     }
     if (isWeb(new BlockPos(player.field_70165_t + 0.3D, player.field_70163_u + 1.5D, player.field_70161_v - 0.3D))) {
       return true;
     }
     if (isWeb(new BlockPos(player.field_70165_t + 0.3D, player.field_70163_u - 0.5D, player.field_70161_v + 0.3D))) {
       return true;
     }
     if (isWeb(new BlockPos(player.field_70165_t - 0.3D, player.field_70163_u - 0.5D, player.field_70161_v + 0.3D))) {
       return true;
     }
     if (isWeb(new BlockPos(player.field_70165_t - 0.3D, player.field_70163_u - 0.5D, player.field_70161_v - 0.3D))) {
       return true;
     }
     if (isWeb(new BlockPos(player.field_70165_t + 0.3D, player.field_70163_u - 0.5D, player.field_70161_v - 0.3D))) {
       return true;
     }
     if (isWeb(new BlockPos(player.field_70165_t + 0.3D, player.field_70163_u + 0.5D, player.field_70161_v + 0.3D))) {
       return true;
     }
     if (isWeb(new BlockPos(player.field_70165_t - 0.3D, player.field_70163_u + 0.5D, player.field_70161_v + 0.3D))) {
       return true;
     }
     if (isWeb(new BlockPos(player.field_70165_t - 0.3D, player.field_70163_u + 0.5D, player.field_70161_v - 0.3D))) {
       return true;
     }
     return isWeb(new BlockPos(player.field_70165_t + 0.3D, player.field_70163_u + 0.5D, player.field_70161_v - 0.3D));
   }

   private static boolean isWeb(BlockPos pos) {
     return (mc.field_71441_e.func_180495_p(pos).func_177230_c() == Blocks.field_150321_G && checkEntity(pos));
   }

   private boolean isSelf(BlockPos pos) {
     if (!((Boolean)this.checkSelf.getValue()).booleanValue()) {
       return false;
     }
     for (Entity entity : mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(pos))) {
       if (entity != mc.field_71439_g)
         continue;  return true;
     }
     return false;
   }

   private static boolean checkEntity(BlockPos pos) {
     for (Entity entity : mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(pos))) {
       if (!(entity instanceof EntityPlayer) || entity == mc.field_71439_g)
         continue;  return true;
     }
     return false;
   }

   private void placeWeb(BlockPos pos) {
     if (this.progress >= ((Integer)this.multiPlace.getValue()).intValue() || PlayerUtil.getDistance(pos) > ((Double)this.range.getValue()).doubleValue()) {
       return;
     }
     if (!mc.field_71441_e.func_175623_d(pos.func_177984_a())) {
       return;
     }
     if (!canPlace(pos)) {
       return;
     }
     if (isSelf(pos)) {
       return;
     }
     if (BurrowUtil.findHotbarBlock(BlockWeb.class) == -1) {
       return;
     }
     int old = mc.field_71439_g.field_71071_by.field_70461_c;
     switchTo(BurrowUtil.findHotbarBlock(BlockWeb.class));
     BlockUtil.placeBlock(pos, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), ((Boolean)this.strict.getValue()).booleanValue(), ((Boolean)this.raytrace.getValue()).booleanValue(), ((Boolean)this.swing.getValue()).booleanValue());
     this.progress++;
     switchTo(old);
     this.timer.reset();
   }

   private void switchTo(int slot) {
     if (slot > -1 && slot < 9 && (
       !((Boolean)this.check.getValue()).booleanValue() || mc.field_71439_g.field_71071_by.field_70461_c != slot)) {
       if (((Boolean)this.silentSwitch.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); }
       else
       { mc.field_71439_g.field_71071_by.field_70461_c = slot;
         mc.field_71442_b.func_78765_e(); }

     }
   }

   private boolean canPlace(BlockPos pos) {
     if (!BlockUtil.canBlockFacing(pos)) {
       return false;
     }
     if (!BlockUtil.canReplace(pos)) {
       return false;
     }
     return strictPlaceCheck(pos);
   }

   private boolean strictPlaceCheck(BlockPos pos) {
     if (!((Boolean)this.strict.getValue()).booleanValue() && ((Boolean)this.raytrace.getValue()).booleanValue()) {
       return true;
     }
     for (EnumFacing side : BlockUtil.getPlacableFacings(pos, true, ((Boolean)this.raytrace.getValue()).booleanValue())) {
       if (!BlockUtil.canClick(pos.func_177972_a(side)))
         continue;  return true;
     }
     return false;
   }
 }
