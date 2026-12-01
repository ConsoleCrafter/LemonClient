package com.lemonclient.client.module.modules.combat;

 import net.minecraft.util.math.BlockPos;
import me.zero.alpine.listener.EventHandler;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.block.state.IBlockState;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import me.zero.alpine.listener.Listener;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.event.events.PacketEvent;
 import net.minecraft.block.Block;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import java.util.List;
 import net.minecraft.util.math.Vec3i;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.network.play.server.SPacketBlockBreakAnim;
 import net.minecraft.network.play.client.CPacketPlayerDigging;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.Packet;
 import net.minecraft.init.Blocks;
 import net.minecraft.entity.Entity;
 import net.minecraft.block.BlockObsidian;
 import java.util.ArrayList;
 import com.lemonclient.api.util.world.HoleUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.player.MathUtil;

 @Declaration(name = "AutoTrap", category = Category.Combat)
 public class AutoTrap extends Module {
   IntegerSetting delay;
   IntegerSetting range;
   IntegerSetting bpt;
   BooleanSetting top;
   BooleanSetting rotate;
   BooleanSetting packet;
   BooleanSetting swing;
   BooleanSetting packetSwitch;
   BooleanSetting check;
   BooleanSetting detect;
   BooleanSetting self;
   BooleanSetting bed;
   BooleanSetting pause;
   int ob;
   int waited;
   int placed;
   BlockPos trapPos;
   BlockPos player;
   List<BlockPos> posList;
   BlockPos[] sides;
   BlockPos[] blocks;
   BlockPos breakPos;
   private int obsidian;
   private int place;
   @EventHandler
   private final Listener<PacketEvent.PostSend> listener;
   @EventHandler
   private final Listener<PacketEvent.Receive> receiveListener;

   public AutoTrap() { this.delay = registerInteger("Delay", 0, 0, 20);
     this.range = registerInteger("Range", 5, 0, 10);
     this.bpt = registerInteger("BlocksPerTick", 4, 0, 20);
     this.top = registerBoolean("Top+", false);
     this.rotate = registerBoolean("Rotate", false);
     this.packet = registerBoolean("Packet Place", false);
     this.swing = registerBoolean("Swing", false);
     this.packetSwitch = registerBoolean("Packet Switch", false);
     this.check = registerBoolean("Switch Check", true);
     this.detect = registerBoolean("Detect Break", false);
     this.self = registerBoolean("Self Break", false, () -> (Boolean)this.detect.getValue());
     this.bed = registerBoolean("Bedrock", false, () -> (Boolean)this.detect.getValue());
     this.pause = registerBoolean("BedrockHole", true);

     this.posList = new ArrayList<>();

     this.sides = new BlockPos[] { new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, -1), new BlockPos(0, 0, 1) };

     this.blocks = new BlockPos[] { new BlockPos(0, 1, 0), new BlockPos(0, 2, 0) };

     this.obsidian = -1;

     this.listener = new Listener<>(event -> { if (this.player == null || !((Boolean)this.self.getValue()).booleanValue()) return;  if (event.getPacket() instanceof CPacketPlayerDigging) { CPacketPlayerDigging packet = (CPacketPlayerDigging)event.getPacket(); if (packet.func_180762_c() == CPacketPlayerDigging.Action.START_DESTROY_BLOCK) { BlockPos ab = packet.func_179715_a(); this.breakPos = packet.func_179715_a(); if (ab.equals(this.player.func_177982_a(0, 1, 0))) this.place = 17;  if (ab.equals(this.player.func_177982_a(1, 1, 0))) this.place = 18;  if (ab.equals(this.player.func_177982_a(-1, 1, 0))) this.place = 19;  if (ab.equals(this.player.func_177982_a(0, 1, 1))) this.place = 20;  if (ab.equals(this.player.func_177982_a(0, 1, -1))) this.place = 21;  if (ab.equals(this.player.func_177982_a(0, 2, 0))) this.place = 22;  if (ab.equals(this.player.func_177982_a(1, 0, 0))) this.place = 1;  if (ab.equals(this.player.func_177982_a(-1, 0, 0))) this.place = 2;  if (ab.equals(this.player.func_177982_a(0, 0, 1))) this.place = 3;  if (ab.equals(this.player.func_177982_a(0, 0, -1))) this.place = 4;  if (ab.equals(this.player.func_177982_a(2, 0, 0))) this.place = 5;  if (ab.equals(this.player.func_177982_a(-2, 0, 0))) this.place = 6;  if (ab.equals(this.player.func_177982_a(0, 0, 2))) this.place = 7;  if (ab.equals(this.player.func_177982_a(0, 0, -2))) this.place = 8;  if (ab.equals(this.player.func_177982_a(1, 1, 0))) this.place = 9;  if (ab.equals(this.player.func_177982_a(-1, 1, 0))) this.place = 10;  if (ab.equals(this.player.func_177982_a(0, 1, 1))) this.place = 11;  if (ab.equals(this.player.func_177982_a(0, 1, -1))) this.place = 12;  if (ab.equals(this.player.func_177982_a(1, 0, 1))) this.place = 13;  if (ab.equals(this.player.func_177982_a(1, 0, -1))) this.place = 14;  if (ab.equals(this.player.func_177982_a(-1, 0, 1))) this.place = 15;  if (ab.equals(this.player.func_177982_a(-1, 0, -1))) this.place = 16;  }  }  });

     this.receiveListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null || this.player == null) return;  if (event.getPacket() instanceof SPacketBlockBreakAnim) { SPacketBlockBreakAnim packet = (SPacketBlockBreakAnim)event.getPacket(); BlockPos ab = packet.func_179821_b(); this.breakPos = packet.func_179821_b(); if (ab.equals(this.player.func_177982_a(0, 1, 0))) this.place = 17;  if (ab.equals(this.player.func_177982_a(1, 0, 0))) this.place = 1;  if (ab.equals(this.player.func_177982_a(-1, 0, 0))) this.place = 2;  if (ab.equals(this.player.func_177982_a(0, 0, 1))) this.place = 3;  if (ab.equals(this.player.func_177982_a(0, 0, -1))) this.place = 4;  if (ab.equals(this.player.func_177982_a(2, 0, 0))) this.place = 5;  if (ab.equals(this.player.func_177982_a(-2, 0, 0))) this.place = 6;  if (ab.equals(this.player.func_177982_a(0, 0, 2))) this.place = 7;  if (ab.equals(this.player.func_177982_a(0, 0, -2))) this.place = 8;  if (ab.equals(this.player.func_177982_a(1, 1, 0))) this.place = 9;  if (ab.equals(this.player.func_177982_a(-1, 1, 0))) this.place = 10;  if (ab.equals(this.player.func_177982_a(0, 1, 1))) this.place = 11;  if (ab.equals(this.player.func_177982_a(0, 1, -1))) this.place = 12;  if (ab.equals(this.player.func_177982_a(1, 0, 1))) this.place = 13;  if (ab.equals(this.player.func_177982_a(1, 0, -1))) this.place = 14;  if (ab.equals(this.player.func_177982_a(-1, 0, 1))) this.place = 15;  if (ab.equals(this.player.func_177982_a(-1, 0, -1))) this.place = 16;  }  }); }
   public static boolean isPlayerInHole(EntityPlayer target) { BlockPos blockPos = getLocalPlayerPosFloored(target); HoleUtil.HoleInfo holeInfo = HoleUtil.isHole(blockPos, true, true, false); HoleUtil.HoleType holeType = holeInfo.getType(); return (holeType == HoleUtil.HoleType.SINGLE); }
   private void switchTo(int slot) { if (slot > -1 && slot < 9 && (!((Boolean)this.check.getValue()).booleanValue() || mc.field_71439_g.field_71071_by.field_70461_c != slot))
       if (((Boolean)this.packetSwitch.getValue()).booleanValue()) {
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot));
       } else {
         mc.field_71439_g.field_71071_by.field_70461_c = slot; mc.field_71442_b.func_78765_e();
       }   }
   public static BlockPos getLocalPlayerPosFloored(EntityPlayer target) { return new BlockPos(target.func_174791_d()); }
   public void onUpdate() { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) {
       this.trapPos = null; this.posList.clear(); return;
     }  this.placed = 0; if (((Integer)this.delay.getValue()).intValue() > 0) {
       if (this.waited++ < ((Integer)this.delay.getValue()).intValue())
         return;  this.waited = 0;
     }  if (BurrowUtil.findHotbarBlock(BlockObsidian.class) == -1)
       return;  EntityPlayer target = PlayerUtil.getNearestPlayer(((Integer)this.range.getValue()).intValue()); if (target == null)
       return;  if (mc.field_71439_g.func_70032_d((Entity)target) > ((Integer)this.range.getValue()).intValue() || !isPlayerInHole(target)) {
       this.posList.clear();
     } else {
       BlockPos pos = EntityUtil.getEntityPos((Entity)target); addBlock(pos);
     }  for (BlockPos block : this.posList) {
       if (this.placed > ((Integer)this.bpt.getValue()).intValue())
         return;  this.ob = BurrowUtil.findHotbarBlock(BlockObsidian.class); if (this.ob == -1)
         return;  if (!mc.field_71441_e.func_175623_d(block) || intersectsWithEntity(block))
         continue;  int oldslot = mc.field_71439_g.field_71071_by.field_70461_c; switchTo(this.ob); BurrowUtil.placeBlock(block, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue()); switchTo(oldslot);
       this.placed++;
     }
     this.player = EntityUtil.getEntityPos((Entity)target).func_177984_a();
     antiCity(this.player); } private IBlockState getBlock(BlockPos block) { if (block == null) return null;
     return mc.field_71441_e.func_180495_p(block); }
   private boolean intersectsWithEntity(BlockPos pos) { for (Entity entity : mc.field_71441_e.field_72996_f) { if (!(entity instanceof net.minecraft.entity.item.EntityItem) && (new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ())) return true;  }  return false; }
   private void addBlock(BlockPos pos) { if (BurrowUtil.findHotbarBlock(BlockObsidian.class) == -1) return;  List<BlockPos> blocklist = new ArrayList<>(); blocklist.add(pos.func_177982_a(0, 2, 0)); if (((Boolean)this.top.getValue()).booleanValue()) blocklist.add(pos.func_177982_a(0, 3, 0));  int obby = 0; for (BlockPos side : this.sides) { if (mc.field_71441_e.func_180495_p(pos.func_177971_a((Vec3i)side)).func_177230_c() != Blocks.field_150357_h || ((Boolean)this.bed.getValue()).booleanValue()) { for (BlockPos blockPos : this.blocks) blocklist.add(pos.func_177971_a((Vec3i)side).func_177971_a((Vec3i)blockPos));  obby++; }  }  if (obby == 0 && !((Boolean)this.pause.getValue()).booleanValue()) return;  this.posList.addAll(blocklist); }
   private boolean noHard(Block block) { return (block != Blocks.field_150357_h || ((Boolean)this.bed.getValue()).booleanValue()); }
   public void antiCity(BlockPos pos) { this.obsidian = BurrowUtil.findHotbarBlock(BlockObsidian.class); if (this.obsidian == -1) return;  if (pos == null) return;  pos = new BlockPos(pos.field_177962_a, pos.field_177960_b + 0.2D, pos.field_177961_c); if (this.breakPos != null) { if ((this.breakPos.equals(pos.func_177982_a(1, 0, 0)) || this.breakPos.equals(pos.func_177982_a(1, 1, 0))) && isAir(pos.func_177982_a(1, 0, 0)) && isAir(pos.func_177982_a(1, 1, 0))) if (this.breakPos.equals(pos.func_177982_a(1, 0, 0))) { perform(pos.func_177982_a(1, 1, 0)); } else { perform(pos.func_177982_a(1, 0, 0)); }   if ((this.breakPos.equals(pos.func_177982_a(-1, 0, 0)) || this.breakPos.equals(pos.func_177982_a(-1, 1, 0))) && isAir(pos.func_177982_a(-1, 0, 0)) && isAir(pos.func_177982_a(-1, 1, 0))) if (this.breakPos.equals(pos.func_177982_a(-1, 0, 0))) { perform(pos.func_177982_a(-1, 1, 0)); } else { perform(pos.func_177982_a(-1, 0, 0)); }   if ((this.breakPos.equals(pos.func_177982_a(0, 0, 1)) || this.breakPos.equals(pos.func_177982_a(0, 1, 1))) && isAir(pos.func_177982_a(0, 0, 1)) && isAir(pos.func_177982_a(0, 1, 1))) if (this.breakPos.equals(pos.func_177982_a(0, 0, 1))) { perform(pos.func_177982_a(0, 1, 1)); } else { perform(pos.func_177982_a(0, 0, 1)); }   if ((this.breakPos.equals(pos.func_177982_a(0, 0, -1)) || this.breakPos.equals(pos.func_177982_a(0, 1, -1))) && isAir(pos.func_177982_a(0, 0, -1)) && isAir(pos.func_177982_a(0, 1, -1))) if (this.breakPos.equals(pos.func_177982_a(0, 0, -1))) { perform(pos.func_177982_a(0, 1, -1)); } else { perform(pos.func_177982_a(0, 0, -1)); }   }  if (noHard(getBlock(pos.func_177982_a(1, 0, 0)).func_177230_c())) { if (this.place == 1) { perform(pos.func_177982_a(2, 0, 0)); perform(pos.func_177982_a(1, 0, 1)); perform(pos.func_177982_a(1, 0, -1)); perform(pos.func_177982_a(1, 1, 0)); }  if (this.place == 5 || this.place == 9 || this.place == 13 || this.place == 14) perform(pos.func_177982_a(1, 0, 0));  }  if (noHard(getBlock(pos.func_177982_a(-1, 0, 0)).func_177230_c())) { if (this.place == 2) { perform(pos.func_177982_a(-2, 0, 0)); perform(pos.func_177982_a(-1, 0, 1)); perform(pos.func_177982_a(-1, 0, -1)); perform(pos.func_177982_a(-1, 1, 0)); }  if (this.place == 6 || this.place == 10 || this.place == 15 || this.place == 16) perform(pos.func_177982_a(-1, 0, 0));  }  if (noHard(getBlock(pos.func_177982_a(0, 0, 1)).func_177230_c())) { if (this.place == 3) { perform(pos.func_177982_a(0, 0, 2)); perform(pos.func_177982_a(1, 0, 1)); perform(pos.func_177982_a(-1, 0, 1)); perform(pos.func_177982_a(0, 1, 1)); }  if (this.place == 7 || this.place == 11 || this.place == 13 || this.place == 15) perform(pos.func_177982_a(0, 0, 1));  }  if (noHard(getBlock(pos.func_177982_a(0, 0, -1)).func_177230_c())) { if (this.place == 4) { perform(pos.func_177982_a(0, 0, -2)); perform(pos.func_177982_a(1, 0, -1)); perform(pos.func_177982_a(-1, 0, -1)); perform(pos.func_177982_a(0, 1, -1)); }  if (this.place == 8 || this.place == 12 || this.place == 14 || this.place == 16) perform(pos.func_177982_a(0, 0, -1));  }  if (noHard(getBlock(pos.func_177982_a(0, 1, 0)).func_177230_c())) { if (this.place == 17) { perform(pos.func_177982_a(0, 2, 0)); perform(pos.func_177982_a(0, 1, -1)); perform(pos.func_177982_a(0, 1, 1)); perform(pos.func_177982_a(1, 1, 0)); perform(pos.func_177982_a(-1, 1, 0)); }  if (this.place == 9 || this.place == 10 || this.place == 11 || this.place == 12 || this.place > 17) perform(pos.func_177982_a(0, 1, 0));  }  this.place = 0; } private void perform(BlockPos pos) { if (this.placed >= ((Integer)this.bpt.getValue()).intValue())
       return;  if (PlayerCheck(pos) || !CanPlace(pos)) {
       return;
     }
     int old = mc.field_71439_g.field_71071_by.field_70461_c;
     switchTo(this.obsidian);
     BurrowUtil.placeBlock(pos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
     switchTo(old);
     this.placed++; }

   public boolean CanPlace(BlockPos block) {
     for (EnumFacing face : EnumFacing.field_82609_l) {
       if (isReplaceable(block) && !BlockUtil.airBlocks.contains(getBlock(block.func_177972_a(face))) && mc.field_71439_g.func_174818_b(block) <= MathUtil.square(5.0D)) {
         return true;
       }
     }
     return false;
   }

   public static boolean isReplaceable(BlockPos pos) {
     return BlockUtil.getState(pos).func_185904_a().func_76222_j();
   }

   private boolean isAir(BlockPos block) {
     return (mc.field_71441_e.func_180495_p(block).func_177230_c() == Blocks.field_150350_a);
   }

   public static boolean PlayerCheck(BlockPos pos) {
     for (Entity entity : mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(pos))) {
       if (entity instanceof EntityPlayer) {
         return true;
       }
     }
     return false;
   }
 }
