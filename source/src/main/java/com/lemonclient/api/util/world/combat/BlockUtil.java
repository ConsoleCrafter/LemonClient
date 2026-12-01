package com.lemonclient.api.util.world.combat;

 import java.util.List;
 import java.util.stream.Collectors;
 import net.minecraft.block.Block;
 import net.minecraft.block.state.IBlockState;
 import net.minecraft.client.Minecraft;
 import net.minecraft.client.multiplayer.PlayerControllerMP;
 import net.minecraft.entity.Entity;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketEntityAction;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.MathHelper;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.util.math.Vec3i;

 public class BlockUtil
 {
   static Minecraft mc = Minecraft.func_71410_x();

   public static boolean isEntitiesEmpty(BlockPos pos) {
     List entities = (List)mc.field_71441_e.func_72839_b(null, new AxisAlignedBB(pos)).stream().filter(e -> !(e instanceof net.minecraft.entity.item.EntityItem)).filter(e -> !(e instanceof net.minecraft.entity.item.EntityXPOrb)).collect(Collectors.toList());
     return entities.isEmpty(); } public static boolean placeBlockScaffold(BlockPos pos, boolean rotate) {
     EnumFacing[] arrayOfEnumFacing;
     int i;
     byte b;
     for (arrayOfEnumFacing = EnumFacing.values(), i = arrayOfEnumFacing.length, b = 0; b < i; ) { EnumFacing side = arrayOfEnumFacing[b];
       BlockPos neighbor = pos.func_177972_a(side);
       EnumFacing side2 = side.func_176734_d();
       if (!canBeClicked(neighbor)) { b++; continue; }
        Vec3d hitVec = (new Vec3d((Vec3i)neighbor)).func_72441_c(0.5D, 0.5D, 0.5D).func_178787_e((new Vec3d(side2.func_176730_m())).func_186678_a(0.5D));
       if (rotate) {
         faceVectorPacketInstant(hitVec);
       }
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.START_SNEAKING));
       processRightClickBlock(neighbor, side2, hitVec);
       mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND);
       mc.field_71467_ac = 0;
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.STOP_SNEAKING));
       return true; }

     return false;
   }

   private static PlayerControllerMP getPlayerController() {
     return mc.field_71442_b;
   }

   public static void processRightClickBlock(BlockPos pos, EnumFacing side, Vec3d hitVec) {
     getPlayerController().func_187099_a(mc.field_71439_g, mc.field_71441_e, pos, side, hitVec, EnumHand.MAIN_HAND);
   }

   public static IBlockState getState(BlockPos pos) {
     return mc.field_71441_e.func_180495_p(pos);
   }

   public static Block getBlock(BlockPos pos) {
     return getState(pos).func_177230_c();
   }

   public static boolean canBeClicked(BlockPos pos) {
     return getBlock(pos).func_176209_a(getState(pos), false);
   }

   public static void faceVectorPacketInstant(Vec3d vec) {
     float[] rotations = getNeededRotations2(vec);
     mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Rotation(rotations[0], rotations[1], mc.field_71439_g.field_70122_E));
   }

   private static float[] getNeededRotations2(Vec3d vec) {
     Vec3d eyesPos = getEyesPos();
     double diffX = vec.field_72450_a - eyesPos.field_72450_a;
     double diffY = vec.field_72448_b - eyesPos.field_72448_b;
     double diffZ = vec.field_72449_c - eyesPos.field_72449_c;
     double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);
     float yaw = (float)Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0F;
     float pitch = (float)-Math.toDegrees(Math.atan2(diffY, diffXZ));
     return new float[] { mc.field_71439_g.field_70177_z + MathHelper.func_76142_g(yaw - mc.field_71439_g.field_70177_z), mc.field_71439_g.field_70125_A + MathHelper.func_76142_g(pitch - mc.field_71439_g.field_70125_A) };
   }

   public static Vec3d getEyesPos() {
     return new Vec3d(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + mc.field_71439_g.func_70047_e(), mc.field_71439_g.field_70161_v);
   }

   public static Vec3d getInterpolatedPos(Entity entity, float ticks) {
     return (new Vec3d(entity.field_70142_S, entity.field_70137_T, entity.field_70136_U)).func_178787_e(getInterpolatedAmount(entity, ticks));
   }

   public static Vec3d getInterpolatedAmount(Entity entity, double ticks) {
     return getInterpolatedAmount(entity, ticks, ticks, ticks);
   }

   public static Vec3d getInterpolatedAmount(Entity entity, double x, double y, double z) {
     return new Vec3d((entity.field_70165_t - entity.field_70142_S) * x, (entity.field_70163_u - entity.field_70137_T) * y, (entity.field_70161_v - entity.field_70136_U) * z);
   }
 }
