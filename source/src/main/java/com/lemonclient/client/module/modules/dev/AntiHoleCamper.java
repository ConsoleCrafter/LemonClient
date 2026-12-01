package com.lemonclient.client.module.modules.dev;

 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3d;
import me.zero.alpine.listener.EventHandler;
 import net.minecraft.util.math.Vec2f;
 import net.minecraft.entity.player.EntityPlayer;
 import com.lemonclient.api.util.misc.Timing;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.event.events.OnUpdateWalkingPlayerEvent;
 import me.zero.alpine.listener.Listener;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.event.events.PacketEvent;
 import net.minecraft.block.Block;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.math.Vec3i;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.EnumHand;
 import net.minecraft.network.play.client.CPacketPlayerDigging;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.Packet;
 import net.minecraft.item.ItemStack;
 import net.minecraft.item.ItemPiston;
 import net.minecraft.item.ItemBlock;
 import net.minecraft.init.Blocks;
 import net.minecraft.entity.EntityLivingBase;
 import net.minecraft.entity.Entity;
 import net.minecraft.block.properties.IProperty;
 import net.minecraft.block.BlockObsidian;
 import java.util.List;
 import java.util.Comparator;
 import java.util.Arrays;
 import java.util.ArrayList;
 import com.lemonclient.client.manager.managers.PlayerPacketManager;
 import com.lemonclient.api.util.world.MotionUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.player.PlayerPacket;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.api.event.Phase;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.player.MathUtil;
 import com.lemonclient.api.util.chat.Notification;
 import com.google.common.collect.UnmodifiableIterator;
 import com.google.common.collect.ImmutableMap;
 import com.lemonclient.client.module.modules.gui.ColorMain;

 @Declaration(name = "AntiHoleCamper", category = Category.Dev, priority = 1000)
 public class AntiHoleCamper extends Module {
   IntegerSetting delay;
   BooleanSetting pause;
   ModeSetting mode;
   IntegerSetting range;
   BooleanSetting look;
   BooleanSetting ground;
   BooleanSetting box;
   BooleanSetting hole;
   BooleanSetting pushCheck;
   BooleanSetting headCheck;
   BooleanSetting breakRedstone;
   BooleanSetting pushedCheck;
   ModeSetting breakBlock;
   BooleanSetting packetPiston;
   BooleanSetting packetRedstone;
   BooleanSetting swing;
   BooleanSetting rotate;
   BooleanSetting block;
   BooleanSetting packet;
   BooleanSetting packetSwitch;
   BooleanSetting update;
   BooleanSetting force;
   BooleanSetting strict;
   BooleanSetting raytrace;
   DoubleSetting maxSpeed;
   BooleanSetting debug;
   ModeSetting disable;
   private final Timing timer;
   BlockPos beforePlayerPos;
   BlockPos pistonPos;
   BlockPos redstonePos;
   PistonPos pos;
   boolean useBlock;
   int redstoneSlot;
   int pistonSlot;
   int obsiSlot;
   int waited;
   int[] enemyCoordsInt;
   EntityPlayer aimTarget;
   Vec2f rotation;
   Vec3d[] sides;
   BlockPos[] torch;
   BlockPos[] Block;
   @EventHandler
   private final Listener<OnUpdateWalkingPlayerEvent> onUpdateWalkingPlayerEventListener;
   @EventHandler
   private final Listener<PacketEvent.Send> sendListener;

   public AntiHoleCamper() { this.delay = registerInteger("Delay", 0, 0, 20);
     this.pause = registerBoolean("Pause When Move", true);
     this.mode = registerMode("Mode", Arrays.asList(new String[] { "Block", "Torch", "Both" }), "Block");
     this.range = registerInteger("Range", 6, 0, 10);
     this.look = registerBoolean("Looking Target", false);
     this.ground = registerBoolean("OnGround Check", true);
     this.box = registerBoolean("Entity Box", true);
     this.hole = registerBoolean("Double Hole Check", false);
     this.pushCheck = registerBoolean("Push Check", false);
     this.headCheck = registerBoolean("Head Check", false);
     this.breakRedstone = registerBoolean("Break Redstone", false);
     this.pushedCheck = registerBoolean("Pushed Check", true, () -> (Boolean)this.breakRedstone.getValue());
     this.breakBlock = registerMode("Break Block", Arrays.asList(new String[] { "Normal", "Packet" }), "Packet", () -> (Boolean)this.breakRedstone.getValue());
     this.packetPiston = registerBoolean("Packet Place Piston", true);
     this.packetRedstone = registerBoolean("Packet Place Redstone", true);
     this.swing = registerBoolean("Swing", true);
     this.rotate = registerBoolean("Rotate", false);
     this.block = registerBoolean("Place Block", true);
     this.packet = registerBoolean("Packet Place", true, () -> (Boolean)this.block.getValue());
     this.packetSwitch = registerBoolean("Packet Switch", true);
     this.update = registerBoolean("Update Controller", true);
     this.force = registerBoolean("Force Rotate", true);
     this.strict = registerBoolean("Strict", true);
     this.raytrace = registerBoolean("RayTrace", true);
     this.maxSpeed = registerDouble("Max Target Speed", 5.0D, 0.0D, 50.0D);
     this.debug = registerBoolean("Debug Msg", true);
     this.disable = registerMode("Disable Mode", Arrays.asList(new String[] { "NoDisable", "Check", "AutoDisable" }), "AutoDisable");
     this.timer = new Timing();

     this.pos = null;

     this.aimTarget = null;

     this.sides = new Vec3d[] { new Vec3d(0.25D, 0.0D, 0.25D), new Vec3d(-0.25D, 0.0D, 0.25D), new Vec3d(0.25D, 0.0D, -0.25D), new Vec3d(-0.25D, 0.0D, -0.25D) };

     this.torch = new BlockPos[] { new BlockPos(0, -1, 0), new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, -1), new BlockPos(0, 0, 1) };

     this.Block = new BlockPos[] { new BlockPos(0, -1, 0), new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, -1), new BlockPos(0, 0, 1), new BlockPos(0, 1, 0) };

     this.onUpdateWalkingPlayerEventListener = new Listener<>(event -> { if (event.getPhase() != Phase.PRE || this.rotation == null) return;  PlayerPacket packet = new PlayerPacket(this, new Vec2f(this.rotation.field_189982_i, (PlayerPacketManager.INSTANCE.getServerSideRotation()).field_189983_j)); PlayerPacketManager.INSTANCE.addPacket(packet); });

     this.sendListener = new Listener<>(event -> { if (this.rotation != null && ((Boolean)this.force.getValue()).booleanValue()) { if (event.getPacket() instanceof CPacketPlayer.Rotation) ((CPacketPlayer.Rotation)event.getPacket()).field_149476_e = this.rotation.field_189982_i;  if (event.getPacket() instanceof CPacketPlayer.PositionRotation) ((CPacketPlayer.PositionRotation)event.getPacket()).field_149476_e = this.rotation.field_189982_i;  }  }); }
   private void switchTo(int slot, Runnable runnable) { int oldslot = mc.field_71439_g.field_71071_by.field_70461_c; if (slot < 0 || slot == oldslot) { runnable.run(); return; }
      if (slot < 9) { boolean packetSwitch = ((Boolean)this.packetSwitch.getValue()).booleanValue(); if (packetSwitch) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); }
       else { mc.field_71439_g.field_71071_by.field_70461_c = slot; }
        if (((Boolean)this.update.getValue()).booleanValue())
         mc.field_71442_b.func_78765_e();  runnable.run(); if (packetSwitch) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(oldslot)); }
       else
       { mc.field_71439_g.field_71071_by.field_70461_c = oldslot; }
        }
      }
   private boolean intersectsWithEntity(BlockPos pos) { for (Entity entity : mc.field_71441_e.field_72996_f) {
       if (!(entity instanceof net.minecraft.entity.item.EntityItem) && (new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ()))
         return true;
     }  return false; } public void onUpdate() { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) {
       disable();
       return;
     }
     this.rotation = null;
     this.aimTarget = null;
     if (this.waited++ < ((Integer)this.delay.getValue()).intValue() || (MotionUtil.isMoving((EntityLivingBase)mc.field_71439_g) && ((Boolean)this.pause.getValue()).booleanValue()))
       return;
     this.waited = 0;

     this.redstoneSlot = this.pistonSlot = this.obsiSlot - 1;
     if (!ready()) {
       if (!((String)this.disable.getValue()).equals("NoDisable")) disable();

       return;
     }
     if (!((Boolean)this.look.getValue()).booleanValue()) { this.aimTarget = PlayerUtil.getNearestPlayer(((Integer)this.range.getValue()).intValue() + 1.5D); }
     else { this.aimTarget = PlayerUtil.findLookingPlayer(((Integer)this.range.getValue()).intValue() + 1.5D); }
      this.pos = null;
     if (this.aimTarget != null) {
       if (LemonClient.speedUtil.getPlayerSpeed(this.aimTarget) > ((Double)this.maxSpeed.getValue()).doubleValue())
         return;  if (!this.aimTarget.field_70122_E && ((Boolean)this.ground.getValue()).booleanValue())
         return;  this.beforePlayerPos = new BlockPos(this.aimTarget.field_70165_t, this.aimTarget.field_70163_u, this.aimTarget.field_70161_v);
       this.enemyCoordsInt = new int[] { (int)this.aimTarget.field_70165_t, (int)this.aimTarget.field_70163_u, (int)this.aimTarget.field_70161_v };
       if (((Boolean)this.box.getValue()).booleanValue())
       { List<PistonPos> list = new ArrayList<>();
         for (Vec3d side : this.sides) {
           Vec3d vec3d = new Vec3d(this.aimTarget.field_70165_t + side.field_72450_a, this.aimTarget.field_70163_u, this.aimTarget.field_70161_v + side.field_72449_c);
           BlockPos blockPos = vec3toBlockPos(vec3d);
           PistonPos piston = getPos(blockPos, blockPos);
           if (piston != null) list.add(piston);

         }
         this

           .pos = list.stream().filter(p -> (p.getMaxRange() <= ((Integer)this.range.getValue()).intValue())).min(Comparator.comparing(PistonPos::getMaxRange)).orElse(null); }
       else { this.pos = getPos(this.beforePlayerPos, this.beforePlayerPos); }
        if (this.pos == null)
         if (((Boolean)this.box.getValue()).booleanValue())
         { List<PistonPos> list = new ArrayList<>();
           for (Vec3d side : this.sides) {
             Vec3d vec3d = new Vec3d(this.aimTarget.field_70165_t + side.field_72450_a, this.aimTarget.field_70163_u, this.aimTarget.field_70161_v + side.field_72449_c);
             BlockPos blockPos = vec3toBlockPos(vec3d);
             PistonPos piston = getPos(blockPos.func_177984_a(), blockPos);
             if (piston != null) {
               list.add(piston);
             }
           }

           this

             .pos = list.stream().filter(p -> (p.getMaxRange() <= ((Integer)this.range.getValue()).intValue())).min(Comparator.comparing(PistonPos::getMaxRange)).orElse(null); }
         else { this.pos = getPos(this.beforePlayerPos.func_177984_a(), this.beforePlayerPos); }

     } else {
       if (((Boolean)this.debug.getValue()).booleanValue()) MessageBus.sendClientDeleteMessage("Cant find target", Notification.Type.ERROR, "AntiCamp", 7);
       if (!((String)this.disable.getValue()).equals("NoDisable")) disable();

     }
     boolean placed = false;
     if (this.pos != null) {
       this.pistonPos = this.pos.piston;
       this.redstonePos = this.pos.redstone;
       this.beforePlayerPos = this.pos.calcPos;
       if (BurrowUtil.getFirstFacing(this.redstonePos) == null) {
         placePiston(this.pistonPos, this.beforePlayerPos);
         placeRedstone(this.redstonePos);
       } else {
         placeRedstone(this.redstonePos);
         placePiston(this.pistonPos, this.beforePlayerPos);
       }
     }
     if (((Boolean)this.block.getValue()).booleanValue() && this.beforePlayerPos != null)
     { if (this.timer.passedMs(500L)) {
         switchTo(this.obsiSlot, () -> BlockUtil.placeBlock(this.beforePlayerPos, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), ((Boolean)this.strict.getValue()).booleanValue(), ((Boolean)this.raytrace.getValue()).booleanValue(), ((Boolean)this.swing.getValue()).booleanValue()));
         this.beforePlayerPos = null;
         if (((String)this.disable.getValue()).equals("AutoDisable")) {
           disable();
           return;
         }
       }  }
     else if (((String)this.disable.getValue()).equals("AutoDisable")) { disable(); }
      if (this.beforePlayerPos != null) {
       placed = (mc.field_71441_e.func_180495_p(this.beforePlayerPos).func_177230_c() == Blocks.field_150343_Z);
       if (((Boolean)this.breakRedstone.getValue()).booleanValue() && this.redstonePos != null && !airBlock(this.redstonePos) && (
         !((Boolean)this.pushedCheck.getValue()).booleanValue() || mc.field_71441_e.func_180495_p(this.beforePlayerPos).func_177230_c() == Blocks.field_150332_K || mc.field_71441_e.func_180495_p(this.beforePlayerPos.func_177984_a()).func_177230_c() == Blocks.field_150332_K)) {
         doBreak(this.redstonePos);
       }
     }
     if (placed) this.beforePlayerPos = null;

     if (((String)this.disable.getValue()).equals("Check") && (!((Boolean)this.block.getValue()).booleanValue() || placed))
       disable();  }
   private boolean airBlock(BlockPos pos) { return BlockUtil.canReplace(pos); }
   private boolean canPlacePiston(BlockPos pos, EnumFacing facing) { BlockPos p = pos.func_177972_a(facing); BlockPos push = pos.func_177967_a(facing, -1); double feetY = mc.field_71439_g.field_70163_u; return (((!intersectsWithEntity(p) && airBlock(p) && (PlayerUtil.getDistanceI(p) >= 1.4D + p.func_177956_o() - feetY || p.func_177956_o() <= feetY + 1.0D) && (PlayerUtil.getDistanceI(p) >= 2.4D + feetY - p.func_177956_o() || p.func_177956_o() >= feetY) && BlockUtil.canPlaceWithoutBase(p, ((Boolean)this.strict.getValue()).booleanValue(), ((Boolean)this.raytrace.getValue()).booleanValue(), true)) || (isFacing(p, pos) && (mc.field_71441_e.func_180495_p(p).func_177230_c() instanceof net.minecraft.block.BlockPistonBase || mc.field_71441_e.func_180495_p(p).func_177230_c() == Blocks.field_150331_J || mc.field_71441_e.func_180495_p(p).func_177230_c() == Blocks.field_150320_F))) && (!((Boolean)this.hole.getValue()).booleanValue() || airBlock(push)) && (!((Boolean)this.pushCheck.getValue()).booleanValue() || (airBlock(push.func_177984_a()) && (airBlock(push.func_177981_b(2)) || airBlock(push))))); }
   private BlockPos getRedstonePos(BlockPos pos) { BlockPos redstone = hasRedstoneBlock(pos); if (redstone != null) return redstone;  List<BlockPos> redstonePos = new ArrayList<>(); List<BlockPos> hasBase = new ArrayList<>(); for (BlockPos side : this.useBlock ? this.Block : this.torch) { BlockPos blockPos = pos.func_177971_a((Vec3i)side); if (!ColorMain.INSTANCE.breakList.contains(blockPos) && (airBlock(blockPos) ? intersectsWithEntity(blockPos) : (mc.field_71441_e.func_180495_p(blockPos).func_177230_c() != Blocks.field_150451_bX && mc.field_71441_e.func_180495_p(blockPos).func_177230_c() != Blocks.field_150429_aA))) if (BlockUtil.canReplace(blockPos)) { if (BlockUtil.canPlaceWithoutBase(blockPos, ((Boolean)this.strict.getValue()).booleanValue(), ((Boolean)this.raytrace.getValue()).booleanValue(), false)) hasBase.add(blockPos);  redstonePos.add(blockPos); }   }  if (hasBase.isEmpty())
       hasBase.addAll(redstonePos);  return hasBase.stream().min(Comparator.comparing(mc.field_71439_g::func_174818_b)).orElse(null); } private boolean isPos2(BlockPos pos1, BlockPos pos2) { if (pos1 == null || pos2 == null)
       return false;
     return (pos1.field_177962_a == pos2.field_177962_a && pos1.field_177960_b == pos2.field_177960_b && pos1.field_177961_c == pos2.field_177961_c); }

   private void placePiston(BlockPos pistonPos, BlockPos targetPos) {
     if (!BlockUtil.isAir(pistonPos))
       return;  float[] angle = MathUtil.calcAngle(new Vec3d(pistonPos.field_177962_a, 0.0D, pistonPos.field_177961_c), new Vec3d(targetPos.field_177962_a, 0.0D, targetPos.field_177961_c));
     this.rotation = new Vec2f(angle[0] + 180.0F, angle[1]);
     mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Rotation(angle[0] + 180.0F, angle[1], true));
     switchTo(this.pistonSlot, () -> {
           BlockUtil.placeBlock(pistonPos, false, ((Boolean)this.packetPiston.getValue()).booleanValue(), ((Boolean)this.strict.getValue()).booleanValue(), ((Boolean)this.raytrace.getValue()).booleanValue(), ((Boolean)this.swing.getValue()).booleanValue());
           if (((Boolean)this.rotate.getValue()).booleanValue())
             EntityUtil.facePlacePos(pistonPos, ((Boolean)this.strict.getValue()).booleanValue(), ((Boolean)this.raytrace.getValue()).booleanValue());
         });
   }
   private void placeRedstone(BlockPos redstonePos) {
     if (!this.useBlock && mc.field_71441_e.func_180495_p(redstonePos.func_177977_b()).func_177230_c() == Blocks.field_150350_a) {
       BlockPos obsiPos = new BlockPos(redstonePos.field_177962_a, redstonePos.field_177960_b - 1, redstonePos.field_177961_c);
       switchTo(this.obsiSlot, () -> BlockUtil.placeBlock(obsiPos, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), ((Boolean)this.strict.getValue()).booleanValue(), ((Boolean)this.raytrace.getValue()).booleanValue(), ((Boolean)this.swing.getValue()).booleanValue()));
     }
     switchTo(this.redstoneSlot, () -> BlockUtil.placeBlock(redstonePos, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packetRedstone.getValue()).booleanValue(), ((Boolean)this.strict.getValue()).booleanValue(), ((Boolean)this.raytrace.getValue()).booleanValue(), ((Boolean)this.swing.getValue()).booleanValue()));
   }

   private PistonPos getPos(BlockPos calcPos, BlockPos playerPos) {
     if (mc.field_71441_e.func_180495_p(calcPos).func_177230_c() == Blocks.field_150357_h || mc.field_71441_e.func_180495_p(calcPos).func_177230_c() == Blocks.field_150343_Z)
       return null;
     List<PistonPos> posList = new ArrayList<>();

     if (((Boolean)this.headCheck.getValue()).booleanValue() && !airBlock(playerPos.func_177981_b(2))) return null;

     for (EnumFacing facing : EnumFacing.field_82609_l) {
       if (facing != EnumFacing.UP && facing != EnumFacing.DOWN &&
         canPlacePiston(calcPos, facing)) {
         BlockPos pistonPos = calcPos.func_177972_a(facing);
         BlockPos redstonePos = getRedstonePos(pistonPos);
         if (redstonePos != null && (
           BlockUtil.hasNeighbour(redstonePos) || BlockUtil.hasNeighbour(pistonPos))) {
           posList.add(new PistonPos(pistonPos, redstonePos, calcPos));
         }
       }
     }

     return posList.stream()
       .filter(p -> (p.getMaxRange() <= ((Integer)this.range.getValue()).intValue()))
       .min(Comparator.comparing(PistonPos::getMaxRange)).orElse(null);
   }

   public static BlockPos vec3toBlockPos(Vec3d vec3d) {
     return new BlockPos(Math.floor(vec3d.field_72450_a), Math.round(vec3d.field_72448_b), Math.floor(vec3d.field_72449_c));
   }

   private boolean ready() {
     this.pistonSlot = findHotbarBlock((Block)Blocks.field_150331_J);
     if (this.pistonSlot == -1) this.pistonSlot = findHotbarBlock((Block)Blocks.field_150320_F);
     this.redstoneSlot = !((String)this.mode.getValue()).equals("Torch") ? findHotbarBlock(Blocks.field_150451_bX) : findHotbarBlock(Blocks.field_150429_aA);
     if (((String)this.mode.getValue()).equals("Both") && this.redstoneSlot == -1) this.redstoneSlot = findHotbarBlock(Blocks.field_150429_aA);
     this.obsiSlot = BurrowUtil.findHotbarBlock(BlockObsidian.class);

     if (this.redstoneSlot == -1) {
       if (((Boolean)this.debug.getValue()).booleanValue()) MessageBus.sendClientDeleteMessage("Cant find Redstone", Notification.Type.ERROR, "AntiCamp", 7);
       return false;
     }
     this.useBlock = (this.redstoneSlot == findHotbarBlock(Blocks.field_150451_bX));

     if ((!this.useBlock || ((Boolean)this.block.getValue()).booleanValue()) && this.obsiSlot == -1) {
       if (((Boolean)this.debug.getValue()).booleanValue()) MessageBus.sendClientDeleteMessage("Cant find Obsidian", Notification.Type.ERROR, "AntiCamp", 7);
       return false;
     }

     if (BurrowUtil.findHotbarBlock(ItemPiston.class) == -1) {
       if (((Boolean)this.debug.getValue()).booleanValue()) MessageBus.sendClientDeleteMessage("Cant find Piston", Notification.Type.ERROR, "AntiCamp", 7);
       return false;
     }
     return true;
   }

   public static int findHotbarBlock(Block blockIn) {
     for (int i = 0; i < 9; ) {
       ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(i);
       if (stack == ItemStack.field_190927_a || !(stack.func_77973_b() instanceof ItemBlock) || ((ItemBlock)stack.func_77973_b()).func_179223_d() != blockIn) {
         i++; continue;
       }  return i;
     }
     return -1;
   }

   private void doBreak(BlockPos pos) {
     if (((Boolean)this.swing.getValue()).booleanValue()) mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND);
     if (((String)this.breakBlock.getValue()).equals("Packet")) {
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.START_DESTROY_BLOCK, pos, EnumFacing.UP));
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.STOP_DESTROY_BLOCK, pos, EnumFacing.UP));
     } else {
       mc.field_71442_b.func_180512_c(pos, EnumFacing.UP);
     }
   }

   public boolean isFacing(BlockPos pos, BlockPos facingPos) {
     ImmutableMap<IProperty<?>, Comparable<?>> properties = mc.field_71441_e.func_180495_p(pos).func_177228_b();
     for (UnmodifiableIterator<IProperty<?>> unmodifiableIterator = properties.keySet().iterator(); unmodifiableIterator.hasNext(); ) { IProperty<?> prop = unmodifiableIterator.next();
       if (prop.func_177699_b() == EnumFacing.class && (prop.func_177701_a().equals("facing") || prop.func_177701_a().equals("rotation"))) {
         BlockPos pushPos = pos.func_177972_a((EnumFacing)properties.get(prop));
         if (isPos2(facingPos, pushPos)) return true;
       }  }

     return false;
   }

   public BlockPos hasRedstoneBlock(BlockPos pos) {
     List<BlockPos> redstone = new ArrayList<>();
     BlockPos[] offsets = { new BlockPos(0, -1, 0), new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, 1), new BlockPos(0, 0, -1) };

     for (BlockPos redstonePos : offsets) redstone.add(pos.func_177971_a((Vec3i)redstonePos));
     if (this.useBlock) redstone.add(pos.func_177982_a(0, 1, 0));
     return redstone.stream().filter(p -> (BlockUtil.getBlock(p) == Blocks.field_150429_aA || BlockUtil.getBlock(p) == Blocks.field_150451_bX)).min(Comparator.comparing(PlayerUtil::getDistanceI)).orElse(null);
   }

   static class PistonPos
   {
     public BlockPos piston;
     public BlockPos redstone;
     public BlockPos calcPos;

     public PistonPos(BlockPos pistonPos, BlockPos redstonePos, BlockPos pos) {
       this.piston = pistonPos;
       this.redstone = redstonePos;
       this.calcPos = pos;
     }

     public double getMaxRange() {
       if (this.piston == null || this.redstone == null) return 999999.0D;
       return Math.max(PlayerUtil.getDistance(this.piston), PlayerUtil.getDistance(this.redstone));
     }
   }
 }
