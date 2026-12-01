package com.lemonclient.client.module.modules.combat;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.client.module.modules.exploits.PacketMine;
 import java.util.ArrayList;
 import java.util.Comparator;
 import java.util.List;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.init.Blocks;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3i;
 import com.lemonclient.client.module.Module;

 @Declaration(name = "AutoHoleMine", category = Category.Combat)
 public final class AutoHoleMine extends Module {
   public static AutoHoleMine INSTANCE;
   BooleanSetting breakTrap;
   BooleanSetting doubleMine;
   BooleanSetting ignore;
   BooleanSetting ignorePiston;

   public AutoHoleMine() {
     this.breakTrap = registerBoolean("Break Trap", false);
     this.doubleMine = registerBoolean("Double Mine", true);
     this.ignore = registerBoolean("Ignore Bed", false);
     this.ignorePiston = registerBoolean("Ignore Piston", false);
     this.ignoreWeb = registerBoolean("Ignore Web", false);
     this.fire = registerBoolean("Fire", false);
     this.sand = registerBoolean("Falling Blocks", false);

     this.side = new BlockPos[] { new BlockPos(0, 0, 1), new BlockPos(0, 0, -1), new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0) };
     INSTANCE = this;
   }
   BooleanSetting ignoreWeb; BooleanSetting fire;
   BooleanSetting sand;
   public boolean working;
   BlockPos[] side;

   public void onUpdate() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) {
       return;
     }
     this.working = false;
     if (AntiBurrow.INSTANCE.mining || AntiRegear.INSTANCE.working || CevBreaker.INSTANCE.working)
       return;
     BlockPos instantPos = null;
     if (ModuleManager.isModuleEnabled(PacketMine.class)) instantPos = PacketMine.INSTANCE.packetPos;
     if (instantPos != null) {
       if (instantPos.equals(new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 2.0D, mc.field_71439_g.field_70161_v)))
         return;  if (instantPos.equals(new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u - 1.0D, mc.field_71439_g.field_70161_v)))
         return;  if (mc.field_71441_e.func_180495_p(instantPos).func_177230_c() == Blocks.field_150321_G)
         return;
     }
     EntityPlayer target = PlayerUtil.getNearestPlayer(8.0D);
     if (target == null)
       return;  BlockPos feet = new BlockPos(target.field_70165_t, target.field_70163_u + 0.2D, target.field_70161_v);

     double breakRange = 0.0D;
     BlockPos doublePos = null;
     if (ModuleManager.isModuleEnabled(PacketMine.class)) {
       doublePos = PacketMine.INSTANCE.doublePos;
       breakRange = ((Double)PacketMine.INSTANCE.breakRange.getValue()).doubleValue();
     }

     BlockPos pos = null;
     for (BlockPos side : this.side) {
       BlockPos surroundPos = feet.func_177971_a((Vec3i)side);
       BlockPos crystalPos = surroundPos.func_177971_a((Vec3i)side);
       if (BlockUtil.isAir(surroundPos)) {
         if (BlockUtil.isAir(surroundPos.func_177984_a()))
           return;  if (BlockUtil.isAirBlock(crystalPos) && BlockUtil.isAirBlock(crystalPos.func_177984_a()))
           if (((Boolean)this.breakTrap.getValue()).booleanValue()) { pos = surroundPos.func_177984_a(); }
           else
           { return; }

       }
     }  if (pos != null) {
       surroundMine(pos);

       return;
     }
     List<BlockPos> posList = new ArrayList<>();
     for (BlockPos side : this.side) {
       BlockPos surroundPos = feet.func_177971_a((Vec3i)side);
       BlockPos crystalPos = surroundPos.func_177971_a((Vec3i)side);
       if (BlockUtil.isAirBlock(crystalPos) && BlockUtil.isAirBlock(crystalPos.func_177984_a()))
       { if (checkMine(surroundPos, breakRange)) posList.add(surroundPos);  }
       else if (BlockUtil.isAir(surroundPos) && BlockUtil.isAirBlock(crystalPos.func_177984_a()))
       { if (checkMine(crystalPos, breakRange)) posList.add(crystalPos);  }
       else if (BlockUtil.isAir(surroundPos) && BlockUtil.isAirBlock(crystalPos) &&
         checkMine(crystalPos.func_177984_a(), breakRange)) { posList.add(crystalPos.func_177984_a()); }

     }

     if (!posList.isEmpty()) {
       surroundMine(posList.stream().min(Comparator.comparing(mc.field_71439_g::func_174818_b)).orElse(null));

       return;
     }
     if (((Boolean)this.doubleMine.getValue()).booleanValue()) {
       List<DoubleBreak> breakList = new ArrayList<>();
       for (BlockPos side : this.side) {
         BlockPos surroundPos = feet.func_177971_a((Vec3i)side);
         BlockPos crystalPos = surroundPos.func_177971_a((Vec3i)side);
         if (!BlockUtil.isAir(surroundPos) && !BlockUtil.isAirBlock(crystalPos) && BlockUtil.isAirBlock(crystalPos.func_177984_a()))
         { if (checkMine(surroundPos, breakRange) && checkMine(crystalPos, breakRange)) breakList.add(new DoubleBreak(surroundPos, crystalPos));  }
         else if (!BlockUtil.isAir(surroundPos) && !BlockUtil.isAirBlock(crystalPos.func_177984_a()) && BlockUtil.isAirBlock(crystalPos))
         { if (checkMine(surroundPos, breakRange) && checkMine(crystalPos.func_177984_a(), breakRange)) breakList.add(new DoubleBreak(surroundPos, crystalPos.func_177984_a()));  }
         else if (BlockUtil.isAir(surroundPos) && !BlockUtil.isAirBlock(crystalPos) && !BlockUtil.isAirBlock(crystalPos.func_177984_a()) &&
           checkMine(crystalPos, breakRange) && checkMine(crystalPos.func_177984_a(), breakRange)) { breakList.add(new DoubleBreak(crystalPos, crystalPos.func_177984_a())); }

       }

       if (breakList.isEmpty()) {
         for (BlockPos side : this.side) {
           BlockPos surroundPos = feet.func_177971_a((Vec3i)side);
           BlockPos crystalPos = surroundPos.func_177971_a((Vec3i)side);
           if (checkMine(surroundPos, breakRange) && checkMine(crystalPos, breakRange) && checkMine(crystalPos.func_177984_a(), breakRange)) {
             breakList.add(new DoubleBreak(crystalPos, crystalPos.func_177984_a()));
           }
         }
       }

       if (breakList.isEmpty()) {
         for (BlockPos side : this.side) {
           BlockPos surroundPos = feet.func_177971_a((Vec3i)side);
           BlockPos crystalPos = surroundPos.func_177971_a((Vec3i)side);
           if (!BlockUtil.isAirBlock(crystalPos) && !BlockUtil.isAirBlock(crystalPos.func_177984_a()) && !checkMine(crystalPos) && !checkMine(crystalPos.func_177984_a()) && checkMine(surroundPos, breakRange) && checkMine(surroundPos.func_177984_a(), breakRange)) {
             breakList.add(new DoubleBreak(surroundPos, surroundPos.func_177984_a()));
           }
         }
       }

       if (!breakList.isEmpty()) {
         DoubleBreak doubleBreak = breakList.stream().min(Comparator.comparing(DoubleBreak::maxRange)).orElse(null);
         surroundMine(doubleBreak.doublePos);
         if (doublePos == null) surroundMine(doubleBreak.packetPos);
         return;
       }
     } else {
       for (BlockPos side : this.side) {
         BlockPos surroundPos = feet.func_177971_a((Vec3i)side);
         BlockPos crystalPos = surroundPos.func_177971_a((Vec3i)side);
         if (!BlockUtil.isAir(surroundPos) && checkMine(surroundPos, breakRange)) {
           if ((BlockUtil.isAirBlock(crystalPos) && checkMine(crystalPos, breakRange)) || (BlockUtil.isAirBlock(crystalPos.func_177984_a()) && checkMine(crystalPos.func_177984_a(), breakRange)))
             posList.add(surroundPos);
         } else if (!BlockUtil.isAirBlock(crystalPos) && checkMine(crystalPos, breakRange)) {
           if ((BlockUtil.isAir(surroundPos) && checkMine(surroundPos, breakRange)) || (BlockUtil.isAirBlock(crystalPos.func_177984_a()) && checkMine(crystalPos.func_177984_a(), breakRange)))
             posList.add(crystalPos);
         } else if (!BlockUtil.isAirBlock(crystalPos.func_177984_a()) && checkMine(crystalPos.func_177984_a(), breakRange) && ((
           BlockUtil.isAir(surroundPos) && checkMine(surroundPos, breakRange)) || (BlockUtil.isAirBlock(crystalPos) && checkMine(crystalPos, breakRange)))) {
           posList.add(crystalPos.func_177984_a());
         }
       }
       if (posList.isEmpty()) {
         for (BlockPos side : this.side) {
           BlockPos surroundPos = feet.func_177971_a((Vec3i)side);
           BlockPos crystalPos = surroundPos.func_177971_a((Vec3i)side);
           if (checkMine(surroundPos, breakRange) && checkMine(crystalPos, breakRange) && checkMine(crystalPos.func_177984_a(), breakRange)) {
             posList.add(crystalPos.func_177984_a());
           }
         }
       }

       if (!posList.isEmpty()) {
         surroundMine(posList.stream().min(Comparator.comparing(mc.field_71439_g::func_174818_b)).orElse(null));

         return;
       }
     }
     boolean hole = true;
     for (BlockPos offset : this.side) {
       if (BlockUtil.isAir(feet.func_177971_a((Vec3i)offset)) && BlockUtil.isAir(feet.func_177971_a((Vec3i)offset).func_177984_a())) hole = false;
     }
     if (!hole)
       return;
     for (BlockPos side : this.side) {
       BlockPos surroundPos = feet.func_177971_a((Vec3i)side);
       if (checkMine(surroundPos, breakRange)) posList.add(surroundPos);

     }
     if (!posList.isEmpty()) surroundMine(posList.stream().min(Comparator.comparing(mc.field_71439_g::func_174818_b)).orElse(null));
   }

   private boolean checkMine(BlockPos pos) {
     return (!BlockUtil.isAir(pos) && (BlockUtil.getBlock(pos)).field_149782_v >= 0.0F && can(pos));
   }
   private boolean checkMine(BlockPos pos, double range) {
     return (!BlockUtil.isAir(pos) && (BlockUtil.getBlock(pos)).field_149782_v >= 0.0F && can(pos) && getDistance(pos) <= range);
   }

   private boolean can(BlockPos pos) {
     return ((!((Boolean)this.ignore.getValue()).booleanValue() || mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150324_C) && (
       !((Boolean)this.ignorePiston.getValue()).booleanValue() || mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150332_K) && (
       !((Boolean)this.ignoreWeb.getValue()).booleanValue() || mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150321_G) && (((Boolean)this.fire
       .getValue()).booleanValue() || mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150480_ab) && (((Boolean)this.sand
       .getValue()).booleanValue() || (mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150354_m && mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150351_n && mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150467_bQ && !(mc.field_71441_e.func_180495_p(pos).func_177230_c() instanceof net.minecraft.block.BlockConcretePowder))));
   }

   private void surroundMine(BlockPos pos) {
     if (pos == null || !checkMine(pos))
       return;  this.working = true;

     BlockPos doublePos = null, instantPos = doublePos;
     if (ModuleManager.isModuleEnabled(PacketMine.class)) {
       instantPos = PacketMine.INSTANCE.packetPos;
       doublePos = PacketMine.INSTANCE.doublePos;
     }
     if (instantPos != null && instantPos.equals(pos))
       return;  if (doublePos != null && doublePos.equals(pos))
       return;
     mc.field_71442_b.func_180512_c(pos, BlockUtil.getRayTraceFacing(pos));
   }

   private double getDistance(BlockPos pos) {
     return mc.field_71439_g.func_70011_f(pos.field_177962_a + 0.5D, pos.field_177960_b + 0.5D, pos.field_177961_c + 0.5D);
   }
   class DoubleBreak { BlockPos packetPos;

     public DoubleBreak(BlockPos packetPos, BlockPos doublePos) {
       this.packetPos = packetPos;
       this.doublePos = doublePos;
     }
     BlockPos doublePos;
     public double maxRange() {
       double packetRange = AutoHoleMine.this.getDistance(this.packetPos);
       double doubleRange = AutoHoleMine.this.getDistance(this.doublePos);
       return Math.max(packetRange, doubleRange);
     } }

 }
