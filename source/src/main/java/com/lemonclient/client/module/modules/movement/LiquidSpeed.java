package com.lemonclient.client.module.modules.movement;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.event.events.PlayerMoveEvent;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.util.world.TimerUtils;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.block.state.IBlockState;
 import net.minecraft.init.MobEffects;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3d;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import net.minecraft.block.material.Material;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.world.World;
 import net.minecraft.block.BlockLiquid;
 import com.lemonclient.api.util.world.MotionUtil;
 import com.lemonclient.api.util.world.BlockUtil;

 @Declaration(name = "LiquidSpeed", category = Category.Movement)
 public class LiquidSpeed extends Module {
   DoubleSetting timerVal;
   DoubleSetting XZWater;
   DoubleSetting upWater;
   DoubleSetting downWater;
   DoubleSetting XZBoostWater;
   DoubleSetting yBoostWater;
   DoubleSetting XZLava;
   DoubleSetting upLava;
   DoubleSetting downLava;

   public LiquidSpeed() {
     this.timerVal = registerDouble("Timer Speed", 1.0D, 1.0D, 2.0D);

     this.XZWater = registerDouble("XZ Water", 5.75D, 0.01D, 8.0D);
     this.upWater = registerDouble("Y+ Water", 2.69D, 0.01D, 8.0D);
     this.downWater = registerDouble("Y- Water", 0.8D, 0.01D, 8.0D);
     this.XZBoostWater = registerDouble("XZ Boost Water", 6.0D, 1.0D, 8.0D);
     this.yBoostWater = registerDouble("Y Boost Water", 2.9D, 0.1D, 8.0D);

     this.XZLava = registerDouble("XZ Lava", 3.8D, 0.01D, 8.0D);
     this.upLava = registerDouble("Y+ Lava", 2.69D, 0.01D, 8.0D);
     this.downLava = registerDouble("Y- Lava", 4.22D, 0.01D, 8.0D);
     this.XZBoostLava = registerDouble("XZ Boost Lava", 4.0D, 1.0D, 8.0D);
     this.yBoostLava = registerDouble("Y Boost Lava", 2.0D, 0.1D, 8.0D);
     this.jitter = registerDouble("Jitter", 1.0D, 1.0D, 20.0D);
     this.groundIgnore = registerBoolean("Ground Ignore", true);
     this.sides = new Vec3d[] { new Vec3d(0.3D, 0.0D, 0.3D), new Vec3d(0.3D, 0.0D, -0.3D), new Vec3d(-0.3D, 0.0D, 0.3D), new Vec3d(-0.3D, 0.0D, -0.3D) };

     this.moveSpeed = 0.0D;
     this.motionY = 0.0D;

     this.receiveListener = new Listener<>(event -> { if (event.getPacket() instanceof net.minecraft.network.play.server.SPacketPlayerPosLook) reset();  });

     this.playerMoveEventListener = new Listener<>(event -> { if (mc.field_71439_g == null || mc.field_71441_e == null) return;  if (!mc.field_71439_g.func_70090_H() && !mc.field_71439_g.func_180799_ab()) return;  if (((Boolean)this.groundIgnore.getValue()).booleanValue() || !mc.field_71439_g.field_70122_E) { if (mc.field_71439_g.func_70090_H()) { waterSwim(event); } else if (mc.field_71439_g.func_180799_ab()) { lavaSwim(event); } else { reset(); }  } else { stopMotion(event); reset(); }  });
   }

   DoubleSetting XZBoostLava;
   DoubleSetting yBoostLava;
   DoubleSetting jitter;
   BooleanSetting groundIgnore;
   Vec3d[] sides;
   double moveSpeed;
   double motionY;
   @EventHandler
   private final Listener<PacketEvent.Receive> receiveListener;
   @EventHandler
   private final Listener<PlayerMoveEvent> playerMoveEventListener;

   public void onDisable() {
     reset();
   }

   private boolean intersect(BlockPos pos) {
     return mc.field_71439_g.field_70121_D.func_72326_a(mc.field_71441_e.func_180495_p(pos).func_185918_c((World)mc.field_71441_e, pos));
   }

   private boolean inLiquid(Material material) {
     Vec3d vec = mc.field_71439_g.func_174791_d();
     for (Vec3d side : this.sides) {
       BlockPos blockPos = new BlockPos(vec.func_178787_e(side));
       if (intersect(blockPos)) {
         IBlockState blockState = BlockUtil.getState(blockPos);
         if (!(blockState instanceof BlockLiquid))
           return false;
         if (((BlockLiquid)blockState).field_149764_J != material)
           return false;
       }
     }
     return true;
   }

   private void lavaSwim(PlayerMoveEvent moveEvent) {
     ySwim(moveEvent, ((Double)this.yBoostLava.getValue()).doubleValue(), ((Double)this.upLava.getValue()).doubleValue(), ((Double)this.downLava.getValue()).doubleValue());
     boolean jump = mc.field_71439_g.field_71158_b.field_78901_c;
     boolean sneak = mc.field_71439_g.field_71158_b.field_78899_d;
     if ((!jump || !sneak) && (jump || sneak)) {
       TimerUtils.setTimerSpeed(((Double)this.timerVal.getValue()).floatValue());
     } else {
       TimerUtils.setTimerSpeed(1.0F);
     }
     if (mc.field_71439_g.field_71158_b.field_192832_b != 0.0F || mc.field_71439_g.field_71158_b.field_78902_a != 0.0F) {
       double yaw = MotionUtil.calcMoveYaw();
       this.moveSpeed = Math.min(Math.max(this.moveSpeed * ((Double)this.XZBoostLava.getValue()).doubleValue(), 0.05D), ((Double)this.XZLava.getValue()).doubleValue() / 20.0D);
       moveEvent.setX(-Math.sin(yaw) * this.moveSpeed);
       moveEvent.setZ(Math.cos(yaw) * this.moveSpeed);
     } else {
       stopMotion(moveEvent);
     }
   }

   private void waterSwim(PlayerMoveEvent moveEvent) {
     ySwim(moveEvent, ((Double)this.yBoostWater.getValue()).doubleValue(), ((Double)this.upWater.getValue()).doubleValue(), ((Double)this.downWater.getValue()).doubleValue() * 20.0D);
     boolean jump = mc.field_71439_g.field_71158_b.field_78901_c;
     boolean sneak = mc.field_71439_g.field_71158_b.field_78899_d;
     if ((!jump || !sneak) && (jump || sneak)) {
       TimerUtils.setTimerSpeed(((Double)this.timerVal.getValue()).floatValue());
     } else {
       TimerUtils.setTimerSpeed(1.0F);
     }
     if (mc.field_71439_g.field_71158_b.field_192832_b != 0.0F || mc.field_71439_g.field_71158_b.field_78902_a != 0.0F) {
       double yaw = MotionUtil.calcMoveYaw();
       double multiplier = applySpeedPotionEffects();
       this.moveSpeed = Math.min(Math.max(this.moveSpeed * ((Double)this.XZBoostWater.getValue()).doubleValue(), 0.075D), ((Double)this.XZWater.getValue()).doubleValue() / 20.0D);
       if (mc.field_71439_g.field_71158_b.field_78899_d && !mc.field_71439_g.field_71158_b.field_78901_c) {
         double downMotion = mc.field_71439_g.field_70181_x * 0.25D;
         this.moveSpeed = Math.min(this.moveSpeed, Math.max(this.moveSpeed + downMotion, 0.0D));
       }
       this.moveSpeed *= multiplier;
       moveEvent.setX(-Math.sin(yaw) * this.moveSpeed);
       moveEvent.setZ(Math.cos(yaw) * this.moveSpeed);
     } else {
       stopMotion(moveEvent);
     }
   }

   private double applySpeedPotionEffects() {
     double result = 1.0D;
     if (mc.field_71439_g.func_70660_b(MobEffects.field_76424_c) != null)
       result += (mc.field_71439_g.func_70660_b(MobEffects.field_76424_c).func_76458_c() + 1.0D) * 0.2D;
     if (mc.field_71439_g.func_70660_b(MobEffects.field_76421_d) != null)
       result -= (mc.field_71439_g.func_70660_b(MobEffects.field_76421_d).func_76458_c() + 1.0D) * 0.15D;
     return result;
   }

   private void ySwim(PlayerMoveEvent moveEvent, double vBoost, double upSpeed, double downSpeed) {
     boolean jump = mc.field_71439_g.field_71158_b.field_78901_c;
     boolean sneak = mc.field_71439_g.field_71158_b.field_78899_d;
     this.motionY = Math.pow(0.1D, ((Double)this.jitter.getValue()).doubleValue());
     if (!jump || !sneak) {
       if (jump)
         this.motionY = Math.min(this.motionY + vBoost / 20.0D, upSpeed / 20.0D);
       if (sneak)
         this.motionY = Math.max(this.motionY - vBoost / 20.0D, -downSpeed / 20.0D);
     }
     moveEvent.setY(this.motionY);
   }

   private void stopMotion(PlayerMoveEvent event) {
     event.setX(0.0D);
     event.setZ(0.0D);
     this.moveSpeed = 0.0D;
   }

   private void reset() {
     this.moveSpeed = 0.0D;
     this.motionY = 0.0D;
   }
 }
