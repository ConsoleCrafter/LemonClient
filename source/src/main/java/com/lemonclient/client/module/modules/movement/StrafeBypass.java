package com.lemonclient.client.module.modules.movement;

 import com.lemonclient.api.event.events.MotionUpdateEvent;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.event.events.PlayerJumpEvent;
 import com.lemonclient.api.event.events.PlayerMoveEvent;
 import com.lemonclient.api.util.world.MotionUtil;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.entity.EntityLivingBase;
 import net.minecraft.init.MobEffects;
 import net.minecraft.network.play.server.SPacketEntityVelocity;
 import com.lemonclient.api.util.misc.Timing;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.entity.Entity;
 import java.util.Arrays;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.api.event.LemonClientEvent;
 import com.lemonclient.api.util.chat.Notification;

 @Declaration(name = "StrafeBypass", category = Category.Movement, priority = 999)
 public class StrafeBypass extends Module {
   ModeSetting mode;
   BooleanSetting boost;
   BooleanSetting randomBoost;
   BooleanSetting debug;
   public Timing rdBoostTimer;
   public float boostFactor;
   public long detectionTime;
   public boolean lagDetected;

   public StrafeBypass() { this.mode = registerMode("Mode", Arrays.asList(new String[] { "Strict", "Normal" }), "Normal");
     this.boost = registerBoolean("DamageBoost", false);
     this.randomBoost = registerBoolean("RandomBoost", false);
     this.debug = registerBoolean("Debug", false);
     this.rdBoostTimer = new Timing();
     this.boostFactor = 4.0F;

     this.stage = 1;

     this.receiveListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) return;  if (event.getPacket() instanceof SPacketEntityVelocity && ((SPacketEntityVelocity)event.getPacket()).func_149412_c() == mc.field_71439_g.func_145782_y() && !((SpeedPlus)ModuleManager.getModule(SpeedPlus.class)).isEnabled()) this.boostSpeed = Math.max(Math.hypot((((SPacketEntityVelocity)event.getPacket()).field_149415_b / 8000.0F), (((SPacketEntityVelocity)event.getPacket()).field_149414_d / 8000.0F)), this.boostSpeed);  if (event.getPacket() instanceof net.minecraft.network.play.server.SPacketPlayerPosLook) { this.detectionTime = System.currentTimeMillis(); this.lagDetected = true; this.rdBoostTimer.reset(); this.boostFactor = 6.0F; }  });

     this.motionUpdateEventListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) return;  if (event.getEra() != LemonClientEvent.Era.PRE) return;  if (System.currentTimeMillis() - this.detectionTime > 3182L) this.lagDetected = false;  if (event.stage == 1) this.lastDist = Math.sqrt((mc.field_71439_g.field_70165_t - mc.field_71439_g.field_70169_q) * (mc.field_71439_g.field_70165_t - mc.field_71439_g.field_70169_q) + (mc.field_71439_g.field_70161_v - mc.field_71439_g.field_70166_s) * (mc.field_71439_g.field_70161_v - mc.field_71439_g.field_70166_s));  });

     this.jumpEventListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) return;  if (!mc.field_71439_g.func_70090_H() && !mc.field_71439_g.func_180799_ab()) event.cancel();  });

     this.moveEventListener = new Listener<>(event -> {
           if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) {
             return;
           }
           if (!mc.field_71439_g.func_70090_H() && !mc.field_71439_g.func_180799_ab()) {
             if (mc.field_71439_g.field_71158_b.field_192832_b == 0.0D && mc.field_71439_g.field_71158_b.field_78902_a == 0.0D) {
               event.setX(0.0D);
               event.setZ(0.0D);
               event.setSpeed(0.0D);
               return;
             }
             if (mc.field_71439_g.field_70122_E) {
               this.stage = 2;
             }
             switch (this.stage) {
               case 0:
                 this.stage++;
                 this.lastDist = 0.0D;
                 break;

               case 3:
                 this.moveSpeed = this.lastDist - (((String)this.mode.getValue()).equals("Normal") ? 0.6896D : 0.795D) * (this.lastDist - getBaseMoveSpeed());
                 break;

               default:
                 if ((!mc.field_71441_e.func_184144_a((Entity)mc.field_71439_g, mc.field_71439_g.func_174813_aQ().func_72317_d(0.0D, mc.field_71439_g.field_70181_x, 0.0D)).isEmpty() || mc.field_71439_g.field_70124_G) && this.stage > 0)
                   this.stage = (mc.field_71439_g.field_191988_bg != 0.0F || mc.field_71439_g.field_70702_br != 0.0F) ? 1 : 0;
                 this.moveSpeed = this.lastDist - this.lastDist / 159.0D;
                 break;
             }
             if (((Boolean)this.boost.getValue()).booleanValue() && this.boostSpeed != 0.0D && MotionUtil.moving((EntityLivingBase)mc.field_71439_g)) {
               this.moveSpeed += this.boostSpeed;
               this.boostSpeed = 0.0D;
             }
             if (((Boolean)this.randomBoost.getValue()).booleanValue() && this.rdBoostTimer.passedMs(3500L) && !this.lagDetected && MotionUtil.moving((EntityLivingBase)mc.field_71439_g) && mc.field_71439_g.field_70122_E) {
               this.moveSpeed += this.moveSpeed / this.boostFactor;
               if (((Boolean)this.debug.getValue()).booleanValue())
                 MessageBus.sendClientPrefixMessage("RandomBoost", Notification.Type.INFO);
               this.boostFactor = 4.0F;
               this.rdBoostTimer.reset();
             }
             if (!mc.field_71474_y.field_74314_A.func_151470_d() && mc.field_71439_g.field_70122_E) {
               this.moveSpeed = getBaseMoveSpeed();
             } else {
               this.moveSpeed = Math.max(this.moveSpeed, getBaseMoveSpeed());
             }
             if (mc.field_71439_g.field_71158_b.field_192832_b != 0.0D && mc.field_71439_g.field_71158_b.field_78902_a != 0.0D) {
               mc.field_71439_g.field_71158_b.field_192832_b *= (float)Math.sin(0.7853981633974483D);
               mc.field_71439_g.field_71158_b.field_78902_a *= (float)Math.cos(0.7853981633974483D);
             }
             event.setX((mc.field_71439_g.field_71158_b.field_192832_b * this.moveSpeed * -Math.sin(Math.toRadians(mc.field_71439_g.field_70177_z)) + mc.field_71439_g.field_71158_b.field_78902_a * this.moveSpeed * Math.cos(Math.toRadians(mc.field_71439_g.field_70177_z))) * (((String)this.mode.getValue()).equals("Normal") ? 0.993D : 0.99D));
             event.setZ((mc.field_71439_g.field_71158_b.field_192832_b * this.moveSpeed * Math.cos(Math.toRadians(mc.field_71439_g.field_70177_z)) - mc.field_71439_g.field_71158_b.field_78902_a * this.moveSpeed * -Math.sin(Math.toRadians(mc.field_71439_g.field_70177_z))) * (((String)this.mode.getValue()).equals("Normal") ? 0.993D : 0.99D));
             this.stage++;
           }
         }); } public double boostSpeed; public int stage; private double lastDist; private double moveSpeed; @EventHandler private final Listener<PacketEvent.Receive> receiveListener; @EventHandler private final Listener<MotionUpdateEvent> motionUpdateEventListener; @EventHandler private final Listener<PlayerJumpEvent> jumpEventListener; @EventHandler
   private final Listener<PlayerMoveEvent> moveEventListener; public double getBaseMoveSpeed() { double result = 0.2873D;

     if (mc.field_71439_g.func_70660_b(MobEffects.field_76424_c) != null) {
       result += 0.2873D * (mc.field_71439_g.func_70660_b(MobEffects.field_76424_c).func_76458_c() + 1.0D) * 0.2D;
     }
     if (mc.field_71439_g.func_70660_b(MobEffects.field_76421_d) != null) {
       result -= 0.2873D * (mc.field_71439_g.func_70660_b(MobEffects.field_76421_d).func_76458_c() + 1.0D) * 0.15D;
     }
     return result; }

 }
