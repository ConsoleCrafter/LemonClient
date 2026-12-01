package com.lemonclient.client.module.modules.combat;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.api.util.render.RenderUtil;
 import java.util.List;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.EntityLivingBase;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3d;
import me.zero.alpine.listener.EventHandler;
 import net.minecraft.util.EnumHand;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.event.events.RenderEvent;
 import com.lemonclient.api.event.events.OnUpdateWalkingPlayerEvent;
 import me.zero.alpine.listener.Listener;
 import com.lemonclient.client.module.Module;
 import java.util.ArrayList;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import java.util.HashMap;
 import com.lemonclient.api.util.misc.Timing;
 import com.lemonclient.api.setting.values.ColorSetting;
 import net.minecraft.util.math.Vec2f;
 import net.minecraft.world.World;
 import net.minecraft.world.IBlockAccess;
 import net.minecraft.util.math.Vec3i;
 import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.play.client.CPacketEntityAction;
 import net.minecraft.network.play.client.CPacketAnimation;
 import net.minecraft.network.Packet;
 import net.minecraft.item.ItemBed;
 import net.minecraft.inventory.ClickType;
 import net.minecraft.init.Items;
 import net.minecraft.init.Blocks;
 import net.minecraft.block.BlockObsidian;
 import net.minecraft.block.Block;
 import java.util.stream.Collectors;
 import java.util.Comparator;
 import java.util.Arrays;
 import com.lemonclient.mixin.mixins.accessor.AccessorCPacketVehicleMove;
 import com.lemonclient.client.module.modules.qwq.AutoEz;
 import com.lemonclient.client.module.modules.gui.ColorMain;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.client.manager.managers.PlayerPacketManager;
 import com.lemonclient.api.util.world.combat.DamageUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.player.PredictUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.player.PlayerPacket;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.api.event.Phase;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.player.RotationUtil;
 import com.mojang.realmsclient.gui.ChatFormatting;

 @Declaration(name = "BedAura", category = Category.Combat, priority = 999)
 public class BedAura extends Module {
   ModeSetting page;
   BooleanSetting predict;
   BooleanSetting selfPredict;
   DoubleSetting resetRotate;
   BooleanSetting detect;
   IntegerSetting startTick;
   IntegerSetting addTick;
   IntegerSetting tickPredict;
   ModeSetting predictMode;
   BooleanSetting calculateYPredict;
   IntegerSetting startDecrease;
   IntegerSetting exponentStartDecrease;
   IntegerSetting decreaseY;
   IntegerSetting exponentDecreaseY;
   BooleanSetting splitXZ;
   BooleanSetting manualOutHole;
   BooleanSetting aboveHoleManual;
   BooleanSetting stairPredict;
   IntegerSetting nStair;
   DoubleSetting speedActivationStair;
   ModeSetting targetMode;
   DoubleSetting smartHealth;
   BooleanSetting monster;
   BooleanSetting neutral;
   BooleanSetting animal;
   ModeSetting mode;
   BooleanSetting debug;
   BooleanSetting packetPlace;
   BooleanSetting placeSwing;
   BooleanSetting breakSwing;

   public BedAura() {
     this.page = registerMode("Page", Arrays.asList(new String[] { "Target", "General", "Delay", "Base", "Calc", "SlowFacePlace", "Switch", "Render" }), "General");

     this.predict = registerBoolean("Predict", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
     this.selfPredict = registerBoolean("Predict Self", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
     this.resetRotate = registerDouble("Reset Yaw Difference", 15.0D, 0.0D, 180.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
     this.detect = registerBoolean("Detect Ping", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
     this.startTick = registerInteger("Start Tick", 2, 0, 30, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
     this.addTick = registerInteger("Add Tick", 4, 0, 10, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
     this.tickPredict = registerInteger("Max Predict Ticks", 10, 0, 30, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Target") && !((Boolean)this.detect.getValue()).booleanValue())));
     this.predictMode = registerMode("Predict Mode", Arrays.asList(new String[] { "Last Pos", "Prev Pos" }), "Prev Pos", () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
     this.calculateYPredict = registerBoolean("Calculate Y Predict", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
     this.startDecrease = registerInteger("Start Decrease", 39, 0, 200, () -> Boolean.valueOf((((Boolean)this.calculateYPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Target"))));
     this.exponentStartDecrease = registerInteger("Exponent Start", 2, 1, 5, () -> Boolean.valueOf((((Boolean)this.calculateYPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Target"))));
     this.decreaseY = registerInteger("Decrease Y", 2, 1, 5, () -> Boolean.valueOf((((Boolean)this.calculateYPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Target"))));
     this.exponentDecreaseY = registerInteger("Exponent Decrease Y", 1, 1, 3, () -> Boolean.valueOf((((Boolean)this.calculateYPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Target"))));
     this.splitXZ = registerBoolean("Split XZ", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
     this.manualOutHole = registerBoolean("Manual Out Hole", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
     this.aboveHoleManual = registerBoolean("Above Hole Manual", false, () -> Boolean.valueOf((((Boolean)this.manualOutHole.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Target"))));
     this.stairPredict = registerBoolean("Stair Predict", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Target")));
     this.nStair = registerInteger("N Stair", 2, 1, 4, () -> Boolean.valueOf((((Boolean)this.stairPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Target"))));
     this.speedActivationStair = registerDouble("Speed Activation Stair", 0.3D, 0.0D, 1.0D, () -> Boolean.valueOf((((Boolean)this.stairPredict.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Target"))));

     this.targetMode = registerMode("Target", Arrays.asList(new String[] { "Nearest", "Damage", "Health", "Smart" }), "Nearest", () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.smartHealth = registerDouble("Smart Health", 16.0D, 0.0D, 36.0D, () -> Boolean.valueOf((((String)this.page.getValue()).equals("General") && ((String)this.targetMode.getValue()).equals("Smart"))));
     this.monster = registerBoolean("Monsters", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.neutral = registerBoolean("Neutrals", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.animal = registerBoolean("Animals", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.mode = registerMode("Mode", Arrays.asList(new String[] { "PlaceBreak", "BreakPlace", "Test" }), "PlaceBreak", () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.debug = registerBoolean("Debug", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.packetPlace = registerBoolean("Packet Place", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.placeSwing = registerBoolean("Place Swing", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.breakSwing = registerBoolean("Break Swing", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.packetSwing = registerBoolean("Packet Swing", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));

     this.highVersion = registerBoolean("1.13", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Base")));
     this.base = registerBoolean("Place Base", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Base") && !((Boolean)this.highVersion.getValue()).booleanValue())));
     this.allPossible = registerBoolean("Calc All Possible", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Base") && ((Boolean)this.base.getValue()).booleanValue() && !((Boolean)this.highVersion.getValue()).booleanValue())));
     this.detectBreak = registerBoolean("Detect Break", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Base") && ((Boolean)this.base.getValue()).booleanValue() && !((Boolean)this.highVersion.getValue()).booleanValue())));
     this.packetBase = registerBoolean("Packet Base Place", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Base") && ((Boolean)this.base.getValue()).booleanValue() && !((Boolean)this.highVersion.getValue()).booleanValue())));
     this.baseSwing = registerBoolean("Base Swing", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Base") && ((Boolean)this.base.getValue()).booleanValue() && !((Boolean)this.highVersion.getValue()).booleanValue())));
     this.toggleDmg = registerDouble("Toggle Damage", 8.0D, 0.0D, 36.0D, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Base") && ((Boolean)this.base.getValue()).booleanValue() && !((Boolean)this.highVersion.getValue()).booleanValue())));
     this.baseDelay = registerInteger("Base Delay", 0, 0, 1000, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Base") && ((Boolean)this.base.getValue()).booleanValue() && !((Boolean)this.highVersion.getValue()).booleanValue())));
     this.baseMinDmg = registerDouble("Base MinDmg", 8.0D, 0.0D, 36.0D, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Base") && ((Boolean)this.base.getValue()).booleanValue() && !((Boolean)this.highVersion.getValue()).booleanValue())));
     this.maxY = registerDouble("Max Y", 1.0D, 0.0D, 3.0D, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Base") && ((Boolean)this.base.getValue()).booleanValue() && !((Boolean)this.highVersion.getValue()).booleanValue())));
     this.maxSpeed = registerDouble("Max Target Speed", 10.0D, 0.0D, 50.0D, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Base") && ((Boolean)this.base.getValue()).booleanValue() && !((Boolean)this.highVersion.getValue()).booleanValue())));

     this.calcDelay = registerInteger("Calc Delay", 0, 0, 1000, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Delay")));
     this.updateDelay = registerInteger("Update Delay", 0, 0, 1000, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Delay")));
     this.placeDelay = registerInteger("Place Delay", 0, 0, 1000, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Delay")));
     this.breakDelay = registerInteger("Break Delay", 0, 0, 1000, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Delay")));
     this.stuckPlaceDelay = registerInteger("Stuck Place Delay", 0, 0, 1000, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Delay") && ((String)this.mode.getValue()).equals("Test"))));
     this.stuckBreakDelay = registerInteger("Stuck Break Delay", 0, 0, 1000, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Delay") && ((String)this.mode.getValue()).equals("Test"))));

     this.range = registerDouble("Place Range", 5.0D, 0.0D, 10.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.yRange = registerDouble("Y Range", 2.5D, 0.0D, 10.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.enemyRange = registerInteger("Enemy Range", 10, 0, 16, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.maxEnemies = registerInteger("Max Calc Enemies", 5, 0, 25, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.handMode = registerMode("Hand", Arrays.asList(new String[] { "Main", "Off", "Auto" }), "Auto", () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.autorotate = registerBoolean("Auto Rotate", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.pause = registerBoolean("Pause While Burrow", false, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Calc") && ((Boolean)this.autorotate.getValue()).booleanValue())));
     this.pitch = registerBoolean("Pitch Down", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Calc") && ((Boolean)this.autorotate.getValue()).booleanValue())));
     this.minDmg = registerDouble("Min Damage", 8.0D, 0.0D, 36.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.ignore = registerBoolean("Ignore Self Dmg", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.maxSelfDmg = registerDouble("Max Self Dmg", 10.0D, 1.0D, 36.0D, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Calc") && !((Boolean)this.ignore.getValue()).booleanValue())));
     this.suicide = registerBoolean("Anti Suicide", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.balance = registerDouble("Health Balance", 2.5D, 0.0D, 10.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.facePlaceValue = registerInteger("FacePlace HP", 8, 0, 36, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.fpMinDmg = registerDouble("FP Min Damage", 1.0D, 0.0D, 36.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.forcePlace = registerBoolean("Force Place", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.autoSwitch = registerBoolean("Auto Switch", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Switch")));
     this.update = registerBoolean("Update", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Switch")));
     this.silentSwitch = registerBoolean("Switch Back", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Switch") && ((Boolean)this.autoSwitch.getValue()).booleanValue())));
     this.packetSwitch = registerBoolean("Packet Switch", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Switch")));
     this.refill = registerBoolean("Refill Beds", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Switch")));
     this.clickMode = registerMode("Click Mode", Arrays.asList(new String[] { "Quick", "Swap", "Pickup" }), "Quick", () -> Boolean.valueOf((((String)this.page.getValue()).equals("Switch") && ((Boolean)this.refill.getValue()).booleanValue())));
     this.refillMode = registerMode("Refill Mode", Arrays.asList(new String[] { "All", "Only" }), "All", () -> Boolean.valueOf((((String)this.page.getValue()).equals("Switch") && ((Boolean)this.refill.getValue()).booleanValue())));
     this.slotS = registerInteger("Slot", 1, 1, 9, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Switch") && ((Boolean)this.refill.getValue()).booleanValue())));
     this.force = registerBoolean("Force Refill", false, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Switch") && ((Boolean)this.refill.getValue()).booleanValue())));

     this.slowFP = registerBoolean("Slow Face Place", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("SlowFacePlace")));
     this.slowPlaceDelay = registerInteger("SlowFP Place Delay", 500, 0, 1000, () -> Boolean.valueOf((((Boolean)this.slowFP.getValue()).booleanValue() && ((String)this.page.getValue()).equals("SlowFacePlace"))));
     this.slowBreakDelay = registerInteger("SlowFP Break Delay", 500, 0, 1000, () -> Boolean.valueOf((((Boolean)this.slowFP.getValue()).booleanValue() && ((String)this.page.getValue()).equals("SlowFacePlace"))));
     this.slowMinDmg = registerDouble("SlowFP Min Dmg", 0.05D, 0.0D, 36.0D, () -> Boolean.valueOf((((Boolean)this.slowFP.getValue()).booleanValue() && ((String)this.page.getValue()).equals("SlowFacePlace"))));

     this.showDamage = registerBoolean("Render Dmg", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Render")));
     this.showSelfDamage = registerBoolean("Self Dmg", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Render") && ((Boolean)this.showDamage.getValue()).booleanValue())));
     this.color = registerColor("Hand Color", new GSColor(255, 0, 0, 50), () -> Boolean.valueOf(((String)this.page.getValue()).equals("Render")));
     this.color2 = registerColor("Base Color", new GSColor(0, 255, 0, 50), () -> Boolean.valueOf(((String)this.page.getValue()).equals("Render")));
     this.gradient = registerBoolean("Gradient", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Render")));
     this.alpha = registerInteger("Alpha", 60, 0, 255, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Render")));
     this.outline = registerBoolean("Outline", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Render")));
     this.outAlpha = registerInteger("Outline Alpha", 120, 0, 255, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Render") && ((Boolean)this.outline.getValue()).booleanValue())));
     this.width = registerInteger("Width", 1, 1, 10, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Render") && ((Boolean)this.outline.getValue()).booleanValue())));
     this.anime = registerBoolean("Animation", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Render")));
     this.movingPlaceSpeed = registerDouble("Moving Speed", 0.1D, 0.01D, 0.5D, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Render") && ((Boolean)this.anime.getValue()).booleanValue())));
     this.reset = registerBoolean("Reset", true, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Render") && ((Boolean)this.anime.getValue()).booleanValue())));
     this.fade = registerBoolean("Fade", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Render")));
     this.fadeAlpha = registerInteger("Fade Alpha", 50, 0, 255, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Render") && ((Boolean)this.fade.getValue()).booleanValue())));
     this.lifeTime = registerInteger("Fade Time", 3000, 0, 5000, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Render") && ((Boolean)this.fade.getValue()).booleanValue())));
     this.renderTest = registerBoolean("Render Test", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Render")));
     this.hudDisplay = registerMode("HUD", Arrays.asList(new String[] { "Target", "Damage", "Both", "None" }), "None", () -> Boolean.valueOf(((String)this.page.getValue()).equals("Render")));
     this.hudSelfDamage = registerBoolean("Show Self Damage", false, () -> Boolean.valueOf((((String)this.page.getValue()).equals("Render") && (((String)this.hudDisplay.getValue()).equals("Damage") || ((String)this.hudDisplay.getValue()).equals("Both")))));
     this.managerClassRenderBlocks = new managerClassRenderBlocks();
     this.playerSpeed = new HashMap<>();
     this.target = null;

     this.movingPlaceNow = new Vec3d(-1.0D, -1.0D, -1.0D);
     this.movingPosNow = new Vec3d(-1.0D, -1.0D, -1.0D);
     this.lastBestPlace = null;
     this.lastBestPos = null;
     this.basetiming = new Timing();
     this.calctiming = new Timing();
     this.placetiming = new Timing();
     this.breaktiming = new Timing();
     this.updatetiming = new Timing();

     this.sides = new BlockPos[] { new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, -1), new BlockPos(0, 0, 1) };

     this.postSendListener = new Listener<>(event -> { if (event.getPacket() instanceof CPacketHeldItemChange) this.nowSlot = ((CPacketHeldItemChange)event.getPacket()).func_149614_c();  });

     this.sendListener = new Listener<>(event -> { if (this.rotation != null) { if (event.getPacket() instanceof CPacketPlayer.Rotation) { ((CPacketPlayer.Rotation)event.getPacket()).field_149476_e = this.rotation.field_189982_i; if (((Boolean)this.pitch.getValue()).booleanValue()) ((CPacketPlayer.Rotation)event.getPacket()).field_149473_f = 90.0F;  }  if (event.getPacket() instanceof CPacketPlayer.PositionRotation) { ((CPacketPlayer.PositionRotation)event.getPacket()).field_149476_e = this.rotation.field_189982_i; if (((Boolean)this.pitch.getValue()).booleanValue()) ((CPacketPlayer.PositionRotation)event.getPacket()).field_149473_f = 90.0F;  }  if (event.getPacket() instanceof net.minecraft.network.play.client.CPacketVehicleMove) ((AccessorCPacketVehicleMove)event.getPacket()).setYaw(this.rotation.field_189982_i);  }  });

     this.onUpdateWalkingPlayerEventListener = new Listener<>(event -> { if (this.rotation == null || event.getPhase() != Phase.PRE) return;  PlayerPacket packet = new PlayerPacket(this, new Vec2f(this.rotation.field_189982_i, ((Boolean)this.pitch.getValue()).booleanValue() ? 90.0F : (PlayerPacketManager.INSTANCE.getServerSideRotation()).field_189983_j)); PlayerPacketManager.INSTANCE.addPacket(packet); });
   }
   BooleanSetting packetSwing; BooleanSetting highVersion; BooleanSetting base; BooleanSetting allPossible; BooleanSetting detectBreak; BooleanSetting packetBase; BooleanSetting baseSwing; DoubleSetting toggleDmg; IntegerSetting baseDelay; DoubleSetting baseMinDmg; DoubleSetting maxY; DoubleSetting maxSpeed; IntegerSetting calcDelay; IntegerSetting updateDelay; IntegerSetting placeDelay; IntegerSetting breakDelay; IntegerSetting stuckPlaceDelay; IntegerSetting stuckBreakDelay; DoubleSetting range; DoubleSetting yRange; IntegerSetting enemyRange; IntegerSetting maxEnemies; ModeSetting handMode; BooleanSetting autorotate; BooleanSetting pause; BooleanSetting pitch; DoubleSetting minDmg; BooleanSetting ignore; DoubleSetting maxSelfDmg; BooleanSetting suicide; DoubleSetting balance; IntegerSetting facePlaceValue; DoubleSetting fpMinDmg; BooleanSetting forcePlace; BooleanSetting autoSwitch; BooleanSetting update; BooleanSetting silentSwitch; BooleanSetting packetSwitch; BooleanSetting refill; ModeSetting clickMode; ModeSetting refillMode; IntegerSetting slotS; BooleanSetting force; BooleanSetting slowFP; IntegerSetting slowPlaceDelay; IntegerSetting slowBreakDelay; DoubleSetting slowMinDmg; BooleanSetting showDamage; BooleanSetting showSelfDamage; ColorSetting color; ColorSetting color2; BooleanSetting gradient; IntegerSetting alpha; BooleanSetting outline; IntegerSetting outAlpha; IntegerSetting width; BooleanSetting anime; DoubleSetting movingPlaceSpeed; BooleanSetting reset; BooleanSetting fade; IntegerSetting fadeAlpha; IntegerSetting lifeTime; BooleanSetting renderTest; ModeSetting hudDisplay; BooleanSetting hudSelfDamage; managerClassRenderBlocks managerClassRenderBlocks; HashMap<EntityPlayer, MoveRotation> playerSpeed; EntityInfo target; BlockPos headPos; BlockPos basePos; boolean canBasePlace; boolean burrow; float damage; float selfDamage; String face; Vec3d movingPlaceNow; Vec3d movingPosNow; BlockPos lastBestPlace; BlockPos lastBestPos; Timing basetiming; Timing calctiming; Timing placetiming; Timing breaktiming; Timing updatetiming; EnumHand hand; int slot; int maxPredict; Vec2f rotation; BlockPos[] sides; int nowSlot; @EventHandler
   private final Listener<PacketEvent.Send> postSendListener; @EventHandler
   private final Listener<PacketEvent.Send> sendListener; @EventHandler
   private final Listener<OnUpdateWalkingPlayerEvent> onUpdateWalkingPlayerEventListener;

   public void onUpdate() {
     if (mc.field_71439_g == null || mc.field_71441_e == null || EntityUtil.isDead((Entity)mc.field_71439_g) || inNether()) {
       this.target = null;
       this.headPos = this.basePos = null;
       this.damage = this.selfDamage = 0.0F;
       this.rotation = null;

       return;
     }
     for (EntityPlayer player : mc.field_71441_e.field_73010_i) {
       if (mc.field_71439_g.func_70068_e((Entity)player) > (((Integer)this.enemyRange.getValue()).intValue() * ((Integer)this.enemyRange.getValue()).intValue()))
         continue;  double lastYaw = 512.0D;
       int tick = ((Integer)this.startTick.getValue()).intValue();
       if (this.playerSpeed.get(player) != null) {
         MoveRotation info = this.playerSpeed.get(player);
         lastYaw = info.yaw;
         tick = info.tick + ((Integer)this.addTick.getValue()).intValue();
       }
       if (tick > this.maxPredict) tick = this.maxPredict;
       this.playerSpeed.put(player, new MoveRotation(player, lastYaw, tick));
     }

     calc();
   }

   public void fast() {
     if (mc.field_71439_g == null || mc.field_71441_e == null || EntityUtil.isDead((Entity)mc.field_71439_g) || inNether()) {
       return;
     }
     if (this.updatetiming.passedMs(((Integer)this.updateDelay.getValue()).intValue())) {
       this.updatetiming.reset();
       if (((Boolean)this.pause.getValue()).booleanValue())
       { BlockPos pos = PlayerUtil.getPlayerFloorPos();
         this.burrow = (isBurrow(pos) && !isBurrow(pos.func_177984_a())); }
       else { this.burrow = false; }
        this.maxPredict = ((Boolean)this.detect.getValue()).booleanValue() ? (int)((mc.func_147104_D() == null) ? 0L : ((mc.func_147104_D()).field_78844_e * 2L / 50L)) : ((Integer)this.tickPredict.getValue()).intValue();
       this.managerClassRenderBlocks.update(((Integer)this.lifeTime.getValue()).intValue());
       if (((Boolean)this.base.getValue()).booleanValue() && this.basetiming.passedMs(((Integer)this.baseDelay.getValue()).intValue())) {
         this.canBasePlace = true;
         this.basetiming.reset();
       }
     }

     bedaura();
   }

   private boolean isBurrow(BlockPos pos) {
     if (!mc.field_71439_g.field_70121_D.func_72326_a(mc.field_71441_e.func_180495_p(pos).func_185918_c((World)mc.field_71441_e, pos))) return false;
     Block block = BlockUtil.getBlock(pos);
     return (block == Blocks.field_150343_Z || block == Blocks.field_150357_h || block == Blocks.field_150477_bB);
   }

   private void bedaura() {
     if (((Boolean)this.renderTest.getValue()).booleanValue() || this.headPos == null || this.basePos == null)
       return;  if (isBed(this.headPos) || isBed(this.basePos)) breakBed(false);

     if (((String)this.mode.getValue()).equals("PlaceBreak") || this.target.defaultPlayer == null) {
       place(false);
       breakBed(false);
     } else if (((String)this.mode.getValue()).equals("BreakPlace")) {
       breakBed(false);
       place(false);
     }
     else if (stuck(this.target)) {
       if (((Boolean)this.debug.getValue()).booleanValue()) MessageBus.sendDeleteMessage("true", "ba", 1);
       breakBed(true);
       place(true);
     } else {
       if (((Boolean)this.debug.getValue()).booleanValue()) MessageBus.sendDeleteMessage("false", "ba", 1);
       place(false);
       breakBed(false);
     }
   }

   private void calc() {
     if (this.calctiming.passedMs(((Integer)this.calcDelay.getValue()).intValue())) {
       this.calctiming.reset();

       this.target = null;
       this.headPos = this.basePos = null;
       this.damage = this.selfDamage = 0.0F;
       this.rotation = null;

       boolean offhand = (!((String)this.handMode.getValue()).equals("Main") && mc.field_71439_g.func_184592_cb().func_77973_b() == Items.field_151104_aV);
       if (!offhand && !((String)this.handMode.getValue()).equals("Off")) {
         if (((Boolean)this.refill.getValue()).booleanValue()) refill_bed();
         this.slot = BurrowUtil.findHotbarBlock(ItemBed.class);
         if (this.slot == -1)
           return;
       }  this.hand = offhand ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND;

       EntityInfo self = new EntityInfo((EntityPlayer)mc.field_71439_g, ((Boolean)this.selfPredict.getValue()).booleanValue());
       PlaceInfo placeInfo = getPlaceInfo(self, findBlocksExcluding((((Boolean)this.base.getValue()).booleanValue() && this.canBasePlace)));

       if (placeInfo == null) {
         List<Entity> entityList = new ArrayList<>();
         for (Entity entity1 : mc.field_71441_e.field_72996_f) {
           if (mc.field_71439_g.func_70032_d(entity1) > ((Integer)this.enemyRange.getValue()).intValue() || EntityUtil.isDead(entity1))
             continue;
           if (((Boolean)this.monster.getValue()).booleanValue() && EntityUtil.isMobAggressive(entity1))
             entityList.add(entity1);
           if (((Boolean)this.neutral.getValue()).booleanValue() && EntityUtil.isNeutralMob(entity1))
             entityList.add(entity1);
           if (((Boolean)this.animal.getValue()).booleanValue() && EntityUtil.isPassive(entity1))
             entityList.add(entity1);
         }
         EntityInfo entity = getNearestEntity(entityList);
         if (entity == null) {
           if (((Boolean)this.reset.getValue()).booleanValue()) {
             this.lastBestPlace = null;
             this.lastBestPos = null;
             this.movingPlaceNow = new Vec3d(-1.0D, -1.0D, -1.0D);
             this.movingPosNow = new Vec3d(-1.0D, -1.0D, -1.0D);
           }
           return;
         }
         placeInfo = calculatePlacement(entity, self, findBlocksExcluding(false));
         this.target = placeInfo.target;
       } else {
         this.target = placeInfo.target;
         if (ModuleManager.isModuleEnabled("AutoEz"))
           AutoEz.INSTANCE.addTargetedPlayer(this.target.defaultPlayer.func_70005_c_());
         if (((Boolean)this.base.getValue()).booleanValue() && placeInfo.basePos != null) {
           this.canBasePlace = false;
           int obbySlot = BurrowUtil.findHotbarBlock(BlockObsidian.class);
           int oldSlot = mc.field_71439_g.field_71071_by.field_70461_c;
           boolean same = (obbySlot == oldSlot);
           if (!same)
           { switchTo(obbySlot);
             BurrowUtil.placeBlock(placeInfo.basePos, EnumHand.MAIN_HAND, false, ((Boolean)this.packetBase.getValue()).booleanValue(), false, ((Boolean)this.baseSwing.getValue()).booleanValue());
             switchTo(oldSlot); }
           else { BurrowUtil.placeBlock(placeInfo.basePos, EnumHand.MAIN_HAND, false, ((Boolean)this.packetBase.getValue()).booleanValue(), false, ((Boolean)this.baseSwing.getValue()).booleanValue()); }

         }
       }
       BlockPos bedPos = placeInfo.placePos;
       if (bedPos == null)
         return;
       this.damage = placeInfo.damage;
       this.selfDamage = placeInfo.selfDamage;

       this.headPos = bedPos;

       switch (RotationUtil.getFacing((PlayerPacketManager.INSTANCE.getServerSideRotation()).field_189982_i)) {
         case SOUTH:
           this.face = "SOUTH";
           this.rotation = new Vec2f(0.0F, 90.0F);
           bedPos = new BlockPos(this.headPos.field_177962_a, this.headPos.field_177960_b, this.headPos.field_177961_c - 1);
           break;

         case WEST:
           this.face = "WEST";
           this.rotation = new Vec2f(90.0F, 90.0F);
           bedPos = new BlockPos(this.headPos.field_177962_a + 1, this.headPos.field_177960_b, this.headPos.field_177961_c);
           break;

         case NORTH:
           this.face = "NORTH";
           this.rotation = new Vec2f(180.0F, 90.0F);
           bedPos = new BlockPos(this.headPos.field_177962_a, this.headPos.field_177960_b, this.headPos.field_177961_c + 1);
           break;

         case EAST:
           this.face = "EAST";
           this.rotation = new Vec2f(-90.0F, 90.0F);
           bedPos = new BlockPos(this.headPos.field_177962_a - 1, this.headPos.field_177960_b, this.headPos.field_177961_c);
           break;
       }

       if (!block(bedPos, true, true)) {
         if (((Boolean)this.autorotate.getValue()).booleanValue() && !this.burrow) {
           if (block(this.headPos.func_177974_f(), true, true)) {
             this.face = "WEST";
             this.rotation = new Vec2f(90.0F, 90.0F);
             bedPos = new BlockPos(this.headPos.field_177962_a + 1, this.headPos.field_177960_b, this.headPos.field_177961_c);
           } else if (block(this.headPos.func_177978_c(), true, true)) {
             this.face = "SOUTH";
             this.rotation = new Vec2f(0.0F, 90.0F);
             bedPos = new BlockPos(this.headPos.field_177962_a, this.headPos.field_177960_b, this.headPos.field_177961_c - 1);
           } else if (block(this.headPos.func_177976_e(), true, true)) {
             this.face = "EAST";
             this.rotation = new Vec2f(-90.0F, 90.0F);
             bedPos = new BlockPos(this.headPos.field_177962_a - 1, this.headPos.field_177960_b, this.headPos.field_177961_c);
           } else if (block(this.headPos.func_177968_d(), true, true)) {
             this.face = "NORTH";
             this.rotation = new Vec2f(180.0F, 90.0F);
             bedPos = new BlockPos(this.headPos.field_177962_a, this.headPos.field_177960_b, this.headPos.field_177961_c + 1);
           } else {
             this.target = null;
             this.headPos = this.basePos = null;
             this.damage = this.selfDamage = 0.0F;
             this.rotation = null;
             return;
           }
         } else {
           this.target = null;
           this.headPos = this.basePos = null;
           this.damage = this.selfDamage = 0.0F;
           this.rotation = null;
           return;
         }
       }
       this.headPos = this.headPos.func_177984_a();
       this.basePos = bedPos.func_177984_a();
     }
   }

   private void place(boolean stuck) {
     if (this.placetiming.passedMs(getPlaceDelay(stuck))) {
       BlockPos neighbour = this.basePos.func_177977_b();
       EnumFacing opposite = EnumFacing.DOWN.func_176734_d();

       Vec3d hitVec = (new Vec3d((Vec3i)neighbour)).func_72441_c(0.5D, 0.5D, 0.5D).func_178787_e((new Vec3d(opposite.func_176730_m())).func_186678_a(0.5D));
       if (BlockUtil.blackList.contains(mc.field_71441_e.func_180495_p(neighbour).func_177230_c()) && !ColorMain.INSTANCE.sneaking)
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.START_SNEAKING));
       run(() -> { if (((Boolean)this.packetPlace.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerTryUseItemOnBlock(neighbour, EnumFacing.UP, this.hand, 0.5F, 1.0F, 0.5F)); } else { mc.field_71442_b.func_187099_a(mc.field_71439_g, mc.field_71441_e, neighbour, EnumFacing.UP, hitVec, this.hand); }  }, this.slot);

       if (((Boolean)this.placeSwing.getValue()).booleanValue()) swing(this.hand);
       this.placetiming.reset();
     }
   }

   private void run(Runnable runnable, int slot) {
     if (this.hand == EnumHand.OFF_HAND) {
       runnable.run();

       return;
     }
     if (slot != this.nowSlot)
     { if (((Boolean)this.autoSwitch.getValue()).booleanValue()) {
         int oldSlot = mc.field_71439_g.field_71071_by.field_70461_c;
         switchTo(slot);
         runnable.run();
         if (((Boolean)this.silentSwitch.getValue()).booleanValue()) switchTo(oldSlot);
       }  }
     else { runnable.run(); }

   }

   private void breakBed(boolean stuck) { if (this.breaktiming.passedMs(getBreakDelay(stuck))) {
       EnumFacing side = EnumFacing.UP;
       Vec3d facing = getHitVecOffset(side);
       if (((ColorMain)ModuleManager.getModule(ColorMain.class)).sneaking) mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.STOP_SNEAKING));
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerTryUseItemOnBlock(this.basePos, side, this.hand, (float)facing.field_72450_a, (float)facing.field_72448_b, (float)facing.field_72449_c));
       if (isBed(this.headPos) && !isBed(this.basePos)) mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerTryUseItemOnBlock(this.headPos, side, this.hand, (float)facing.field_72450_a, (float)facing.field_72448_b, (float)facing.field_72449_c));
       if (((Boolean)this.breakSwing.getValue()).booleanValue()) swing(this.hand);
       this.breaktiming.reset();
     }  } private PlaceInfo getPlaceInfo(EntityInfo self, List<BlockPos> posList) { EntityPlayer entityPlayer; PlaceInfo best; List<EntityPlayer> players;
     EntityPlayer target, player;
     PlaceInfo placeInfo1;
     double health;
     PlaceInfo placeInfo = null;
     List<EntityPlayer> playerList = PlayerUtil.getNearPlayers(((Integer)this.enemyRange.getValue()).intValue(), ((Integer)this.maxEnemies.getValue()).intValue());
     switch ((String)this.targetMode.getValue()) {
       case "Nearest":
         entityPlayer = playerList.stream().min(Comparator.comparing(p -> Float.valueOf(mc.field_71439_g.func_70032_d((Entity)p)))).orElse(null);
         if (entityPlayer != null) {
           EntityInfo entityInfo = new EntityInfo(entityPlayer, ((Boolean)this.predict.getValue()).booleanValue());
           placeInfo = calculateBestPlacement(entityInfo, self, posList);
         }
         break;

       case "Damage":
         best = null;
         for (EntityPlayer entityPlayer1 : playerList) {
           if (entityPlayer1 != null) {
             EntityInfo entityInfo = new EntityInfo(entityPlayer1, ((Boolean)this.predict.getValue()).booleanValue());
             PlaceInfo info = calculateBestPlacement(entityInfo, self, posList);
             if (best == null || info.damage > best.damage) {
               best = info;
             }
           }
         }
         placeInfo = best;
         break;

       case "Health":
         health = 37.0D;
         player = null;
         for (EntityPlayer entityPlayer1 : playerList) {
           if (player == null || health > (entityPlayer1.func_110143_aJ() + entityPlayer1.func_110139_bj())) {
             player = entityPlayer1;
             health = (entityPlayer1.func_110143_aJ() + entityPlayer1.func_110139_bj());
           }
         }
         if (player != null) {
           placeInfo = calculateBestPlacement(new EntityInfo(player, ((Boolean)this.predict.getValue()).booleanValue()), self, posList);
         }
         break;

       case "Smart":
         players = new ArrayList<>();
         for (EntityPlayer entityPlayer1 : playerList) {
           if (((Double)this.smartHealth.getValue()).doubleValue() >= (entityPlayer1.func_110143_aJ() + entityPlayer1.func_110139_bj())) {
             players.add(entityPlayer1);
           }
         }
         target = players.stream().min(Comparator.comparing(p -> Float.valueOf(p.func_110143_aJ() + p.func_110139_bj()))).orElse(null);
         placeInfo1 = null;
         if (target != null) {
           EntityInfo entityInfo = new EntityInfo(target, ((Boolean)this.predict.getValue()).booleanValue());
           placeInfo1 = calculateBestPlacement(entityInfo, self, posList);
         }
         if (placeInfo1 == null) {
           for (EntityPlayer entityPlayer1 : playerList) {
             if (entityPlayer1 != null) {
               EntityInfo entityInfo = new EntityInfo(entityPlayer1, ((Boolean)this.predict.getValue()).booleanValue());
               PlaceInfo info = calculateBestPlacement(entityInfo, self, posList);
               if (placeInfo1 == null || info.damage > placeInfo1.damage) {
                 placeInfo1 = info;
               }
             }
           }
         }
         placeInfo = placeInfo1;
         break;
     }

     return placeInfo; }

   private List<BlockPos> findBlocksExcluding(boolean calcWithOutBase) {
     return (List<BlockPos>)EntityUtil.getSphere(PlayerUtil.getEyesPos(), Double.valueOf(((Double)this.range.getValue()).doubleValue() + 1.0D), (Double)this.yRange.getValue(), false, false, 0).stream().filter(pos -> canPlaceBed(pos, !calcWithOutBase)).collect(Collectors.toList());
   }

   private PlaceInfo calculateBestPlacement(EntityInfo target, EntityInfo self, List<BlockPos> blocks) {
     PlaceInfo best = new PlaceInfo(target, null, (float)Math.min(Math.min(((Double)this.minDmg.getValue()).doubleValue(), ((Double)this.slowMinDmg.getValue()).doubleValue()), this.fpMinDmg.getMin()), -1.0F, null);
     if (target == null || self == null) return best;
     for (BlockPos pos : blocks) {
       BlockPos basePos = null;
       boolean air = BlockUtil.canReplace(pos);
       boolean canPlace = (((Boolean)this.highVersion.getValue()).booleanValue() || (!air && !needBase(pos)));
       if (!canPlace) {
         if (!((Boolean)this.base.getValue()).booleanValue() || (
           best.damage >= ((Double)this.toggleDmg.getValue()).doubleValue() && best.basePos == null) || (
           pos.func_177956_o() + 1) > target.player.field_70163_u + ((Double)this.maxY.getValue()).doubleValue() ||
           BurrowUtil.findHotbarBlock(BlockObsidian.class) == -1 ||
           LemonClient.speedUtil.getPlayerSpeed(target.defaultPlayer) > ((Double)this.maxSpeed.getValue()).doubleValue())
           continue;  basePos = getBestBasePos(pos);
         if (basePos == null)
           continue;
       }  double x = pos.func_177958_n() + 0.5D;
       double y = pos.func_177956_o() + 1.5625D;
       double z = pos.func_177952_p() + 0.5D;
       float targetDamage = DamageUtil.calculateDamage((EntityLivingBase)target.player, x, y, z, 5.0F, "Bed");
       if (targetDamage <= best.damage || (
         targetDamage < ((Double)this.baseMinDmg.getValue()).doubleValue() && !canPlace) || (
         (target.hp > ((Integer)this.facePlaceValue.getValue()).intValue()) ? (
         targetDamage < ((Double)this.minDmg.getValue()).doubleValue() && (targetDamage < ((Double)this.slowMinDmg.getValue()).doubleValue() || !((Boolean)this.slowFP.getValue()).booleanValue())) : (
         targetDamage < ((Double)this.fpMinDmg.getValue()).doubleValue())))
         continue;  float selfDamage = 0.0F;
       if (!self.player.func_184812_l_()) {
         selfDamage = DamageUtil.calculateDamage((EntityLivingBase)self.player, x, y, z, 5.0F, "Bed");
         if (selfDamage + ((Double)this.balance.getValue()).doubleValue() > ((Double)this.maxSelfDmg.getValue()).doubleValue() && (
           (targetDamage >= target.hp) ?
           !((Boolean)this.forcePlace.getValue()).booleanValue() :
           !((Boolean)this.ignore.getValue()).booleanValue()))
           continue;
         if (((Boolean)this.suicide.getValue()).booleanValue() && selfDamage + ((Double)this.balance.getValue()).doubleValue() >= self.hp)
           continue;
       }  best = new PlaceInfo(target, pos, targetDamage, selfDamage, basePos);
     }

     return best;
   }

   private PlaceInfo calculatePlacement(EntityInfo target, EntityInfo self, List<BlockPos> poslist) {
     PlaceInfo best = new PlaceInfo(target, null, (float)Math.min(Math.min(((Double)this.minDmg.getValue()).doubleValue(), ((Double)this.slowMinDmg.getValue()).doubleValue()), this.fpMinDmg.getMin()), -1.0F, null);
     if (target == null || self == null) return best;
     for (BlockPos pos : poslist) {
       double x = pos.func_177958_n() + 0.5D;
       double y = pos.func_177956_o() + 1.5625D;
       double z = pos.func_177952_p() + 0.5D;
       float targetDamage = DamageUtil.calculateDamage(target.entity, x, y, z, 5.0F, "Bed");
       float selfDamage = DamageUtil.calculateDamage((EntityLivingBase)self.player, x, y, z, 5.0F, "Bed");
       if (targetDamage < ((Double)this.minDmg.getValue()).doubleValue() && (targetDamage < ((Double)this.slowMinDmg.getValue()).doubleValue() || !((Boolean)this.slowFP.getValue()).booleanValue()) && targetDamage < ((Double)this.fpMinDmg.getValue()).doubleValue())
         continue;
       if (!self.player.func_184812_l_()) {
         if (selfDamage + ((Double)this.balance.getValue()).doubleValue() > ((Double)this.maxSelfDmg.getValue()).doubleValue() && !((Boolean)this.ignore.getValue()).booleanValue())
           continue;
         if (((Boolean)this.suicide.getValue()).booleanValue() && selfDamage + ((Double)this.balance.getValue()).doubleValue() >= self.hp)
           continue;
       }
       if (targetDamage > best.damage) {
         best = new PlaceInfo(target, pos, targetDamage, selfDamage, null);
       }
     }

     return best;
   }

   private boolean near(EntityInfo player) {
     boolean below = ((int)(player.defaultPlayer.field_70163_u + 0.5D) + 2 > this.headPos.field_177960_b);

     boolean near = ((player.defaultPlayer.func_70011_f(this.headPos.func_177958_n() + 0.5D, this.headPos.func_177956_o() + 0.25D, this.headPos.func_177952_p() + 0.5D) < 2.5D || player.defaultPlayer.func_70011_f(this.basePos.func_177958_n() + 0.5D, this.basePos.func_177956_o() + 0.25D, this.basePos.func_177952_p() + 0.5D) < 2.5D) && player.defaultPlayer.func_70032_d((Entity)mc.field_71439_g) <= 7.5D);

     boolean predictBelow = (player.player.field_70163_u + 1.0D > this.headPos.field_177960_b);

     boolean predictNear = ((player.player.func_70011_f(this.headPos.func_177958_n() + 0.5D, this.headPos.func_177956_o() + 0.25D, this.headPos.func_177952_p() + 0.5D) < 2.5D || player.player.func_70011_f(this.basePos.func_177958_n() + 0.5D, this.basePos.func_177956_o() + 0.25D, this.basePos.func_177952_p() + 0.5D) < 2.5D) && player.player.func_70032_d((Entity)mc.field_71439_g) <= 7.5D);
     return ((below && near) || (predictBelow && predictNear));
   }

   private boolean stuck(EntityPlayer player) {
     double distTraveledLastTickX = player.field_70165_t - player.field_70169_q;
     double distTraveledLastTickZ = player.field_70161_v - player.field_70166_s;
     double playerSpeed = distTraveledLastTickX * distTraveledLastTickX + distTraveledLastTickZ * distTraveledLastTickZ;
     return (player.field_70163_u - (int)player.field_70163_u > 0.3D || player.field_70143_R > 0.4D || playerSpeed > 3.0D);
   }

   private boolean stuck(EntityInfo target) {
     EntityPlayer player = target.defaultPlayer;
     EntityPlayer predict = target.player;
     boolean inAir = false;
     for (Vec3d vec3d : new Vec3d[] { new Vec3d(0.25D, 0.0D, 0.25D), new Vec3d(0.25D, 0.0D, -0.25D), new Vec3d(-0.25D, 0.0D, 0.25D), new Vec3d(-0.25D, 0.0D, -0.25D) }) {
       BlockPos pos = new BlockPos(player.field_70165_t + vec3d.field_72450_a, player.field_70163_u + 0.7D, player.field_70161_v + vec3d.field_72449_c);
       pos = pos.func_177977_b();
       if (BlockUtil.canReplace(pos) || BlockUtil.getBlock(pos) == Blocks.field_150324_C) {
         inAir = true;
         break;
       }
     }
     double y = predict.field_70163_u - player.field_70163_u;
     return (near(target) && (stuck(player) || stuck(predict) || inAir || y > 0.3D || y < -0.3D));
   }

   private int getPlaceDelay(boolean stuck) {
     if (this.damage >= ((Double)this.minDmg.getValue()).doubleValue()) {
       if (stuck) return ((Integer)this.stuckPlaceDelay.getValue()).intValue();
       return ((Integer)this.placeDelay.getValue()).intValue();
     }
     return ((Integer)this.slowPlaceDelay.getValue()).intValue();
   }

   private int getBreakDelay(boolean stuck) {
     if (this.damage >= ((Double)this.minDmg.getValue()).doubleValue()) {
       if (stuck) return ((Integer)this.stuckBreakDelay.getValue()).intValue();
       return ((Integer)this.breakDelay.getValue()).intValue();
     }
     return ((Integer)this.slowBreakDelay.getValue()).intValue();
   }

   private EntityInfo getNearestEntity(List<Entity> list) {
     Entity entity = list.stream().filter(target -> target instanceof EntityLivingBase).min(Comparator.comparing(p -> Float.valueOf(mc.field_71439_g.func_70032_d(p)))).orElse(null);
     return (entity == null) ? null : new EntityInfo((EntityLivingBase)entity);
   }

   private boolean canPlaceBed(BlockPos blockPos, boolean baseCheck) {
     if (!block(blockPos, (!((Boolean)this.allPossible.getValue()).booleanValue() || baseCheck), false)) return false;
     if (((Boolean)this.autorotate.getValue()).booleanValue() && !this.burrow) {
       for (EnumFacing facing : EnumFacing.field_82609_l) {
         if (facing != EnumFacing.UP && facing != EnumFacing.DOWN) {
           BlockPos blockPos1 = blockPos.func_177972_a(facing);
           if (block(blockPos1, baseCheck, true)) return true;
         }
       }  return false;
     }
     BlockPos pos = blockPos.func_177967_a(mc.field_71439_g.func_174811_aO(), -1);
     return (block(pos, baseCheck, true) && inRange(pos.func_177984_a()));
   }

   private boolean canPlaceBase(BlockPos pos) {
     if (((Boolean)this.detectBreak.getValue()).booleanValue() && ColorMain.INSTANCE.breakList.contains(pos)) return false;
     if (!inRange(pos)) return false;
     if (BurrowUtil.getBedFacing(pos) == null) return false;
     return (space(pos.func_177984_a()) && !intersectsWithEntity(pos));
   }

   private boolean needBase(BlockPos pos) {
     for (BlockPos side : this.sides) {
       BlockPos blockPos = pos.func_177971_a((Vec3i)side);
       if (space(blockPos.func_177984_a()) &&
         !BlockUtil.canReplace(blockPos) && solid(pos)) return false;
     }
     return true;
   }

   private BlockPos getBestBasePos(BlockPos pos) {
     if (BlockUtil.canReplace(pos)) {
       if (!inRange(pos)) return null;
       return pos;
     }

     BlockPos bestPos = null;
     double bestRange = 1000.0D;
     if (!((Boolean)this.autorotate.getValue()).booleanValue() || this.burrow) {
       BlockPos base = pos.func_177972_a(mc.field_71439_g.func_174811_aO());
       if (canPlaceBase(base)) return base;
     } else {
       for (BlockPos side : this.sides) {
         BlockPos base = pos.func_177971_a((Vec3i)side);
         if (canPlaceBase(base) && (
           bestPos == null || bestRange > mc.field_71439_g.func_174818_b(base))) {
           bestRange = mc.field_71439_g.func_174818_b(base);
           bestPos = base;
         }
       }
       return bestPos;
     }
     return null;
   }

   private boolean intersectsWithEntity(BlockPos pos) {
     for (Entity entity : mc.field_71441_e.field_72996_f) {
       if (!(entity instanceof net.minecraft.entity.item.EntityItem) && (
         new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ())) return true;
     }
     return false;
   }

   private boolean block(BlockPos pos, boolean baseCheck, boolean rangeCheck) {
     if (!space(pos.func_177984_a())) return false;
     if (BlockUtil.canReplace(pos))
     { if (baseCheck || !canPlaceBase(pos)) return false;  }
     else if (!((Boolean)this.highVersion.getValue()).booleanValue() && !solid(pos)) { return false; }
      return (!rangeCheck || inRange(pos.func_177984_a()));
   }

   private boolean isBed(BlockPos pos) {
     Block block = mc.field_71441_e.func_180495_p(pos).func_177230_c();
     return (block == Blocks.field_150324_C || block instanceof net.minecraft.block.BlockBed);
   }

   private boolean space(BlockPos pos) {
     return (mc.field_71441_e.func_175623_d(pos) || mc.field_71441_e.func_180495_p(pos).func_177230_c() == Blocks.field_150324_C);
   }

   private boolean solid(BlockPos pos) {
     return (!BlockUtil.isBlockUnSolid(pos) && !(mc.field_71441_e.func_180495_p(pos).func_177230_c() instanceof net.minecraft.block.BlockBed) && mc.field_71441_e.func_180495_p(pos).isSideSolid((IBlockAccess)mc.field_71441_e, pos, EnumFacing.UP) && (BlockUtil.getBlock(pos)).field_149787_q);
   }

   private boolean inRange(BlockPos pos) {
     double x = pos.field_177962_a - mc.field_71439_g.field_70165_t;
     double z = pos.field_177961_c - mc.field_71439_g.field_70161_v;
     double y = (pos.field_177960_b - (PlayerUtil.getEyesPos()).field_177960_b);
     double add = Math.sqrt(y * y) / 2.0D;
     return (x * x + z * z <= (((Double)this.range.getValue()).doubleValue() - add) * (((Double)this.range.getValue()).doubleValue() - add) && y * y <= ((Double)this.yRange.getValue()).doubleValue() * ((Double)this.yRange.getValue()).doubleValue());
   }

   private static boolean isPos2(BlockPos pos1, BlockPos pos2) {
     if (pos1 == null || pos2 == null)
       return false;
     return (pos1.field_177962_a == pos2.field_177962_a && pos1.field_177960_b == pos2.field_177960_b && pos1.field_177961_c == pos2.field_177961_c);
   }

   public void refill_bed() {
     if (!(mc.field_71462_r instanceof net.minecraft.client.gui.inventory.GuiContainer) || mc.field_71462_r instanceof net.minecraft.client.gui.inventory.GuiInventory) {
       int airSlot = isSpace();
       if (airSlot != -1) {
         for (int i = 9; i < 36; i++) {
           if (mc.field_71439_g.field_71071_by.func_70301_a(i).func_77973_b() == Items.field_151104_aV) {
             if (((String)this.clickMode.getValue()).equalsIgnoreCase("Quick")) {
               if (mc.field_71439_g.field_71071_by.func_70301_a(airSlot).func_77973_b() != Items.field_190931_a) mc.field_71442_b.func_187098_a(mc.field_71439_g.field_71069_bz.field_75152_c, airSlot + 36, 0, ClickType.QUICK_MOVE, (EntityPlayer)mc.field_71439_g);
               mc.field_71442_b.func_187098_a(mc.field_71439_g.field_71069_bz.field_75152_c, i, 0, ClickType.QUICK_MOVE, (EntityPlayer)mc.field_71439_g); break;
             }  if (((String)this.clickMode.getValue()).equalsIgnoreCase("Swap")) {
               mc.field_71442_b.func_187098_a(0, i, airSlot, ClickType.SWAP, (EntityPlayer)mc.field_71439_g); break;
             }
             mc.field_71442_b.func_187098_a(mc.field_71439_g.field_71069_bz.field_75152_c, i, 0, ClickType.PICKUP, (EntityPlayer)mc.field_71439_g);
             mc.field_71442_b.func_187098_a(mc.field_71439_g.field_71069_bz.field_75152_c, airSlot + 36, 0, ClickType.PICKUP, (EntityPlayer)mc.field_71439_g);
             break;
           }
         }
       }
     }
   }

   private int isSpace() {
     int slot = -1;
     if (((Boolean)this.force.getValue()).booleanValue()) {
       if (((String)this.refillMode.getValue()).equals("Only")) {
         int slot1 = ((Integer)this.slotS.getValue()).intValue() - 1;
         if (mc.field_71439_g.field_71071_by.func_70301_a(slot1).func_77973_b() != Items.field_151104_aV) {
           slot = slot1;
         }
       } else {
         for (int i = 0; i < 9; i++) {
           if (mc.field_71439_g.field_71071_by.func_70301_a(i).func_77973_b() != Items.field_151104_aV) {
             slot = i;
           }
         }

       }
     } else if (((String)this.refillMode.getValue()).equals("Only")) {
       int slot1 = ((Integer)this.slotS.getValue()).intValue() - 1;
       if (mc.field_71439_g.field_71071_by.func_70301_a(slot1).func_77973_b() == Items.field_190931_a) {
         slot = slot1;
       }
     } else {
       for (int i = 0; i < 9; i++) {
         if (mc.field_71439_g.field_71071_by.func_70301_a(i).func_77973_b() == Items.field_190931_a) {
           slot = i;
         }
       }
     }

     return slot;
   }

   private Vec3d getHitVecOffset(EnumFacing face) {
     Vec3i vec = face.func_176730_m();
     return new Vec3d((vec.field_177962_a * 0.5F + 0.5F), (vec.field_177960_b * 0.5F + 0.5F), (vec.field_177961_c * 0.5F + 0.5F));
   }

   private void switchTo(int slot) {
     if (slot > -1 && slot < 9) {
       if (((Boolean)this.packetSwitch.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); }
       else { mc.field_71439_g.field_71071_by.field_70461_c = slot; }
        if (((Boolean)this.update.getValue()).booleanValue()) mc.field_71442_b.func_78765_e();
       mc.field_71439_g.field_71070_bA.func_75142_b();
     }
   }

   private void swing(EnumHand hand) {
     if (((Boolean)this.packetSwing.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketAnimation(hand)); }
     else { mc.field_71439_g.func_184609_a(hand); }

   }
   private boolean inNether() {
     return (mc.field_71439_g.field_71093_bK == 0);
   }

   public void onEnable() {
     this.calctiming.reset();
     this.basetiming.reset();
     this.placetiming.reset();
     this.breaktiming.reset();
     this.updatetiming.reset();
     if (((Boolean)this.reset.getValue()).booleanValue()) {
       this.lastBestPlace = null;
       this.lastBestPos = null;
       this.managerClassRenderBlocks.blocks.clear();
       this.movingPlaceNow = new Vec3d(-1.0D, -1.0D, -1.0D);
       this.movingPosNow = new Vec3d(-1.0D, -1.0D, -1.0D);
     }
   }

   public void onDisable() {
     this.headPos = null;
     this.basePos = null;
     if (((Boolean)this.reset.getValue()).booleanValue()) {
       this.lastBestPlace = null;
       this.lastBestPos = null;
       this.managerClassRenderBlocks.blocks.clear();
       this.movingPlaceNow = new Vec3d(-1.0D, -1.0D, -1.0D);
       this.movingPosNow = new Vec3d(-1.0D, -1.0D, -1.0D);
     }
   }

   public void onWorldRender(RenderEvent event) {
     if (mc.field_71441_e == null)
       return;
     this.managerClassRenderBlocks.render();

     if (this.headPos == null || this.basePos == null)
       return;
     if (!((Boolean)this.anime.getValue()).booleanValue()) {
       drawRender();
     } else {
       this.lastBestPlace = this.headPos;
       this.lastBestPos = this.basePos;
     }

     if (((Boolean)this.fade.getValue()).booleanValue()) {
       this.managerClassRenderBlocks.addRender(this.headPos, this.basePos);
     }

     if (((Boolean)this.anime.getValue()).booleanValue() && this.lastBestPlace != null && this.lastBestPos != null) {
       if (this.movingPlaceNow.field_72448_b == -1.0D && this.movingPlaceNow.field_72450_a == -1.0D && this.movingPlaceNow.field_72449_c == -1.0D) {
         this.movingPlaceNow = new Vec3d(this.lastBestPlace.func_177958_n(), this.lastBestPlace.func_177956_o(), this.lastBestPlace.func_177952_p());
       }

       if (this.movingPosNow.field_72448_b == -1.0D && this.movingPosNow.field_72450_a == -1.0D && this.movingPosNow.field_72449_c == -1.0D) {
         this.movingPosNow = new Vec3d(this.lastBestPos.func_177958_n(), this.lastBestPos.func_177956_o(), this.lastBestPos.func_177952_p());
       }

       this

         .movingPlaceNow = new Vec3d(this.movingPlaceNow.field_72450_a + (this.lastBestPlace.func_177958_n() - this.movingPlaceNow.field_72450_a) * ((Double)this.movingPlaceSpeed.getValue()).floatValue(), this.movingPlaceNow.field_72448_b + (this.lastBestPlace.func_177956_o() - this.movingPlaceNow.field_72448_b) * ((Double)this.movingPlaceSpeed.getValue()).floatValue(), this.movingPlaceNow.field_72449_c + (this.lastBestPlace.func_177952_p() - this.movingPlaceNow.field_72449_c) * ((Double)this.movingPlaceSpeed.getValue()).floatValue());

       this

         .movingPosNow = new Vec3d(this.movingPosNow.field_72450_a + (this.lastBestPos.func_177958_n() - this.movingPosNow.field_72450_a) * ((Double)this.movingPlaceSpeed.getValue()).floatValue(), this.movingPosNow.field_72448_b + (this.lastBestPos.func_177956_o() - this.movingPosNow.field_72448_b) * ((Double)this.movingPlaceSpeed.getValue()).floatValue(), this.movingPosNow.field_72449_c + (this.lastBestPos.func_177952_p() - this.movingPosNow.field_72449_c) * ((Double)this.movingPlaceSpeed.getValue()).floatValue());

       drawBoxMain(this.movingPlaceNow.field_72450_a, this.movingPlaceNow.field_72448_b, this.movingPlaceNow.field_72449_c, this.movingPosNow.field_72450_a, this.movingPosNow.field_72448_b, this.movingPosNow.field_72449_c);

       if (Math.abs(this.movingPlaceNow.field_72450_a - this.lastBestPlace.func_177958_n()) <= 0.125D && Math.abs(this.movingPlaceNow.field_72448_b - this.lastBestPlace.func_177956_o()) <= 0.125D && Math.abs(this.movingPlaceNow.field_72449_c - this.lastBestPlace.func_177952_p()) <= 0.125D) {
         this.lastBestPlace = null;
       }

       if (Math.abs(this.movingPosNow.field_72450_a - this.lastBestPos.func_177958_n()) <= 0.125D && Math.abs(this.movingPosNow.field_72448_b - this.lastBestPos.func_177956_o()) <= 0.125D && Math.abs(this.movingPosNow.field_72449_c - this.lastBestPos.func_177952_p()) <= 0.125D) {
         this.lastBestPos = null;
       }
     }
   }

   private void drawAnimationRender(AxisAlignedBB box1, AxisAlignedBB box2) {
     AxisAlignedBB box, nBox1 = new AxisAlignedBB(box1.field_72340_a, box1.field_72338_b, box1.field_72339_c, box1.field_72340_a + 1.0D, box1.field_72338_b + 0.5625D, box1.field_72339_c + 1.0D), nBox2 = new AxisAlignedBB(box2.field_72340_a, box2.field_72338_b, box2.field_72339_c, box2.field_72340_a + 1.0D, box2.field_72338_b + 0.5625D, box2.field_72339_c + 1.0D);

     boolean x1 = (box1.field_72340_a < box2.field_72340_a);
     boolean z2 = (box1.field_72339_c > box2.field_72339_c);
     if (x1)
     { if (z2) { box = new AxisAlignedBB(box1.field_72340_a, box1.field_72338_b, box2.field_72339_c, box2.field_72340_a + 1.0D, box2.field_72338_b + 0.5625D, box1.field_72339_c + 1.0D); }
       else { box = new AxisAlignedBB(box1.field_72340_a, box1.field_72338_b, box1.field_72339_c, box2.field_72340_a + 1.0D, box2.field_72338_b + 0.5625D, box2.field_72339_c + 1.0D); }
        }
     else if (z2) { box = new AxisAlignedBB(box2.field_72340_a, box1.field_72338_b, box2.field_72339_c, box1.field_72340_a + 1.0D, box2.field_72338_b + 0.5625D, box1.field_72339_c + 1.0D); }
     else { box = new AxisAlignedBB(box2.field_72340_a, box1.field_72338_b, box1.field_72339_c, box1.field_72340_a + 1.0D, box2.field_72338_b + 0.5625D, box2.field_72339_c + 1.0D); }

     if ((new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue())).equals(new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()))) {
       RenderUtil.drawBox(box, false, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 63);
       if (((Boolean)this.outline.getValue()).booleanValue()) RenderUtil.drawBoundingBox(box, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), 255));
     } else {
       switch (this.face) {
         case "WEST":
           if (((Boolean)this.gradient.getValue()).booleanValue()) {
             RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 16);
             RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 32);
             if (((Boolean)this.outline.getValue()).booleanValue()) {
               RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), 0, 16);
               RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), 0, 32);
             }  break;
           }
           RenderUtil.drawBox(nBox1, false, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 31);
           RenderUtil.drawBox(nBox2, false, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 47);
           if (((Boolean)this.outline.getValue()).booleanValue()) {
             RenderUtil.drawBoundingBox(nBox1, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()));
             RenderUtil.drawBoundingBox(nBox2, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), ((Integer)this.outAlpha.getValue()).intValue()));
           }
           break;

         case "EAST":
           if (((Boolean)this.gradient.getValue()).booleanValue()) {
             RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 32);
             RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 16);
             if (((Boolean)this.outline.getValue()).booleanValue()) {
               RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), 0, 32);
               RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), 0, 16);
             }  break;
           }
           RenderUtil.drawBox(nBox1, false, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 47);
           RenderUtil.drawBox(nBox2, false, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 31);
           if (((Boolean)this.outline.getValue()).booleanValue()) {
             RenderUtil.drawBoundingBox(nBox1, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()));
             RenderUtil.drawBoundingBox(nBox2, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), ((Integer)this.outAlpha.getValue()).intValue()));
           }
           break;

         case "SOUTH":
           if (((Boolean)this.gradient.getValue()).booleanValue()) {
             RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 8);
             RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 4);
             if (((Boolean)this.outline.getValue()).booleanValue()) {
               RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), 0, 8);
               RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), 0, 4);
             }  break;
           }
           RenderUtil.drawBox(nBox1, false, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 59);
           RenderUtil.drawBox(nBox2, false, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 55);
           if (((Boolean)this.outline.getValue()).booleanValue()) {
             RenderUtil.drawBoundingBox(nBox1, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()));
             RenderUtil.drawBoundingBox(nBox2, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), ((Integer)this.outAlpha.getValue()).intValue()));
           }
           break;

         case "NORTH":
           if (((Boolean)this.gradient.getValue()).booleanValue()) {
             RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 4);
             RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 8);
             if (((Boolean)this.outline.getValue()).booleanValue()) {
               RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), 0, 4);
               RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), 0, 8);
             }  break;
           }
           RenderUtil.drawBox(nBox1, false, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 55);
           RenderUtil.drawBox(nBox2, false, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 59);
           if (((Boolean)this.outline.getValue()).booleanValue()) {
             RenderUtil.drawBoundingBox(nBox1, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()));
             RenderUtil.drawBoundingBox(nBox2, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), ((Integer)this.outAlpha.getValue()).intValue()));
           }
           break;
       }

     }
     if (((Boolean)this.showDamage.getValue()).booleanValue()) {
       String[] damageText = { String.format("%.1f", new Object[] { Float.valueOf(this.damage) }) };
       if (((Boolean)this.showSelfDamage.getValue()).booleanValue()) {
         damageText = new String[] { String.format("%.1f", new Object[] { Float.valueOf(this.damage) }) + "/" + String.format("%.1f", new Object[] { Float.valueOf(this.selfDamage) }) };
       }
       RenderUtil.drawNametag(box1.field_72340_a + 0.5D, box1.field_72338_b + 0.28125D, box1.field_72339_c + 0.5D, damageText, new GSColor(255, 255, 255), 1, 0.02666666666666667D, 0.0D);
     }
   }

   private void drawFade(BlockPos render, BlockPos render2, int alpha, int outlineAlpha) {
     if (render == null || render2 == null || alpha < 0 || outlineAlpha < 0)
       return;
     if ((new GSColor(this.color.getValue(), alpha)).equals(new GSColor(this.color2.getValue(), alpha))) {
       AxisAlignedBB box;
       if (render.field_177962_a - render2.field_177962_a < 0 || render.field_177961_c - render2.field_177961_c < 0) { box = new AxisAlignedBB(render.field_177962_a, render.field_177960_b, render.field_177961_c, (render2.func_177958_n() + 1), render2.func_177956_o() + 0.5625D, (render2.func_177952_p() + 1)); }
       else { box = new AxisAlignedBB(render2.field_177962_a, render2.field_177960_b, render2.field_177961_c, (render.func_177958_n() + 1), render.func_177956_o() + 0.5625D, (render.func_177952_p() + 1)); }
        RenderUtil.drawBox(box, false, 0.5625D, new GSColor(this.color.getValue(), alpha), 63);
       if (((Boolean)this.outline.getValue()).booleanValue()) RenderUtil.drawBoundingBox(box, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), outlineAlpha));

     } else if (((Boolean)this.gradient.getValue()).booleanValue()) {
       AxisAlignedBB box;
       if (render.field_177962_a - render2.field_177962_a < 0 || render.field_177961_c - render2.field_177961_c < 0) { box = new AxisAlignedBB(render.field_177962_a, render.field_177960_b, render.field_177961_c, (render2.func_177958_n() + 1), render2.func_177956_o() + 0.5625D, (render2.func_177952_p() + 1)); }
       else { box = new AxisAlignedBB(render2.field_177962_a, render2.field_177960_b, render2.field_177961_c, (render.func_177958_n() + 1), render.func_177956_o() + 0.5625D, (render.func_177952_p() + 1)); }
        if (render.field_177962_a - render2.field_177962_a < 0) {
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color.getValue(), alpha), 0, 16);
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color2.getValue(), alpha), 0, 32);
         if (((Boolean)this.outline.getValue()).booleanValue()) {
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), outlineAlpha), 0, 16);
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), outlineAlpha), 0, 32);
         }

       } else if (render.field_177961_c - render2.field_177961_c < 0) {
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color.getValue(), alpha), 0, 4);
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color2.getValue(), alpha), 0, 8);
         if (((Boolean)this.outline.getValue()).booleanValue()) {
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), outlineAlpha), 0, 4);
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), outlineAlpha), 0, 8);
         }
       } else if (render.field_177961_c - render2.field_177961_c == 0) {
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color.getValue(), alpha), 0, 32);
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color2.getValue(), alpha), 0, 16);
         if (((Boolean)this.outline.getValue()).booleanValue()) {
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), outlineAlpha), 0, 32);
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), outlineAlpha), 0, 16);
         }
       } else {
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color.getValue(), alpha), 0, 8);
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color2.getValue(), alpha), 0, 4);
         if (((Boolean)this.outline.getValue()).booleanValue()) {
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), outlineAlpha), 0, 8);
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), outlineAlpha), 0, 4);
         }

       }

     }
     else if (render.field_177962_a - render2.field_177962_a < 0) {
       RenderUtil.drawBox(render, 0.5625D, new GSColor(this.color.getValue(), alpha), 31);
       RenderUtil.drawBox(render2, 0.5625D, new GSColor(this.color2.getValue(), alpha), 47);
       if (((Boolean)this.outline.getValue()).booleanValue()) {
         RenderUtil.drawBoundingBoxDire(render, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), outlineAlpha), outlineAlpha, 31);
         RenderUtil.drawBoundingBoxDire(render2, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), outlineAlpha), outlineAlpha, 47);
       }

     } else if (render.field_177961_c - render2.field_177961_c < 0) {
       RenderUtil.drawBox(render, 0.5625D, new GSColor(this.color.getValue(), alpha), 55);
       RenderUtil.drawBox(render2, 0.5625D, new GSColor(this.color2.getValue(), alpha), 59);
       if (((Boolean)this.outline.getValue()).booleanValue()) {
         RenderUtil.drawBoundingBoxDire(render, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), outlineAlpha), outlineAlpha, 55);
         RenderUtil.drawBoundingBoxDire(render2, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), outlineAlpha), outlineAlpha, 59);
       }
     } else if (render.field_177961_c - render2.field_177961_c == 0) {
       RenderUtil.drawBox(render, 0.5625D, new GSColor(this.color.getValue(), alpha), 47);
       RenderUtil.drawBox(render2, 0.5625D, new GSColor(this.color2.getValue(), alpha), 31);
       if (((Boolean)this.outline.getValue()).booleanValue()) {
         RenderUtil.drawBoundingBoxDire(render, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), outlineAlpha), outlineAlpha, 47);
         RenderUtil.drawBoundingBoxDire(render2, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), outlineAlpha), outlineAlpha, 31);
       }
     } else {
       RenderUtil.drawBox(render, 0.5625D, new GSColor(this.color.getValue(), alpha), 59);
       RenderUtil.drawBox(render2, 0.5625D, new GSColor(this.color2.getValue(), alpha), 55);
       if (((Boolean)this.outline.getValue()).booleanValue()) {
         RenderUtil.drawBoundingBoxDire(render, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), outlineAlpha), outlineAlpha, 59);
         RenderUtil.drawBoundingBoxDire(render2, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), outlineAlpha), outlineAlpha, 47);
       }
     }
   }

   private void drawRender() {
     if ((new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue())).equals(new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()))) {
       AxisAlignedBB box;
       if (this.headPos.field_177962_a - this.basePos.field_177962_a < 0 || this.headPos.field_177961_c - this.basePos.field_177961_c < 0) { box = new AxisAlignedBB(this.headPos.field_177962_a, this.headPos.field_177960_b, this.headPos.field_177961_c, (this.basePos.func_177958_n() + 1), this.basePos.func_177956_o() + 0.5625D, (this.basePos.func_177952_p() + 1)); }
       else { box = new AxisAlignedBB(this.basePos.field_177962_a, this.basePos.field_177960_b, this.basePos.field_177961_c, (this.headPos.func_177958_n() + 1), this.headPos.func_177956_o() + 0.5625D, (this.headPos.func_177952_p() + 1)); }
        RenderUtil.drawBox(box, false, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 63);
       if (((Boolean)this.outline.getValue()).booleanValue()) RenderUtil.drawBoundingBox(box, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), 255));

     } else if (((Boolean)this.gradient.getValue()).booleanValue()) {
       AxisAlignedBB box;
       if (this.headPos.field_177962_a - this.basePos.field_177962_a < 0 || this.headPos.field_177961_c - this.basePos.field_177961_c < 0) { box = new AxisAlignedBB(this.headPos.field_177962_a, this.headPos.field_177960_b, this.headPos.field_177961_c, (this.basePos.func_177958_n() + 1), this.basePos.func_177956_o() + 0.5625D, (this.basePos.func_177952_p() + 1)); }
       else { box = new AxisAlignedBB(this.basePos.field_177962_a, this.basePos.field_177960_b, this.basePos.field_177961_c, (this.headPos.func_177958_n() + 1), this.headPos.func_177956_o() + 0.5625D, (this.headPos.func_177952_p() + 1)); }
        if (this.headPos.field_177962_a - this.basePos.field_177962_a < 0) {
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 16);
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 32);
         if (((Boolean)this.outline.getValue()).booleanValue()) {
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), 255), 0, 16);
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), 255), 0, 32);
         }

       } else if (this.headPos.field_177961_c - this.basePos.field_177961_c < 0) {
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 4);
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 8);
         if (((Boolean)this.outline.getValue()).booleanValue()) {
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), 255), 0, 4);
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), 255), 0, 8);
         }
       } else if (this.headPos.field_177961_c - this.basePos.field_177961_c == 0) {
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 32);
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 16);
         if (((Boolean)this.outline.getValue()).booleanValue()) {
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), 255), 0, 32);
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), 255), 0, 16);
         }
       } else {
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 8);
         RenderUtil.drawBoxDire(box, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 0, 4);
         if (((Boolean)this.outline.getValue()).booleanValue()) {
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), 255), 0, 8);
           RenderUtil.drawBoundingBoxDire(box, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), 255), 0, 4);
         }

       }

     } else if (this.headPos.field_177962_a - this.basePos.field_177962_a < 0) {
       RenderUtil.drawBox(this.headPos, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 31);
       RenderUtil.drawBox(this.basePos, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 47);
       if (((Boolean)this.outline.getValue()).booleanValue()) {
         RenderUtil.drawBoundingBoxDire(this.headPos, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), ((Integer)this.outAlpha.getValue()).intValue(), 31);
         RenderUtil.drawBoundingBoxDire(this.basePos, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), ((Integer)this.outAlpha.getValue()).intValue(), 47);
       }

     } else if (this.headPos.field_177961_c - this.basePos.field_177961_c < 0) {
       RenderUtil.drawBox(this.headPos, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 55);
       RenderUtil.drawBox(this.basePos, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 59);
       if (((Boolean)this.outline.getValue()).booleanValue()) {
         RenderUtil.drawBoundingBoxDire(this.headPos, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), ((Integer)this.outAlpha.getValue()).intValue(), 55);
         RenderUtil.drawBoundingBoxDire(this.basePos, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), ((Integer)this.outAlpha.getValue()).intValue(), 59);
       }
     } else if (this.headPos.field_177961_c - this.basePos.field_177961_c == 0) {
       RenderUtil.drawBox(this.headPos, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 47);
       RenderUtil.drawBox(this.basePos, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 31);
       if (((Boolean)this.outline.getValue()).booleanValue()) {
         RenderUtil.drawBoundingBoxDire(this.headPos, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), ((Integer)this.outAlpha.getValue()).intValue(), 47);
         RenderUtil.drawBoundingBoxDire(this.basePos, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), ((Integer)this.outAlpha.getValue()).intValue(), 31);
       }
     } else {
       RenderUtil.drawBox(this.headPos, 0.5625D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 59);
       RenderUtil.drawBox(this.basePos, 0.5625D, new GSColor(this.color2.getValue(), ((Integer)this.alpha.getValue()).intValue()), 55);
       if (((Boolean)this.outline.getValue()).booleanValue()) {
         RenderUtil.drawBoundingBoxDire(this.headPos, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), ((Integer)this.outAlpha.getValue()).intValue(), 59);
         RenderUtil.drawBoundingBoxDire(this.basePos, 0.5625D, ((Integer)this.width.getValue()).intValue(), new GSColor(this.color2.getValue(), ((Integer)this.outAlpha.getValue()).intValue()), ((Integer)this.outAlpha.getValue()).intValue(), 55);
       }
     }

     if (((Boolean)this.showDamage.getValue()).booleanValue()) {
       String[] damageText = { String.format("%.1f", new Object[] { Float.valueOf(this.damage) }) };
       if (((Boolean)this.showSelfDamage.getValue()).booleanValue()) {
         damageText = new String[] { String.format("%.1f", new Object[] { Float.valueOf(this.damage) }) + "/" + String.format("%.1f", new Object[] { Float.valueOf(this.selfDamage) }) };
       }
       RenderUtil.drawNametag(this.headPos.func_177958_n() + 0.5D, this.headPos.func_177956_o() + 0.28125D, this.headPos.func_177952_p() + 0.5D, damageText, new GSColor(255, 255, 255), 1, 0.02666666666666667D, 0.0D);
     }
   }

   class renderBlock { private final BlockPos pos;
     private final BlockPos pos2;
     private long start;

     public renderBlock(BlockPos pos, BlockPos pos2) {
       this.start = System.currentTimeMillis();
       this.pos = pos;
       this.pos2 = pos2;
     }

     void resetTime() {
       this.start = System.currentTimeMillis();
     }

     void render() {
       BedAura.this.drawBoxMain(this.pos, this.pos2, returnGradient(), returnOutlineGradient());
     }

     public int returnGradient() {
       long end = this.start + ((Integer)BedAura.this.lifeTime.getValue()).intValue();
       int result = (int)((float)(end - System.currentTimeMillis()) / (float)(end - this.start) * 100.0F);
       if (result < 0) {
         result = 0;
       }
       int startFade = ((Integer)BedAura.this.fadeAlpha.getValue()).intValue();
       int endFade = 0;

       return (int)((startFade - endFade) * result / 100.0D);
     }
     public int returnOutlineGradient() {
       long end = this.start + ((Integer)BedAura.this.lifeTime.getValue()).intValue();
       int result = (int)((float)(end - System.currentTimeMillis()) / (float)(end - this.start) * 100.0F);
       if (result < 0) {
         result = 0;
       }
       int startFade = 255;
       int endFade = 0;

       return (int)((startFade - endFade) * result / 100.0D);
     } }

   AxisAlignedBB getBox(double x, double y, double z) {
     double maxX = x + 1.0D;
     double maxZ = z + 1.0D;
     return new AxisAlignedBB(x, y, z, maxX, y, maxZ);
   }

   void drawBoxMain(BlockPos pos, BlockPos pos2, int alpha, int outline) {
     drawFade(pos, pos2, alpha, outline);
   }

   void drawBoxMain(double x, double y, double z, double x2, double y2, double z2) {
     AxisAlignedBB box = getBox(x, y, z);
     AxisAlignedBB box2 = getBox(x2, y2, z2);
     box = new AxisAlignedBB(box.field_72340_a, box.field_72337_e, box.field_72339_c, box.field_72336_d, box.field_72337_e + 0.5625D, box.field_72334_f);
     box2 = new AxisAlignedBB(box2.field_72340_a, box2.field_72337_e, box2.field_72339_c, box2.field_72336_d, box2.field_72337_e + 0.5625D, box2.field_72334_f);
     drawAnimationRender(box, box2);
   }

   class managerClassRenderBlocks {
     ArrayList<BedAura.renderBlock> blocks = new ArrayList<>();

     void update(int time) {
       this.blocks.removeIf(e -> (System.currentTimeMillis() - e.start > time));
     }
     void render() {
       this.blocks.forEach(e -> {
             if (BedAura.this.headPos != null && ((BedAura.isPos2(e.pos, BedAura.this.headPos) && BedAura.isPos2(e.pos2, BedAura.this.basePos)) || (BedAura.isPos2(e.pos2, BedAura.this.headPos) && BedAura.isPos2(e.pos, BedAura.this.basePos)))) {
               e.resetTime();
             } else {
               e.render();
             }
           });
     }
     void addRender(BlockPos pos, BlockPos pos2) {
       boolean render = true;
       for (BedAura.renderBlock block : this.blocks) {
         if ((BedAura.isPos2(block.pos, pos) && BedAura.isPos2(block.pos2, pos2)) || (BedAura.isPos2(block.pos2, pos2) && BedAura.isPos2(block.pos, pos))) {
           render = false;
           block.resetTime();
           break;
         }
       }
       if (render) {
         this.blocks.add(new BedAura.renderBlock(pos, pos2));
       }
     }
   }

   public String getHudInfo() {
     Entity currentTarget = null;
     if (this.target != null) {
       currentTarget = (this.target.defaultPlayer == null) ? (Entity)this.target.entity : (Entity)this.target.defaultPlayer;
     }
     boolean isNull = (currentTarget == null);
     switch ((String)this.hudDisplay.getValue()) {
       case "Target":
         return isNull ? ("[" + ChatFormatting.WHITE + "None" + ChatFormatting.GRAY + "]") : ("[" + ChatFormatting.WHITE + currentTarget
           .func_70005_c_() + ChatFormatting.GRAY + "]");

       case "Damage":
         return "[" + ChatFormatting.WHITE + String.format("%.1f", new Object[] { Float.valueOf(this.damage)
             }) + (((Boolean)this.hudSelfDamage.getValue()).booleanValue() ? (" Self: " + String.format("%.1f", new Object[] { Float.valueOf(this.selfDamage) })) : "") + ChatFormatting.GRAY + "]";

       case "Both":
         return "[" + ChatFormatting.WHITE + (isNull ? "None" : currentTarget.func_70005_c_()) + " " +
           String.format("%.1f", new Object[] { Float.valueOf(this.damage)
             }) + (((Boolean)this.hudSelfDamage.getValue()).booleanValue() ? (" Self: " + String.format("%.1f", new Object[] { Float.valueOf(this.selfDamage) })) : "") + ChatFormatting.GRAY + "]";
     }

     return "";
   }
   class PlaceInfo { BedAura.EntityInfo target; BlockPos placePos;
     BlockPos basePos;
     float damage;
     float selfDamage;

     public PlaceInfo(BedAura.EntityInfo target, BlockPos placePos, float damage, float selfDamage, BlockPos basePos) {
       this.target = target;
       this.placePos = placePos;
       this.damage = damage;
       this.selfDamage = selfDamage;
       this.basePos = basePos;
     } }

   class EntityInfo {
     EntityPlayer player = null; EntityPlayer defaultPlayer = null;
     EntityLivingBase entity = null; double hp;

     public EntityInfo(EntityPlayer player, boolean predict) {
       if (player == null)
         return;  this.defaultPlayer = player;
       this.player = predict ? PredictUtil.predictPlayer((EntityLivingBase)player, new PredictUtil.PredictSettings(((BedAura.MoveRotation)BedAura.this.playerSpeed.get(player)).tick, ((Boolean)BedAura.this.calculateYPredict.getValue()).booleanValue(), ((Integer)BedAura.this.startDecrease.getValue()).intValue(), ((Integer)BedAura.this.exponentStartDecrease.getValue()).intValue(), ((Integer)BedAura.this.decreaseY.getValue()).intValue(), ((Integer)BedAura.this.exponentDecreaseY.getValue()).intValue(), ((Boolean)BedAura.this.splitXZ.getValue()).booleanValue(), ((Boolean)BedAura.this.manualOutHole.getValue()).booleanValue(), ((Boolean)BedAura.this.aboveHoleManual.getValue()).booleanValue(), ((Boolean)BedAura.this.stairPredict.getValue()).booleanValue(), ((Integer)BedAura.this.nStair.getValue()).intValue(), ((Double)BedAura.this.speedActivationStair.getValue()).doubleValue())) : player;
       this.hp = (player.func_110143_aJ() + player.func_110139_bj());
     }
     public EntityInfo(EntityLivingBase entity) {
       if (entity == null)
         return;  this.entity = entity;
       this.hp = (entity.func_110143_aJ() + entity.func_110139_bj());
     } }

   class MoveRotation {
     double yaw;
     double lastYaw;
     int tick;

     public MoveRotation(EntityPlayer player, double lastYaw, int tick) {
       this.yaw = (RotationUtil.getRotationTo(player.func_174791_d(), new Vec3d(player.field_70169_q, player.field_70167_r, player.field_70166_s))).field_189982_i;
       this.lastYaw = lastYaw;
       double difference = this.yaw - lastYaw;
       if ((lastYaw != 512.0D && (difference > ((Double)BedAura.this.resetRotate.getValue()).doubleValue() || difference < -((Double)BedAura.this.resetRotate.getValue()).doubleValue())) || LemonClient.speedUtil.getPlayerSpeed(player) == 0.0D) {
         this.tick = 0;
         return;
       }
       this.tick = tick;
     }
   }
 }
