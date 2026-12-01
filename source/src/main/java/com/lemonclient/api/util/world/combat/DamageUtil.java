package com.lemonclient.api.util.world.combat;

 import com.lemonclient.api.util.world.BlockUtil;
 import net.minecraft.block.Block;
 import net.minecraft.block.material.Material;
 import net.minecraft.block.state.IBlockState;
 import net.minecraft.entity.EntityLivingBase;
 import net.minecraft.entity.SharedMonsterAttributes;
 import net.minecraft.entity.item.EntityEnderCrystal;
 import net.minecraft.init.Blocks;
 import net.minecraft.init.MobEffects;
 import net.minecraft.item.ItemStack;
 import net.minecraft.nbt.NBTTagCompound;
 import net.minecraft.nbt.NBTTagList;
 import net.minecraft.potion.PotionEffect;
 import net.minecraft.util.CombatRules;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.RayTraceResult;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.world.EnumDifficulty;
 import net.minecraft.world.IBlockAccess;

 public class DamageUtil
 {
   public static float calculateDamage(EntityLivingBase entity, EntityEnderCrystal crystal) {
     return calculateCrystalDamage(entity, crystal.field_70165_t, crystal.field_70163_u, crystal.field_70161_v);
   }

   public static float calculateDamage(EntityLivingBase entity, double posX, double posY, double posZ, float size, String mode) {
     Vec3d entityPos = entity.func_174791_d();
     AxisAlignedBB entityBox = entity.func_174813_aQ();
     boolean isPlayer = entity instanceof net.minecraft.entity.player.EntityPlayer;
     if (isPlayer && entity.field_70170_p.func_175659_aa() == EnumDifficulty.PEACEFUL) return 0.0F;

     float damage = calcRawDamage(entity, entityPos, entityBox, posX, posY, posZ, size * 2.0F, mode);

     if (isPlayer) damage = calcDifficultyDamage(entity, damage);
     return calcReductionDamage(entity, damage);
   }
   public static float calculateCrystalDamage(EntityLivingBase entity, double posX, double posY, double posZ) {
     float damage;
     Vec3d entityPos = entity.func_174791_d();
     BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
     boolean isPlayer = entity instanceof net.minecraft.entity.player.EntityPlayer;
     if (isPlayer && entity.field_70170_p.func_175659_aa() == EnumDifficulty.PEACEFUL) return 0.0F;

     mutableBlockPos.func_181079_c((int)posX, (int)posY - 1, (int)posZ);

     if (isPlayer && posY - entityPos.field_72448_b > 1.5652173822904127D && isResistant(entity.field_70170_p.func_180495_p((BlockPos)mutableBlockPos))) {
       damage = 1.0F;
     } else {
       float scaledDist = (float)(entityPos.func_72438_d(new Vec3d(posX, posY, posZ)) / 12.0D);
       if (scaledDist > 1.0F) { damage = 0.0F; }
       else

       { float blockDensity = ignoreTerrainDensity(new Vec3d(posX, posY, posZ), entity.func_174813_aQ(), entity, "Crystal");

         float factor = (1.0F - scaledDist) * blockDensity;
         damage = Math.abs((factor * factor + factor) * 12.0F * 3.5F); }

     }

     if (isPlayer) damage = calcDifficultyDamage(entity, damage);
     return calcReductionDamage(entity, damage);
   }

   public static float ignoreTerrainDensity(Vec3d vec, AxisAlignedBB bb, EntityLivingBase entity, String mode) {
     double d0 = 1.0D / ((bb.field_72336_d - bb.field_72340_a) * 2.0D + 1.0D);
     double d1 = 1.0D / ((bb.field_72337_e - bb.field_72338_b) * 2.0D + 1.0D);
     double d2 = 1.0D / ((bb.field_72334_f - bb.field_72339_c) * 2.0D + 1.0D);
     double d3 = (1.0D - Math.floor(1.0D / d0) * d0) / 2.0D;
     double d4 = (1.0D - Math.floor(1.0D / d2) * d2) / 2.0D;

     if (d0 >= 0.0D && d1 >= 0.0D && d2 >= 0.0D) {
       int j2 = 0;
       int k2 = 0;
       float f;
       for (f = 0.0F; f <= 1.0F; f = (float)(f + d0)) {
         float f1; for (f1 = 0.0F; f1 <= 1.0F; f1 = (float)(f1 + d1)) {
           float f2; for (f2 = 0.0F; f2 <= 1.0F; f2 = (float)(f2 + d2)) {
             double d5 = bb.field_72340_a + (bb.field_72336_d - bb.field_72340_a) * f;
             double d6 = bb.field_72338_b + (bb.field_72337_e - bb.field_72338_b) * f1;
             double d7 = bb.field_72339_c + (bb.field_72334_f - bb.field_72339_c) * f2;
             Vec3d newVec = new Vec3d(d5 + d3, d6, d7 + d4);
             RayTraceResult result = entity.field_70170_p.func_72933_a(newVec, vec);

             if (result == null) {
               j2++;
             } else {
               IBlockState state = BlockUtil.getState(result.func_178782_a());
               if (getRaytrace(entity, mode, result.func_178782_a(), state).equals("SKIP")) j2++;

             }
             k2++;
           }
         }
       }

       return j2 / k2;
     }  return 0.0F;
   }

   public static float calcReductionDamage(EntityLivingBase entity, float damage) {
     PotionEffect potionEffect = entity.func_70660_b(MobEffects.field_76429_m);
     float resistance = (potionEffect == null) ? 1.0F : Math.max(1.0F - (potionEffect.func_76458_c() + 1) * 0.2F, 0.0F);
     float blastReduction = 1.0F - Math.min(calcTotalEPF(entity), 20) / 25.0F;
     return CombatRules.func_189427_a(damage, entity.func_70658_aO(), (float)entity.func_110148_a(SharedMonsterAttributes.field_189429_h).func_111126_e()) * resistance * blastReduction;
   }

   public static int calcTotalEPF(EntityLivingBase entity) {
     int epf = 0;
     for (ItemStack itemStack : entity.func_184193_aE()) {
       NBTTagList nbtTagList = itemStack.func_77986_q();
       for (int i = 0; i <= nbtTagList.func_74745_c(); i++) {
         NBTTagCompound nbtTagCompound = nbtTagList.func_150305_b(i);
         int id = nbtTagCompound.func_74762_e("id");
         int level = nbtTagCompound.func_74765_d("lvl");
         if (id == 0) {

           epf += level;
         } else if (id == 3) {

           epf += level * 2;
         }
       }
     }
     return epf;
   }

   public static float calcDifficultyDamage(EntityLivingBase entity, float damage) {
     switch (entity.field_70170_p.func_175659_aa()) { case PEACEFUL:
         return 0.0F;
       case EASY: return Math.min(damage * 0.5F + 1.0F, damage);
       case HARD: return damage * 1.5F; }
      return damage;
   }

   private static float calcRawDamage(EntityLivingBase entity, Vec3d entityPos, AxisAlignedBB entityBox, double posX, double posY, double posZ, float doubleSize, String mode) {
     float scaledDist = (float)(entityPos.func_72438_d(new Vec3d(posX, posY, posZ)) / doubleSize);
     if (scaledDist > 1.0F) return 0.0F;
     float factor = (1.0F - scaledDist) * ignoreTerrainDensity(new Vec3d(posX, posY, posZ), entityBox, entity, mode);
     return (factor * factor + factor) * doubleSize * 3.5F + 1.0F;
   }

   public static boolean isResistant(IBlockState blockState) {
     return (blockState.func_185904_a() != Material.field_151579_a && !(blockState instanceof net.minecraft.block.BlockLiquid) && (blockState.func_177230_c()).field_149781_w >= 19.7D);
   }
   public static String getRaytrace(EntityLivingBase entity, String mode, BlockPos pos, IBlockState blockState) {
     Block block;
     switch (mode) {
       case "Crystal":
         if (isResistant(blockState)) return "CALC";
         return "SKIP";

       case "Bed":
         block = blockState.func_177230_c();
         if (block == Blocks.field_150350_a || block == Blocks.field_150324_C || !isResistant(blockState)) return "SKIP";
         return "CALC";

       case "Calc":
         return "Calc";

       case "Skip":
         return "Skip";
     }

     return (blockState.func_185890_d((IBlockAccess)entity.field_70170_p, pos) != null) ? "CALC" : "SKIP";
   }

   public static boolean in(double number, double floor, double ceil) {
     return (number >= floor && number <= ceil);
   }
 }
