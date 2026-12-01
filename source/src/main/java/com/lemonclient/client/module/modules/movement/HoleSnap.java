package com.lemonclient.client.module.modules.movement;
 import net.minecraftforge.client.event.InputUpdateEvent;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.entity.player.EntityPlayer;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.event.events.StepEvent;
 import com.lemonclient.api.event.events.PlayerMoveEvent;
 import me.zero.alpine.listener.Listener;
 import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.NonNullList;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.network.Packet;
 import net.minecraft.entity.Entity;
 import java.util.List;
 import java.util.Comparator;
 import java.util.Arrays;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.api.util.world.TimerUtils;
 import com.lemonclient.api.util.world.MotionUtil;
 import com.lemonclient.api.util.world.HoleUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.player.RotationUtil;
@Declaration(name = "HoleSnap", category = Category.Movement, priority = 120)
 public class HoleSnap extends Module { IntegerSetting downRange; IntegerSetting upRange; DoubleSetting hRange; DoubleSetting timer; DoubleSetting speed; BooleanSetting step; ModeSetting mode; ModeSetting height; ModeSetting vHeight; BooleanSetting abnormal; IntegerSetting centerSpeed; IntegerSetting timeoutTicks; BooleanSetting only;
   BooleanSetting single;
   BooleanSetting twoBlocks;
   BooleanSetting custom;
   BooleanSetting four;
   BooleanSetting near;
   BooleanSetting bedrock;
   BooleanSetting autoPhase;
   private int stuckTicks;
   private int enabledTicks;
   BlockPos originPos;
   BlockPos startPos;
   boolean isActive;
   boolean slowDown;
   double playerSpeed;
   @EventHandler
   private final Listener<PacketEvent.Receive> listener;
   @EventHandler
   private final Listener<InputUpdateEvent> inputUpdateEventListener;
   @EventHandler
   private final Listener<PlayerMoveEvent> playerMoveListener;
   double[] pointFiveToOne;
   double[] one;
   double[] oneFive;
   double[] oneSixTwoFive;
   double[] oneEightSevenFive;
   double[] two;
   double[] twoFive;
   double[] threeStep;
   double[] fourStep;
   @EventHandler
   private final Listener<StepEvent> stepEventListener;

   public HoleSnap() { this.downRange = registerInteger("Down Range", 5, 0, 8);
     this.upRange = registerInteger("Up Range", 1, 0, 8);
     this.hRange = registerDouble("H Range", 4.0D, 1.0D, 8.0D);
     this.timer = registerDouble("Timer", 2.0D, 1.0D, 50.0D);
     this.speed = registerDouble("Max Speed", 2.0D, 0.0D, 10.0D);
     this.step = registerBoolean("Step", true);
     this.mode = registerMode("Mode", Arrays.asList(new String[] { "NCP", "Vanilla" }), "NCP", () -> (Boolean)this.step.getValue());
     this.height = registerMode("NCP Height", Arrays.asList(new String[] { "1", "1.5", "2", "2.5", "3", "4" }), "2.5", () -> Boolean.valueOf((((String)this.mode.getValue()).equalsIgnoreCase("NCP") && ((Boolean)this.step.getValue()).booleanValue())));
     this.vHeight = registerMode("Vanilla Height", Arrays.asList(new String[] { "1", "1.5", "2", "2.5", "3", "4" }), "2.5", () -> Boolean.valueOf((((String)this.mode.getValue()).equalsIgnoreCase("Vanilla") && ((Boolean)this.step.getValue()).booleanValue())));
     this.abnormal = registerBoolean("Abnormal", false, () -> Boolean.valueOf((!((String)this.mode.getValue()).equalsIgnoreCase("Vanilla") && ((Boolean)this.step.getValue()).booleanValue())));
     this.centerSpeed = registerInteger("Center Speed", 2, 10, 1);
     this.timeoutTicks = registerInteger("Timeout Ticks", 10, 0, 100);
     this.only = registerBoolean("Only 1x1", true);
     this.single = registerBoolean("Single Hole", true, () -> Boolean.valueOf(!((Boolean)this.only.getValue()).booleanValue()));
     this.twoBlocks = registerBoolean("Double Hole", true, () -> Boolean.valueOf(!((Boolean)this.only.getValue()).booleanValue()));
     this.custom = registerBoolean("Custom Hole", true, () -> Boolean.valueOf(!((Boolean)this.only.getValue()).booleanValue()));
     this.four = registerBoolean("Four Blocks", true, () -> Boolean.valueOf(!((Boolean)this.only.getValue()).booleanValue()));
     this.near = registerBoolean("Near Target", true);
     this.bedrock = registerBoolean("Preferred Bedrock", true);
     this.autoPhase = registerBoolean("AutoPhase OnDisable", true);
     this.stuckTicks = 0;
     this.enabledTicks = 0;

     this.listener = new Listener<>(event -> { if (event.getPacket() instanceof net.minecraft.network.play.server.SPacketPlayerPosLook) disable();  });

     this.inputUpdateEventListener = new Listener<>(event -> { if (event.getMovementInput() instanceof net.minecraft.util.MovementInputFromOptions && this.isActive) { (event.getMovementInput()).field_78901_c = false; (event.getMovementInput()).field_78899_d = false; (event.getMovementInput()).field_187255_c = false; (event.getMovementInput()).field_187256_d = false; (event.getMovementInput()).field_187257_e = false; (event.getMovementInput()).field_187258_f = false; (event.getMovementInput()).field_192832_b = 0.0F; (event.getMovementInput()).field_78902_a = 0.0F; }  });

     this.playerMoveListener = new Listener<>(event -> {
           this.isActive = false;
           if (++this.enabledTicks > ((Integer)this.timeoutTicks.getValue()).intValue()) {
             disable();
             return;
           }
           if (!mc.field_71439_g.func_70089_S() || mc.field_71439_g.func_184613_cA() || mc.field_71439_g.field_71075_bZ.field_75100_b) {
             return;
           }
           double currentSpeed = Math.hypot(mc.field_71439_g.field_70159_w, mc.field_71439_g.field_70179_y);
           if (currentSpeed <= 0.05D)
             this.originPos = PlayerUtil.getPlayerPos();
           if (shouldDisable(Double.valueOf(currentSpeed))) {
             disable();
             return;
           }
           BlockPos hole = findHoles();
           if (hole != null) {
             double x = hole.func_177958_n() + 0.5D;
             double y = hole.func_177956_o();
             double z = hole.func_177952_p() + 0.5D;
             this.enabledTicks = 0;
             if (checkYRange((int)mc.field_71439_g.field_70163_u, this.originPos.field_177960_b) && mc.field_71439_g.func_70011_f(x + 0.5D, mc.field_71439_g.field_70163_u, z + 0.5D) <= ((Double)this.hRange.getValue()).doubleValue()) {
               this.isActive = true;
               TimerUtils.setTickLength((float)(50.0D / ((Double)this.timer.getValue()).doubleValue()));
               Vec3d playerPos = mc.field_71439_g.func_174791_d();
               double yawRad = Math.toRadians((RotationUtil.getRotationTo(playerPos, new Vec3d(x, y, z))).field_189982_i);
               double dist = Math.hypot(x - playerPos.field_72450_a, z - playerPos.field_72449_c);
               if (mc.field_71439_g.field_70122_E) {
                 this.playerSpeed = MotionUtil.getBaseMoveSpeed() * ((EntityUtil.isColliding(0.0D, -0.5D, 0.0D) instanceof net.minecraft.block.BlockLiquid && !EntityUtil.isInLiquid()) ? 0.91D : ((Double)this.speed.getValue()).doubleValue());

                 this.slowDown = true;
               }

               double speed = Math.min(dist, this.playerSpeed);

               mc.field_71439_g.field_70159_w = 0.0D;

               mc.field_71439_g.field_70179_y = 0.0D;

               event.setX(-Math.sin(yawRad) * speed);

               event.setZ(Math.cos(yawRad) * speed);
             }
           }

           if (mc.field_71439_g.field_70123_F && hole == null) {
             this.stuckTicks++;
           } else {
             this.stuckTicks = 0;
           }
         });

     this.pointFiveToOne = new double[] { 0.41999998688698D };
     this.one = new double[] { 0.41999998688698D, 0.7531999805212D };
     this.oneFive = new double[] { 0.42D, 0.753D, 1.001D, 1.084D, 1.006D };
     this.oneSixTwoFive = new double[] { 0.425D, 0.821D, 0.699D, 0.599D, 1.022D, 1.372D };
     this.oneEightSevenFive = new double[] { 0.425D, 0.821D, 0.699D, 0.599D, 1.022D, 1.372D, 1.652D };
     this.two = new double[] { 0.425D, 0.821D, 0.699D, 0.599D, 1.022D, 1.372D, 1.652D, 1.869D };
     this.twoFive = new double[] { 0.425D, 0.821D, 0.699D, 0.599D, 1.022D, 1.372D, 1.652D, 1.869D, 2.019D, 1.907D };
     this.threeStep = new double[] { 0.42D, 0.78D, 0.63D, 0.51D, 0.9D, 1.21D, 1.45D, 1.43D, 1.78D, 1.63D, 1.51D, 1.9D, 2.21D, 2.45D, 2.43D };
     this.fourStep = new double[] { 0.42D, 0.75D, 0.63D, 0.51D, 0.9D, 1.21D, 1.45D, 1.43D, 1.78D, 1.63D, 1.51D, 1.9D, 2.21D, 2.45D, 2.43D, 2.78D, 2.63D, 2.51D, 2.9D, 3.21D, 3.45D, 3.43D };

     this.stepEventListener = new Listener<>(event -> { if (!canStep()) return;  double step = (event.getBB()).field_72338_b - mc.field_71439_g.field_70163_u; if (((String)this.mode.getValue()).equalsIgnoreCase("Vanilla")) return;  if (((String)this.mode.getValue()).equalsIgnoreCase("NCP")) if (step == 0.625D && ((Boolean)this.abnormal.getValue()).booleanValue()) { sendOffsets(this.pointFiveToOne); } else if (step == 1.0D || ((step == 0.875D || step == 1.0625D || step == 0.9375D) && ((Boolean)this.abnormal.getValue()).booleanValue())) { sendOffsets(this.one); } else if (step == 1.5D) { sendOffsets(this.oneFive); } else if (step == 1.875D && ((Boolean)this.abnormal.getValue()).booleanValue()) { sendOffsets(this.oneEightSevenFive); } else if (step == 1.625D && ((Boolean)this.abnormal.getValue()).booleanValue()) { sendOffsets(this.oneSixTwoFive); } else if (step == 2.0D) { sendOffsets(this.two); } else if (step == 2.5D) { sendOffsets(this.twoFive); } else if (step == 3.0D) { sendOffsets(this.threeStep); } else if (step == 4.0D) { sendOffsets(this.fourStep); } else { event.cancel(); }   }); }

   public static EntityPlayer getNearestPlayer() {
     return mc.field_71441_e.field_73010_i.stream().filter(p -> (mc.field_71439_g.func_70032_d((Entity)p) <= 8.0F)).filter(p -> (mc.field_71439_g.field_145783_c != p.field_145783_c)).filter(p -> !EntityUtil.basicChecksEntity(p)).filter(p -> HoleUtil.isInHole((Entity)p, false, true, false)).min(Comparator.comparing(p -> Float.valueOf(mc.field_71439_g.func_70032_d((Entity)p)))).orElse(null);
   }

   public void onUpdate() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L || this.startPos == null) {
       disable();
       return;
     }
     if (((Boolean)this.step.getValue()).booleanValue())
       mc.field_71439_g.field_70138_W = getHeight((String)this.mode.getValue());
   }

   public void onEnable() {
     this.startPos = this.originPos = PlayerUtil.getPlayerPos();
   }

   public void onDisable() {
     this.isActive = false;
     this.stuckTicks = this.enabledTicks = 0;
     TimerUtils.setTickLength(50.0F);
     if (mc.field_71439_g != null) {
       if (mc.field_71439_g.func_184187_bx() != null)
         (mc.field_71439_g.func_184187_bx()).field_70138_W = 1.0F;
       mc.field_71439_g.field_70138_W = 0.6F;
     }
     if (((Boolean)this.autoPhase.getValue()).booleanValue())
       ModuleManager.getModule("AutoPhase").enable();
   }

   float getHeight(String mode) {
     return Float.parseFloat(mode.equals("Vanilla") ? (String)this.vHeight.getValue() : (String)this.height.getValue());
   }
   private BlockPos findHoles() { EntityPlayer target = getNearestPlayer(); boolean near = (((Boolean)this.near.getValue()).booleanValue() && target != null); NonNullList<HoleBlock> holes = NonNullList.func_191196_a(); List<BlockPos> blockPosList = EntityUtil.getSphere(PlayerUtil.getPlayerPos(), (Double)this.hRange.getValue(), Double.valueOf(8.0D), false, true, 0); blockPosList.forEach(pos -> { if (!checkYRange((int)mc.field_71439_g.field_70163_u, pos.field_177960_b)) return;  if (!mc.field_71441_e.func_175623_d(PlayerUtil.getPlayerPos().func_177981_b(2)) && (int)mc.field_71439_g.field_70163_u < pos.field_177960_b) return;  HoleUtil.HoleInfo holeInfo = HoleUtil.isHole(pos, ((Boolean)this.only.getValue()).booleanValue(), false, false); HoleUtil.HoleType holeType = holeInfo.getType(); if (holeType != HoleUtil.HoleType.NONE) { if (((Boolean)this.only.getValue()).booleanValue()) { if (holeType != HoleUtil.HoleType.SINGLE) return;  } else { if (!((Boolean)this.single.getValue()).booleanValue() && holeType == HoleUtil.HoleType.SINGLE) return;  if (!((Boolean)this.twoBlocks.getValue()).booleanValue() && holeType == HoleUtil.HoleType.DOUBLE) return;  if (!((Boolean)this.custom.getValue()).booleanValue() && holeType == HoleUtil.HoleType.CUSTOM) return;  if (!((Boolean)this.four.getValue()).booleanValue() && holeType == HoleUtil.HoleType.FOUR) return;  }  if (mc.field_71441_e.func_175623_d(pos) && mc.field_71441_e.func_175623_d(pos.func_177982_a(0, 1, 0)) && mc.field_71441_e.func_175623_d(pos.func_177982_a(0, 2, 0))) { for (int high = 0; high < mc.field_71439_g.field_70163_u - pos.field_177960_b; high++) { if (high != 0) { if (mc.field_71439_g.field_70163_u > pos.field_177960_b && !mc.field_71441_e.func_175623_d(new BlockPos(pos.field_177962_a, pos.field_177960_b + high, pos.field_177961_c))) return;  if (mc.field_71439_g.field_70163_u < pos.field_177960_b) { BlockPos newPos = new BlockPos(pos.field_177962_a, pos.field_177960_b + high, pos.field_177961_c); if (mc.field_71441_e.func_175623_d(newPos) && (mc.field_71441_e.func_175623_d(newPos.func_177977_b()) || mc.field_71441_e.func_175623_d(newPos.func_177984_a()))) return;  }  }  }  holes.add(new HoleBlock(pos, (near ? target.func_70011_f(pos.field_177962_a + 0.5D, pos.field_177960_b, pos.field_177961_c + 0.5D) : mc.field_71439_g.func_70011_f(pos.field_177962_a + 0.5D, pos.field_177960_b, pos.field_177961_c + 0.5D)) + (((Boolean)this.bedrock.getValue()).booleanValue() ? ((holeInfo.getSafety() == HoleUtil.BlockSafety.UNBREAKABLE) ? -100 : 0) : 0))); }  }  }); if (holes.isEmpty()) return null;  return ((HoleBlock)holes.stream().min(Comparator.comparing(p -> Double.valueOf(p.value))).orElse(null)).pos; }
   private boolean shouldDisable(Double currentSpeed) { if (!mc.field_71439_g.field_70122_E) return false;  if (this.stuckTicks > 5 && currentSpeed.doubleValue() < 0.05D) return true;  HoleUtil.HoleInfo holeInfo = HoleUtil.isHole(new BlockPos((PlayerUtil.getPlayerPos()).field_177962_a, (PlayerUtil.getPlayerPos()).field_177960_b + 0.5D, (PlayerUtil.getPlayerPos()).field_177961_c), false, false, false); HoleUtil.HoleType holeType = holeInfo.getType(); if (holeType != HoleUtil.HoleType.NONE) { if (((Boolean)this.only.getValue()).booleanValue()) { if (holeType != HoleUtil.HoleType.SINGLE) return false;  } else { if (!((Boolean)this.single.getValue()).booleanValue() && holeType == HoleUtil.HoleType.SINGLE) return false;  if (!((Boolean)this.twoBlocks.getValue()).booleanValue() && holeType == HoleUtil.HoleType.DOUBLE) return false;  if (!((Boolean)this.custom.getValue()).booleanValue() && holeType == HoleUtil.HoleType.CUSTOM) return false;  if (!((Boolean)this.four.getValue()).booleanValue() && holeType == HoleUtil.HoleType.FOUR) return false;  }  Vec3d center = getCenter(holeInfo.getCentre()); double XDiff = Math.abs(center.field_72450_a - mc.field_71439_g.field_70165_t); double ZDiff = Math.abs(center.field_72449_c - mc.field_71439_g.field_70161_v); if (XDiff > 0.3D || ZDiff > 0.3D) { double MotionX = center.field_72450_a - mc.field_71439_g.field_70165_t; double MotionZ = center.field_72449_c - mc.field_71439_g.field_70161_v; mc.field_71439_g.field_70159_w = MotionX / ((Integer)this.centerSpeed.getValue()).intValue(); mc.field_71439_g.field_70179_y = MotionZ / ((Integer)this.centerSpeed.getValue()).intValue(); }  return true; }  return false; } public Vec3d getCenter(AxisAlignedBB box) { boolean air = mc.field_71441_e.func_175623_d(new BlockPos(box.field_72340_a, box.field_72338_b + 1.0D, box.field_72339_c)); return air ? new Vec3d(box.field_72340_a + (box.field_72336_d - box.field_72340_a) / 2.0D, box.field_72338_b, box.field_72339_c + (box.field_72334_f - box.field_72339_c) / 2.0D) : new Vec3d(box.field_72336_d - 0.5D, box.field_72338_b, box.field_72334_f - 0.5D); } private boolean checkYRange(int playerY, int holeY) { if (playerY >= holeY) return (playerY - holeY <= ((Integer)this.downRange.getValue()).intValue());  return (holeY - playerY <= -((Integer)this.upRange.getValue()).intValue()); } static class HoleBlock {
     public final BlockPos pos; public final double value; public HoleBlock(BlockPos pos, double value) { this.pos = pos; this.value = value; } } protected boolean canStep() { return (!mc.field_71439_g.func_70090_H() && mc.field_71439_g.field_70122_E &&

       !mc.field_71439_g.func_70617_f_() && !mc.field_71439_g.field_71158_b.field_78901_c && mc.field_71439_g.field_70124_G && mc.field_71439_g.field_70143_R < 0.1D && ((Boolean)this.step

       .getValue()).booleanValue()); }

   void sendOffsets(double[] offsets) {
     for (double i : offsets)
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + i + 0.0D, mc.field_71439_g.field_70161_v, false));
   } }
