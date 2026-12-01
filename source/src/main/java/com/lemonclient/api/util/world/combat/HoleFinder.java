package com.lemonclient.api.util.world.combat;

 import com.google.common.collect.Sets;
 import java.util.HashSet;
 import java.util.Set;
 import net.minecraft.block.Block;
 import net.minecraft.block.state.IBlockState;
 import net.minecraft.client.Minecraft;
 import net.minecraft.init.Blocks;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3i;

 public class HoleFinder
 {
   private static final Minecraft mc = Minecraft.func_71410_x();
   public static boolean isAir(BlockPos pos) {
     return mc.field_71441_e.func_175623_d(pos);
   }

   private static final Vec3i[] OFFSETS_2x2 = new Vec3i[] { new Vec3i(0, 0, 0), new Vec3i(1, 0, 0), new Vec3i(0, 0, 1), new Vec3i(1, 0, 1) };

   public static final Set<Block> NO_BLAST = Sets.newHashSet(new Block[] { Blocks.field_150357_h, Blocks.field_150343_Z, Blocks.field_150467_bQ, Blocks.field_150477_bB });

   public static final Set<Block> UNSAFE = Sets.newHashSet(new Block[] { Blocks.field_150343_Z, Blocks.field_150467_bQ, Blocks.field_150477_bB });

   public static boolean[] isHole(BlockPos pos, boolean above) {
     boolean[] result = { false, true };
     if (!isAir(pos) || !isAir(pos.func_177984_a()) || (above && !isAir(pos.func_177981_b(2))))
     {
       return result;
     }

     return is1x1(pos, result);
   }

   public static boolean[] is1x1(BlockPos pos) {
     return is1x1(pos, new boolean[] { false, true });
   }

   public static boolean[] is1x1(BlockPos pos, boolean[] result) {
     for (EnumFacing facing : EnumFacing.values()) {

       if (facing != EnumFacing.UP) {

         BlockPos offset = pos.func_177972_a(facing);
         IBlockState state = mc.field_71441_e.func_180495_p(offset);
         if (state.func_177230_c() != Blocks.field_150357_h) {

           if (!NO_BLAST.contains(state.func_177230_c()))
           {
             return result;
           }

           result[1] = false;
         }
       }
     }

     result[0] = true;
     return result;
   }

   public static boolean is2x1(BlockPos pos) {
     return is2x1(pos, true);
   }

   public static boolean is2x1(BlockPos pos, boolean upper) {
     if (upper && (!isAir(pos) || !isAir(pos.func_177984_a()) || isAir(pos.func_177977_b())))
     {
       return false;
     }

     int airBlocks = 0;
     for (EnumFacing facing : EnumFacing.field_176754_o) {

       BlockPos offset = pos.func_177972_a(facing);
       if (isAir(offset)) {

         if (isAir(offset.func_177984_a())) {

           if (!isAir(offset.func_177977_b())) {

             for (EnumFacing offsetFacing : EnumFacing.field_176754_o) {

               if (offsetFacing != facing.func_176734_d())
               {
                 IBlockState state = mc.field_71441_e.func_180495_p(offset
                     .func_177972_a(offsetFacing));

                 if (!NO_BLAST.contains(state.func_177230_c()))
                 {
                   return false;
                 }
               }

             }
           } else {

             return false;
           }

         } else {

           return false;
         }

         airBlocks++;
       }

       if (airBlocks > 1)
       {
         return false;
       }
     }

     return (airBlocks == 1);
   }

   public static boolean is2x2Partial(BlockPos pos) {
     Set<BlockPos> positions = new HashSet<>();
     for (Vec3i vec : OFFSETS_2x2)
     {
       positions.add(pos.func_177971_a(vec));
     }

     boolean airBlock = false;
     for (BlockPos holePos : positions) {

       if (isAir(holePos) && isAir(holePos.func_177984_a()) && !isAir(holePos.func_177977_b())) {

         if (isAir(holePos.func_177981_b(2)))
         {
           airBlock = true;
         }

         for (EnumFacing facing : EnumFacing.field_176754_o) {

           BlockPos offset = holePos.func_177972_a(facing);
           if (!positions.contains(offset)) {

             IBlockState state = mc.field_71441_e.func_180495_p(offset);
             if (!NO_BLAST.contains(state.func_177230_c()))
             {
               return false;
             }
           }
         }

         continue;
       }
       return false;
     }

     return airBlock;
   }

   public static boolean is2x2(BlockPos pos) {
     return is2x2(pos, true);
   }

   public static boolean is2x2(BlockPos pos, boolean upper) {
     if (upper && !isAir(pos))
     {
       return false;
     }

     if (is2x2Partial(pos))
     {
       return true;
     }

     BlockPos l = pos.func_177982_a(-1, 0, 0);
     boolean airL = isAir(l);
     if (airL && is2x2Partial(l))
     {
       return true;
     }

     BlockPos r = pos.func_177982_a(0, 0, -1);
     boolean airR = isAir(r);
     if (airR && is2x2Partial(r))
     {
       return true;
     }

     return ((airL || airR) && is2x2Partial(pos.func_177982_a(-1, 0, -1)));
   }

   public static boolean is2x2single(BlockPos pos, boolean upper) {
     if (upper && !isAir(pos))
     {
       return false;
     }

     return is2x2Partial(pos);
   }
 }
