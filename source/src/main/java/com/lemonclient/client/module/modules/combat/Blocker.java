package com.lemonclient.client.module.modules.combat;
 import com.google.common.collect.ImmutableMap;
 import com.google.common.collect.UnmodifiableIterator;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.player.PlacementUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.player.SpoofRotationUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.world.combat.CrystalUtil;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.ArrayList;
 import java.util.Arrays;
 import java.util.List;
 import net.minecraft.block.Block;
 import net.minecraft.block.BlockObsidian;
 import net.minecraft.block.BlockRedstoneTorch;
 import net.minecraft.block.BlockSkull;
 import net.minecraft.block.properties.IProperty;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.item.EntityFallingBlock;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.init.Blocks;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3i;

 @Declaration(name = "Blocker", category = Category.Combat)
 public class Blocker extends Module {
   ModeSetting time = registerMode("Time Mode", Arrays.asList(new String[] { "Tick", "onUpdate", "Both", "Fast" }), "Tick");
   ModeSetting breakType = registerMode("Type", Arrays.asList(new String[] { "Vanilla", "Packet" }), "Vanilla");
   BooleanSetting packet = registerBoolean("Packet Place", false);
   BooleanSetting swing = registerBoolean("Swing", false);
   BooleanSetting rotate = registerBoolean("Rotate", true);
   BooleanSetting packetSwitch = registerBoolean("Packet Switch", true);
   BooleanSetting check = registerBoolean("Switch Check", true);
   BooleanSetting anvilBlocker = registerBoolean("Anvil", true);
   BooleanSetting fallingBlocks = registerBoolean("Block FallingBlocks", true);
   BooleanSetting trap = registerBoolean("Trap", true, () -> (Boolean)this.fallingBlocks.getValue());
   ModeSetting fallingMode = registerMode("Block Mode", Arrays.asList(new String[] { "Break", "Torch", "Skull" }), "Break", () -> (Boolean)this.fallingBlocks.getValue());
   BooleanSetting pistonBlocker = registerBoolean("Break Piston", true);
   BooleanSetting pistonBlockerNew = registerBoolean("Block Piston", true);
   IntegerSetting tickDelay = registerInteger("Tick Delay", 5, 0, 10);
   DoubleSetting range = registerDouble("Range", 5.0D, 0.0D, 10.0D);
   DoubleSetting yrange = registerDouble("YRange", 5.0D, 0.0D, 10.0D);
   List<BlockPos> pistonList = new ArrayList<>();
   private int delayTimeTicks = 0;

   BlockPos[] sides = new BlockPos[] { new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, 1), new BlockPos(0, 0, -1) };

   private void switchTo(int slot) {
     if (slot > -1 && slot < 9 && (
       !((Boolean)this.check.getValue()).booleanValue() || mc.field_71439_g.field_71071_by.field_70461_c != slot)) {
       if (((Boolean)this.packetSwitch.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); }
       else
       { mc.field_71439_g.field_71071_by.field_70461_c = slot; }

       mc.field_71442_b.func_78765_e();
     }
   }

   public void onEnable() {
     this.pistonList = new ArrayList<>();
     SpoofRotationUtil.ROTATION_UTIL.onEnable();
     PlacementUtil.onEnable();
   }

   public void onDisable() {
     SpoofRotationUtil.ROTATION_UTIL.onDisable();
     PlacementUtil.onDisable();
   }

   public void onUpdate() {
     if (((String)this.time.getValue()).equals("onUpdate") || ((String)this.time.getValue()).equals("Both")) block();

   }

   public void onTick() {
     if (((String)this.time.getValue()).equals("Tick") || ((String)this.time.getValue()).equals("Both")) block();

   }

   public void fast() {
     if (((String)this.time.getValue()).equals("Fast")) block();
   }

   private void block() {
     if (mc.field_71439_g == null || mc.field_71441_e == null || mc.field_71439_g.field_70128_L) {
       this.pistonList.clear();

       return;
     }
     if (this.delayTimeTicks < ((Integer)this.tickDelay.getValue()).intValue()) {
       this.delayTimeTicks++;
     } else {
       SpoofRotationUtil.ROTATION_UTIL.shouldSpoofAngles(true);
       this.delayTimeTicks = 0;

       if (((Boolean)this.anvilBlocker.getValue()).booleanValue())
         blockAnvil();
       if (((Boolean)this.fallingBlocks.getValue()).booleanValue())
         blockFallingBlocks();
       if (((Boolean)this.pistonBlocker.getValue()).booleanValue())
         blockPiston();
       if (((Boolean)this.pistonBlockerNew.getValue()).booleanValue()) {
         blockPA();
       }
     }
   }

   private List<BlockPos> posList() {
     return EntityUtil.getSphere(PlayerUtil.getPlayerPos(), (Double)this.range.getValue(), (Double)this.yrange.getValue(), false, false, 0);
   }

   private void blockPA() {
     int slot = BurrowUtil.findHotbarBlock(BlockObsidian.class);
     if (slot == -1)
       return;  for (BlockPos pos : posList()) {
       if (!this.pistonList.contains(pos) && (mc.field_71441_e.func_180495_p(pos).func_177230_c() instanceof net.minecraft.block.BlockPistonBase || mc.field_71441_e.func_180495_p(pos).func_177230_c() == Blocks.field_150331_J || mc.field_71441_e.func_180495_p(pos).func_177230_c() == Blocks.field_150320_F))
         this.pistonList.add(pos);
     }  this.pistonList.removeIf(blockPos -> (mc.field_71439_g.func_174818_b(blockPos) > ((Double)this.range.getValue()).doubleValue() * ((Double)this.range.getValue()).doubleValue()));
     if (!this.pistonList.isEmpty()) {
       int oldslot = mc.field_71439_g.field_71071_by.field_70461_c;
       switchTo(slot);
       for (BlockPos pos : this.pistonList) {
         BlockPos head = getHeadPos(pos);
         if (!BlockUtil.canReplace(pos) && !BlockUtil.canReplace(head))
           continue;  BurrowUtil.placeBlock(pos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
         BurrowUtil.placeBlock(head, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
       }
       switchTo(oldslot);
     }
     this.pistonList.removeIf(blockPos -> (mc.field_71441_e.func_180495_p(blockPos).func_177230_c() == Blocks.field_150343_Z));
   }

   public BlockPos getHeadPos(BlockPos pos) {
     ImmutableMap<IProperty<?>, Comparable<?>> properties = mc.field_71441_e.func_180495_p(pos).func_177228_b();
     for (UnmodifiableIterator<IProperty<?>> unmodifiableIterator = properties.keySet().iterator(); unmodifiableIterator.hasNext(); ) { IProperty<?> prop = unmodifiableIterator.next();
       if (prop.func_177699_b() == EnumFacing.class && (prop.func_177701_a().equals("facing") || prop.func_177701_a().equals("rotation"))) {
         BlockPos pushPos = pos.func_177972_a((EnumFacing)properties.get(prop));
         for (BlockPos side : this.sides) {
           if (isPos2(pos.func_177971_a((Vec3i)side), pushPos))
             return pos.func_177971_a((Vec3i)side);
         }
       }  }

     return null;
   }
   private boolean isPos2(BlockPos pos1, BlockPos pos2) {
     if (pos1 == null || pos2 == null)
       return false;
     return (pos1.field_177962_a == pos2.field_177962_a && pos1.field_177960_b == pos2.field_177960_b && pos1.field_177961_c == pos2.field_177961_c);
   }

   private void blockAnvil() {
     for (Entity t : mc.field_71441_e.field_72996_f) {

       if (t instanceof EntityFallingBlock) {
         Block ex = ((EntityFallingBlock)t).field_175132_d.func_177230_c();

         if (ex instanceof net.minecraft.block.BlockAnvil && (int)t.field_70165_t == (int)mc.field_71439_g.field_70165_t && (int)t.field_70161_v == (int)mc.field_71439_g.field_70161_v &&

           BlockUtil.getBlock(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 2.0D, mc.field_71439_g.field_70161_v) instanceof net.minecraft.block.BlockAir)
         {
           placeBlock(new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 2.0D, mc.field_71439_g.field_70161_v));
         }
       }
     }
   }

   private void blockFallingBlocks() {
     for (Entity t : mc.field_71441_e.field_72996_f) {

       if (t instanceof EntityFallingBlock) {
         Block ex = ((EntityFallingBlock)t).field_175132_d.func_177230_c();

         if (!(ex instanceof net.minecraft.block.BlockAnvil) && (int)t.field_70165_t == (int)mc.field_71439_g.field_70165_t && (int)t.field_70161_v == (int)mc.field_71439_g.field_70161_v)
         {
           if ((int)t.field_70163_u > (int)mc.field_71439_g.field_70163_u) {
             if (((Boolean)this.trap.getValue()).booleanValue()) placeBlock(new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 2.0D, mc.field_71439_g.field_70161_v));
             int slot = -1;
             switch ((String)this.fallingMode.getValue()) {
               case "Break":
                 mc.field_71442_b.func_180512_c(PlayerUtil.getPlayerPos(), EnumFacing.UP);
                 break;

               case "Torch":
                 slot = BurrowUtil.findHotbarBlock(BlockRedstoneTorch.class);
                 break;

               case "Skull":
                 slot = BurrowUtil.findHotbarBlock(BlockSkull.class);
                 break;
             }

             if (slot != -1) {
               int oldslot = mc.field_71439_g.field_71071_by.field_70461_c;
               switchTo(slot);
               BurrowUtil.placeBlock(PlayerUtil.getPlayerPos(), EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
               switchTo(oldslot);
             }
           }
         }
       }
     }
   }

   private void blockPiston() {
     for (Entity t : mc.field_71441_e.field_72996_f) {

       if (t instanceof net.minecraft.entity.item.EntityEnderCrystal && t.field_70165_t >= mc.field_71439_g.field_70165_t - 1.5D && t.field_70165_t <= mc.field_71439_g.field_70165_t + 1.5D && t.field_70161_v >= mc.field_71439_g.field_70161_v - 1.5D && t.field_70161_v <= mc.field_71439_g.field_70161_v + 1.5D)
       {

         for (int i = -2; i < 3; i++) {
           for (int j = -2; j < 3; j++) {
             if (i == 0 || j == 0)
             {
               if (BlockUtil.getBlock(t.field_70165_t + i, t.field_70163_u, t.field_70161_v + j) instanceof net.minecraft.block.BlockPistonBase)
               {
                 breakCrystalPiston(t);
               }
             }
           }
         }
       }
     }
   }

   private void placeBlock(BlockPos pos) {
     if (!mc.field_71441_e.func_175623_d(pos))
       return;
     int oldslot = mc.field_71439_g.field_71071_by.field_70461_c;
     int obsidianSlot = BurrowUtil.findHotbarBlock(BlockObsidian.class);

     if (obsidianSlot == -1) {
       return;
     }
     switchTo(obsidianSlot);
     boolean isNull = true;
     if (BurrowUtil.getFirstFacing(pos) == null) {
       for (BlockPos side : this.sides) {
         BlockPos added = pos.func_177971_a((Vec3i)side);
         if (!intersectsWithEntity(added) && BurrowUtil.getFirstFacing(added) != null) {
           BurrowUtil.placeBlock(added, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
           isNull = false; break;
         }
       }
     } else {
       isNull = false;
     }  if (!isNull) BurrowUtil.placeBlock(pos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
     switchTo(oldslot);
   }

   private boolean intersectsWithEntity(BlockPos pos) {
     for (Entity entity : mc.field_71441_e.field_72996_f) {
       if (!(entity instanceof net.minecraft.entity.item.EntityItem) && (
         new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ()))
         return true;
     }
     return false;
   }

   private void breakCrystalPiston(Entity crystal) {
     if (((Boolean)this.rotate.getValue()).booleanValue()) {
       SpoofRotationUtil.ROTATION_UTIL.lookAtPacket(crystal.field_70165_t, crystal.field_70163_u, crystal.field_70161_v, (EntityPlayer)mc.field_71439_g);
     }
     if (((String)this.breakType.getValue()).equals("Vanilla")) {
       CrystalUtil.breakCrystal(crystal, ((Boolean)this.swing.getValue()).booleanValue());
     } else {
       CrystalUtil.breakCrystalPacket(crystal, ((Boolean)this.swing.getValue()).booleanValue());
     }

     if (((Boolean)this.rotate.getValue()).booleanValue())
       SpoofRotationUtil.ROTATION_UTIL.resetRotation();
   }
 }
