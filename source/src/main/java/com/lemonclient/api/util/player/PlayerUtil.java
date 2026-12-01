package com.lemonclient.api.util.player;

 import com.lemonclient.api.util.player.social.SocialManager;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import java.util.ArrayList;
 import java.util.Comparator;
 import java.util.List;
 import java.util.Objects;
 import java.util.stream.Collectors;
 import net.minecraft.block.Block;
 import net.minecraft.client.Minecraft;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.MoverType;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.MathHelper;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.world.IBlockAccess;

 public class PlayerUtil
 {
   private static final Minecraft mc = Minecraft.func_71410_x();

   public static void setPosition(double x, double y, double z) {
     mc.field_71439_g.func_70107_b(x, y, z);
   }

   public static void setPosition(BlockPos pos) {
     mc.field_71439_g.func_70107_b(pos.func_177958_n() + 0.5D, pos.func_177956_o(), pos.func_177952_p() + 0.5D);
   }

   public static Vec3d getMotionVector() {
     return new Vec3d(mc.field_71439_g.field_70159_w, mc.field_71439_g.field_70181_x, mc.field_71439_g.field_70179_y);
   }

   public static void vClip(double d) {
     mc.field_71439_g.func_70107_b(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + d, mc.field_71439_g.field_70161_v);
   }

   public static void move(double x, double y, double z) {
     mc.field_71439_g.func_70091_d(MoverType.SELF, x, y, z);
   }

   public static void setMotionVector(Vec3d vec) {
     mc.field_71439_g.field_70159_w = vec.field_72450_a;
     mc.field_71439_g.field_70181_x = vec.field_72448_b;
     mc.field_71439_g.field_70179_y = vec.field_72449_c;
   }
   public static boolean isInsideBlock() {
     try {
       AxisAlignedBB playerBoundingBox = mc.field_71439_g.func_174813_aQ();
       for (int x = MathHelper.func_76128_c(playerBoundingBox.field_72340_a); x < MathHelper.func_76128_c(playerBoundingBox.field_72336_d) + 1; x++) {
         for (int y = MathHelper.func_76128_c(playerBoundingBox.field_72338_b); y < MathHelper.func_76128_c(playerBoundingBox.field_72337_e) + 1; y++) {
           for (int z = MathHelper.func_76128_c(playerBoundingBox.field_72339_c); z < MathHelper.func_76128_c(playerBoundingBox.field_72334_f) + 1; z++) {
             Block block = mc.field_71441_e.func_180495_p(new BlockPos(x, y, z)).func_177230_c();
             if (!(block instanceof net.minecraft.block.BlockAir)) {
               AxisAlignedBB boundingBox = ((AxisAlignedBB)Objects.<AxisAlignedBB>requireNonNull(block.func_180646_a(mc.field_71441_e.func_180495_p(new BlockPos(x, y, z)), (IBlockAccess)mc.field_71441_e, new BlockPos(x, y, z)))).func_72317_d(x, y, z);
               if (block instanceof net.minecraft.block.BlockHopper) {
                 boundingBox = new AxisAlignedBB(x, y, z, (x + 1), (y + 1), (z + 1));
               }
               if (playerBoundingBox.func_72326_a(boundingBox)) {
                 return true;
               }
             }

           }
         }
       }
     } catch (Exception e) {
       return false;
     }
     return false;
   }

   public static BlockPos getPlayerPos() {
     return new BlockPos(Math.floor(mc.field_71439_g.field_70165_t), Math.floor(mc.field_71439_g.field_70163_u + 0.5D), Math.floor(mc.field_71439_g.field_70161_v));
   }
   public static BlockPos getPlayerFloorPos() {
     return new BlockPos(Math.floor(mc.field_71439_g.field_70165_t), Math.floor(mc.field_71439_g.field_70163_u), Math.floor(mc.field_71439_g.field_70161_v));
   }

   public static boolean isPlayerClipped() {
     return !mc.field_71441_e.func_184144_a((Entity)mc.field_71439_g, mc.field_71439_g.func_174813_aQ()).isEmpty();
   }

   public static void fakeJump() {
     fakeJump(5);
   }

   public static void fakeJump(int packets) {
     if (packets > 0 && packets != 5)
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u, mc.field_71439_g.field_70161_v, true));
     if (packets > 1)
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.419999986887D, mc.field_71439_g.field_70161_v, true));
     if (packets > 2)
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.7531999805212D, mc.field_71439_g.field_70161_v, true));
     if (packets > 3)
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.0013359791121D, mc.field_71439_g.field_70161_v, true));
     if (packets > 4) {
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.1661092609382D, mc.field_71439_g.field_70161_v, true));
     }
   }

   public static double getDistance(Entity entity) {
     return mc.field_71439_g.func_70032_d(entity);
   }

   public static double getDistance(BlockPos pos) {
     return mc.field_71439_g.func_70011_f(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
   }

   public static double getDistanceI(BlockPos pos) {
     return getEyesPos().func_185332_f(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
   }

   public static double getDistanceL(BlockPos pos) {
     return mc.field_71439_g.func_70011_f(pos.func_177958_n(), getEyesPos().func_177956_o(), pos.func_177952_p());
   }

   public static BlockPos getEyesPos() {
     return new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + mc.field_71439_g.func_70047_e(), mc.field_71439_g.field_70161_v);
   }

   public static EntityPlayer getNearestPlayer(double range) {
     List<EntityPlayer> playerList = (List<EntityPlayer>)mc.field_71441_e.field_73010_i.stream().filter(p -> (mc.field_71439_g.func_70032_d((Entity)p) <= range)).filter(p -> !EntityUtil.basicChecksEntity(p)).filter(p -> (mc.field_71439_g.field_145783_c != p.field_145783_c)).filter(p -> !EntityUtil.isDead((Entity)p)).collect(Collectors.toList());
     List<EntityPlayer> players = (List<EntityPlayer>)playerList.stream().filter(p -> SocialManager.isEnemy(p.func_70005_c_())).collect(Collectors.toList());
     if (players.isEmpty()) players.addAll(playerList);
     return players.stream().min(Comparator.comparing(mc.field_71439_g::func_70032_d)).orElse(null);
   }

   public static EntityPlayer findLookingPlayer(double rangeMax) {
     ArrayList<EntityPlayer> listPlayer = new ArrayList<>();

     for (EntityPlayer playerSin : mc.field_71441_e.field_73010_i) {
       if (EntityUtil.basicChecksEntity(playerSin))
         continue;
       if (mc.field_71439_g.func_70032_d((Entity)playerSin) <= rangeMax) {
         listPlayer.add(playerSin);
       }
     }

     EntityPlayer target = null;

     Vec3d positionEyes = mc.field_71439_g.func_174824_e(mc.func_184121_ak());
     Vec3d rotationEyes = mc.field_71439_g.func_70676_i(mc.func_184121_ak());

     int precision = 2;

     for (int i = 0; i < (int)rangeMax; i++) {

       for (int j = precision; j > 0; j--) {

         for (EntityPlayer targetTemp : listPlayer) {

           AxisAlignedBB playerBox = targetTemp.func_174813_aQ();

           double xArray = positionEyes.field_72450_a + rotationEyes.field_72450_a * i + rotationEyes.field_72450_a / j;
           double yArray = positionEyes.field_72448_b + rotationEyes.field_72448_b * i + rotationEyes.field_72448_b / j;
           double zArray = positionEyes.field_72449_c + rotationEyes.field_72449_c * i + rotationEyes.field_72449_c / j;

           if (playerBox.field_72337_e >= yArray && playerBox.field_72338_b <= yArray && playerBox.field_72336_d >= xArray && playerBox.field_72340_a <= xArray && playerBox.field_72334_f >= zArray && playerBox.field_72339_c <= zArray)
           {

             target = targetTemp;
           }
         }
       }
     }

     return target;
   }

   public static List<EntityPlayer> getNearPlayers(double range, int count) {
     List<EntityPlayer> targetList = new ArrayList<>();
     List<EntityPlayer> list = new ArrayList<>();
     for (EntityPlayer player : mc.field_71441_e.field_73010_i) {
       if (mc.field_71439_g.func_70032_d((Entity)player) > range ||
         EntityUtil.basicChecksEntity(player) ||
         EntityUtil.isDead((Entity)player))
         continue;  targetList.add(player);
     }

     List<EntityPlayer> players = (List<EntityPlayer>)targetList.stream().filter(p -> SocialManager.isEnemy(p.func_70005_c_())).collect(Collectors.toList());
     if (players.isEmpty()) players.addAll(targetList);

     players.stream().sorted(Comparator.comparing(PlayerUtil::getDistance)).forEach(list::add);
     return new ArrayList<>(list.subList(0, Math.min(count, list.size())));
   }

   public static float getHealth() {
     return mc.field_71439_g.func_110143_aJ() + mc.field_71439_g.func_110139_bj();
   }

   public static void centerPlayer() {
     double newX = -2.0D;
     double newZ = -2.0D;
     int xRel = (mc.field_71439_g.field_70165_t < 0.0D) ? -1 : 1;
     int zRel = (mc.field_71439_g.field_70161_v < 0.0D) ? -1 : 1;
     if (BlockUtil.getBlock(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u - 1.0D, mc.field_71439_g.field_70161_v) instanceof net.minecraft.block.BlockAir) {
       if (Math.abs(mc.field_71439_g.field_70165_t % 1.0D) * 100.0D <= 30.0D) {
         newX = Math.round(mc.field_71439_g.field_70165_t - 0.3D * xRel) + 0.5D * -xRel;
       } else if (Math.abs(mc.field_71439_g.field_70165_t % 1.0D) * 100.0D >= 70.0D) {
         newX = Math.round(mc.field_71439_g.field_70165_t + 0.3D * xRel) - 0.5D * -xRel;
       }
       if (Math.abs(mc.field_71439_g.field_70161_v % 1.0D) * 100.0D <= 30.0D) {
         newZ = Math.round(mc.field_71439_g.field_70161_v - 0.3D * zRel) + 0.5D * -zRel;
       } else if (Math.abs(mc.field_71439_g.field_70161_v % 1.0D) * 100.0D >= 70.0D) {
         newZ = Math.round(mc.field_71439_g.field_70161_v + 0.3D * zRel) - 0.5D * -zRel;
       }
     }

     if (newX == -2.0D) {
       if (mc.field_71439_g.field_70165_t > Math.round(mc.field_71439_g.field_70165_t)) {
         newX = Math.round(mc.field_71439_g.field_70165_t) + 0.5D;

       }
       else if (mc.field_71439_g.field_70165_t < Math.round(mc.field_71439_g.field_70165_t)) {
         newX = Math.round(mc.field_71439_g.field_70165_t) - 0.5D;
       } else {
         newX = mc.field_71439_g.field_70165_t;
       }
     }
     if (newZ == -2.0D) {
       if (mc.field_71439_g.field_70161_v > Math.round(mc.field_71439_g.field_70161_v)) {
         newZ = Math.round(mc.field_71439_g.field_70161_v) + 0.5D;
       } else if (mc.field_71439_g.field_70161_v < Math.round(mc.field_71439_g.field_70161_v)) {
         newZ = Math.round(mc.field_71439_g.field_70161_v) - 0.5D;
       } else {
         newZ = mc.field_71439_g.field_70161_v;
       }
     }
     mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(newX, mc.field_71439_g.field_70163_u, newZ, true));
     mc.field_71439_g.func_70107_b(newX, mc.field_71439_g.field_70163_u, newZ);
   }
 }
