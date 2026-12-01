package com.lemonclient.client.module.modules.qwq;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.util.math.BlockPos;
import me.zero.alpine.listener.EventHandler;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.network.play.client.CPacketUseEntity;
 import net.minecraft.item.ItemStack;
 import net.minecraft.inventory.ClickType;
 import net.minecraft.entity.item.EntityEnderCrystal;
 import net.minecraft.entity.EntityLivingBase;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.event.events.RenderEvent;
 import com.lemonclient.api.event.events.OnUpdateWalkingPlayerEvent;
 import me.zero.alpine.listener.Listener;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.util.player.PredictUtil;
 import com.lemonclient.api.event.events.PacketEvent;
 import java.util.ArrayList;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import java.util.List;
 import com.lemonclient.api.util.misc.Timing;
 import com.lemonclient.api.setting.values.ColorSetting;
 import net.minecraft.util.math.Vec3i;
 import net.minecraft.util.math.Vec2f;
 import net.minecraft.util.math.RayTraceResult;
 import net.minecraft.util.SoundCategory;
 import net.minecraft.util.NonNullList;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.potion.PotionEffect;
 import net.minecraft.network.play.server.SPacketSpawnObject;
 import net.minecraft.network.play.server.SPacketSoundEffect;
 import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.play.client.CPacketConfirmTransaction;
 import net.minecraft.network.play.client.CPacketClickWindow;
 import net.minecraft.network.play.client.CPacketAnimation;
 import net.minecraft.network.Packet;
 import net.minecraft.item.Item;
 import net.minecraft.init.SoundEvents;
 import net.minecraft.init.MobEffects;
 import net.minecraft.init.Items;
 import net.minecraft.init.Blocks;
 import net.minecraft.client.entity.EntityPlayerSP;
 import net.minecraft.block.state.IBlockState;
 import net.minecraft.block.Block;
 import java.util.stream.Collectors;
 import java.util.Objects;
 import java.util.Comparator;
 import java.util.Collection;
 import java.util.Arrays;
 import com.lemonclient.mixin.mixins.accessor.AccessorCPacketUseEntity;
 import com.lemonclient.client.module.modules.dev.PistonAura;
 import com.lemonclient.client.module.modules.dev.OffHand;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.client.manager.managers.PlayerPacketManager;
 import com.lemonclient.api.util.world.combat.DamageUtil;
 import com.lemonclient.api.util.world.HoleUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.render.RenderUtil;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.player.PlayerPacket;
 import com.lemonclient.api.event.Phase;
 import com.lemonclient.api.util.player.RotationUtil;
 import com.lemonclient.api.util.player.MathUtil;
 import com.lemonclient.api.util.misc.CrystalUtil;

 @Declaration(name = "FacePlace", category = Category.qwq, priority = 999)
 public class FacePlace extends Module {
   public static Entity renderEnt;
   ModeSetting p;
   ModeSetting logic;
   IntegerSetting updateDelay;
   BooleanSetting place;
   BooleanSetting calc;
   BooleanSetting y256;
   IntegerSetting placeDelay;
   BooleanSetting explode;
   IntegerSetting hitDelay;
   BooleanSetting antiWeakness;
   BooleanSetting silentAntiWeak;
   BooleanSetting weakBypass;
   BooleanSetting packetWeak;
   BooleanSetting wall;
   BooleanSetting wallAI;
   IntegerSetting enemyRange;
   DoubleSetting placeRange;
   DoubleSetting placeWallRange;
   DoubleSetting breakRange;
   IntegerSetting breakMinDmg;
   DoubleSetting breakWallRange;
   DoubleSetting minDamage;
   DoubleSetting maxDamage;
   ModeSetting godMode;
   DoubleSetting maxSelfDMG;
   DoubleSetting balance;
   ModeSetting switchMode;
   BooleanSetting offhand;
   BooleanSetting switchBack;
   BooleanSetting bypass;
   DoubleSetting switchSpeed;
   BooleanSetting packetSwitch;
   BooleanSetting packet;
   BooleanSetting rotate;
   BooleanSetting placeRotate;
   BooleanSetting swing;
   BooleanSetting packetSwing;
   BooleanSetting crystalCheck;
   BooleanSetting highVersion;
   BooleanSetting PacketExplode;
   IntegerSetting PacketExplodeDelay;
   BooleanSetting ClientSide;
   BooleanSetting PredictHit;
   IntegerSetting PredictHitFactor;
   BooleanSetting target;
   BooleanSetting self;
   IntegerSetting tickPredict;
   BooleanSetting calculateYPredict;
   IntegerSetting startDecrease;
   IntegerSetting exponentStartDecrease;
   IntegerSetting decreaseY;
   IntegerSetting exponentDecreaseY;
   BooleanSetting splitXZ;

   public FacePlace() {
     this.p = registerMode("Page", Arrays.asList(new String[] { "General", "Combat", "Predict", "Dev", "Render" }), "General");

     this.logic = registerMode("Logic", Arrays.asList(new String[] { "PlaceBreak", "BreakPlace" }), "BreakPlace", () -> Boolean.valueOf(((String)this.p.getValue()).equals("General")));
     this.updateDelay = registerInteger("UpdateDelay", 25, 0, 1000, () -> Boolean.valueOf(((String)this.p.getValue()).equals("General")));
     this.place = registerBoolean("Place", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("General")));
     this.calc = registerBoolean("CalcHitVec", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("General")));
     this.y256 = registerBoolean("Y256", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("General")));
     this.placeDelay = registerInteger("PlaceDelay", 25, 0, 1000, () -> Boolean.valueOf((((Boolean)this.place.getValue()).booleanValue() && ((String)this.p.getValue()).equals("General"))));
     this.explode = registerBoolean("Explode", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("General")));
     this.hitDelay = registerInteger("HitDelay", 25, 0, 1000, () -> Boolean.valueOf((((Boolean)this.explode.getValue()).booleanValue() && ((String)this.p.getValue()).equals("General"))));
     this.antiWeakness = registerBoolean("AntiWeakness", false, () -> Boolean.valueOf((((Boolean)this.explode.getValue()).booleanValue() && ((String)this.p.getValue()).equals("General"))));
     this.silentAntiWeak = registerBoolean("SilentAntiWeakness", false, () -> Boolean.valueOf((((Boolean)this.antiWeakness.getValue()).booleanValue() && ((String)this.p.getValue()).equals("General"))));
     this.weakBypass = registerBoolean("BypassSilent", false, () -> Boolean.valueOf((((Boolean)this.antiWeakness.getValue()).booleanValue() && ((Boolean)this.silentAntiWeak.getValue()).booleanValue() && ((String)this.p.getValue()).equals("General"))));
     this.packetWeak = registerBoolean("PacketSwitch", false, () -> Boolean.valueOf((((Boolean)this.antiWeakness.getValue()).booleanValue() && ((Boolean)this.silentAntiWeak.getValue()).booleanValue() && !((Boolean)this.weakBypass.getValue()).booleanValue() && ((String)this.p.getValue()).equals("General"))));
     this.wall = registerBoolean("Wall", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("General")));
     this.wallAI = registerBoolean("WallAI", true, () -> Boolean.valueOf((((Boolean)this.wall.getValue()).booleanValue() && ((String)this.p.getValue()).equals("General"))));
     this.enemyRange = registerInteger("EnemyRange", 7, 1, 16, () -> Boolean.valueOf(((String)this.p.getValue()).equals("General")));
     this.placeRange = registerDouble("PlaceRange", 5.5D, 0.0D, 6.0D, () -> Boolean.valueOf((((Boolean)this.place.getValue()).booleanValue() && ((String)this.p.getValue()).equals("General"))));
     this.placeWallRange = registerDouble("PlaceWallRange", 3.0D, 0.1D, 6.0D, () -> Boolean.valueOf((!((Boolean)this.wallAI.getValue()).booleanValue() && ((String)this.p.getValue()).equals("General"))));
     this.breakRange = registerDouble("BreakRange", 5.5D, 0.0D, 6.0D, () -> Boolean.valueOf((((Boolean)this.explode.getValue()).booleanValue() && ((String)this.p.getValue()).equals("General"))));
     this.breakMinDmg = registerInteger("BreakMinDmg", 2, 0, 36, () -> Boolean.valueOf((((Boolean)this.explode.getValue()).booleanValue() && ((String)this.p.getValue()).equals("General"))));
     this.breakWallRange = registerDouble("BreakWallRange", 3.0D, 0.1D, 6.0D, () -> Boolean.valueOf(((String)this.p.getValue()).equals("General")));
     this.minDamage = registerDouble("MinDmg", 4.0D, 0.0D, 36.0D, () -> Boolean.valueOf(((String)this.p.getValue()).equals("General")));
     this.maxDamage = registerDouble("MaxDmg", 12.0D, 0.0D, 36.0D, () -> Boolean.valueOf(((String)this.p.getValue()).equals("General")));
     this.godMode = registerMode("SelfDamage", Arrays.asList(new String[] { "Auto", "GodMode", "NoGodMode" }), "Auto", () -> Boolean.valueOf(((String)this.p.getValue()).equals("General")));
     this.maxSelfDMG = registerDouble("MaxSelfDmg", 12.0D, 0.0D, 36.0D, () -> Boolean.valueOf((((String)this.p.getValue()).equals("General") && !((String)this.godMode.getValue()).equals("GodMode"))));
     this.balance = registerDouble("HealthBalance", 1.5D, 0.0D, 10.0D, () -> Boolean.valueOf((((String)this.p.getValue()).equals("General") && !((String)this.godMode.getValue()).equals("GodMode"))));

     this.switchMode = registerMode("SwitchMode", Arrays.asList(new String[] { "AutoSwitch", "Off" }), "Off", () -> Boolean.valueOf(((String)this.p.getValue()).equals("Combat")));
     this.offhand = registerBoolean("Offhand", false, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Combat") && ((String)this.switchMode.getValue()).equals("AutoSwitch"))));
     this.switchBack = registerBoolean("SwitchBack", true, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Combat") && ((String)this.switchMode.getValue()).equals("AutoSwitch") && !((Boolean)this.offhand.getValue()).booleanValue())));
     this.bypass = registerBoolean("Bypass", false, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Combat") && ((String)this.switchMode.getValue()).equals("AutoSwitch") && !((Boolean)this.offhand.getValue()).booleanValue() && ((Boolean)this.switchBack.getValue()).booleanValue())));
     this.switchSpeed = registerDouble("SwitchSpeed", 10.0D, 0.1D, 20.0D, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Combat") && ((String)this.switchMode.getValue()).equals("AutoSwitch") && !((Boolean)this.offhand.getValue()).booleanValue() && ((Boolean)this.switchBack.getValue()).booleanValue() && ((Boolean)this.bypass.getValue()).booleanValue())));
     this.packetSwitch = registerBoolean("PacketSwitch", false, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Combat") && !((Boolean)this.offhand.getValue()).booleanValue() && ((Boolean)this.switchBack.getValue()).booleanValue() && !((Boolean)this.bypass.getValue()).booleanValue())));
     this.packet = registerBoolean("PacketCrystal", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Combat")));
     this.rotate = registerBoolean("Rotate", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Combat")));
     this.placeRotate = registerBoolean("PlaceRotate", true, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Combat") && ((Boolean)this.rotate.getValue()).booleanValue())));
     this.swing = registerBoolean("Swing", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Combat")));
     this.packetSwing = registerBoolean("PacketSwing", false, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Combat") && ((Boolean)this.swing.getValue()).booleanValue())));
     this.crystalCheck = registerBoolean("CrystalCheck", false, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Combat")));
     this.highVersion = registerBoolean("1.13Place", false, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Combat")));
     this.PacketExplode = registerBoolean("PacketExplode", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Combat")));
     this.PacketExplodeDelay = registerInteger("PacketExplodeDelay", 45, 0, 500, () -> Boolean.valueOf((((Boolean)this.PacketExplode.getValue()).booleanValue() && ((String)this.p.getValue()).equals("Combat"))));
     this.ClientSide = registerBoolean("ClientSide", false, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Combat")));
     this.PredictHit = registerBoolean("PredictHit", false, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Combat")));
     this.PredictHitFactor = registerInteger("PredictHitFactor", 2, 1, 20, () -> Boolean.valueOf((((Boolean)this.PredictHit.getValue()).booleanValue() && ((String)this.p.getValue()).equals("Combat"))));

     this.target = registerBoolean("Target", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Predict")));
     this.self = registerBoolean("Self", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Predict")));
     this.tickPredict = registerInteger("TickPredict", 8, 0, 30, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Predict")));
     this.calculateYPredict = registerBoolean("CalculateYPredict", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Predict")));
     this.startDecrease = registerInteger("StartDecrease", 39, 0, 200, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Predict") && ((Boolean)this.calculateYPredict.getValue()).booleanValue())));
     this.exponentStartDecrease = registerInteger("ExponentStart", 2, 1, 5, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Predict") && ((Boolean)this.calculateYPredict.getValue()).booleanValue())));
     this.decreaseY = registerInteger("DecreaseY", 2, 1, 5, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Predict") && ((Boolean)this.calculateYPredict.getValue()).booleanValue())));
     this.exponentDecreaseY = registerInteger("ExponentDecreaseY", 1, 1, 3, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Predict") && ((Boolean)this.calculateYPredict.getValue()).booleanValue())));
     this.splitXZ = registerBoolean("SplitXZ", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Predict")));
     this.manualOutHole = registerBoolean("ManualOutHole", false, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Predict")));
     this.aboveHoleManual = registerBoolean("AboveHoleManual", false, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Predict") && ((Boolean)this.manualOutHole.getValue()).booleanValue())));
     this.stairPredict = registerBoolean("StairPredict", false, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Predict")));
     this.nStair = registerInteger("NStair", 2, 1, 4, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Predict") && ((Boolean)this.stairPredict.getValue()).booleanValue())));
     this.speedActivationStair = registerDouble("SpeedActivationStair", 0.11D, 0.0D, 1.0D, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Predict") && ((Boolean)this.stairPredict.getValue()).booleanValue())));

     this.onlyInHole = registerBoolean("InHole Only", false, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Dev")));
     this.sword = registerBoolean("Pause While Swording", false, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Dev")));
     this.pause = registerBoolean("PausePistonAura", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Dev")));
     this.eat = registerBoolean("WhileEating", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Dev")));

     this.mode = registerMode("Mode", Arrays.asList(new String[] { "Solid", "Both", "Outline" }), "Full", () -> Boolean.valueOf(((String)this.p.getValue()).equals("Render")));
     this.showDamage = registerBoolean("ShowDamage", false, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Render")));
     this.flat = registerBoolean("Flat", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Render")));
     this.color = registerColor("Color", new GSColor(255, 255, 255), () -> Boolean.valueOf(((String)this.p.getValue()).equals("Render")));
     this.alpha = registerInteger("Alpha", 50, 0, 255, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Render")));
     this.outAlpha = registerInteger("OutlineAlpha", 125, 0, 255, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Render")));
     this.move = registerBoolean("Move", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Render")));
     this.movingSpeed = registerDouble("MovingSpeed", 0.1D, 0.01D, 0.5D, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Render") && ((Boolean)this.move.getValue()).booleanValue())));
     this.reset = registerBoolean("Reset", true, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Render") && ((Boolean)this.move.getValue()).booleanValue())));
     this.fade = registerBoolean("Fade", true, () -> Boolean.valueOf(((String)this.p.getValue()).equals("Render")));
     this.fadeAlpha = registerInteger("FadeAlpha", 50, 0, 255, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Render") && ((Boolean)this.fade.getValue()).booleanValue())));
     this.fadeOutAlpha = registerInteger("FadeOutlineAlpha", 125, 0, 255, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Render") && ((Boolean)this.fade.getValue()).booleanValue())));
     this.lifeTime = registerInteger("LifeTime", 3000, 0, 5000, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Render") && ((Boolean)this.fade.getValue()).booleanValue())));
     this.scale = registerBoolean("BoxScale", true, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Render") && (((Boolean)this.move.getValue()).booleanValue() || ((Boolean)this.fade.getValue()).booleanValue()))));
     this.growSpeed = registerDouble("BoxGrowSpeed", 0.1D, 0.01D, 0.5D, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Render") && this.scale.isVisible() && ((Boolean)this.scale.getValue()).booleanValue())));
     this.reduceSpeed = registerDouble("BoxReduceSpeed", 0.1D, 0.01D, 0.5D, () -> Boolean.valueOf((((String)this.p.getValue()).equals("Render") && this.scale.isVisible() && ((Boolean)this.scale.getValue()).booleanValue())));
     this.managerRenderBlocks = new managerClassRenderBlocks();

     this.shorts = new ArrayList<>();
     this.PacketExplodeTimer = new Timing();
     this.ExplodeTimer = new Timing();
     this.UpdateTimer = new Timing();
     this.PlaceTimer = new Timing();
     this.CalcTimer = new Timing();

     this.movingPlaceNow = new Vec3d(-1.0D, -1.0D, -1.0D);
     this.lastBestPlace = null;

     this.ShouldInfoLastBreak = false;
     this.afterAttacking = false;
     this.canPredictHit = false;

     this.lastEntityID = -1;
     this.placements = 0;
     this.StuckTimes = 0;

     this.size = -1.0D;

     this.timer = new Timing();

     this.onUpdateWalkingPlayerEventListener = new Listener<>(event -> { if (event.getPhase() != Phase.PRE || this.lastHitVec == null || !((Boolean)this.rotate.getValue()).booleanValue()) return;  PlayerPacket packet = new PlayerPacket(this, RotationUtil.getRotationTo(this.lastHitVec)); PlayerPacketManager.INSTANCE.addPacket(packet); });

     this.sendListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) return;  if (event.getPacket() instanceof CPacketConfirmTransaction) { short id = ((CPacketConfirmTransaction)event.getPacket()).func_149533_d(); if (this.shorts.contains(Short.valueOf(id))) event.cancel();  }  if (((Boolean)this.rotate.getValue()).booleanValue() && this.lastHitVec != null) { Vec2f vec = RotationUtil.getRotationTo(this.lastHitVec); if (event.getPacket() instanceof CPacketPlayer.Rotation) { ((CPacketPlayer.Rotation)event.getPacket()).field_149476_e = vec.field_189982_i; ((CPacketPlayer.Rotation)event.getPacket()).field_149473_f = vec.field_189983_j; }  if (event.getPacket() instanceof CPacketPlayer.PositionRotation) { ((CPacketPlayer.PositionRotation)event.getPacket()).field_149476_e = vec.field_189982_i; ((CPacketPlayer.PositionRotation)event.getPacket()).field_149473_f = vec.field_189983_j; }  }  });

     this.receiveListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) return;  if (event.getPacket() instanceof SPacketSpawnObject) { SPacketSpawnObject packet = (SPacketSpawnObject)event.getPacket(); if (((Boolean)this.PredictHit.getValue()).booleanValue()) for (Entity e : mc.field_71441_e.field_72996_f) { if ((e instanceof net.minecraft.entity.item.EntityItem || e instanceof net.minecraft.entity.projectile.EntityArrow || e instanceof net.minecraft.entity.item.EntityEnderPearl || e instanceof net.minecraft.entity.projectile.EntitySnowball || e instanceof net.minecraft.entity.projectile.EntityEgg) && e.func_70011_f(packet.func_186880_c(), packet.func_186882_d(), packet.func_186881_e()) <= 6.0D) { this.lastEntityID = -1; this.canPredictHit = false; event.cancel(); }  }   if (packet.func_148993_l() == 51) { this.lastEntityID = packet.func_149001_c(); EntityEnderCrystal crystal = (EntityEnderCrystal)mc.field_71441_e.func_73045_a(this.lastEntityID); if (crystal != null && ((Boolean)this.PacketExplode.getValue()).booleanValue() && this.PacketExplodeTimer.passedMs(((Integer)this.PacketExplodeDelay.getValue()).intValue()) && ((Boolean)this.explode.getValue()).booleanValue() && this.lastCrystal != null && renderEnt != null) { if (((Boolean)this.wall.getValue()).booleanValue() && mc.field_71439_g.func_70032_d((Entity)this.lastCrystal) > ((Double)this.breakWallRange.getValue()).doubleValue() && !CrystalUtil.canSeePos(new BlockPos(this.lastCrystal.func_174791_d()))) return;  if (canHitCrystal(crystal)) { PacketExplode(this.lastEntityID); this.PacketExplodeTimer.reset(); }  }  }  }  if (event.getPacket() instanceof SPacketSoundEffect) { SPacketSoundEffect packet = (SPacketSoundEffect)event.getPacket(); if (packet.func_186978_a().equals(SoundEvents.field_187601_be) || packet.func_186978_a().equals(SoundEvents.field_187635_cQ)) this.canPredictHit = false;  if (packet.func_186978_a().equals(SoundEvents.field_191263_gW)) for (EntityPlayer entity : mc.field_71441_e.field_73010_i) renderEnt = (Entity)entity;   if (packet.func_186977_b() == SoundCategory.BLOCKS && packet.func_186978_a() == SoundEvents.field_187539_bB && this.render != null) { this.ShouldInfoLastBreak = true; for (Entity e : new ArrayList<Entity>(mc.field_71441_e.field_72996_f)) { if (e instanceof EntityEnderCrystal && e.func_70011_f(packet.func_149207_d(), packet.func_149211_e(), packet.func_149210_f()) <= 6.0D) e.func_70106_y();  }  }  }  });
   }
   BooleanSetting manualOutHole; BooleanSetting aboveHoleManual; BooleanSetting stairPredict; IntegerSetting nStair; DoubleSetting speedActivationStair; BooleanSetting onlyInHole; BooleanSetting sword; BooleanSetting pause; BooleanSetting eat; ModeSetting mode; BooleanSetting showDamage; BooleanSetting flat; ColorSetting color; IntegerSetting alpha; IntegerSetting outAlpha; BooleanSetting move; DoubleSetting movingSpeed; BooleanSetting reset; BooleanSetting fade; IntegerSetting fadeAlpha; IntegerSetting fadeOutAlpha; IntegerSetting lifeTime; BooleanSetting scale; DoubleSetting growSpeed; DoubleSetting reduceSpeed; managerClassRenderBlocks managerRenderBlocks; PredictUtil.PredictSettings settings; List<Short> shorts; Timing PacketExplodeTimer; Timing ExplodeTimer; Timing UpdateTimer; Timing PlaceTimer; Timing CalcTimer; EntityEnderCrystal lastCrystal; Vec3d movingPlaceNow; BlockPos lastBestPlace; BlockPos render; BlockPos webPos; boolean ShouldInfoLastBreak; boolean afterAttacking; boolean canPredictHit; boolean calculated; int lastEntityID; int placements; int StuckTimes; int crystalSlot; double size; float damage; Vec3d lastHitVec; Timing timer; @EventHandler
   private final Listener<OnUpdateWalkingPlayerEvent> onUpdateWalkingPlayerEventListener; @EventHandler
   private final Listener<PacketEvent.Send> sendListener; @EventHandler
   private final Listener<PacketEvent.Receive> receiveListener; boolean tryCalc; BlockPos blockPos;
   public ItemStack windowClick(int windowId, int slotId, int mouseButton, ClickType type, EntityPlayer player, short id) {
     ItemStack itemstack = player.field_71070_bA.func_184996_a(slotId, mouseButton, type, player);
     mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketClickWindow(windowId, slotId, mouseButton, type, itemstack, id));
     return itemstack;
   }
   private void switchTo(int slot, boolean bypass, boolean shouldSwitch, boolean back, Runnable runnable) {
     int oldslot = mc.field_71439_g.field_71071_by.field_70461_c;
     if (!shouldSwitch || slot < 0 || slot == oldslot) {
       runnable.run();
       return;
     }
     if (bypass) {
       if (this.timer.passedMs((long)(1000.0D / ((Double)this.switchSpeed.getValue()).doubleValue()))) {
         this.timer.reset();
         ItemStack itemStack = mc.field_71439_g.field_71071_by.func_70301_a(slot);
         if (slot < 9)
           slot += 36;
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketClickWindow(0, slot, oldslot, ClickType.SWAP, ItemStack.field_190927_a, mc.field_71439_g.field_71069_bz.func_75136_a(mc.field_71439_g.field_71071_by)));
         runnable.run();
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketClickWindow(0, slot, oldslot, ClickType.SWAP, itemStack, mc.field_71439_g.field_71069_bz.func_75136_a(mc.field_71439_g.field_71071_by)));
       }
     } else if (slot < 9) {
       boolean packetSwitch = (back && ((Boolean)this.packetSwitch.getValue()).booleanValue());
       if (packetSwitch) {
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot));
       } else {
         mc.field_71439_g.field_71071_by.field_70461_c = slot;
       }
       runnable.run();
       if (back)
         if (packetSwitch) {
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(oldslot));
         } else {
           mc.field_71439_g.field_71071_by.field_70461_c = oldslot;
         }
     }
   }
   public static double getDistance(BlockPos blockPos, double n, double n2, double n3) {
     double n4 = blockPos.func_177958_n() - n;
     double n5 = blockPos.func_177956_o() - n2;
     double n6 = blockPos.func_177952_p() - n3;
     return Math.sqrt(n4 * n4 + n5 * n5 + n6 * n6);
   }

   public static double getRange(Vec3d a, double x, double y, double z) {
     double xl = a.field_72450_a - x;
     double yl = a.field_72448_b - y;
     double zl = a.field_72449_c - z;
     return Math.sqrt(xl * xl + yl * yl + zl * zl);
   }

   public void onTick() {
     if (!this.tryCalc)
       return;  if (this.UpdateTimer.passedMs(((Integer)this.updateDelay.getValue()).intValue())) {
       CrystalTarget crystalTarget = Calc();
       renderEnt = crystalTarget.target;
       this.render = crystalTarget.blockPos;
       this.damage = (float)crystalTarget.dmg;

       if (renderEnt == null || this.render == null) {
         if (((Boolean)this.reset.getValue()).booleanValue()) {
           this.lastBestPlace = null;
         }
         this.damage = 0.0F;
         this.render = null;
         switchOffhand(false);
         pausePA(false);
         this.lastHitVec = null;
         return;
       }
       if (renderEnt instanceof EntityPlayer) AutoEz.INSTANCE.addTargetedPlayer(renderEnt.func_70005_c_());
       this.UpdateTimer.reset();
     }
   }

   public void fast() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) {
       return;
     }
     this.managerRenderBlocks.update(((Integer)this.lifeTime.getValue()).intValue());
     if (((Boolean)this.sword.getValue()).booleanValue() && mc.field_71439_g.func_184614_ca().func_77973_b() instanceof net.minecraft.item.ItemSword)
       return;
     if (this.CalcTimer.passedMs(1000L)) {
       this.CalcTimer.reset();
       this.calculated = true;
     }

     this.crystalSlot = getItemHotbar();
     if (this.crystalSlot == -1 && (!((Boolean)this.offhand.getValue()).booleanValue() || !((String)this.switchMode.getValue()).equals("AutoSwitch")) && mc.field_71439_g.func_184592_cb().func_77973_b() != Items.field_185158_cP) {
       if (((Boolean)this.reset.getValue()).booleanValue()) {
         this.lastBestPlace = null;
       }
       this.damage = 0.0F;
       renderEnt = null;
       this.render = null;
       switchOffhand(false);
       pausePA(false);
       this.lastHitVec = null;
       this.tryCalc = false;

       return;
     }
     this.tryCalc = true;

     if (renderEnt == null || this.render == null)
       return;
     if (!((Boolean)this.eat.getValue()).booleanValue() && EntityUtil.isEating()) {
       this.lastHitVec = null;

       return;
     }
     if (((String)this.logic.getValue()).equals("BreakPlace")) {
       explode();
       place(((Boolean)this.crystalCheck.getValue()).booleanValue());
     } else {
       place(((Boolean)this.crystalCheck.getValue()).booleanValue());
       explode();
     }
   }

   public void explode() {
     if (this.damage == 0.0F)
       return;
     EntityEnderCrystal crystal = mc.field_71441_e.field_72996_f.stream().filter(e -> (e instanceof EntityEnderCrystal && !e.field_70128_L && canHitCrystal((EntityEnderCrystal)e))).map(e -> (EntityEnderCrystal)e).min(Comparator.comparing(e -> Float.valueOf(mc.field_71439_g.func_70032_d((Entity)e)))).orElse(null);
     if (mc.field_71439_g != null && crystal != null && renderEnt != null) {
       if (((Boolean)this.explode.getValue()).booleanValue() && mc.field_71439_g.func_70032_d((Entity)crystal) <= ((Double)this.breakRange.getValue()).doubleValue()) {
         this.lastCrystal = crystal;
         if (!mc.field_71439_g.func_70685_l((Entity)crystal)) {
           this.afterAttacking = false;
           this.StuckTimes++;
         }

         if (mc.field_71439_g.func_70685_l((Entity)crystal) || (mc.field_71439_g.func_70032_d((Entity)crystal) < ((Double)this.breakWallRange.getValue()).doubleValue() && ((Boolean)this.wall.getValue()).booleanValue())) {
           if (this.StuckTimes > 0) {
             this.StuckTimes = 0;
           }
           this.lastHitVec = new Vec3d(crystal.field_70165_t, crystal.field_70163_u, crystal.field_70161_v);
           ExplodeCrystal((Entity)this.lastCrystal);
           this.afterAttacking = true;
         }
       }

       if (((Boolean)this.ClientSide.getValue()).booleanValue()) {
         for (Entity o : mc.field_71441_e.func_72910_y()) {
           if (o instanceof EntityEnderCrystal && o.func_70011_f(o.field_70165_t, o.field_70163_u, o.field_70161_v) <= 6.0D) {
             o.func_70106_y();
           }
         }
         mc.field_71441_e.func_73022_a();
       }
     }
   }

   private boolean in(int number, int floor, int ceil) {
     return (number >= floor && number <= ceil);
   }

   private boolean crystalPlaceBoxIntersectsCrystalBox(BlockPos placePos, Double x, Double y, Double z) {
     return (in(x.intValue() - placePos.field_177960_b, 0, 2) &&
       in(y.intValue() - placePos.field_177962_a, -1, 1) &&
       in(z.intValue() - placePos.field_177961_c, -1, 1));
   }

   private void place(boolean check) {
     if (((Boolean)this.place.getValue()).booleanValue() && this.render != null) {

       boolean useOffhand = (mc.field_71439_g.func_184592_cb().func_77973_b() == Items.field_185158_cP);
       if (mc.field_71439_g.field_71071_by.field_70461_c != this.crystalSlot && !useOffhand)
         if (((String)this.switchMode.getValue()).equals("AutoSwitch")) {
           if (((Boolean)this.offhand.getValue()).booleanValue()) {
             switchOffhand(true);
             return;
           }
         } else {
           return;
         }
       pausePA(((Boolean)this.pause.getValue()).booleanValue());

       if (this.PlaceTimer.passedMs(((Integer)this.placeDelay.getValue()).intValue())) {
         boolean detected = true;
         for (Entity entity : new ArrayList<Entity>(mc.field_71441_e.field_72996_f)) {
           if (entity instanceof EntityEnderCrystal &&
             !entity.field_70128_L &&
             crystalPlaceBoxIntersectsCrystalBox(this.render, Double.valueOf(entity.field_70165_t), Double.valueOf(entity.field_70163_u), Double.valueOf(entity.field_70161_v))) {
             detected = false;
           }
         }
         if (detected || !check) {
           EnumHand hand = useOffhand ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND;
           EnumFacing facing = (((Boolean)this.y256.getValue()).booleanValue() && this.render.func_177956_o() == 255) ? EnumFacing.DOWN : EnumFacing.UP;
           if (((Boolean)this.calc.getValue()).booleanValue()) {
             RayTraceResult result = mc.field_71441_e.func_72933_a(new Vec3d(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + mc.field_71439_g.func_70047_e(), mc.field_71439_g.field_70161_v), new Vec3d(this.render.func_177958_n() + 0.5D, this.render.func_177956_o() + 0.5D, this.render.func_177952_p() + 0.5D));
             if (result != null && result.field_178784_b != null) facing = result.field_178784_b;
           }
           EnumFacing opposite = facing.func_176734_d();
           Vec3d vec = (new Vec3d((Vec3i)this.render)).func_72441_c(0.5D, 0.5D, 0.5D).func_178787_e(new Vec3d(opposite.func_176730_m()));
           this.lastHitVec = ((Boolean)this.placeRotate.getValue()).booleanValue() ? vec : new Vec3d(this.render.field_177962_a + 0.5D, (this.render.field_177960_b + 1), this.render.field_177961_c + 0.5D);

           EnumFacing finalFacing = facing;
           switchTo(this.crystalSlot, findInventory(), (!useOffhand && ((String)this.switchMode.getValue()).equals("AutoSwitch")), ((Boolean)this.switchBack.getValue()).booleanValue(), () -> { if (((Boolean)this.packet.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerTryUseItemOnBlock(this.render, finalFacing, hand, 0.0F, 0.0F, 0.0F)); }
                 else
                 { mc.field_71442_b.func_187099_a(mc.field_71439_g, mc.field_71441_e, this.render, finalFacing, vec, hand); }

               }); if (((Boolean)this.swing.getValue()).booleanValue())
             if (((Boolean)this.packetSwing.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketAnimation(hand)); }
             else { mc.field_71439_g.func_184609_a(hand); }

           this.placements++;
           this.PlaceTimer.reset();
         }
       }

       if (((Boolean)this.PredictHit.getValue()).booleanValue() && renderEnt != null && DamageUtil.calculateCrystalDamage((EntityLivingBase)renderEnt, this.render.field_177962_a + 0.5D, (this.render.field_177960_b + 1), this.render.field_177961_c + 0.5D) > ((Integer)this.breakMinDmg.getValue()).intValue())
         try {
           if (renderEnt.field_70128_L || !this.canPredictHit || !mc.field_71439_g.func_70685_l((Entity)this.lastCrystal)) {
             this.PlaceTimer.reset();
             return;
           }
           if (((Boolean)this.wall.getValue()).booleanValue() && mc.field_71439_g.func_70032_d((Entity)this.lastCrystal) > ((Double)this.breakWallRange.getValue()).doubleValue() && !CrystalUtil.canSeePos(new BlockPos(this.lastCrystal.func_174791_d())))
             return;
           if ((mc.field_71439_g.func_110143_aJ() + mc.field_71439_g.func_110139_bj()) > ((Double)this.maxSelfDMG.getValue()).doubleValue() && this.lastEntityID != -1 && this.lastCrystal != null && this.canPredictHit) {
             for (int i = 0; i < ((Integer)this.PredictHitFactor.getValue()).intValue(); i++) {
               PacketExplode(this.lastEntityID + i + 2);
             }
           }
         } catch (Exception exception) {}
     }
   }

   public CrystalTarget Calc() {
     EntityPlayer entityPlayer1 = null;
     List<BlockPos> default_blocks;
     List<EntityLivingBase> entities = getEntities();
     double damage = 0.0D;
     EntityLivingBase renderEnt = null;
     BlockPos render = null;
     BlockPos setToAir = null;
     IBlockState state = null;

     if (((Boolean)this.wall.getValue()).booleanValue() && ((Boolean)this.wallAI.getValue()).booleanValue())
     { double TempRange = ((Double)this.placeRange.getValue()).doubleValue();
       double temp2 = TempRange - this.StuckTimes * 0.5D;
       if (this.StuckTimes > 0) {
         TempRange = ((Double)this.placeRange.getValue()).doubleValue();
         if (temp2 > ((Double)this.placeWallRange.getValue()).doubleValue()) {
           TempRange = temp2;
         } else if (((Double)this.placeWallRange.getValue()).doubleValue() < ((Double)this.placeRange.getValue()).doubleValue()) {
           TempRange = 3.0D;
         }
       }
       default_blocks = renditions(TempRange); }
     else { default_blocks = renditions(((Double)this.placeRange.getValue()).doubleValue()); }
      this.settings = new PredictUtil.PredictSettings(((Integer)this.tickPredict.getValue()).intValue(), ((Boolean)this.calculateYPredict.getValue()).booleanValue(), ((Integer)this.startDecrease.getValue()).intValue(), ((Integer)this.exponentStartDecrease.getValue()).intValue(), ((Integer)this.decreaseY.getValue()).intValue(), ((Integer)this.exponentDecreaseY.getValue()).intValue(), ((Boolean)this.splitXZ.getValue()).booleanValue(), ((Boolean)this.manualOutHole.getValue()).booleanValue(), ((Boolean)this.aboveHoleManual.getValue()).booleanValue(), ((Boolean)this.stairPredict.getValue()).booleanValue(), ((Integer)this.nStair.getValue()).intValue(), ((Double)this.speedActivationStair.getValue()).doubleValue());
     EntityPlayerSP entityPlayerSP = mc.field_71439_g;
     EntityPlayer entityPlayer2 = ((Boolean)this.self.getValue()).booleanValue() ? PredictUtil.predictPlayer((EntityLivingBase)entityPlayerSP, this.settings) : (EntityPlayer)entityPlayerSP;
     for (EntityLivingBase entity2 : entities) {
       EntityPlayer entityPlayer = (EntityPlayer)entity2; if (entity2.func_110143_aJ() <= 0.0F || entity2.field_70128_L || (((Boolean)this.onlyInHole.getValue()).booleanValue() && !HoleUtil.isInHole((Entity)entity2, false, false, false))) {
         continue;
       }
       if (((Boolean)this.target.getValue()).booleanValue()) entityPlayer = PredictUtil.predictPlayer(entity2, this.settings);
       BlockPos playerPos = new BlockPos(entityPlayer.func_174791_d());
       Block web = mc.field_71441_e.func_180495_p(playerPos).func_177230_c();
       if (web == Blocks.field_150321_G) {
         setToAir = playerPos;
         state = mc.field_71441_e.func_180495_p(playerPos);
         mc.field_71441_e.func_175698_g(playerPos);
       }
       BlockPos vec = new BlockPos(((EntityLivingBase)entityPlayer).field_70165_t, ((EntityLivingBase)entityPlayer).field_70163_u, ((EntityLivingBase)entityPlayer).field_70161_v);
       Vec3d doubleTargetPos = new Vec3d((Vec3i)vec);
       List<BlockPos> legBlocks = findLegBlocks(doubleTargetPos);
       this.canPredictHit = (((!((Boolean)this.PredictHit.getValue()).booleanValue() || !entityPlayer.func_184614_ca().func_77973_b().equals(Items.field_151062_by)) && !entityPlayer.func_184592_cb().func_77973_b().equals(Items.field_151062_by)) || !ModuleManager.getModule("AutoMend").isEnabled());
       legBlocks.addAll(default_blocks);
       for (BlockPos blockPos : legBlocks) {
         if (intersectsWithEntity(blockPos.func_177984_a()) || intersectsWithEntity(blockPos.func_177981_b(2)))
           continue;  double d = DamageUtil.calculateCrystalDamage((EntityLivingBase)entityPlayer, blockPos.func_177958_n() + 0.5D, (blockPos.func_177956_o() + 1), blockPos.func_177952_p() + 0.5D);
         if (d > ((Double)this.maxDamage.getValue()).doubleValue()) return new CrystalTarget(null, (Entity)PlayerUtil.getNearestPlayer(((Integer)this.enemyRange.getValue()).intValue()), 0.0D);
         if (blockPos.equals(vec) ||
           d < damage ||
           entityPlayer.func_174818_b(blockPos) >= (((Integer)this.enemyRange.getValue()).intValue() * ((Integer)this.enemyRange.getValue()).intValue()) ||
           mc.field_71439_g.func_70011_f(blockPos.func_177958_n(), blockPos.func_177956_o(), blockPos.func_177952_p()) > ((Double)this.placeRange.getValue()).doubleValue() ||
           d < ((Double)this.minDamage.getValue()).doubleValue())
           continue;
         float healthTarget = entityPlayer.func_110143_aJ() + entityPlayer.func_110139_bj();
         float healthSelf = mc.field_71439_g.func_110143_aJ() + mc.field_71439_g.func_110139_bj();
         double self = DamageUtil.calculateCrystalDamage((EntityLivingBase)entityPlayer2, blockPos.func_177958_n() + 0.5D, (blockPos.func_177956_o() + 1), blockPos.func_177952_p() + 0.5D);
         switch ((String)this.godMode.getValue()) {
           case "GodMode":
             self = 0.0D;
             break;

           case "Auto":
             if (mc.field_71439_g.func_184812_l_()) {
               self = 0.0D;
             }
             break;
         }
         if ((self > d && d < healthTarget) || (
           self != 0.0D && self + ((Double)this.balance.getValue()).doubleValue() > healthSelf) || (
           self != 0.0D && self + ((Double)this.balance.getValue()).doubleValue() > ((Double)this.maxSelfDMG.getValue()).doubleValue()) || (
           !((Boolean)this.wall.getValue()).booleanValue() &&
           !CrystalUtil.canSeePos(blockPos) &&
           getDistance(blockPos, mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u, mc.field_71439_g.field_70161_v) > ((Double)this.placeWallRange.getValue()).doubleValue())) {
           continue;
         }
         damage = d;
         render = blockPos;
         entityPlayer1 = entityPlayer;
       }
       if (setToAir != null) {
         mc.field_71441_e.func_175656_a(setToAir, state);
         this.webPos = render;
       }

       if (entityPlayer1 != null) {
         break;
       }
     }
     if (entityPlayer1 == null) entityPlayer1 = PlayerUtil.getNearestPlayer(((Integer)this.enemyRange.getValue()).intValue());
     return new CrystalTarget(render, (Entity)entityPlayer1, damage);
   }

   private void switchOffhand(boolean value) {
     if (ModuleManager.isModuleEnabled(OffHand.class)) OffHand.INSTANCE.autoCrystal = value;
   }

   private void pausePA(boolean value) {
     if (ModuleManager.isModuleEnabled(PistonAura.class)) PistonAura.INSTANCE.autoCrystal = value;
   }

   private boolean intersectsWithEntity(BlockPos pos) {
     for (Entity entity : mc.field_71441_e.field_72996_f) {
       if (!(entity instanceof net.minecraft.entity.item.EntityItem) && !(entity instanceof EntityEnderCrystal) && (
         new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ()))
         return true;
     }
     return false;
   }

   public List<EntityLivingBase> getEntities() {
     return (List<EntityLivingBase>)(List<?>)mc.field_71441_e.field_73010_i.stream()
       .filter(entity -> (mc.field_71439_g.func_70032_d((Entity)entity) < ((Integer)this.enemyRange.getValue()).intValue()))
       .filter(entity -> !EntityUtil.basicChecksEntity(entity)).sorted(Comparator.comparingDouble(entity -> entity.func_70032_d((Entity)mc.field_71439_g))).collect(Collectors.toList());
   }

   public void ExplodeCrystal(Entity crystal) {
     if (crystal != null &&
       this.ExplodeTimer.passedMs(((Integer)this.hitDelay.getValue()).intValue()) && mc.func_147114_u() != null) {
       PacketExplode(crystal.func_145782_y());
       EnumHand hand = (mc.field_71439_g.func_184592_cb().func_77973_b() == Items.field_185158_cP) ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND;
       if (((Boolean)this.swing.getValue()).booleanValue())
         if (((Boolean)this.packetSwing.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketAnimation(hand)); }
         else { mc.field_71439_g.func_184609_a(hand); }

       mc.field_71439_g.func_184821_cY();
       this.ExplodeTimer.reset();
     }
   }

   public void PacketExplode(int i) {
     if (this.lastCrystal != null && renderEnt != null) {
       try {
         if (mc.field_71439_g.func_70032_d((Entity)this.lastCrystal) > ((Double)this.breakRange.getValue()).doubleValue() || !canHitCrystal(this.lastCrystal))
           return;  int slot = -1;
         if (((Boolean)this.antiWeakness.getValue()).booleanValue() && mc.field_71439_g.func_70644_a(MobEffects.field_76437_t) && (!mc.field_71439_g.func_70644_a(MobEffects.field_76420_g) || ((PotionEffect)Objects.requireNonNull(mc.field_71439_g.func_70660_b(MobEffects.field_76420_g))).func_76458_c() < 1)) {
           for (int b = 0; b < (findInventory() ? 36 : 9); b++) {
             ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(b);
             if (stack != ItemStack.field_190927_a) {
               if (stack.func_77973_b() instanceof net.minecraft.item.ItemSword) {
                 slot = b; break;
               }
               if (stack.func_77973_b() instanceof net.minecraft.item.ItemTool) {
                 slot = b;

                 break;
               }
             }
           }
         }
         switchTo(slot, ((Boolean)this.weakBypass.getValue()).booleanValue(), true, ((Boolean)this.packetWeak.getValue()).booleanValue(), () -> {
               CPacketUseEntity crystal = new CPacketUseEntity();
               setEntityId(crystal, i);
               setAction(crystal, CPacketUseEntity.Action.ATTACK);
               mc.field_71439_g.field_71174_a.func_147297_a((Packet)crystal);
             });
       } catch (Exception exception) {}
     }
   }

   public static void setEntityId(CPacketUseEntity packet, int entityId) {
     ((AccessorCPacketUseEntity)packet).setId(entityId);
   }
   public static void setAction(CPacketUseEntity packet, CPacketUseEntity.Action action) {
     ((AccessorCPacketUseEntity)packet).setAction(action);
   }
   public boolean canHitCrystal(EntityEnderCrystal crystal) {
     if (mc.field_71439_g.func_70032_d((Entity)crystal) > ((Double)this.breakRange.getValue()).doubleValue()) return false;
     float healthSelf = mc.field_71439_g.func_110143_aJ() + mc.field_71439_g.func_110139_bj();
     if (mc.field_71439_g.field_70128_L || healthSelf <= 0.0F) return false;
     float selfDamage = DamageUtil.calculateCrystalDamage(((Boolean)this.self.getValue()).booleanValue() ? (EntityLivingBase)PredictUtil.predictPlayer((EntityLivingBase)mc.field_71439_g, this.settings) : (EntityLivingBase)mc.field_71439_g, crystal.field_70165_t, crystal.field_70163_u, crystal.field_70161_v);
     switch ((String)this.godMode.getValue()) {
       case "GodMode":
         selfDamage = 0.0F;
         break;

       case "Auto":
         if (mc.field_71439_g.func_184812_l_()) selfDamage = 0.0F;

         break;
     }
     if (selfDamage != 0.0F && selfDamage + ((Double)this.balance.getValue()).doubleValue() >= healthSelf) return false;
     if (this.render != null && ((
       new AxisAlignedBB(this.render)).func_72326_a(crystal.func_174813_aQ()) || (new AxisAlignedBB(this.render.func_177984_a())).func_72326_a(crystal.func_174813_aQ()))) {
       return true;
     }

     List<EntityPlayer> entities = (List<EntityPlayer>)mc.field_71441_e.field_73010_i.stream().filter(p -> !EntityUtil.basicChecksEntity(p)).sorted(Comparator.comparing(crystal::func_70032_d)).collect(Collectors.toList());

     for (EntityPlayer player : entities) {
       double target = DamageUtil.calculateCrystalDamage((EntityLivingBase)player, crystal.field_70165_t, crystal.field_70163_u, crystal.field_70161_v);
       if (target > (player.func_110143_aJ() + player.func_110139_bj())) return true;

       double minDamage = ((Integer)this.breakMinDmg.getValue()).intValue();
       if (target < minDamage ||
         selfDamage > target)
         continue;  return true;
     }
     return false;
   }
   public static List<BlockPos> getSphere(Vec3d loc, double r, double h, boolean hollow, boolean sphere, int plus_y) {
     List<BlockPos> circleBlocks = new ArrayList<>();
     int cx = (int)loc.field_72450_a;
     int cy = (int)loc.field_72448_b;
     int cz = (int)loc.field_72449_c;
     for (int x = cx - (int)r; x <= cx + r; x++) {
       for (int z = cz - (int)r; z <= cz + r; ) {
         int y = sphere ? (cy - (int)r) : cy; for (;; z++) { if (y < (sphere ? (cy + r) : (cy + h))) {
             double dist = ((cx - x) * (cx - x) + (cz - z) * (cz - z) + (sphere ? ((cy - y) * (cy - y)) : 0));
             if (dist < r * r && (!hollow || dist >= (r - 1.0D) * (r - 1.0D))) {
               BlockPos l = new BlockPos(x, y + plus_y, z);
               circleBlocks.add(l);
             }  y++; continue;
           }  }

       }
     }  return circleBlocks;
   }
   public List<BlockPos> renditions(double range) {
     NonNullList<BlockPos> positions = NonNullList.func_191196_a();
     positions.addAll((Collection)getSphere(getPlayerPos(), range, range, false, true, 0)

         .stream()
         .filter(this::canPlaceCrystal).collect(Collectors.toList()));
     return (List<BlockPos>)positions;
   }

   public static List<BlockPos> getLegVec(Vec3d add) {
     List<BlockPos> circleBlocks = new ArrayList<>();
     BlockPos uwu = new BlockPos(add.field_72450_a, add.field_72448_b, add.field_72449_c);
     circleBlocks.add(uwu);
     return circleBlocks;
   }
   private List<BlockPos> findLegBlocks(Vec3d targetPos) {
     NonNullList<BlockPos> positions = NonNullList.func_191196_a();
     positions.addAll((Collection)getLegVec(targetPos.func_72441_c(0.0D, 0.0D, 0.0D))
         .stream().filter(this::canPlaceCrystal).collect(Collectors.toList()));
     return (List<BlockPos>)positions;
   }
   public Vec3d getPlayerPos() {
     return new Vec3d(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u, mc.field_71439_g.field_70161_v);
   }

   public boolean canPlaceCrystal(BlockPos blockPos) {
     BlockPos boost = blockPos.func_177982_a(0, 1, 0);
     BlockPos boost2 = blockPos.func_177982_a(0, 2, 0);
     if (mc.field_71441_e.func_180495_p(boost).func_177230_c() == Blocks.field_150355_j || mc.field_71441_e
       .func_180495_p(boost).func_177230_c() == Blocks.field_150392_bi || mc.field_71441_e
       .func_180495_p(boost).func_177230_c() == Blocks.field_150358_i || mc.field_71441_e
       .func_180495_p(boost).func_177230_c() == Blocks.field_189877_df || mc.field_71441_e
       .func_180495_p(boost).func_177230_c() == Blocks.field_150353_l || mc.field_71441_e
       .func_180495_p(boost).func_177230_c() == Blocks.field_150356_k)
       return false;
     if (mc.field_71441_e.func_180495_p(boost2).func_177230_c() == Blocks.field_150355_j || mc.field_71441_e
       .func_180495_p(boost2).func_177230_c() == Blocks.field_150392_bi || mc.field_71441_e
       .func_180495_p(boost2).func_177230_c() == Blocks.field_150358_i || mc.field_71441_e
       .func_180495_p(boost2).func_177230_c() == Blocks.field_189877_df || mc.field_71441_e
       .func_180495_p(boost2).func_177230_c() == Blocks.field_150353_l || mc.field_71441_e
       .func_180495_p(boost2).func_177230_c() == Blocks.field_150356_k)
       return false;
     if (mc.field_71441_e.func_180495_p(blockPos).func_177230_c() != Blocks.field_150357_h && mc.field_71441_e.func_180495_p(blockPos).func_177230_c() != Blocks.field_150343_Z) {
       return false;
     }
     if (((Boolean)this.highVersion.getValue()).booleanValue())
     { if (mc.field_71441_e.func_180495_p(boost).func_177230_c() != Blocks.field_150350_a) return false;
        }
     else if (mc.field_71441_e.func_180495_p(boost).func_177230_c() != Blocks.field_150350_a || mc.field_71441_e.func_180495_p(boost2).func_177230_c() != Blocks.field_150350_a) { return false; }

     for (Entity entity : mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(boost))) {
       if (!(entity instanceof EntityEnderCrystal)) {
         return false;
       }
     }
     for (Entity entity : mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(boost2))) {
       if (!(entity instanceof EntityEnderCrystal)) {
         return false;
       }
     }
     webCalc();
     if (this.afterAttacking) {
       for (Entity entity : mc.field_71441_e.field_72996_f) {
         if (!(entity instanceof EntityEnderCrystal))
           continue;  EntityEnderCrystal entityEnderCrystal = (EntityEnderCrystal)entity;
         if (Math.abs(entityEnderCrystal.field_70163_u - (blockPos.func_177956_o() + 1)) >= 2.0D)
           continue;  double d2 = (this.lastCrystal != null) ? this.lastCrystal.func_70011_f(blockPos.func_177958_n() + 0.5D, (blockPos.func_177956_o() + 1), blockPos.func_177952_p() + 0.5D) : 10000.0D;
         if (d2 <= 6.0D ||
           getRange(entityEnderCrystal.func_174791_d(), blockPos.func_177958_n() + 0.5D, (blockPos.func_177956_o() + 1), blockPos.func_177952_p() + 0.5D) >= 2.0D)
           continue;  return false;
       }
     }
     return true;
   }

   public void webCalc() {
     if (this.webPos != null)
       if (mc.field_71439_g.func_174818_b(this.webPos) > MathUtil.square((Double)this.breakRange.getValue())) {
         this.webPos = null;
       } else {
         for (Entity entity : mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(this.webPos))) {
           if (entity instanceof EntityEnderCrystal) {
             this.webPos = null;
             break;
           }
         }
       }
   }

   private int getItemHotbar() {
     for (int i = 0; i < (findInventory() ? 36 : 9); ) {
       Item item = mc.field_71439_g.field_71071_by.func_70301_a(i).func_77973_b();
       if (Item.func_150891_b(item) != Item.func_150891_b(Items.field_185158_cP)) { i++; continue; }
        return i;
     }
     return -1;
   }

   public void onEnable() {
     this.lastEntityID = -1;
     this.size = 0.0D;
     this.ShouldInfoLastBreak = false;
     this.afterAttacking = false;
     this.canPredictHit = true;
     this.PlaceTimer.reset();
     this.ExplodeTimer.reset();
     this.PacketExplodeTimer.reset();
     this.UpdateTimer.reset();
     this.CalcTimer.reset();
     this.timer = new Timing();
     if (((Boolean)this.reset.getValue()).booleanValue()) {
       this.lastBestPlace = null;
       this.managerRenderBlocks.blocks.clear();
     }
   }

   public void onDisable() {
     switchOffhand(false);
     pausePA(false);
     this.lastHitVec = null;
     renderEnt = null;
     this.render = null;
     this.StuckTimes = 0;
     if (((Boolean)this.reset.getValue()).booleanValue()) {
       this.lastBestPlace = null;
       this.managerRenderBlocks.blocks.clear();
     }
   }

   private boolean findInventory() {
     return (((Boolean)this.bypass.getValue()).booleanValue() && ((Boolean)this.switchBack.getValue()).booleanValue());
   }

   public String getHudInfo() {
     if (renderEnt == null) return "";
     return "[" + renderEnt.func_70005_c_() + "]";
   }

   public static class CrystalTarget {
     public BlockPos blockPos;
     public Entity target;
     public double dmg;

     public CrystalTarget(BlockPos block, Entity target, double dmg) {
       this.blockPos = block;
       this.target = target;
       this.dmg = dmg;
     }
   }

   public void onWorldRender(RenderEvent event) {
     if (mc.field_71441_e == null || mc.field_71439_g == null) {
       return;
     }
     if (this.render != null) {
       this.blockPos = this.render;
       if (((Boolean)this.move.getValue()).booleanValue()) { this.lastBestPlace = this.render; }
       else { drawBoxMain(this.blockPos.field_177962_a, this.blockPos.field_177960_b, this.blockPos.field_177961_c); }
        if (((Boolean)this.fade.getValue()).booleanValue()) this.managerRenderBlocks.addRender(this.render);

     }
     this.managerRenderBlocks.render();

     if (!((Boolean)this.move.getValue()).booleanValue())
       return;  if (this.lastBestPlace != null) {
       if (this.movingPlaceNow.field_72450_a == -1.0D && this.movingPlaceNow.field_72448_b == -1.0D && this.movingPlaceNow.field_72449_c == -1.0D) {
         this.movingPlaceNow = new Vec3d(this.lastBestPlace.func_177958_n(), this.lastBestPlace.func_177956_o(), this.lastBestPlace.func_177952_p());
       }

       this

         .movingPlaceNow = new Vec3d(this.movingPlaceNow.field_72450_a + (this.lastBestPlace.func_177958_n() - this.movingPlaceNow.field_72450_a) * ((Double)this.movingSpeed.getValue()).floatValue(), this.movingPlaceNow.field_72448_b + (this.lastBestPlace.func_177956_o() - this.movingPlaceNow.field_72448_b) * ((Double)this.movingSpeed.getValue()).floatValue(), this.movingPlaceNow.field_72449_c + (this.lastBestPlace.func_177952_p() - this.movingPlaceNow.field_72449_c) * ((Double)this.movingSpeed.getValue()).floatValue());

       if (Math.abs(this.movingPlaceNow.field_72450_a - this.lastBestPlace.func_177958_n()) <= 0.125D && Math.abs(this.movingPlaceNow.field_72448_b - this.lastBestPlace.func_177956_o()) <= 0.125D && Math.abs(this.movingPlaceNow.field_72449_c - this.lastBestPlace.func_177952_p()) <= 0.125D) {
         this.lastBestPlace = null;
       }
     }

     if (this.movingPlaceNow.field_72450_a != -1.0D && this.movingPlaceNow.field_72448_b != -1.0D && this.movingPlaceNow.field_72449_c != -1.0D) drawBoxMain(this.movingPlaceNow.field_72450_a, this.movingPlaceNow.field_72448_b, this.movingPlaceNow.field_72449_c);

   }

   AxisAlignedBB getBox(double x, double y, double z) {
     double maxX = x + 1.0D;
     double maxZ = z + 1.0D;

     return new AxisAlignedBB(x, y, z, maxX, y + 1.0D, maxZ);
   }

   void drawBoxMain(double x, double y, double z) {
     AxisAlignedBB box = getBox(x, y, z);

     if (((Boolean)this.scale.getValue()).booleanValue() && this.scale.isVisible())
     { if (renderEnt == null || this.render == null || Math.abs(x - this.render.field_177962_a) > 0.5D || Math.abs(z - this.render.field_177961_c) > 0.5D)
       { this.size -= ((Double)this.reduceSpeed.getValue()).doubleValue(); }
       else if (this.size != 1.0D) { this.size += ((Double)this.growSpeed.getValue()).doubleValue(); }
        if (this.size > 1.0D) this.size = 1.0D;
       if (this.size < 0.0D) this.size = 0.0D;

       if ((renderEnt == null || this.render == null) &&
         this.size == 0.0D) this.movingPlaceNow = new Vec3d(-1.0D, -1.0D, -1.0D);

       box = box.func_186662_g((1.0D - this.size) * (1.0D - this.size) / 2.0D - 1.0D); }
     else if (renderEnt == null || this.render == null) { this.movingPlaceNow = new Vec3d(-1.0D, -1.0D, -1.0D); }

     if (((Boolean)this.flat.getValue()).booleanValue()) box = new AxisAlignedBB(box.field_72340_a, box.field_72337_e, box.field_72339_c, box.field_72336_d, box.field_72337_e, box.field_72334_f);

     switch ((String)this.mode.getValue()) {
       case "Outline":
         RenderUtil.drawBoundingBox(box, 1.0D, new GSColor(this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()));
         break;

       case "Solid":
         RenderUtil.drawBox(box, true, ((Boolean)this.flat.getValue()).booleanValue() ? 0.0D : 1.0D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 63);
         break;

       case "Both":
         RenderUtil.drawBox(box, true, ((Boolean)this.flat.getValue()).booleanValue() ? 0.0D : 1.0D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 63);
         RenderUtil.drawBoundingBox(box, 1.0D, new GSColor(this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()));
         break;
     }

     if (((Boolean)this.showDamage.getValue()).booleanValue()) {
       box = getBox(x, y, z);
       String[] damageText = { String.format("%.1f", new Object[] { Float.valueOf(this.damage) }) };
       RenderUtil.drawNametag(box.field_72340_a + 0.5D, box.field_72338_b + 0.5D, box.field_72339_c + 0.5D, damageText, new GSColor(255, 255, 255), 1, 0.02666666666666667D, 0.0D);
     }
   }

   void drawBoxMain(double x, double y, double z, double percent) {
     int alpha = (int)(((Integer)this.fadeAlpha.getValue()).intValue() * percent);
     int outAlpha = (int)(((Integer)this.fadeOutAlpha.getValue()).intValue() * percent);
     AxisAlignedBB box = getBox(x, y, z);

     if (((Boolean)this.scale.getValue()).booleanValue() && this.scale.isVisible()) {
       box = box.func_186662_g((1.0D - percent) * (1.0D - percent) / 2.0D - 1.0D);
     }

     if (((Boolean)this.flat.getValue()).booleanValue()) box = new AxisAlignedBB(box.field_72340_a, box.field_72337_e, box.field_72339_c, box.field_72336_d, box.field_72337_e, box.field_72334_f);

     switch ((String)this.mode.getValue()) {
       case "Outline":
         RenderUtil.drawBoundingBox(box, 1.0D, new GSColor(this.color.getValue(), outAlpha));
         break;

       case "Solid":
         RenderUtil.drawBox(box, true, ((Boolean)this.flat.getValue()).booleanValue() ? 0.0D : 1.0D, new GSColor(this.color.getValue(), alpha), 63);
         break;

       case "Both":
         RenderUtil.drawBox(box, true, ((Boolean)this.flat.getValue()).booleanValue() ? 0.0D : 1.0D, new GSColor(this.color.getValue(), alpha), 63);
         RenderUtil.drawBoundingBox(box, 1.0D, new GSColor(this.color.getValue(), outAlpha));
         break;
     }
   }

   boolean sameBlockPos(BlockPos first, BlockPos second) {
     if (first == null || second == null)
       return false;
     return (first.func_177958_n() == second.func_177958_n() && first.func_177956_o() == second.func_177956_o() && first.func_177952_p() == second.func_177952_p());
   }

   class managerClassRenderBlocks {
     ArrayList<FacePlace.renderBlock> blocks = new ArrayList<>();
     void update(int time) {
       this.blocks.removeIf(e -> (System.currentTimeMillis() - e.start > time));
     }

     void render()
     {
       this.blocks.forEach(e -> {
             if (FacePlace.this.render != null && FacePlace.this.sameBlockPos(e.pos, FacePlace.this.render)) {
               e.resetTime();
             } else {
               e.render();
             }
           }); } void addRender(BlockPos pos) {
       boolean render = true;
       for (FacePlace.renderBlock block : this.blocks) {
         if (FacePlace.this.sameBlockPos(block.pos, pos)) {
           render = false;
           block.resetTime(); break;
         }
       }
       if (render)
         this.blocks.add(new FacePlace.renderBlock(pos));
     }
   }

   class renderBlock
   {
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
       FacePlace.this.drawBoxMain(this.pos.field_177962_a, this.pos.field_177960_b, this.pos.field_177961_c, returnGradient());
     }

     public int returnGradient() {
       long end = this.start + ((Integer)FacePlace.this.lifeTime.getValue()).intValue();
       int result = (int)((float)(end - System.currentTimeMillis()) / (float)(end - this.start) * 100.0F);
       if (result < 0) {
         result = 0;
       }
       int startFade = ((Integer)FacePlace.this.fadeAlpha.getValue()).intValue();

       return (int)(startFade * result / 100.0D);
     }
   }
 }
