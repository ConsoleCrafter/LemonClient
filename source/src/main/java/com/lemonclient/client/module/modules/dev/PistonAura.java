package com.lemonclient.client.module.modules.dev;

 import net.minecraft.util.math.BlockPos;
import me.zero.alpine.listener.EventHandler;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.util.math.AxisAlignedBB;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.event.events.RenderEvent;
 import me.zero.alpine.listener.Listener;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.entity.Entity;
 import java.util.List;
 import com.lemonclient.api.util.misc.Timing;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.block.Block;
 import net.minecraft.util.math.Vec3i;
 import net.minecraft.util.SoundCategory;
 import net.minecraft.network.play.server.SPacketSoundEffect;
 import net.minecraft.network.play.client.CPacketUseEntity;
 import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.play.client.CPacketEntityAction;
 import net.minecraft.network.play.client.CPacketClickWindow;
 import net.minecraft.network.Packet;
 import net.minecraft.item.ItemStack;
 import net.minecraft.item.ItemBlock;
 import net.minecraft.item.Item;
 import net.minecraft.inventory.ClickType;
 import net.minecraft.init.SoundEvents;
 import net.minecraft.init.MobEffects;
 import net.minecraft.init.Items;
 import net.minecraft.init.Blocks;
 import net.minecraft.block.properties.IProperty;
 import java.util.stream.Collectors;
 import java.util.Iterator;
 import java.util.Comparator;
 import java.util.Arrays;
 import java.util.ArrayList;
 import com.lemonclient.client.module.modules.qwq.AutoEz;
 import com.lemonclient.client.module.modules.gui.ColorMain;
 import com.lemonclient.api.util.world.combat.DamageUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.render.RenderUtil;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.player.MathUtil;
 import com.lemonclient.api.util.misc.CrystalUtil;
 import com.mojang.realmsclient.gui.ChatFormatting;
 import com.google.common.collect.UnmodifiableIterator;
 import com.google.common.collect.ImmutableMap;

 @Declaration(name = "PistonAura", category = Category.Dev)
 public class PistonAura extends Module {
   public static PistonAura INSTANCE;
   public boolean autoCrystal;
   ModeSetting page;
   IntegerSetting maxTarget;
   DoubleSetting range;
   IntegerSetting maxY;
   IntegerSetting delay;
   IntegerSetting baseDelay;
   IntegerSetting startBreakDelay;
   IntegerSetting breakDelay;
   BooleanSetting alwaysCalc;
   BooleanSetting pistonCheck;
   BooleanSetting entityCheck;
   BooleanSetting base;
   BooleanSetting fiveB;
   BooleanSetting push;
   BooleanSetting crystal;
   BooleanSetting fire;
   BooleanSetting fireCheck;
   BooleanSetting different;
   IntegerSetting maxPos;
   ModeSetting redstone;
   BooleanSetting packetPlace;
   BooleanSetting packet;
   BooleanSetting packetBreak;
   BooleanSetting antiWeakness;
   BooleanSetting swingArm;
   BooleanSetting silentSwitch;
   BooleanSetting packetSwitch;
   BooleanSetting crystalBypass;
   BooleanSetting force;
   BooleanSetting strict;
   BooleanSetting rotate;
   BooleanSetting pistonRotate;
   BooleanSetting raytrace;
   BooleanSetting baseRaytrace;
   DoubleSetting forceRange;
   BooleanSetting pauseEat;
   BooleanSetting pause1;
   DoubleSetting maxSelfSpeed;
   DoubleSetting maxTargetSpeed;
   BooleanSetting bypass;
   BooleanSetting dance;
   BooleanSetting render;
   BooleanSetting fireRender;
   BooleanSetting box;
   BooleanSetting outline;
   BooleanSetting iq;
   DoubleSetting speed;
   BooleanSetting hud;
   Vec3d movingPistonNow;
   BlockPos lastBestPiston;
   Vec3d movingCrystalNow;
   BlockPos lastBestCrystal;
   Vec3d movingRedstoneNow;
   BlockPos lastBestRedstone;

   public PistonAura() { this.page = registerMode("Page", Arrays.asList(new String[] { "Calc", "General", "Render" }), "Calc");

     this.maxTarget = registerInteger("Max Target", 1, 1, 10, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.range = registerDouble("Range", 6.0D, 0.0D, 10.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.maxY = registerInteger("MaxY", 3, 1, 5, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.delay = registerInteger("Delay", 20, 0, 100, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.baseDelay = registerInteger("Base Delay", 0, 0, 100, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.startBreakDelay = registerInteger("Start Break Delay", 0, 0, 100, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.breakDelay = registerInteger("Break Delay", 0, 0, 100, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.alwaysCalc = registerBoolean("Loop Calc", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.pistonCheck = registerBoolean("Piston Check", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.entityCheck = registerBoolean("Crystal Check", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.base = registerBoolean("Base", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.fiveB = registerBoolean("5b Mode", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.push = registerBoolean("Push To Block", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.crystal = registerBoolean("Crystal Detect", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.fire = registerBoolean("Fire", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.fireCheck = registerBoolean("Fire Check", true, () -> Boolean.valueOf((((Boolean)this.fire.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Calc"))));
     this.different = registerBoolean("Different Pos", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Calc")));
     this.maxPos = registerInteger("Max Pos", 10, 1, 25, () -> Boolean.valueOf((((Boolean)this.different.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Calc"))));

     this.redstone = registerMode("Redstone", Arrays.asList(new String[] { "Block", "Torch", "Both" }), "Block", () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.packetPlace = registerBoolean("Packet Place", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.packet = registerBoolean("Packet Crystal", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.packetBreak = registerBoolean("Packet Break", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.antiWeakness = registerBoolean("Anti Weakness", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.swingArm = registerBoolean("Swing Arm", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.silentSwitch = registerBoolean("Switch Back", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.packetSwitch = registerBoolean("Packet Switch", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.crystalBypass = registerBoolean("Crystal Bypass", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.force = registerBoolean("Force Bypass", false, () -> Boolean.valueOf((((Boolean)this.crystalBypass.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));
     this.strict = registerBoolean("Strict", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.rotate = registerBoolean("Rotate", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.pistonRotate = registerBoolean("Piston Rotate", true, () -> Boolean.valueOf((((Boolean)this.rotate.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));
     this.raytrace = registerBoolean("RayTrace", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.baseRaytrace = registerBoolean("Base RayTrace", true, () -> Boolean.valueOf((((Boolean)this.base.getValue()).booleanValue() && ((Boolean)this.raytrace.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));
     this.forceRange = registerDouble("Force Range", 3.0D, 0.0D, 6.0D, () -> Boolean.valueOf((((Boolean)this.raytrace.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));
     this.pauseEat = registerBoolean("Pause When Eating", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.pause1 = registerBoolean("Pause When Burrow", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.maxSelfSpeed = registerDouble("Max Self Speed", 10.0D, 0.0D, 50.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.maxTargetSpeed = registerDouble("Max Target Speed", 10.0D, 0.0D, 50.0D, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.bypass = registerBoolean("Bypass", false, () -> Boolean.valueOf((((Boolean)this.silentSwitch.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));
     this.dance = registerBoolean("Hotbar Dance (?", false, () -> Boolean.valueOf((((Boolean)this.silentSwitch.getValue()).booleanValue() && ((Boolean)this.bypass.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));

     this.render = registerBoolean("Render", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Render")));
     this.fireRender = registerBoolean("Fire Render", false, () -> Boolean.valueOf((((Boolean)this.render.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Render"))));
     this.box = registerBoolean("Box", false, () -> Boolean.valueOf((((Boolean)this.render.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Render"))));
     this.outline = registerBoolean("Outline", false, () -> Boolean.valueOf((((Boolean)this.render.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Render"))));
     this.iq = registerBoolean("IQ", false, () -> Boolean.valueOf((((Boolean)this.render.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Render"))));
     this.speed = registerDouble("Speed", 0.5D, 0.01D, 1.0D, () -> Boolean.valueOf((((Boolean)this.render.getValue()).booleanValue() && ((Boolean)this.iq.getValue()).booleanValue() && ((String)this.page.getValue()).equals("Render"))));
     this.hud = registerBoolean("HUD", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Render")));

     this.movingPistonNow = new Vec3d(-1.0D, -1.0D, -1.0D);
     this.lastBestPiston = null;
     this.movingCrystalNow = new Vec3d(-1.0D, -1.0D, -1.0D);
     this.lastBestCrystal = null;
     this.movingRedstoneNow = new Vec3d(-1.0D, -1.0D, -1.0D);
     this.lastBestRedstone = null;

     this.obbySlot = -1;
     this.timer = new Timing(); this.baseTimer = new Timing(); this.startBreakTimer = new Timing(); this.breakTimer = new Timing();

     this.saveArray = new BlockPos[25];
     this.sides = new Vec3d[] { new Vec3d(0.24D, 0.0D, 0.24D), new Vec3d(-0.24D, 0.0D, 0.24D), new Vec3d(0.24D, 0.0D, -0.24D), new Vec3d(-0.24D, 0.0D, -0.24D) };

     this.fireList = new BlockPos[] { new BlockPos(0, 0, 0), new BlockPos(1, 1, 1), new BlockPos(1, 1, 0), new BlockPos(1, 1, -1), new BlockPos(0, 1, 1), new BlockPos(0, 1, -1), new BlockPos(-1, 1, 1), new BlockPos(-1, 1, 0), new BlockPos(-1, 1, -1), new BlockPos(1, 0, 1), new BlockPos(1, 0, 0), new BlockPos(1, 0, -1), new BlockPos(0, 0, 1), new BlockPos(0, 0, -1), new BlockPos(-1, 0, 1), new BlockPos(-1, 0, 0), new BlockPos(-1, 0, -1), new BlockPos(0, 1, 0) };

     this.receiveListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null || this.crystalPos == null) return;  if (event.getPacket() instanceof SPacketSoundEffect) { SPacketSoundEffect packet = (SPacketSoundEffect)event.getPacket(); if (packet.func_186977_b() == SoundCategory.BLOCKS && packet.func_186978_a() == SoundEvents.field_187539_bB && this.crystalPos.func_177954_c(packet.func_149207_d(), packet.func_149211_e(), packet.func_149210_f()) <= 9.0D) this.boom = true;  }  });

     this.listener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) return;  if (event.getPacket() instanceof SPacketSoundEffect) { SPacketSoundEffect packet = (SPacketSoundEffect)event.getPacket(); if (packet.func_186977_b() == SoundCategory.BLOCKS && packet.func_186978_a() == SoundEvents.field_187539_bB) for (Entity crystal : new ArrayList<Entity>(mc.field_71441_e.field_72996_f)) { if (crystal instanceof net.minecraft.entity.item.EntityEnderCrystal && crystal.func_70011_f(packet.func_149207_d(), packet.func_149211_e(), packet.func_149210_f()) <= ((Double)this.range.getValue()).doubleValue() + 5.0D) crystal.func_70106_y();  }   }  });
     INSTANCE = this; }

   public static EntityPlayer target = null; public BlockPos targetPos; public BlockPos pistonPos; public BlockPos crystalPos; public BlockPos redStonePos; public BlockPos firePos; public BlockPos lastTargetPos; public int pistonSlot; public int crystalSlot; public int redStoneSlot; public int obbySlot; public Timing timer; public Timing baseTimer; public Timing startBreakTimer; public Timing breakTimer; public boolean preparedSpace; public boolean placedPiston; public boolean placedCrystal; public boolean placedRedstone; public boolean brokeCrystal; int oldSlot; boolean useBlock; boolean boom; boolean burrowed; boolean moving; boolean first; BlockPos[] saveArray; Vec3d[] sides;
   BlockPos[] fireList;
   @EventHandler
   private final Listener<PacketEvent.Receive> receiveListener;
   @EventHandler
   private final Listener<PacketEvent.Receive> listener;

   public void onEnable() {
     this.lastBestPiston = this.lastBestCrystal = this.lastBestRedstone = null;
     this.movingPistonNow = this.movingCrystalNow = this.movingRedstoneNow = new Vec3d(-1.0D, -1.0D, -1.0D);
     this.saveArray = new BlockPos[25];
     this.first = true;
     reset();
   }

   private int fireLevel(BlockPos pos, BlockPos targetPos) { return (pos.func_177958_n() == targetPos.func_177958_n() || pos.func_177952_p() == targetPos.func_177952_p()) ? 1 : 0; }
   public void onTick() { if (this.autoCrystal) return;  doPA(); }
   public void doPA() { this.moving = false; this.burrowed = false; BlockPos originalPos = PlayerUtil.getPlayerPos(); Block block = BlockUtil.getBlock(originalPos); if (block == Blocks.field_150357_h || block == Blocks.field_150343_Z || block == Blocks.field_150477_bB) this.burrowed = true;  if (((Boolean)this.pause1.getValue()).booleanValue() && this.burrowed) return;  if (((Boolean)this.pauseEat.getValue()).booleanValue() && EntityUtil.isEating()) return;  if (LemonClient.speedUtil.getPlayerSpeed((EntityPlayer)mc.field_71439_g) > ((Double)this.maxSelfSpeed.getValue()).doubleValue()) return;  _doPA(); } public void _doPA() { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) return;  try { if (!findMaterials()) return;  if (((Boolean)this.alwaysCalc.getValue()).booleanValue() || this.boom || target == null || !EntityUtil.isAlive((Entity)target)) { PistonAuraPos pos = findSpace(); if (pos == null) { this.first = true; target = null; this.targetPos = this.pistonPos = this.redStonePos = this.crystalPos = null; return; }  target = pos.target; this.targetPos = pos.targetPos; this.pistonPos = pos.piston; this.redStonePos = pos.redstone; this.crystalPos = pos.crystal; }  if (this.targetPos == null || this.pistonPos == null || this.redStonePos == null || this.crystalPos == null) { if (this.breakTimer.passedDms(((Integer)this.breakDelay.getValue()).intValue())) { if (((Boolean)this.packetBreak.getValue()).booleanValue()) { CrystalUtil.breakCrystalPacket(this.lastTargetPos, ((Boolean)this.swingArm.getValue()).booleanValue()); } else { CrystalUtil.breakCrystal(this.lastTargetPos, ((Boolean)this.swingArm.getValue()).booleanValue()); }  this.breakTimer.reset(); }  reset(); return; }  AutoEz.INSTANCE.addTargetedPlayer(target.func_70005_c_()); this.lastTargetPos = new BlockPos(this.targetPos.func_177958_n(), this.crystalPos.func_177956_o() + 2, this.targetPos.func_177952_p()); this.oldSlot = mc.field_71439_g.field_71071_by.field_70461_c; BlockPos offset = new BlockPos(this.crystalPos.func_177958_n() - this.targetPos.func_177958_n(), 0, this.crystalPos.func_177952_p() - this.targetPos.func_177952_p()); BlockPos headPos = this.pistonPos.func_177982_a(offset.func_177958_n() * -1, 0, offset.func_177952_p() * -1); Block block = BlockUtil.getBlock(headPos); if (block == Blocks.field_150357_h || block == Blocks.field_150343_Z || block == Blocks.field_150477_bB || checkPos(headPos)) { reset(); return; }  Block piston = BlockUtil.getBlock(this.pistonPos); this.placedPiston = piston instanceof net.minecraft.block.BlockPistonBase; this.placedRedstone = hasRedstone(this.pistonPos); this.placedCrystal = (getCrystal(this.crystalPos.func_177984_a()) != null && getCrystal(new BlockPos(this.targetPos.func_177958_n(), this.crystalPos.func_177956_o() + 2, this.targetPos.func_177952_p())) != null); if (!this.placedCrystal && (!BlockUtil.isAirBlock(this.crystalPos.func_177984_a()) || !BlockUtil.isAirBlock(this.crystalPos.func_177981_b(2)))) { reset(); return; }  if (!this.placedPiston && (intersectsWithEntity(this.pistonPos) || !BlockUtil.canReplace(this.pistonPos))) { reset(); return; }  if (!this.placedRedstone && (intersectsWithEntity(this.redStonePos) || !BlockUtil.canReplace(this.redStonePos))) { reset(); return; }  if (!this.preparedSpace) { this.preparedSpace = (canPlace(this.pistonPos) || canPlace(this.redStonePos)); if (!this.preparedSpace) if (!((Boolean)this.base.getValue()).booleanValue()) { this.preparedSpace = true; } else if (this.baseTimer.passedDms(((Integer)this.baseDelay.getValue()).intValue())) { this.baseTimer.reset(); this.preparedSpace = prepareSpace(); }   this.timer.reset(); }  if (this.preparedSpace && this.first) { this.timer.setMs(1000000000L); this.first = false; }  if (this.timer.passedDms(((Integer)this.delay.getValue()).intValue())) { this.timer.reset(); if (!this.placedPiston && !canPlace(this.pistonPos) && canPlace(this.redStonePos)) placeRedstone((this.preparedSpace && !this.placedRedstone));  placePiston((this.preparedSpace && !this.placedPiston)); placeCrystal((this.placedPiston && !this.placedCrystal)); placeRedstone((this.placedCrystal && !this.placedRedstone)); }  boolean finish = (this.placedPiston && this.placedCrystal && this.placedRedstone); if (this.breakTimer.passedDms(((Integer)this.breakDelay.getValue()).intValue())) breakCrystal(finish);  restoreItem(); } catch (Exception exception) {} } private void placePiston(boolean work) { if (!work) return;  setItem(this.pistonSlot, false); float[] angle = MathUtil.calcAngle(new Vec3d((Vec3i)this.crystalPos), new Vec3d((Vec3i)this.targetPos)); mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Rotation(angle[0] + 180.0F, angle[1], true)); this.placedPiston = placeBlock(this.pistonPos, ((Boolean)this.packetPlace.getValue()).booleanValue()); if (!((Boolean)this.dance.getValue()).booleanValue()) setItem(this.pistonSlot, true);  this.startBreakTimer.reset(); this.breakTimer.reset(); } private void placeCrystal(boolean work) { if (!work) return;  EnumHand hand = (this.crystalSlot != 999) ? EnumHand.MAIN_HAND : EnumHand.OFF_HAND; if (((Boolean)this.crystalBypass.getValue()).booleanValue() && (this.crystalSlot >= 9 || ((Boolean)this.force.getValue()).booleanValue()) && hand == EnumHand.MAIN_HAND) { int slot = this.crystalSlot; if (slot < 9) slot += 36;  mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketClickWindow(0, slot, mc.field_71439_g.field_71071_by.field_70461_c, ClickType.SWAP, ItemStack.field_190927_a, mc.field_71439_g.field_71069_bz.func_75136_a(mc.field_71439_g.field_71071_by))); this.placedCrystal = CrystalUtil.placeCrystal(this.crystalPos, hand, ((Boolean)this.packet.getValue()).booleanValue(), ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.swingArm.getValue()).booleanValue()); mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketClickWindow(0, slot, mc.field_71439_g.field_71071_by.field_70461_c, ClickType.SWAP, Items.field_185158_cP.func_190903_i(), mc.field_71439_g.field_71069_bz.func_75136_a(mc.field_71439_g.field_71071_by))); } else { setItem(this.crystalSlot, false); this.placedCrystal = CrystalUtil.placeCrystal(this.crystalPos, hand, ((Boolean)this.packet.getValue()).booleanValue(), ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.swingArm.getValue()).booleanValue()); if (!((Boolean)this.dance.getValue()).booleanValue()) setItem(this.crystalSlot, true);  }  this.startBreakTimer.reset(); this.breakTimer.reset(); if (this.placedCrystal && ((Boolean)this.fire.getValue()).booleanValue()) { int slot = BurrowUtil.findHotbarBlock(Items.field_151033_d.getClass()); if (slot != -1) { List<BlockPos> canPos = new ArrayList<>(); boolean placedFire = false; for (BlockPos firePos : this.fireList) { BlockPos pos = (new BlockPos(this.targetPos.func_177958_n(), this.crystalPos.func_177956_o() + 1, this.targetPos.func_177952_p())).func_177971_a((Vec3i)firePos); boolean cancel = false; for (EnumFacing facing : EnumFacing.values()) { if (isPos2(this.pistonPos.func_177967_a(facing, 1), pos)) { cancel = true; break; }  }  if (!cancel && !isPos2(this.pistonPos, pos) && !isPos2(this.redStonePos, pos)) { int x = this.crystalPos.func_177958_n() - this.targetPos.func_177958_n(); int z = this.crystalPos.func_177952_p() - this.targetPos.func_177952_p(); BlockPos pos1 = this.targetPos.func_177982_a(-x, 0, -z); BlockPos pos2 = pos1.func_177982_a(z, 0, x); BlockPos pos3 = pos1.func_177982_a(-z, 0, -x); BlockPos pos4 = this.targetPos.func_177982_a(-x, 1, -z); BlockPos pos5 = pos1.func_177982_a(z, 1, x); BlockPos pos6 = pos1.func_177982_a(-z, 1, -x); boolean air = (BlockUtil.canReplace(pos1) && BlockUtil.canReplace(pos2) && BlockUtil.canReplace(pos3) && BlockUtil.canReplace(pos4) && BlockUtil.canReplace(pos5) && BlockUtil.canReplace(pos6)); if (((this.targetPos.func_177982_a(-x, 0, 0).func_177958_n() != pos.func_177958_n() && this.targetPos.func_177982_a(0, 0, -z).func_177952_p() != pos.func_177952_p()) || (this.crystalPos.func_177956_o() + 1 >= pos.func_177956_o() && air)) && this.crystalPos.func_177982_a(x, 0, 0).func_177958_n() != pos.func_177958_n() && this.crystalPos.func_177982_a(0, 0, z).func_177952_p() != pos.func_177952_p()) { if (BlockUtil.getBlock(pos) == Blocks.field_150480_ab) { placedFire = true; break; }  if (canPlaceFire(pos) && !BlockUtil.isBlockUnSolid(pos.func_177977_b()) && !BlockUtil.canOpen(pos.func_177977_b()) && mc.field_71441_e.func_175623_d(pos)) canPos.add(pos);  }  }  }  if (!placedFire) { this.firePos = canPos.stream().sorted(this::fireLevel).min(Comparator.comparing(PlayerUtil::getDistanceI)).orElse(null); setItem(slot, false); placeBlock(this.firePos, ((Boolean)this.packetPlace.getValue()).booleanValue()); if (!((Boolean)this.dance.getValue()).booleanValue()) setItem(slot, true);  }  }  }  } private void placeRedstone(boolean work) { if (!work) return;  setItem(this.redStoneSlot, false); this.placedRedstone = BlockUtil.placeBlockBoolean(this.redStonePos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packetPlace.getValue()).booleanValue(), ((Boolean)this.strict.getValue()).booleanValue(), needRaytrace(this.redStonePos), ((Boolean)this.swingArm.getValue()).booleanValue()); if (!((Boolean)this.dance.getValue()).booleanValue()) setItem(this.redStoneSlot, true);  this.startBreakTimer.reset(); this.breakTimer.reset(); } private void breakCrystal(boolean work) { if (!work) return;  if (!this.startBreakTimer.passedDms(((Integer)this.startBreakDelay.getValue()).intValue())) return;  Entity crystal = mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(this.crystalPos.func_177981_b(2))).stream().filter(e -> e instanceof net.minecraft.entity.item.EntityEnderCrystal).min(Comparator.comparing(e -> Double.valueOf(getDistance(target, e)))).orElse(null); if (crystal != null) { this.breakTimer.reset(); int oldSlot = mc.field_71439_g.field_71071_by.field_70461_c; if (((Boolean)this.antiWeakness.getValue()).booleanValue() && mc.field_71439_g.func_70644_a(MobEffects.field_76437_t)) { int newSlot = -1; for (int i = 0; i < 9; i++) { ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(i); if (stack != ItemStack.field_190927_a) { if (stack.func_77973_b() instanceof net.minecraft.item.ItemSword) { newSlot = i; break; }  if (stack.func_77973_b() instanceof net.minecraft.item.ItemTool) newSlot = i;  }  }  if (newSlot != -1) setItem(newSlot, false);  }  if (((Boolean)this.packetBreak.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketUseEntity(crystal)); } else { mc.field_71442_b.func_78764_a((EntityPlayer)mc.field_71439_g, crystal); }  if (((Boolean)this.swingArm.getValue()).booleanValue()) mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND);  if (((Boolean)this.silentSwitch.getValue()).booleanValue()) setItem(oldSlot, false);  }  } public boolean prepareSpace() { BlockPos piston = this.pistonPos.func_177982_a(0, -1, 0); if (isPos2(piston, this.redStonePos)) piston = piston.func_177977_b();  BlockPos redstone = this.redStonePos.func_177982_a(0, -1, 0); if (!canPlace(this.pistonPos)) { if (intersectsWithEntity(this.pistonPos)) { reset(); } else { BlockPos offset = new BlockPos(this.crystalPos.func_177958_n() - this.targetPos.func_177958_n(), 0, this.crystalPos.func_177952_p() - this.targetPos.func_177952_p()); BlockPos crystalOffset = this.crystalPos.func_177971_a((Vec3i)offset); BlockPos crystalOffset1 = crystalOffset.func_177971_a((Vec3i)offset); setItem(this.obbySlot, false); if (canPlace(piston) && BlockUtil.canReplace(piston) && !isPos2(piston, this.redStonePos)) { if (intersectsWithEntity(piston)) { reset(); } else { BlockUtil.placeBlock(piston, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packetPlace.getValue()).booleanValue(), ((Boolean)this.strict.getValue()).booleanValue(), (((Boolean)this.raytrace.getValue()).booleanValue() && ((Boolean)this.baseRaytrace.getValue()).booleanValue()), ((Boolean)this.swingArm.getValue()).booleanValue()); }  } else if (canPlace(crystalOffset1) && BlockUtil.canReplace(crystalOffset1) && !isPos2(crystalOffset1, this.redStonePos)) { if (intersectsWithEntity(crystalOffset1)) { reset(); } else { BlockUtil.placeBlock(crystalOffset1, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packetPlace.getValue()).booleanValue(), ((Boolean)this.strict.getValue()).booleanValue(), (((Boolean)this.raytrace.getValue()).booleanValue() && ((Boolean)this.baseRaytrace.getValue()).booleanValue()), ((Boolean)this.swingArm.getValue()).booleanValue()); }  } else if (canPlace(crystalOffset) && BlockUtil.canReplace(crystalOffset) && !isPos2(crystalOffset, this.redStonePos)) { if (intersectsWithEntity(crystalOffset)) { reset(); } else { BlockUtil.placeBlock(crystalOffset, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packetPlace.getValue()).booleanValue(), ((Boolean)this.strict.getValue()).booleanValue(), (((Boolean)this.raytrace.getValue()).booleanValue() && ((Boolean)this.baseRaytrace.getValue()).booleanValue()), ((Boolean)this.swingArm.getValue()).booleanValue()); }  } else { reset(); }  if (!((Boolean)this.dance.getValue()).booleanValue()) setItem(this.obbySlot, true);  }  return false; }  if (!canPlace(this.redStonePos) && canPlace(redstone) && !isPos2(redstone, this.pistonPos)) { if (intersectsWithEntity(redstone)) { reset(); } else { setItem(this.obbySlot, false); BlockUtil.placeBlock(redstone, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packetPlace.getValue()).booleanValue(), ((Boolean)this.strict.getValue()).booleanValue(), (((Boolean)this.raytrace.getValue()).booleanValue() && ((Boolean)this.baseRaytrace.getValue()).booleanValue()), ((Boolean)this.swingArm.getValue()).booleanValue()); if (!((Boolean)this.dance.getValue()).booleanValue()) setItem(this.obbySlot, true);  }  return false; }  return true; } public PistonAuraPos findSpace() { List<PistonAuraPos> list = new ArrayList<>(); for (Iterator<EntityPlayer> iterator = PlayerUtil.getNearPlayers(((Double)this.range.getValue()).doubleValue() + 4.0D, ((Integer)this.maxTarget.getValue()).intValue()).iterator(); iterator.hasNext(); ) { EntityPlayer target = iterator.next(); if (LemonClient.speedUtil.getPlayerSpeed(target) > ((Double)this.maxTargetSpeed.getValue()).doubleValue()) continue;  List<PistonAuraPos> sideList = new ArrayList<>(); for (Vec3d vec3d : this.sides) { BlockPos targetPos = new BlockPos(target.field_70165_t + vec3d.field_72450_a, target.field_70163_u + 0.5D, target.field_70161_v + vec3d.field_72449_c); BlockPos cPos = null; for (Entity entity : mc.field_71441_e.field_72996_f) { if (entity instanceof net.minecraft.entity.item.EntityEnderCrystal) { cPos = new BlockPos(entity.field_70165_t, entity.field_70163_u - 1.0D, entity.field_70161_v); int x = Math.abs(cPos.func_177958_n() - targetPos.func_177958_n()); int i = cPos.field_177960_b - targetPos.field_177960_b; int z = Math.abs(cPos.func_177952_p() - targetPos.func_177952_p()); if (x > 1 || i > 5 || i < 0 || z > 1) { cPos = null; continue; }  break; }  }  BlockPos[] offsets = { new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, 1), new BlockPos(0, 0, -1) }; boolean calc = false; List<PistonAuraPos> can = new ArrayList<>(); for (int y = 0; y <= ((Integer)this.maxY.getValue()).intValue(); y++) { boolean cantPlace = false, block = false; for (int high = y + 1; high >= 0; high--) { BlockPos pos = targetPos.func_177981_b(high); if (DamageUtil.isResistant(BlockUtil.getState(pos))) if (high < y + 1) { cantPlace = true; } else if (!((Boolean)this.push.getValue()).booleanValue()) { cantPlace = true; } else { block = true; }   }  if (!cantPlace) for (BlockPos side : offsets) { if (!((Boolean)this.crystal.getValue()).booleanValue()) cPos = null;  BlockPos offset = (cPos == null) ? side : new BlockPos(cPos.func_177958_n() - targetPos.func_177958_n(), 0, cPos.func_177952_p() - targetPos.func_177952_p()); if (cPos != null && isPos2(new BlockPos(-offset.func_177958_n(), 0, -offset.func_177952_p()), side)) cPos = null;  if (cPos == null) { offset = side; } else if (calc) { continue; }  BlockPos crystalPos = (cPos == null) ? targetPos.func_177982_a(offset.func_177958_n(), y, offset.func_177952_p()) : cPos; if (cPos == null) { if (BlockUtil.getBlock(crystalPos) != Blocks.field_150343_Z && BlockUtil.getBlock(crystalPos) != Blocks.field_150357_h) continue;  if (!mc.field_71441_e.func_175623_d(crystalPos.func_177984_a()) || !mc.field_71441_e.func_175623_d(crystalPos.func_177981_b(2))) continue;  if (PlayerUtil.getDistanceI(crystalPos) > ((Double)this.range.getValue()).doubleValue() || !mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(crystalPos.func_177984_a())).isEmpty() || !mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(crystalPos.func_177981_b(2))).isEmpty()) continue;  }  BlockPos normal = crystalPos.func_177971_a((Vec3i)offset); BlockPos oneBlock = normal.func_177971_a((Vec3i)offset); BlockPos side0 = normal.func_177982_a(offset.func_177952_p(), 0, offset.func_177958_n()); BlockPos side1 = normal.func_177982_a(offset.func_177952_p() * -1, 0, offset.func_177958_n() * -1); BlockPos side2 = oneBlock.func_177982_a(offset.func_177952_p(), 0, offset.func_177958_n()); BlockPos side3 = oneBlock.func_177982_a(offset.func_177952_p() * -1, 0, offset.func_177958_n() * -1); BlockPos side4 = crystalPos.func_177982_a(offset.func_177952_p(), 0, offset.func_177958_n()); BlockPos side5 = crystalPos.func_177982_a(offset.func_177952_p() * -1, 0, offset.func_177958_n() * -1); List<BlockPos> pistons = new ArrayList<>(); if (!((Boolean)this.fiveB.getValue()).booleanValue()) add(pistons, normal);  if (!((Boolean)this.fiveB.getValue()).booleanValue()) add(pistons, oneBlock);  add(pistons, side0); add(pistons, side1); add(pistons, side2); add(pistons, side3); add(pistons, side4); add(pistons, side5); pistons.removeIf(p -> { if (!((Boolean)this.different.getValue()).booleanValue()) return false;  boolean same = false; for (BlockPos savePos : this.saveArray) { if (isPos2(savePos, p)) { same = true; break; }  }  return same; }); BlockPos finalOffset = offset; if (!pistons.isEmpty()) { List<BlockPos> pistonList = (List<BlockPos>)pistons.stream().filter(p -> { if (mc.field_71439_g.func_70011_f(p.func_177958_n() + 0.5D, p.func_177956_o() + 0.5D, p.func_177952_p() + 0.5D) > ((Double)this.range.getValue()).doubleValue()) return false;  BlockPos headPos = p.func_177982_a(finalOffset.func_177958_n() * -1, 0, finalOffset.func_177952_p() * -1); Block headBlock = BlockUtil.getBlock(headPos); if (headBlock == Blocks.field_150357_h || headBlock == Blocks.field_150343_Z || headBlock == Blocks.field_150477_bB || headBlock == Blocks.field_150332_K || checkPos(headPos)) return false;  boolean isPiston = BlockUtil.getBlock(p) instanceof net.minecraft.block.BlockPistonBase; if (!isPiston) { if (!canPlace(p)) return false;  double feetY = mc.field_71439_g.field_70163_u; if ((PlayerUtil.getDistanceI(p) < 0.8D + p.func_177956_o() - feetY && p.func_177956_o() > feetY + 1.0D) || (PlayerUtil.getDistanceI(p) < 1.8D + feetY - p.func_177956_o() && p.func_177956_o() < feetY)) return false;  } else if (((Boolean)this.pistonCheck.getValue()).booleanValue() && (hasRedstone(p) || !isFacing(p, headPos))) { return false; }  BlockPos redstonePos = getRedStonePos(crystalPos, p, finalOffset); if (redstonePos == null) return false;  if (((Boolean)this.fire.getValue()).booleanValue() && ((Boolean)this.fireCheck.getValue()).booleanValue()) { int slot = BurrowUtil.findHotbarBlock(Items.field_151033_d.getClass()); if (slot != -1) { BlockPos origin = new BlockPos(targetPos.func_177958_n(), crystalPos.func_177956_o() + 1, targetPos.func_177952_p()); for (BlockPos firePos : this.fireList) { BlockPos pos = origin.func_177971_a((Vec3i)firePos); boolean cancel = false; for (EnumFacing facing : EnumFacing.values()) { if (isPos2(p.func_177967_a(facing, 1), pos)) { cancel = true; break; }  }  if (!cancel && !isPos2(p, pos) && !isPos2(redstonePos, pos)) { int x = crystalPos.func_177958_n() - targetPos.func_177958_n(); int z = crystalPos.func_177952_p() - targetPos.func_177952_p(); BlockPos pos1 = targetPos.func_177982_a(-x, 0, -z); BlockPos pos2 = pos1.func_177982_a(z, 0, x); BlockPos pos3 = pos1.func_177982_a(-z, 0, -x); BlockPos pos4 = targetPos.func_177982_a(-x, 1, -z); BlockPos pos5 = pos1.func_177982_a(z, 1, x); BlockPos pos6 = pos1.func_177982_a(-z, 1, -x); boolean air = (BlockUtil.canReplace(pos1) && BlockUtil.canReplace(pos2) && BlockUtil.canReplace(pos3) && BlockUtil.canReplace(pos4) && BlockUtil.canReplace(pos5) && BlockUtil.canReplace(pos6)); if ((targetPos.func_177982_a(-x, 0, 0).func_177958_n() != pos.func_177958_n() && targetPos.func_177982_a(0, 0, -z).func_177952_p() != pos.func_177952_p()) || (crystalPos.func_177956_o() + 1 >= pos.func_177956_o() && air)) if (crystalPos.func_177982_a(x, 0, 0).func_177958_n() != pos.func_177958_n() && crystalPos.func_177982_a(0, 0, z).func_177952_p() != pos.func_177952_p()) { if (BlockUtil.getBlock(pos) == Blocks.field_150480_ab) return true;  if (canPlaceFire(pos) && mc.field_71441_e.func_175623_d(pos) && !BlockUtil.isBlockUnSolid(pos.func_177977_b()) && !BlockUtil.canOpen(pos.func_177977_b())) return true;  }   }  }  }  }  return (isPiston || BlockUtil.canPlaceWithoutBase(p, ((Boolean)this.strict.getValue()).booleanValue(), needRaytrace(p), (((((Boolean)this.base.getValue()).booleanValue() || canPlace(redstonePos.func_177977_b())) && this.obbySlot != -1) || canPlace(redstonePos) || BlockUtil.getBlock(p) instanceof net.minecraft.block.BlockPistonBase))); }).collect(Collectors.toList()); if (pistonList.isEmpty()) pistonList.addAll(pistons);  BlockPos piston = pistonList.stream().min(Comparator.comparing(this::blockLevel)).orElse(null); PistonAuraPos pos = new PistonAuraPos(crystalPos, piston, getRedStonePos(crystalPos, piston, offset), offset, target, targetPos, block); can.add(pos); if (cPos != null) calc = true;  }  continue; }   }  List<PistonAuraPos> paList = (List<PistonAuraPos>)can.stream().filter(p -> (!p.block || p.offset.field_177961_c == 1)).collect(Collectors.toList()); if (paList.isEmpty()) paList.addAll(can);  PistonAuraPos pistonAuraPos = paList.stream().min(Comparator.comparing(PistonAuraPos::range)).orElse(null); if (pistonAuraPos != null) sideList.add(pistonAuraPos);  }  if (!sideList.isEmpty()) list.add(sideList.stream().min(Comparator.comparing(PistonAuraPos::range)).orElse(null));  }  PistonAuraPos best = list.stream().min(Comparator.comparing(PistonAuraPos::range)).orElse(null); if (best == null) { this.saveArray = new BlockPos[25]; return null; }  return best; } public boolean isFacing(BlockPos pos, BlockPos facingPos) { ImmutableMap<IProperty<?>, Comparable<?>> properties = mc.field_71441_e.func_180495_p(pos).func_177228_b(); for (UnmodifiableIterator<IProperty<?>> unmodifiableIterator = properties.keySet().iterator(); unmodifiableIterator.hasNext(); ) { IProperty<?> prop = unmodifiableIterator.next(); if (prop.func_177699_b() == EnumFacing.class && (prop.func_177701_a().equals("facing") || prop.func_177701_a().equals("rotation"))) { BlockPos pushPos = pos.func_177972_a((EnumFacing)properties.get(prop)); return isPos2(facingPos, pushPos); }  }  return false; } public BlockPos getRedStonePos(BlockPos crystalPos, BlockPos pistonPos, BlockPos offset) { BlockPos pos = hasRedstoneBlock(pistonPos); if (pos != null) return pos;  if (this.useBlock) { List<BlockPos> redstone = new ArrayList<>(); for (EnumFacing facing : EnumFacing.field_82609_l) { BlockPos redstonePos = pistonPos.func_177972_a(facing); boolean can = true; for (BlockPos blockPos : this.fireList) { if (isPos2(crystalPos.func_177984_a().func_177971_a((Vec3i)blockPos), redstonePos)) { can = false; break; }  }  if (can) redstone.add(redstonePos);  }  return redstone.stream().filter(p -> BlockUtil.canPlaceWithoutBase(p, ((Boolean)this.strict.getValue()).booleanValue(), needRaytrace(p), ((Boolean)this.base.getValue()).booleanValue())).min(Comparator.comparing(this::blockLevel)).orElse(null); }  BlockPos[] offsets = { new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, 1), new BlockPos(0, 0, -1) }; BlockPos pistonPush = pistonPos.func_177982_a(offset.func_177958_n() * -1, 0, offset.func_177952_p() * -1); List<BlockPos> torches = new ArrayList<>(); for (BlockPos offs : offsets) { BlockPos torch = pistonPos.func_177971_a((Vec3i)offs); if (!BlockUtil.canPlaceWithoutBase(torch, ((Boolean)this.strict.getValue()).booleanValue(), needRaytrace(torch), ((Boolean)this.base.getValue()).booleanValue()) && (torch.func_177958_n() != crystalPos.func_177958_n() || torch.func_177952_p() != crystalPos.func_177952_p()) && (torch.func_177958_n() != pistonPush.func_177958_n() || torch.func_177952_p() != pistonPush.func_177952_p()) && mc.field_71439_g.func_70011_f(torch.func_177958_n() + 0.5D, torch.func_177956_o() + 0.5D, torch.func_177952_p() + 0.5D) <= ((Double)this.range.getValue()).doubleValue()) torches.add(torch);  }  return torches.stream().min(Comparator.comparing(this::blockLevel)).orElse(null); } public boolean hasRedstone(BlockPos pos) { return (hasRedstoneBlock(pos) != null); } public BlockPos hasRedstoneBlock(BlockPos pos) { List<BlockPos> redstone = new ArrayList<>(); BlockPos[] offsets = { new BlockPos(0, -1, 0), new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, 1), new BlockPos(0, 0, -1) }; for (BlockPos redstonePos : offsets) redstone.add(pos.func_177971_a((Vec3i)redstonePos));  if (this.useBlock) redstone.add(pos.func_177982_a(0, 1, 0));  return redstone.stream().filter(p -> (BlockUtil.getBlock(p) == Blocks.field_150429_aA || BlockUtil.getBlock(p) == Blocks.field_150451_bX)).min(Comparator.comparing(PlayerUtil::getDistanceI)).orElse(null); } private boolean isPos2(BlockPos pos1, BlockPos pos2) { if (pos1 == null || pos2 == null) return false;  return (pos1.field_177962_a == pos2.field_177962_a && pos1.field_177960_b == pos2.field_177960_b && pos1.field_177961_c == pos2.field_177961_c); } private double getDistance(EntityPlayer player, Entity entity) { double x = player.field_70165_t - entity.field_70165_t; double z = player.field_70161_v - entity.field_70161_v; return Math.sqrt(x * x + z * z); } private boolean canPlace(BlockPos pos) { return (BlockUtil.getFirstFacing(pos, ((Boolean)this.strict.getValue()).booleanValue(), needRaytrace(pos)) != null && !intersectsWithEntity(pos)); } private boolean canPlaceFire(BlockPos pos) { return (BlockUtil.getFirstFacing(pos, ((Boolean)this.strict.getValue()).booleanValue(), needRaytrace(pos)) != null); } private Entity getCrystal(BlockPos pos) { for (Entity entity : mc.field_71441_e.field_72996_f) { if (entity instanceof net.minecraft.entity.item.EntityEnderCrystal && (new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ())) return entity;  }  return null; } private boolean intersectsWithEntity(BlockPos pos) { for (Entity entity : mc.field_71441_e.field_72996_f) { if (!entity.field_70128_L && !(entity instanceof net.minecraft.entity.item.EntityItem) && !(entity instanceof net.minecraft.entity.item.EntityXPOrb) && !(entity instanceof net.minecraft.entity.item.EntityExpBottle) && !(entity instanceof net.minecraft.entity.projectile.EntityArrow) && (((Boolean)this.entityCheck.getValue()).booleanValue() || !(entity instanceof net.minecraft.entity.item.EntityEnderCrystal)) && (new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ())) return true;  }  return false; } public void add(List<BlockPos> pistons, BlockPos pos) { pistons.add(pos.func_177982_a(0, 1, 0)); pistons.add(pos.func_177982_a(0, 2, 0)); } public static int findHotbarBlock(Block blockIn) { for (int i = 0; i < 9; ) { ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(i); if (stack == ItemStack.field_190927_a || !(stack.func_77973_b() instanceof ItemBlock) || ((ItemBlock)stack.func_77973_b()).func_179223_d() != blockIn) { i++; continue; }  return i; }  return -1; } private int getItemHotbar() { for (int i = 0; i < (((Boolean)this.crystalBypass.getValue()).booleanValue() ? 36 : 9); ) { Item item = mc.field_71439_g.field_71071_by.func_70301_a(i).func_77973_b(); if (Item.func_150891_b(item) != Item.func_150891_b(Items.field_185158_cP)) { i++; continue; }  return i; }  return -1; } public boolean findMaterials() { this.pistonSlot = findHotbarBlock((Block)Blocks.field_150331_J); this.obbySlot = findHotbarBlock(Blocks.field_150343_Z); this.crystalSlot = getItemHotbar(); if (this.pistonSlot == -1) this.pistonSlot = findHotbarBlock((Block)Blocks.field_150320_F);  if (mc.field_71439_g.func_184592_cb().func_77973_b() == Items.field_185158_cP) this.crystalSlot = 999;  int block = findHotbarBlock(Blocks.field_150451_bX); int torch = findHotbarBlock(Blocks.field_150429_aA); if (((String)this.redstone.getValue()).equals("Block")) this.redStoneSlot = block;  if (((String)this.redstone.getValue()).equals("Torch")) this.redStoneSlot = torch;  if (((String)this.redstone.getValue()).equals("Both")) if (block != -1) { this.redStoneSlot = block; } else { this.redStoneSlot = torch; }   this.useBlock = (this.redStoneSlot == block); return (this.pistonSlot != -1 && this.crystalSlot != -1 && this.redStoneSlot != -1); } private void reset() { int i; for (i = this.saveArray.length - 1; i > 0; i--) this.saveArray[i] = this.saveArray[i - 1];  if (this.pistonPos != null) this.saveArray[0] = this.pistonPos;  for (i = 0; i < this.saveArray.length; i++) { if (i >= ((Integer)this.maxPos.getValue()).intValue()) this.saveArray[i] = null;  }  if (!((Boolean)this.different.getValue()).booleanValue()) this.saveArray = new BlockPos[25];  target = null; this.targetPos = null; this.pistonPos = null; this.crystalPos = null; this.redStonePos = null; this.firePos = null; this.pistonSlot = -1; this.crystalSlot = -1; this.redStoneSlot = -1; this.obbySlot = -1; this.baseTimer = new Timing(); this.timer = new Timing(); this.startBreakTimer = new Timing(); this.breakTimer = new Timing(); this.preparedSpace = false; this.placedPiston = false; this.placedCrystal = false; this.placedRedstone = false; this.brokeCrystal = false; this.boom = false; } public boolean checkPos(BlockPos pos) { BlockPos myPos = PlayerUtil.getPlayerPos(); return (pos.func_177958_n() == myPos.func_177958_n() && pos.func_177952_p() == myPos.func_177952_p() && (myPos.func_177956_o() == pos.func_177956_o() || myPos.func_177956_o() + 1 == pos.func_177956_o())); } public void setItem(int slot, boolean back) { if (slot == 999) return;  if (((Boolean)this.bypass.getValue()).booleanValue()) { bypassSwitch(slot); } else if (!back) { normalSwitch(slot); }  } private void normalSwitch(int slot) { if (((Boolean)this.packetSwitch.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); } else { mc.field_71439_g.field_71071_by.field_70461_c = slot; }  } private void bypassSwitch(int slot) { mc.field_71442_b.func_187098_a(0, slot + 36, mc.field_71439_g.field_71071_by.field_70461_c, ClickType.SWAP, (EntityPlayer)mc.field_71439_g); } public void restoreItem() { if (((Boolean)this.silentSwitch.getValue()).booleanValue() && !((Boolean)this.bypass.getValue()).booleanValue()) if (((Boolean)this.packetSwitch.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(this.oldSlot)); } else { mc.field_71439_g.field_71071_by.field_70461_c = this.oldSlot; mc.field_71442_b.func_78765_e(); }   } public static class PistonAuraPos {
     public BlockPos targetPos; public BlockPos crystal; public BlockPos piston; public BlockPos redstone; public BlockPos offset; EntityPlayer target; boolean block; public PistonAuraPos(BlockPos crystal, BlockPos piston, BlockPos redstone, BlockPos offset, EntityPlayer target, BlockPos targetPos, boolean block) { this.crystal = crystal; this.piston = piston; this.redstone = redstone; this.offset = offset; this.targetPos = targetPos; this.target = target; this.block = block; } public double range() { double crystalRange = PlayerUtil.getDistanceL(this.crystal); double pistonRange = PlayerUtil.getDistanceL(this.piston); return Math.max(pistonRange, crystalRange); } } private boolean placeBlock(BlockPos pos, boolean packet) { if (!BlockUtil.canReplace(pos)) return false;  EnumFacing side = BlockUtil.getFirstFacing(pos, ((Boolean)this.strict.getValue()).booleanValue(), needRaytrace(pos)); if (side == null) return false;  BlockPos neighbour = pos.func_177972_a(side); EnumFacing opposite = side.func_176734_d(); if (!BlockUtil.canBeClicked(neighbour)) return false;  Vec3d hitVec = (new Vec3d((Vec3i)neighbour)).func_72441_c(0.5D, 0.5D, 0.5D).func_178787_e((new Vec3d(opposite.func_176730_m())).func_186678_a(0.5D)); boolean sneak = false; if (!ColorMain.INSTANCE.sneaking && BlockUtil.blackList.contains(BlockUtil.getBlock(neighbour))) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.START_SNEAKING)); mc.field_71439_g.func_70095_a(true); sneak = true; }  if (packet) { rightClickBlock(neighbour, hitVec, EnumHand.MAIN_HAND, opposite); } else { mc.field_71442_b.func_187099_a(mc.field_71439_g, mc.field_71441_e, neighbour, opposite, hitVec, EnumHand.MAIN_HAND); }  if (((Boolean)this.swingArm.getValue()).booleanValue()) mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND);  if (((Boolean)this.rotate.getValue()).booleanValue() && ((Boolean)this.pistonRotate.getValue()).booleanValue()) BlockUtil.faceVector(hitVec);  if (sneak) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.STOP_SNEAKING)); mc.field_71439_g.func_70095_a(false); }  return true; } public static void rightClickBlock(BlockPos pos, Vec3d vec, EnumHand hand, EnumFacing direction) { float f = (float)(vec.field_72450_a - pos.func_177958_n()); float f1 = (float)(vec.field_72448_b - pos.func_177956_o()); float f2 = (float)(vec.field_72449_c - pos.func_177952_p()); mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerTryUseItemOnBlock(pos, direction, hand, f, f1, f2)); } private int blockLevel(BlockPos pos) { return pos.func_177956_o() * 10000; }

   private boolean needRaytrace(BlockPos pos) {
     return (mc.field_71439_g.func_70011_f(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D) > ((Double)this.forceRange.getValue()).doubleValue() && ((Boolean)this.raytrace.getValue()).booleanValue());
   }

   public boolean canPistonCrystal(BlockPos crystalPos, BlockPos targetPos) {
     BlockPos offset = new BlockPos(targetPos.field_177962_a - crystalPos.field_177962_a, crystalPos.field_177960_b, targetPos.field_177961_c - crystalPos.field_177961_c);

     if (BlockUtil.getBlock(crystalPos) != Blocks.field_150343_Z && BlockUtil.getBlock(crystalPos) != Blocks.field_150357_h) return false;
     if (!mc.field_71441_e.func_175623_d(crystalPos.func_177984_a()) || !mc.field_71441_e.func_175623_d(crystalPos.func_177981_b(2))) return false;

     BlockPos normal = crystalPos.func_177971_a((Vec3i)offset);

     BlockPos oneBlock = normal.func_177971_a((Vec3i)offset);

     BlockPos side0 = normal.func_177982_a(offset.func_177952_p(), 0, offset.func_177958_n());
     BlockPos side1 = normal.func_177982_a(offset.func_177952_p() * -1, 0, offset.func_177958_n() * -1);

     BlockPos side2 = oneBlock.func_177982_a(offset.func_177952_p(), 0, offset.func_177958_n());
     BlockPos side3 = oneBlock.func_177982_a(offset.func_177952_p() * -1, 0, offset.func_177958_n() * -1);

     BlockPos side4 = crystalPos.func_177982_a(offset.func_177952_p(), 0, offset.func_177958_n());
     BlockPos side5 = crystalPos.func_177982_a(offset.func_177952_p() * -1, 0, offset.func_177958_n() * -1);

     List<BlockPos> pistons = new ArrayList<>();
     if (!((Boolean)this.fiveB.getValue()).booleanValue()) add(pistons, normal);
     if (!((Boolean)this.fiveB.getValue()).booleanValue()) add(pistons, oneBlock);
     add(pistons, side0);
     add(pistons, side1);
     add(pistons, side2);
     add(pistons, side3);
     add(pistons, side4);
     add(pistons, side5);

     List<BlockPos> posList = new ArrayList<>(pistons);
     posList.removeIf(p -> {
           if (!((Boolean)this.different.getValue()).booleanValue()) {
             return false;
           }
           boolean same = false;
           for (BlockPos savePos : this.saveArray) {
             if (isPos2(savePos, p)) {
               same = true;
               break;
             }
           }
           return same;
         });
     pistons.removeIf(p -> {
           if (mc.field_71439_g.func_70011_f(p.func_177958_n() + 0.5D, p.func_177956_o() + 0.5D, p.func_177952_p() + 0.5D) > ((Double)this.range.getValue()).doubleValue()) {
             return true;
           }
           BlockPos headPos = p.func_177982_a(offset.func_177958_n() * -1, 0, offset.func_177952_p() * -1);
           Block headBlock = BlockUtil.getBlock(headPos);
           if (headBlock == Blocks.field_150357_h || headBlock == Blocks.field_150343_Z || headBlock == Blocks.field_150477_bB || headBlock == Blocks.field_150332_K || checkPos(headPos)) {
             return true;
           }
           boolean isPiston = BlockUtil.getBlock(p) instanceof net.minecraft.block.BlockPistonBase;
           if (!isPiston) {
             if (!BlockUtil.canPlaceWithoutBase(p, ((Boolean)this.strict.getValue()).booleanValue(), needRaytrace(p), true))
               return true;
             double feetY = mc.field_71439_g.field_70163_u;
             if ((PlayerUtil.getDistanceI(p) < 0.8D + p.func_177956_o() - feetY && p.func_177956_o() > feetY + 1.0D) || (PlayerUtil.getDistanceI(p) < 1.8D + feetY - p.func_177956_o() && p.func_177956_o() < feetY))
               return true;
           } else if (hasRedstone(p) || !isFacing(p, headPos)) {
             return true;
           }
           BlockPos redstonePos = getRedStonePos(crystalPos, p, offset);
           if (redstonePos == null)
             return true;
           if (((Boolean)this.fire.getValue()).booleanValue() && ((Boolean)this.fireCheck.getValue()).booleanValue()) {
             int slot = BurrowUtil.findHotbarBlock(Items.field_151033_d.getClass());
             if (slot != -1) {
               BlockPos origin = new BlockPos(targetPos.func_177958_n(), crystalPos.func_177956_o() + 1, targetPos.func_177952_p());
               for (BlockPos firePos : this.fireList) {
                 BlockPos pos = origin.func_177971_a((Vec3i)firePos);
                 boolean cancel = false;
                 for (EnumFacing facing : EnumFacing.values()) {
                   if (isPos2(p.func_177967_a(facing, 1), pos)) {
                     cancel = true;
                     break;
                   }
                 }
                 if (!cancel && !isPos2(p, pos) && !isPos2(redstonePos, pos)) {
                   int x = crystalPos.func_177958_n() - targetPos.func_177958_n();
                   int z = crystalPos.func_177952_p() - targetPos.func_177952_p();
                   BlockPos pos1 = targetPos.func_177982_a(-x, 0, -z);
                   BlockPos pos2 = pos1.func_177982_a(z, 0, x);
                   BlockPos pos3 = pos1.func_177982_a(-z, 0, -x);
                   BlockPos pos4 = targetPos.func_177982_a(-x, 1, -z);
                   BlockPos pos5 = pos1.func_177982_a(z, 1, x);
                   BlockPos pos6 = pos1.func_177982_a(-z, 1, -x);
                   boolean air = (BlockUtil.canReplace(pos1) && BlockUtil.canReplace(pos2) && BlockUtil.canReplace(pos3) && BlockUtil.canReplace(pos4) && BlockUtil.canReplace(pos5) && BlockUtil.canReplace(pos6));
                   if ((targetPos.func_177982_a(-x, 0, 0).func_177958_n() != pos.func_177958_n() && targetPos.func_177982_a(0, 0, -z).func_177952_p() != pos.func_177952_p()) || (crystalPos.func_177956_o() + 1 >= pos.func_177956_o() && air))
                     if (crystalPos.func_177982_a(x, 0, 0).func_177958_n() != pos.func_177958_n() && crystalPos.func_177982_a(0, 0, z).func_177952_p() != pos.func_177952_p()) {
                       if (BlockUtil.getBlock(pos) == Blocks.field_150480_ab)
                         return false;
                       if (canPlaceFire(pos) && mc.field_71441_e.func_175623_d(pos) && !BlockUtil.isBlockUnSolid(pos.func_177977_b()) && !BlockUtil.canOpen(pos.func_177977_b()))
                         return false;
                     }
                 }
               }
             }
           }
           return false;
         });
     return !pistons.isEmpty();
   }

   public void onWorldRender(RenderEvent event) {
     if (mc.field_71441_e == null || mc.field_71439_g == null)
       return;  if (((Boolean)this.render.getValue()).booleanValue()) {
       if (this.firePos != null && ((Boolean)this.fireRender.getValue()).booleanValue()) {
         drawBoxMain(this.firePos.field_177962_a, this.firePos.field_177960_b, this.firePos.field_177961_c, 255, 160, 0);
       }
       this.lastBestPiston = this.pistonPos;
       this.lastBestCrystal = this.crystalPos;
       this.lastBestRedstone = this.redStonePos;
       if (((Boolean)this.iq.getValue()).booleanValue()) {
         if (this.lastBestPiston != null) {
           if (this.movingPistonNow.field_72450_a == -1.0D && this.movingPistonNow.field_72448_b == -1.0D && this.movingPistonNow.field_72449_c == -1.0D) {
             this.movingPistonNow = new Vec3d(this.lastBestPiston.func_177958_n(), this.lastBestPiston.func_177956_o(), this.lastBestPiston.func_177952_p());
           }

           this

             .movingPistonNow = new Vec3d(this.movingPistonNow.field_72450_a + (this.lastBestPiston.func_177958_n() - this.movingPistonNow.field_72450_a) * ((Double)this.speed.getValue()).floatValue(), this.movingPistonNow.field_72448_b + (this.lastBestPiston.func_177956_o() - this.movingPistonNow.field_72448_b) * ((Double)this.speed.getValue()).floatValue(), this.movingPistonNow.field_72449_c + (this.lastBestPiston.func_177952_p() - this.movingPistonNow.field_72449_c) * ((Double)this.speed.getValue()).floatValue());

           drawBoxMain(this.movingPistonNow.field_72450_a, this.movingPistonNow.field_72448_b, this.movingPistonNow.field_72449_c, 255, 255, 150);

           if (Math.abs(this.movingPistonNow.field_72450_a - this.lastBestPiston.func_177958_n()) <= 0.125D && Math.abs(this.movingPistonNow.field_72448_b - this.lastBestPiston.func_177956_o()) <= 0.125D && Math.abs(this.movingPistonNow.field_72449_c - this.lastBestPiston.func_177952_p()) <= 0.125D) {
             this.lastBestPiston = null;
           }
         }
         if (this.lastBestCrystal != null) {
           if (this.movingCrystalNow.field_72450_a == -1.0D && this.movingCrystalNow.field_72448_b == -1.0D && this.movingCrystalNow.field_72449_c == -1.0D) {
             this.movingCrystalNow = new Vec3d(this.lastBestCrystal.func_177958_n(), this.lastBestCrystal.func_177956_o(), this.lastBestCrystal.func_177952_p());
           }

           this

             .movingCrystalNow = new Vec3d(this.movingCrystalNow.field_72450_a + (this.lastBestCrystal.func_177958_n() - this.movingCrystalNow.field_72450_a) * ((Double)this.speed.getValue()).floatValue(), this.movingCrystalNow.field_72448_b + (this.lastBestCrystal.func_177956_o() - this.movingCrystalNow.field_72448_b) * ((Double)this.speed.getValue()).floatValue(), this.movingCrystalNow.field_72449_c + (this.lastBestCrystal.func_177952_p() - this.movingCrystalNow.field_72449_c) * ((Double)this.speed.getValue()).floatValue());

           drawBoxMain(this.movingCrystalNow.field_72450_a, this.movingCrystalNow.field_72448_b, this.movingCrystalNow.field_72449_c, 255, 255, 255);

           if (Math.abs(this.movingCrystalNow.field_72450_a - this.lastBestCrystal.func_177958_n()) <= 0.125D && Math.abs(this.movingCrystalNow.field_72448_b - this.lastBestCrystal.func_177956_o()) <= 0.125D && Math.abs(this.movingCrystalNow.field_72449_c - this.lastBestCrystal.func_177952_p()) <= 0.125D) {
             this.lastBestCrystal = null;
           }
         }
         if (this.lastBestRedstone != null) {
           if (this.movingRedstoneNow.field_72450_a == -1.0D && this.movingRedstoneNow.field_72448_b == -1.0D && this.movingRedstoneNow.field_72449_c == -1.0D) {
             this.movingRedstoneNow = new Vec3d(this.lastBestRedstone.func_177958_n(), this.lastBestRedstone.func_177956_o(), this.lastBestRedstone.func_177952_p());
           }

           this

             .movingRedstoneNow = new Vec3d(this.movingRedstoneNow.field_72450_a + (this.lastBestRedstone.func_177958_n() - this.movingRedstoneNow.field_72450_a) * ((Double)this.speed.getValue()).floatValue(), this.movingRedstoneNow.field_72448_b + (this.lastBestRedstone.func_177956_o() - this.movingRedstoneNow.field_72448_b) * ((Double)this.speed.getValue()).floatValue(), this.movingRedstoneNow.field_72449_c + (this.lastBestRedstone.func_177952_p() - this.movingRedstoneNow.field_72449_c) * ((Double)this.speed.getValue()).floatValue());

           drawBoxMain(this.movingRedstoneNow.field_72450_a, this.movingRedstoneNow.field_72448_b, this.movingRedstoneNow.field_72449_c, 225, 50, 50);

           if (Math.abs(this.movingRedstoneNow.field_72450_a - this.lastBestRedstone.func_177958_n()) <= 0.125D && Math.abs(this.movingRedstoneNow.field_72448_b - this.lastBestRedstone.func_177956_o()) <= 0.125D && Math.abs(this.movingRedstoneNow.field_72449_c - this.lastBestRedstone.func_177952_p()) <= 0.125D) {
             this.lastBestRedstone = null;
           }
         }
       } else if (this.pistonPos != null && this.crystalPos != null && this.redStonePos != null) {
         drawBoxMain(this.pistonPos.field_177962_a, this.pistonPos.field_177960_b, this.pistonPos.field_177961_c, 255, 255, 150);
         drawBoxMain(this.crystalPos.field_177962_a, this.crystalPos.field_177960_b, this.crystalPos.field_177961_c, 255, 255, 255);
         drawBoxMain(this.redStonePos.field_177962_a, this.redStonePos.field_177960_b, this.redStonePos.field_177961_c, 225, 50, 50);
       }
     }
   }

   void drawBoxMain(double x, double y, double z, int r, int g, int b) {
     AxisAlignedBB box = getBox(x, y, z);
     if (((Boolean)this.box.getValue()).booleanValue()) RenderUtil.drawBox(box, false, 1.0D, new GSColor(r, g, b, 25), 63);
     if (((Boolean)this.outline.getValue()).booleanValue()) RenderUtil.drawBoundingBox(box, 1.0D, new GSColor(r, g, b, 255));
   }

   AxisAlignedBB getBox(double x, double y, double z) {
     double maxX = x + 1.0D;
     double maxZ = z + 1.0D;

     return new AxisAlignedBB(x, y, z, maxX, y + 1.0D, maxZ);
   }

   public String getHudInfo() {
     return (((Boolean)this.hud.getValue()).booleanValue() && target != null) ? ("[" + ChatFormatting.WHITE + target.func_70005_c_() + ChatFormatting.GRAY + "]") : "";
   }
 }
