package com.lemonclient.client.module.modules.combat;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.player.RotationUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.client.manager.managers.PlayerPacketManager;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.client.module.modules.exploits.PacketMine;
 import java.util.ArrayList;
 import java.util.Arrays;
 import java.util.Comparator;
 import java.util.List;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.block.state.IBlockState;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.init.Blocks;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.network.play.client.CPacketPlayerDigging;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3i;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Category;

 @Declaration(name = "AutoCity", category = Category.Combat)
 public class AutoCityDev extends Module {
   public static AutoCityDev INSTANCE;
   ModeSetting breakBlock;

   public AutoCityDev() {
     this.breakBlock = registerMode("Break Block", Arrays.asList(new String[] { "Normal", "Packet" }), "Packet");
     this.range = registerInteger("Range", 6, 0, 10);
     this.swing = registerBoolean("Swing", false);
     this.rotate = registerBoolean("Rotate", true);
     this.ignore = registerBoolean("Ignore Bed", false);

     this.listener = new Listener<>(event -> { if (!((Boolean)this.rotate.getValue()).booleanValue()) return;  if (event.getPacket() instanceof CPacketPlayer) { CPacketPlayer packet = (CPacketPlayer)event.getPacket(); packet.field_149476_e = this.yaw; packet.field_149473_f = this.pitch; }  });
     INSTANCE = this;
   }

   IntegerSetting range;
   BooleanSetting swing;
   BooleanSetting rotate;
   BooleanSetting ignore;
   public boolean working;
   float pitch;
   float yaw;
   BlockPos blockMine;
   @EventHandler
   private final Listener<PacketEvent.Send> listener;

   public void onUpdate() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L)
       return;
     this.working = false;
     if (AntiBurrow.INSTANCE.mining || AntiRegear.INSTANCE.working || CevBreaker.INSTANCE.working)
       return;
     BlockPos instantPos = null;
     if (ModuleManager.isModuleEnabled(PacketMine.class))
       instantPos = PacketMine.INSTANCE.packetPos;
     if (instantPos != null) {
       if (instantPos.equals(new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 2.0D, mc.field_71439_g.field_70161_v)))
         return;
       if (instantPos.equals(new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u - 1.0D, mc.field_71439_g.field_70161_v)))
         return;
       if (mc.field_71441_e.func_180495_p(instantPos).func_177230_c() == Blocks.field_150321_G)
         return;
       if (this.blockMine != null && !isPos2(this.blockMine, instantPos))
         this.blockMine = null;
     } else {
       this.blockMine = null;
     }
     EntityPlayer aimTarget = PlayerUtil.getNearestPlayer((((Integer)this.range.getValue()).intValue() + 2));
     if (aimTarget == null)
       return;
     BlockPos[] offsets = { new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, 1), new BlockPos(0, 0, -1) };
     BlockPos playerPos = EntityUtil.getEntityPos((Entity)aimTarget);
     if (this.blockMine != null)
       if (mc.field_71439_g.func_70011_f(this.blockMine.field_177962_a + 0.5D, this.blockMine.field_177960_b + 0.5D, this.blockMine.field_177961_c + 0.5D) > ((Integer)this.range.getValue()).intValue()) {
         this.blockMine = null;
       } else {
         boolean same = false;
         for (BlockPos offset : offsets) {
           if (isPos2(playerPos.func_177971_a((Vec3i)offset), this.blockMine))
             same = true;
         }
         if (!same)
           this.blockMine = null;
       }
     boolean hole = true;
     for (BlockPos offset : offsets) {
       BlockPos pos = playerPos.func_177971_a((Vec3i)offset);
       IBlockState blockState = BlockUtil.getState(pos);
       if (BlockUtil.isAir(pos) || (((Boolean)this.ignore.getValue()).booleanValue() && blockState == Blocks.field_150324_C))
         hole = false;
     }
     if (!hole)
       return;
     if (this.blockMine != null) {
       this.working = true;
       return;
     }
     EnumFacing facing = RotationUtil.getFacing((PlayerPacketManager.INSTANCE.getServerSideRotation()).field_189982_i);
     this.blockMine = playerPos.func_177967_a(facing, -1);
     if (mc.field_71439_g.func_70011_f(this.blockMine.field_177962_a + 0.5D, this.blockMine.field_177960_b + 0.5D, this.blockMine.field_177961_c + 0.5D) > ((Integer)this.range.getValue()).intValue() || (((Boolean)this.ignore.getValue()).booleanValue() && BlockUtil.getBlock(this.blockMine) == Blocks.field_150324_C) || (BlockUtil.getBlock(this.blockMine)).field_149782_v < 0.0F) {
       List<BlockPos> posList = new ArrayList<>();
       for (BlockPos offset : offsets) {
         BlockPos pos = playerPos.func_177971_a((Vec3i)offset);
         if (mc.field_71439_g.func_174818_b(pos) <= (((Integer)this.range.getValue()).intValue() * ((Integer)this.range.getValue()).intValue()) && BlockUtil.getBlock(pos) != Blocks.field_150357_h) {
           if (((Boolean)this.ignore.getValue()).booleanValue() && BlockUtil.getBlock(pos) == Blocks.field_150324_C)
             return;
           if (mc.field_71439_g.func_70011_f(pos.field_177962_a + 0.5D, pos.field_177960_b + 0.5D, pos.field_177961_c + 0.5D) <= ((Integer)this.range.getValue()).intValue())
             posList.add(pos);
         }
       }
       this.blockMine = posList.stream().min(Comparator.comparing(p -> Double.valueOf(mc.field_71439_g.func_70011_f(p.field_177962_a + 0.5D, p.field_177960_b + 0.5D, p.field_177961_c + 0.5D)))).orElse(null);
     }
     if (this.blockMine == null)
       return;
     this.working = true;
     if (((Boolean)this.swing.getValue()).booleanValue())
       mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND);
     if (((String)this.breakBlock.getValue()).equalsIgnoreCase("Packet")) {
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.START_DESTROY_BLOCK, this.blockMine, EnumFacing.UP));
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.STOP_DESTROY_BLOCK, this.blockMine, EnumFacing.UP));
     } else {
       mc.field_71442_b.func_180512_c(this.blockMine, EnumFacing.UP);
     }
   }

   private static boolean isPos2(BlockPos pos1, BlockPos pos2) {
     if (pos1 == null || pos2 == null)
       return false;
     return (pos1.field_177962_a == pos2.field_177962_a && pos1.field_177960_b == pos2.field_177960_b && pos1.field_177961_c == pos2.field_177961_c);
   }
 }
