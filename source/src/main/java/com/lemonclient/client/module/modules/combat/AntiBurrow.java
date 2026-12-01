package com.lemonclient.client.module.modules.combat;

 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.client.module.modules.exploits.PacketMine;
 import net.minecraft.block.Block;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.init.Blocks;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.network.play.client.CPacketPlayerDigging;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3d;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import me.zero.alpine.listener.Listener;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import java.util.List;
 import net.minecraft.world.World;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.network.Packet;
 import net.minecraft.entity.Entity;
 import java.util.Arrays;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.world.BlockUtil;

 @Declaration(name = "AutoMineBurrow", category = Category.Combat)
 public class AntiBurrow extends Module {
   public static AntiBurrow INSTANCE;
   ModeSetting breakBlock;
   DoubleSetting balance;
   BooleanSetting up;
   BooleanSetting down;
   BooleanSetting first;
   BooleanSetting swing;
   BooleanSetting rotate;
   BooleanSetting ignore;
   BooleanSetting ignorePiston;
   BooleanSetting ignoreWeb;
   BooleanSetting fire;
   BooleanSetting sand;
   IntegerSetting range;
   BooleanSetting doubleMine;
   public double yaw;
   public double pitch;
   public boolean mining;
   @EventHandler
   private final Listener<PacketEvent.Send> listener;

   public AntiBurrow() { this.breakBlock = registerMode("Break Block", Arrays.asList(new String[] { "Normal", "Packet" }), "Packet");
     this.balance = registerDouble("Reduce", 0.24D, 0.0D, 0.5D);
     this.up = registerBoolean("Head", true);
     this.down = registerBoolean("Feet", true);
     this.first = registerBoolean("Head First", false, () -> (Boolean)this.up.getValue());
     this.swing = registerBoolean("Swing", true);
     this.rotate = registerBoolean("Rotate", false);
     this.ignore = registerBoolean("Ignore Bed", false);
     this.ignorePiston = registerBoolean("Ignore Piston", false);
     this.ignoreWeb = registerBoolean("Ignore Web", false);
     this.fire = registerBoolean("Fire", false);
     this.sand = registerBoolean("Falling Blocks", false);
     this.range = registerInteger("Range", 5, 0, 10);
     this.doubleMine = registerBoolean("Double Mine", false);

     this.listener = new Listener<>(event -> { if (!((Boolean)this.rotate.getValue()).booleanValue() || !this.mining) return;  if (event.getPacket() instanceof CPacketPlayer) { CPacketPlayer packet = (CPacketPlayer)event.getPacket(); packet.field_149476_e = (float)this.yaw; packet.field_149473_f = (float)this.pitch; }  });
     INSTANCE = this; }

   public BlockPos getCityPos(BlockPos pos) {
     EntityPlayer player = PlayerUtil.getNearestPlayer(((Integer)this.range.getValue()).intValue());
     if (player == null) return null;

     Vec3d[] sides = { new Vec3d(((Double)this.balance.getValue()).doubleValue(), 0.0D, ((Double)this.balance.getValue()).doubleValue()), new Vec3d(-((Double)this.balance.getValue()).doubleValue(), 0.0D, ((Double)this.balance.getValue()).doubleValue()), new Vec3d(((Double)this.balance.getValue()).doubleValue(), 0.0D, -((Double)this.balance.getValue()).doubleValue()), new Vec3d(-((Double)this.balance.getValue()).doubleValue(), 0.0D, -((Double)this.balance.getValue()).doubleValue()) };

     if (((Boolean)this.first.getValue()).booleanValue() && ((Boolean)this.up.getValue()).booleanValue()) {
       for (int x = 1; x > -1 && ((
         (Boolean)this.down.getValue()).booleanValue() || x != 0); x--) {
         for (Vec3d side : sides) {
           BlockPos burrowPos = new BlockPos(player.field_70165_t + side.field_72450_a, player.field_70163_u + x, player.field_70161_v + side.field_72449_c);
           if (intersect(player, burrowPos) &&
             !isPos2(burrowPos, pos) && burrow(burrowPos)) return burrowPos;
         }
       }
     } else {
       for (int x = ((Boolean)this.down.getValue()).booleanValue() ? 0 : 1; x < 2 && ((
         (Boolean)this.up.getValue()).booleanValue() || x != 1); x++) {
         for (Vec3d side : sides) {
           BlockPos burrowPos = new BlockPos(player.field_70165_t + side.field_72450_a, player.field_70163_u + x, player.field_70161_v + side.field_72449_c);
           if (intersect(player, burrowPos) &&
             !isPos2(burrowPos, pos) && burrow(burrowPos)) return burrowPos;
         }
       }
     }
     return null;
   } public void onUpdate() { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) return;  if (AntiRegear.INSTANCE.working) return;  BlockPos instantPos = null; if (ModuleManager.isModuleEnabled(PacketMine.class)) instantPos = PacketMine.INSTANCE.packetPos;  if (instantPos != null) { if (instantPos.equals(new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 2.0D, mc.field_71439_g.field_70161_v))) return;  if (instantPos.equals(new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u - 1.0D, mc.field_71439_g.field_70161_v))) return;  if (mc.field_71441_e.func_180495_p(instantPos).func_177230_c() == Blocks.field_150321_G) return;  }  BlockPos pos = getCityPos((BlockPos)null); this.mining = (pos != null); if (!this.mining) return;  if (((Boolean)this.doubleMine.getValue()).booleanValue()) { BlockPos doublePos = null; if (ModuleManager.isModuleEnabled(PacketMine.class)) doublePos = PacketMine.INSTANCE.doublePos;  if (doublePos == null)
         doBreak(getCityPos(pos));  }  double[] rotate = EntityUtil.calculateLookAt(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D, (Entity)mc.field_71439_g); this.yaw = rotate[0]; this.pitch = rotate[1]; doBreak(pos); } public static final List<Block> airBlocks = Arrays.asList(new Block[] { Blocks.field_150350_a, (Block)Blocks.field_150353_l, (Block)Blocks.field_150356_k, (Block)Blocks.field_150355_j, (Block)Blocks.field_150358_i, (Block)Blocks.field_150349_c });

   private boolean burrow(BlockPos pos) {
     return (!airBlocks.contains(mc.field_71441_e.func_180495_p(pos).func_177230_c()) &&
       (BlockUtil.getBlock(pos)).field_149782_v >= 0.0F && (
       !((Boolean)this.ignore.getValue()).booleanValue() || mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150324_C) && (
       !((Boolean)this.ignorePiston.getValue()).booleanValue() || mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150332_K) && (
       !((Boolean)this.ignoreWeb.getValue()).booleanValue() || mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150321_G) && (((Boolean)this.fire
       .getValue()).booleanValue() || mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150480_ab) && (((Boolean)this.sand
       .getValue()).booleanValue() || (mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150354_m && mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150351_n && mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150467_bQ && !(mc.field_71441_e.func_180495_p(pos).func_177230_c() instanceof net.minecraft.block.BlockConcretePowder))));
   }

   private void doBreak(BlockPos pos) {
     if (pos == null)
       return;  if (((Boolean)this.swing.getValue()).booleanValue()) {
       mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND);
     }
     if (((String)this.breakBlock.getValue()).equals("Packet")) {
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.START_DESTROY_BLOCK, pos, EnumFacing.UP));
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.STOP_DESTROY_BLOCK, pos, EnumFacing.UP));
     } else {
       mc.field_71442_b.func_180512_c(pos, EnumFacing.UP);
     }
   }

   private boolean intersect(EntityPlayer player, BlockPos pos) {
     return player.field_70121_D.func_72326_a(mc.field_71441_e.func_180495_p(pos).func_185918_c((World)mc.field_71441_e, pos));
   }

   private boolean isPos2(BlockPos pos1, BlockPos pos2) {
     if (pos1 == null || pos2 == null)
       return false;
     return (pos1.field_177962_a == pos2.field_177962_a && pos1.field_177960_b == pos2.field_177960_b && pos1.field_177961_c == pos2.field_177961_c);
   }
 }
