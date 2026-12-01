package com.lemonclient.api.util.world;

 import com.lemonclient.api.util.world.combat.HoleFinder;
 import java.util.HashMap;
 import java.util.Map;
 import net.minecraft.block.Block;
 import net.minecraft.client.Minecraft;
 import net.minecraft.entity.Entity;
 import net.minecraft.init.Blocks;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;

 public class HoleUtil
 {
   private static final Minecraft mc = Minecraft.func_71410_x();

   public static boolean isInHole(Entity e, boolean onlyOneWide, boolean ignoreDown, boolean render) {
     return !isHole(new BlockPos(e.func_174791_d()), onlyOneWide, ignoreDown, render).getType().equals(HoleType.NONE);
   }

   public static boolean isHoleBlock(BlockPos blockPos, boolean onlyOneWide, boolean ignoreDown, boolean render) {
     return (!isHole(blockPos, onlyOneWide, ignoreDown, render).getType().equals(HoleType.NONE) && !isHole(blockPos, onlyOneWide, ignoreDown, render).getType().equals(HoleType.CUSTOM));
   }

   public static BlockSafety isBlockSafe(Block block) {
     if (block == Blocks.field_150357_h) {
       return BlockSafety.UNBREAKABLE;
     }
     if (block == Blocks.field_150343_Z || block == Blocks.field_150477_bB || block == Blocks.field_150467_bQ) {
       return BlockSafety.RESISTANT;
     }
     return BlockSafety.BREAKABLE;
   }

   public static HoleInfo isHole(BlockPos centreBlock, boolean onlyOneWide, boolean ignoreDown, boolean render) {
     HoleInfo output = new HoleInfo();
     HashMap<BlockOffset, BlockSafety> unsafeSides = getUnsafeSides(centreBlock);

     if (unsafeSides.containsKey(BlockOffset.DOWN) &&
       unsafeSides.remove(BlockOffset.DOWN, BlockSafety.BREAKABLE) &&
       !ignoreDown) {
       output.setSafety(BlockSafety.BREAKABLE);
       return output;
     }

     int size = unsafeSides.size();

     unsafeSides.entrySet().removeIf(entry -> (entry.getValue() == BlockSafety.RESISTANT));

     if (unsafeSides.size() != size) {
       output.setSafety(BlockSafety.RESISTANT);
     }

     size = unsafeSides.size();

     if (size == 0) {
       output.setType(HoleType.SINGLE);
       output.setCentre(new AxisAlignedBB(centreBlock));
       return output;
     }

     if (size == 1 && !onlyOneWide)
       return isDoubleHole(output, centreBlock, unsafeSides.keySet().stream().findFirst().get());
     if (size == 2 && !onlyOneWide) {
       return isFourHole(output, centreBlock, render);
     }
     output.setSafety(BlockSafety.BREAKABLE);
     return output;
   }

   private static HoleInfo isDoubleHole(HoleInfo info, BlockPos centreBlock, BlockOffset weakSide) {
     BlockPos unsafePos = weakSide.offset(centreBlock);

     HashMap<BlockOffset, BlockSafety> unsafeSides = getUnsafeSides(unsafePos);

     int size = unsafeSides.size();

     unsafeSides.entrySet().removeIf(entry -> (entry.getValue() == BlockSafety.RESISTANT));

     if (unsafeSides.size() != size) {
       info.setSafety(BlockSafety.RESISTANT);
     }

     if (unsafeSides.containsKey(BlockOffset.DOWN)) {
       info.setType(HoleType.CUSTOM);
       unsafeSides.remove(BlockOffset.DOWN);
     }

     if (unsafeSides.size() > 1) {
       info.setType(HoleType.NONE);
       return info;
     }

     double minX = Math.min(centreBlock.func_177958_n(), unsafePos.func_177958_n());
     double maxX = (Math.max(centreBlock.func_177958_n(), unsafePos.func_177958_n()) + 1);
     double minZ = Math.min(centreBlock.func_177952_p(), unsafePos.func_177952_p());
     double maxZ = (Math.max(centreBlock.func_177952_p(), unsafePos.func_177952_p()) + 1);

     info.setCentre(new AxisAlignedBB(minX, centreBlock.func_177956_o(), minZ, maxX, (centreBlock.func_177956_o() + 1), maxZ));

     if (info.getType() != HoleType.CUSTOM) {
       info.setType(HoleType.DOUBLE);
     }
     return info;
   }
   private static HoleInfo isFourHole(HoleInfo info, BlockPos centreBlock, boolean render) {
     if (render ? HoleFinder.is2x2single(centreBlock, true) : HoleFinder.is2x2(centreBlock, true)) {
       info.setSafety(BlockSafety.RESISTANT);
       double minX = centreBlock.func_177958_n();
       double maxX = (centreBlock.func_177958_n() + 2);
       double minZ = centreBlock.func_177952_p();
       double maxZ = (centreBlock.func_177952_p() + 2);
       if (!render) {
         BlockPos blockPos = centreBlock;
         if (mc.field_71441_e.func_175623_d(centreBlock.func_177982_a(-1, 0, 0)))
           blockPos = blockPos.func_177982_a(-1, 0, 0);
         if (mc.field_71441_e.func_175623_d(centreBlock.func_177982_a(0, 0, -1)))
           blockPos = blockPos.func_177982_a(0, 0, -1);
         minX = blockPos.func_177958_n();
         maxX = (blockPos.func_177958_n() + 2);
         minZ = blockPos.func_177952_p();
         maxZ = (blockPos.func_177952_p() + 2);
       }
       info.setCentre(new AxisAlignedBB(minX, centreBlock.func_177956_o(), minZ, maxX, (centreBlock.func_177956_o() + 1), maxZ));
       info.setType(HoleType.FOUR);
     } else {
       info.setType(HoleType.NONE);
     }

     return info;
   }

   public static HashMap<BlockOffset, BlockSafety> getUnsafeSides(BlockPos pos) {
     HashMap<BlockOffset, BlockSafety> output = new HashMap<>();

     BlockSafety temp = isBlockSafe(mc.field_71441_e.func_180495_p(BlockOffset.DOWN.offset(pos)).func_177230_c());
     if (temp != BlockSafety.UNBREAKABLE) {
       output.put(BlockOffset.DOWN, temp);
     }
     temp = isBlockSafe(mc.field_71441_e.func_180495_p(BlockOffset.NORTH.offset(pos)).func_177230_c());
     if (temp != BlockSafety.UNBREAKABLE) {
       output.put(BlockOffset.NORTH, temp);
     }
     temp = isBlockSafe(mc.field_71441_e.func_180495_p(BlockOffset.SOUTH.offset(pos)).func_177230_c());
     if (temp != BlockSafety.UNBREAKABLE) {
       output.put(BlockOffset.SOUTH, temp);
     }
     temp = isBlockSafe(mc.field_71441_e.func_180495_p(BlockOffset.EAST.offset(pos)).func_177230_c());
     if (temp != BlockSafety.UNBREAKABLE) {
       output.put(BlockOffset.EAST, temp);
     }
     temp = isBlockSafe(mc.field_71441_e.func_180495_p(BlockOffset.WEST.offset(pos)).func_177230_c());
     if (temp != BlockSafety.UNBREAKABLE) {
       output.put(BlockOffset.WEST, temp);
     }
     return output;
   }

   public enum BlockSafety {
     UNBREAKABLE,
     RESISTANT,
     BREAKABLE;
   }

   public enum HoleType {
     SINGLE,
     DOUBLE,
     CUSTOM,
     FOUR,
     NONE;
   }

   public static class HoleInfo
   {
     private HoleUtil.HoleType type;
     private HoleUtil.BlockSafety safety;
     private AxisAlignedBB centre;

     public HoleInfo() {
       this(HoleUtil.BlockSafety.UNBREAKABLE, HoleUtil.HoleType.NONE);
     }

     public HoleInfo(HoleUtil.BlockSafety safety, HoleUtil.HoleType type) {
       this.type = type;
       this.safety = safety;
     }

     public void setType(HoleUtil.HoleType type) {
       this.type = type;
     }

     public void setSafety(HoleUtil.BlockSafety safety) {
       this.safety = safety;
     }

     public void setCentre(AxisAlignedBB centre) {
       this.centre = centre;
     }

     public HoleUtil.HoleType getType() {
       return this.type;
     }

     public HoleUtil.BlockSafety getSafety() {
       return this.safety;
     }

     public AxisAlignedBB getCentre() {
       return this.centre;
     }
   }

   public enum BlockOffset {
     DOWN(0, -1, 0),
     UP(0, 1, 0),
     NORTH(0, 0, -1),
     EAST(1, 0, 0),
     SOUTH(0, 0, 1),
     WEST(-1, 0, 0);

     private final int x;
     private final int y;
     private final int z;

     BlockOffset(int x, int y, int z) {
       this.x = x;
       this.y = y;
       this.z = z;
     }

     public BlockPos offset(BlockPos pos) {
       return pos.func_177982_a(this.x, this.y, this.z);
     }

     public BlockPos forward(BlockPos pos, int scale) {
       return pos.func_177982_a(this.x * scale, 0, this.z * scale);
     }

     public BlockPos backward(BlockPos pos, int scale) {
       return pos.func_177982_a(-this.x * scale, 0, -this.z * scale);
     }

     public BlockPos left(BlockPos pos, int scale) {
       return pos.func_177982_a(this.z * scale, 0, -this.x * scale);
     }

     public BlockPos right(BlockPos pos, int scale) {
       return pos.func_177982_a(-this.z * scale, 0, this.x * scale);
     }
   }
 }
