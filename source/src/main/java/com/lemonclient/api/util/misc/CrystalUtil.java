package com.lemonclient.api.util.misc;
 import com.lemonclient.api.util.world.BlockUtil;
 import java.util.ArrayList;
 import net.minecraft.block.Block;
 import net.minecraft.block.state.IBlockState;
 import net.minecraft.entity.Entity;
 import net.minecraft.init.Blocks;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.MathHelper;
 import net.minecraft.util.math.RayTraceResult;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.util.math.Vec3i;
 import net.minecraft.world.IBlockAccess;
 import net.minecraft.world.World;
 import net.minecraft.network.play.client.CPacketUseEntity;
 import net.minecraft.init.Items;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.client.Minecraft;
 import java.util.Arrays;
 import net.minecraft.block.material.Material;
 import java.util.List;

 public class CrystalUtil {
   public static Minecraft mc = Minecraft.func_71410_x();
   public static void placeCrystal(BlockPos pos, boolean rotate) {
     boolean offhand = (mc.field_71439_g.func_184592_cb().func_77973_b() == Items.field_185158_cP);
     BlockPos obsPos = pos.func_177977_b();
     RayTraceResult result = mc.field_71441_e.func_72933_a(new Vec3d(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + mc.field_71439_g.func_70047_e(), mc.field_71439_g.field_70161_v), new Vec3d(pos.func_177958_n() + 0.5D, pos.func_177956_o() - 0.5D, pos.func_177952_p() + 0.5D));
     EnumFacing facing = (result == null || result.field_178784_b == null) ? EnumFacing.UP : result.field_178784_b;
     EnumFacing opposite = facing.func_176734_d();
     Vec3d vec = (new Vec3d((Vec3i)obsPos)).func_72441_c(0.5D, 0.5D, 0.5D).func_178787_e(new Vec3d(opposite.func_176730_m()));
     if (rotate) {
       BlockUtil.faceVector(vec);
     }
     mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerTryUseItemOnBlock(obsPos, facing, offhand ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND, 0.0F, 0.0F, 0.0F));
     mc.field_71439_g.func_184609_a(offhand ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND);
   }
   public static boolean placeCrystal(BlockPos pos, EnumHand hand, boolean packet, boolean rotate, boolean swing) {
     EnumFacing facing = EnumFacing.UP;
     EnumFacing opposite = facing.func_176734_d();
     Vec3d vec = (new Vec3d((Vec3i)pos)).func_72441_c(0.5D, 0.5D, 0.5D).func_178787_e(new Vec3d(opposite.func_176730_m()));
     if (rotate) {
       BlockUtil.faceVector(vec);
     }
     if (packet) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerTryUseItemOnBlock(pos, facing, hand, 0.0F, 0.0F, 0.0F)); }
     else { mc.field_71442_b.func_187099_a(mc.field_71439_g, mc.field_71441_e, pos, facing, vec, hand); }
      if (swing) mc.field_71439_g.func_184609_a(hand);
     return true;
   }
   public static boolean canSeePos(BlockPos pos) {
     RayTraceResult result = mc.field_71441_e.func_72933_a(new Vec3d(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + mc.field_71439_g.func_70047_e(), mc.field_71439_g.field_70161_v), new Vec3d(pos.func_177958_n() + 0.5D, pos.func_177956_o() - 0.5D, pos.func_177952_p() + 0.5D));
     return (result == null || result.field_178784_b == null || mc.field_71441_e.func_147447_a(new Vec3d(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + mc.field_71439_g.func_70047_e(), mc.field_71439_g.field_70161_v), new Vec3d(pos.func_177958_n() + 0.5D, pos.func_177956_o(), pos.func_177952_p() + 0.5D), false, true, false) != null);
   }

   public static RayTraceResult rayTraceBlocks(Vec3d start, Vec3d end) {
     return rayTraceBlocks(start, end, false, false, false);
   }
   private static final List<Block> valid = Arrays.asList(new Block[] { Blocks.field_150343_Z, Blocks.field_150357_h, Blocks.field_150477_bB, Blocks.field_150467_bQ });

   public static RayTraceResult rayTraceBlocks(Vec3d vec31, Vec3d vec32, boolean stopOnLiquid, boolean ignoreBlockWithoutBoundingBox, boolean returnLastUncollidableBlock) {
     if (!Double.isNaN(vec31.field_72450_a) && !Double.isNaN(vec31.field_72448_b) && !Double.isNaN(vec31.field_72449_c)) {
       if (!Double.isNaN(vec32.field_72450_a) && !Double.isNaN(vec32.field_72448_b) && !Double.isNaN(vec32.field_72449_c)) {

         int i = MathHelper.func_76128_c(vec32.field_72450_a);
         int j = MathHelper.func_76128_c(vec32.field_72448_b);
         int k = MathHelper.func_76128_c(vec32.field_72449_c);
         int l = MathHelper.func_76128_c(vec31.field_72450_a); int i1, j1;
         BlockPos blockpos = new BlockPos(l, i1 = MathHelper.func_76128_c(vec31.field_72448_b), j1 = MathHelper.func_76128_c(vec31.field_72449_c));
         IBlockState iblockstate = mc.field_71441_e.func_180495_p(blockpos);
         Block block = iblockstate.func_177230_c();
         if (!valid.contains(block)) {
           block = Blocks.field_150350_a;
           iblockstate = Blocks.field_150350_a.func_176194_O().func_177621_b();
         }
         if ((!ignoreBlockWithoutBoundingBox || iblockstate.func_185890_d((IBlockAccess)mc.field_71441_e, blockpos) != Block.field_185506_k) && block.func_176209_a(iblockstate, stopOnLiquid)) {
           return iblockstate.func_185910_a((World)mc.field_71441_e, blockpos, vec31, vec32);
         }
         RayTraceResult raytraceresult2 = null;
         int k1 = 200;
         while (k1-- >= 0) {
           EnumFacing enumfacing;
           if (Double.isNaN(vec31.field_72450_a) || Double.isNaN(vec31.field_72448_b) || Double.isNaN(vec31.field_72449_c)) {
             return null;
           }
           if (l == i && i1 == j && j1 == k) {
             return returnLastUncollidableBlock ? raytraceresult2 : null;
           }
           boolean flag2 = true;
           boolean flag = true;
           boolean flag1 = true;
           double d0 = 999.0D;
           double d1 = 999.0D;
           double d2 = 999.0D;
           if (i > l) {
             d0 = l + 1.0D;
           } else if (i < l) {
             d0 = l + 0.0D;
           } else {
             flag2 = false;
           }
           if (j > i1) {
             d1 = i1 + 1.0D;
           } else if (j < i1) {
             d1 = i1 + 0.0D;
           } else {
             flag = false;
           }
           if (k > j1) {
             d2 = j1 + 1.0D;
           } else if (k < j1) {
             d2 = j1 + 0.0D;
           } else {
             flag1 = false;
           }
           double d3 = 999.0D;
           double d4 = 999.0D;
           double d5 = 999.0D;
           double d6 = vec32.field_72450_a - vec31.field_72450_a;
           double d7 = vec32.field_72448_b - vec31.field_72448_b;
           double d8 = vec32.field_72449_c - vec31.field_72449_c;
           if (flag2) {
             d3 = (d0 - vec31.field_72450_a) / d6;
           }
           if (flag) {
             d4 = (d1 - vec31.field_72448_b) / d7;
           }
           if (flag1) {
             d5 = (d2 - vec31.field_72449_c) / d8;
           }
           if (d3 == -0.0D) {
             d3 = -1.0E-4D;
           }
           if (d4 == -0.0D) {
             d4 = -1.0E-4D;
           }
           if (d5 == -0.0D) {
             d5 = -1.0E-4D;
           }
           if (d3 < d4 && d3 < d5) {
             enumfacing = (i > l) ? EnumFacing.WEST : EnumFacing.EAST;
             vec31 = new Vec3d(d0, vec31.field_72448_b + d7 * d3, vec31.field_72449_c + d8 * d3);
           } else if (d4 < d5) {
             enumfacing = (j > i1) ? EnumFacing.DOWN : EnumFacing.UP;
             vec31 = new Vec3d(vec31.field_72450_a + d6 * d4, d1, vec31.field_72449_c + d8 * d4);
           } else {
             enumfacing = (k > j1) ? EnumFacing.NORTH : EnumFacing.SOUTH;
             vec31 = new Vec3d(vec31.field_72450_a + d6 * d5, vec31.field_72448_b + d7 * d5, d2);
           }
           l = MathHelper.func_76128_c(vec31.field_72450_a) - ((enumfacing == EnumFacing.EAST) ? 1 : 0);
           i1 = MathHelper.func_76128_c(vec31.field_72448_b) - ((enumfacing == EnumFacing.UP) ? 1 : 0);
           j1 = MathHelper.func_76128_c(vec31.field_72449_c) - ((enumfacing == EnumFacing.SOUTH) ? 1 : 0);
           blockpos = new BlockPos(l, i1, j1);
           IBlockState iblockstate1 = mc.field_71441_e.func_180495_p(blockpos);
           Block block1 = iblockstate1.func_177230_c();
           if (!valid.contains(block1)) {
             block1 = Blocks.field_150350_a;
             iblockstate1 = Blocks.field_150350_a.func_176194_O().func_177621_b();
           }
           if (ignoreBlockWithoutBoundingBox && iblockstate1.func_185904_a() != Material.field_151567_E && iblockstate1.func_185890_d((IBlockAccess)mc.field_71441_e, blockpos) == Block.field_185506_k)
             continue;  if (block1.func_176209_a(iblockstate1, stopOnLiquid)) {
             return iblockstate1.func_185910_a((World)mc.field_71441_e, blockpos, vec31, vec32);
           }
           raytraceresult2 = new RayTraceResult(RayTraceResult.Type.MISS, vec31, enumfacing, blockpos);
         }
         return returnLastUncollidableBlock ? raytraceresult2 : null;
       }
       return null;
     }
     return null;
   }

   public static boolean canPlaceCrystal(BlockPos pos) {
     return (BlockUtil.getBlock(pos.func_177982_a(0, 1, 0)) == Blocks.field_150350_a &&
       BlockUtil.getBlock(pos.func_177982_a(0, 2, 0)) == Blocks.field_150350_a);
   }

   public static List<BlockPos> getSphere(BlockPos pos, float r, int h, boolean hollow, boolean sphere, int plus_y) {
     ArrayList<BlockPos> circleBlocks = new ArrayList<>();
     int cx = pos.func_177958_n();
     int cy = pos.func_177956_o();
     int cz = pos.func_177952_p();
     int x = cx - (int)r;
     while (x <= cx + r) {
       int z = cz - (int)r;
       while (z <= cz + r) {
         int y = sphere ? (cy - (int)r) : cy;
         while (true) {
           float f = y;
           float f2 = sphere ? (cy + r) : (cy + h);
           if (f >= f2)
             break;  double dist = ((cx - x) * (cx - x) + (cz - z) * (cz - z) + (sphere ? ((cy - y) * (cy - y)) : 0));
           if (dist < (r * r) && (!hollow || dist >= ((r - 1.0F) * (r - 1.0F)))) {
             BlockPos l = new BlockPos(x, y + plus_y, z);
             circleBlocks.add(l);
           }
           y++;
         }
         z++;
       }
       x++;
     }
     return circleBlocks;
   }

   public static boolean canPlaceCrystal(BlockPos blockPos, boolean specialEntityCheck) {
     return canPlaceCrystal(blockPos, specialEntityCheck, false);
   }

   public static boolean canPlaceCrystal(BlockPos blockPos, boolean specialEntityCheck, boolean onepointThirteen) {
     BlockPos boost = blockPos.func_177982_a(0, 1, 0);
     BlockPos boost2 = blockPos.func_177982_a(0, 2, 0);
     try {
       if (!onepointThirteen) {
         if (mc.field_71441_e.func_180495_p(blockPos).func_177230_c() != Blocks.field_150357_h && mc.field_71441_e.func_180495_p(blockPos).func_177230_c() != Blocks.field_150343_Z) {
           return false;
         }
         if (mc.field_71441_e.func_180495_p(boost).func_177230_c() != Blocks.field_150350_a || mc.field_71441_e.func_180495_p(boost2).func_177230_c() != Blocks.field_150350_a) {
           return false;
         }
         if (!specialEntityCheck) {
           return (mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(boost)).isEmpty() && mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(boost2)).isEmpty());
         }
         for (Entity entity : mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(boost))) {
           if (entity instanceof net.minecraft.entity.item.EntityEnderCrystal)
             continue;  return false;
         }
         for (Entity entity : mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(boost2))) {
           if (entity instanceof net.minecraft.entity.item.EntityEnderCrystal)
             continue;  return false;
         }
       } else {
         if (mc.field_71441_e.func_180495_p(blockPos).func_177230_c() != Blocks.field_150357_h && mc.field_71441_e.func_180495_p(blockPos).func_177230_c() != Blocks.field_150343_Z) {
           return false;
         }
         if (mc.field_71441_e.func_180495_p(boost).func_177230_c() != Blocks.field_150350_a) {
           return false;
         }
         if (!specialEntityCheck) {
           return mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(boost)).isEmpty();
         }
         for (Entity entity : mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(boost))) {
           if (entity instanceof net.minecraft.entity.item.EntityEnderCrystal)
             continue;  return false;
         }
       }
     } catch (Exception e) {
       e.printStackTrace();
       return false;
     }
     return true;
   }

   public static void breakCrystal(BlockPos pos, boolean swing) {
     if (pos == null)
       return;  for (Entity entity : mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(pos))) {
       if (!(entity instanceof net.minecraft.entity.item.EntityEnderCrystal))
         continue;  breakCrystal(entity, swing);
     }
   }

   public static void breakCrystalPacket(BlockPos pos, boolean swing) {
     if (pos == null)
       return;  for (Entity entity : mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(pos))) {
       if (!(entity instanceof net.minecraft.entity.item.EntityEnderCrystal))
         continue;  breakCrystalPacket(entity, swing);
     }
   }

   public static void breakCrystal(Entity crystal, boolean swing) {
     mc.field_71442_b.func_78764_a((EntityPlayer)mc.field_71439_g, crystal);
     if (swing) mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND);
   }

   public static void breakCrystalPacket(Entity crystal, boolean swing) {
     mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketUseEntity(crystal));
     if (swing) mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND);
   }
 }
