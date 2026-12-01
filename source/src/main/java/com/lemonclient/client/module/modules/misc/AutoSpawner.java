package com.lemonclient.client.module.modules.misc;

 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.Arrays;
 import java.util.List;
 import net.minecraft.block.Block;
 import net.minecraft.block.state.IBlockState;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.boss.EntityWither;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.init.Blocks;
 import net.minecraft.init.Items;
 import net.minecraft.item.Item;
 import net.minecraft.item.ItemBlock;
 import net.minecraft.item.ItemStack;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketEntityAction;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3i;

 @Declaration(name = "AutoSpawner", category = Category.Misc)
 public class AutoSpawner
   extends Module
 {
   ModeSetting useMode = registerMode("Use Mode", Arrays.asList(new String[] { "Single", "Spam" }), "Spam");
   BooleanSetting party = registerBoolean("Wither Party", false);
   ModeSetting entityMode = registerMode("Entity Mode", Arrays.asList(new String[] { "Snow", "Iron", "Wither" }), "Wither");
   BooleanSetting nametagWithers = registerBoolean("Nametag", true);
   DoubleSetting placeRange = registerDouble("Place Range", 3.5D, 1.0D, 10.0D);
   IntegerSetting delay = registerInteger("Delay", 20, 0, 100);
   BooleanSetting rotate = registerBoolean("Rotate", true);
   BooleanSetting packetSwitch = registerBoolean("Packet Switch", true);
   BooleanSetting check = registerBoolean("Switch Check", true);
   BooleanSetting packet = registerBoolean("Packet Place", true);
   BooleanSetting swing = registerBoolean("Swing", true);

   private static boolean isSneaking;

   private BlockPos placeTarget;

   private boolean rotationPlaceableX;

   private boolean rotationPlaceableZ;
   private int bodySlot;
   private int headSlot;
   private int buildStage;
   private int delayStep;

   private void useNameTag() {
     int originalSlot = mc.field_71439_g.field_71071_by.field_70461_c;
     for (Entity w : mc.field_71441_e.func_72910_y()) {
       if (w instanceof EntityWither && w.func_145748_c_().func_150260_c().equalsIgnoreCase("Wither")) {
         EntityWither wither = (EntityWither)w;
         if (mc.field_71439_g.func_70032_d((Entity)wither) <= ((Double)this.placeRange.getValue()).doubleValue()) {
           selectNameTags();
           mc.field_71442_b.func_187097_a((EntityPlayer)mc.field_71439_g, (Entity)wither, EnumHand.MAIN_HAND);
         }
       }
     }
     switchTo(originalSlot);
   }

   private void selectNameTags() {
     int tagSlot = -1;
     for (int i = 0; i < 9; i++) {
       ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(i);
       if (stack != ItemStack.field_190927_a && !(stack.func_77973_b() instanceof ItemBlock)) {
         Item tag = stack.func_77973_b();
         if (tag instanceof net.minecraft.item.ItemNameTag) tagSlot = i;
       }
     }
     if (tagSlot == -1) {
       return;
     }

     switchTo(tagSlot);
   }

   private static EnumFacing getPlaceableSide(BlockPos pos) {
     for (EnumFacing side : EnumFacing.values()) {
       BlockPos neighbour = pos.func_177972_a(side);

       if (mc.field_71441_e.func_180495_p(neighbour).func_177230_c().func_176209_a(mc.field_71441_e.func_180495_p(neighbour), false)) {

         IBlockState blockState = mc.field_71441_e.func_180495_p(neighbour);
         if (!blockState.func_185904_a().func_76222_j() && !(blockState.func_177230_c() instanceof net.minecraft.block.BlockTallGrass) && !(blockState.func_177230_c() instanceof net.minecraft.block.BlockDeadBush)) {
           return side;
         }
       }
     }

     return null;
   }

   protected void onEnable() {
     this.buildStage = 1;
     this.delayStep = 1;
   }

   private boolean checkBlocksInHotbar() {
     this.headSlot = -1;
     this.bodySlot = -1;

     for (int i = 0; i < 9; i++) {
       ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(i);

       if (stack == ItemStack.field_190927_a) {
         continue;
       }

       if (((String)this.entityMode.getValue()).equals("Wither")) {

         if (stack.func_77973_b() == Items.field_151144_bL && stack.func_77952_i() == 1) {
           if ((mc.field_71439_g.field_71071_by.func_70301_a(i)).field_77994_a >= 3) {
             this.headSlot = i;
           }

           continue;
         }
         if (!(stack.func_77973_b() instanceof ItemBlock))
           continue;
         Block block = ((ItemBlock)stack.func_77973_b()).func_179223_d();
         if (block instanceof net.minecraft.block.BlockSoulSand &&
           (mc.field_71439_g.field_71071_by.func_70301_a(i)).field_77994_a >= 4) {
           this.bodySlot = i;
         }
       }

       if (((String)this.entityMode.getValue()).equals("Iron")) {
         if (!(stack.func_77973_b() instanceof ItemBlock))
           continue;
         Block block = ((ItemBlock)stack.func_77973_b()).func_179223_d();

         if ((block == Blocks.field_150428_aP || block == Blocks.field_150423_aK) &&
           (mc.field_71439_g.field_71071_by.func_70301_a(i)).field_77994_a >= 1) {
           this.headSlot = i;
         }

         if (block == Blocks.field_150339_S &&
           (mc.field_71439_g.field_71071_by.func_70301_a(i)).field_77994_a >= 4) {
           this.bodySlot = i;
         }
       }

       if (((String)this.entityMode.getValue()).equals("Snow") &&
         stack.func_77973_b() instanceof ItemBlock) {

         Block block = ((ItemBlock)stack.func_77973_b()).func_179223_d();

         if ((block == Blocks.field_150428_aP || block == Blocks.field_150423_aK) &&
           (mc.field_71439_g.field_71071_by.func_70301_a(i)).field_77994_a >= 1) {
           this.headSlot = i;
         }

         if (block == Blocks.field_150433_aE &&
           (mc.field_71439_g.field_71071_by.func_70301_a(i)).field_77994_a >= 2) {
           this.bodySlot = i;
         }
       }

       continue;
     }

     return (this.bodySlot != -1 && this.headSlot != -1);
   }

   private boolean testStructure() {
     if (((String)this.entityMode.getValue()).equals("Wither")) return testWitherStructure();

     if (((String)this.entityMode.getValue()).equals("Iron")) return testIronGolemStructure();

     if (((String)this.entityMode.getValue()).equals("Snow")) return testSnowGolemStructure();

     return false;
   }

   private boolean testWitherStructure() {
     boolean noRotationPlaceable = true;
     this.rotationPlaceableX = true;
     this.rotationPlaceableZ = true;
     boolean isShitGrass = false;

     if (mc.field_71441_e.func_180495_p(this.placeTarget) == null) return false;

     Block block = mc.field_71441_e.func_180495_p(this.placeTarget).func_177230_c();
     if (block instanceof net.minecraft.block.BlockTallGrass || block instanceof net.minecraft.block.BlockDeadBush) isShitGrass = true;

     if (getPlaceableSide(this.placeTarget.func_177984_a()) == null) return false;

     for (BlockPos pos : BodyParts.bodyBase) {
       if (placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos))) {
         noRotationPlaceable = false;
       }
     }

     for (BlockPos pos : BodyParts.ArmsX) {
       if (placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos)) || placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos.func_177977_b()))) {
         this.rotationPlaceableX = false;
       }
     }

     for (BlockPos pos : BodyParts.ArmsZ) {
       if (placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos)) || placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos.func_177977_b()))) {
         this.rotationPlaceableZ = false;
       }
     }

     for (BlockPos pos : BodyParts.headsX) {
       if (placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos))) {
         this.rotationPlaceableX = false;
       }
     }

     for (BlockPos pos : BodyParts.headsZ) {
       if (placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos))) {
         this.rotationPlaceableZ = false;
       }
     }

     return (!isShitGrass && noRotationPlaceable && (this.rotationPlaceableX || this.rotationPlaceableZ));
   }

   private boolean testIronGolemStructure() {
     boolean noRotationPlaceable = true;
     this.rotationPlaceableX = true;
     this.rotationPlaceableZ = true;
     boolean isShitGrass = false;

     if (mc.field_71441_e.func_180495_p(this.placeTarget) == null) return false;

     Block block = mc.field_71441_e.func_180495_p(this.placeTarget).func_177230_c();
     if (block instanceof net.minecraft.block.BlockTallGrass || block instanceof net.minecraft.block.BlockDeadBush) isShitGrass = true;

     if (getPlaceableSide(this.placeTarget.func_177984_a()) == null) return false;

     for (BlockPos pos : BodyParts.bodyBase) {
       if (placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos))) {
         noRotationPlaceable = false;
       }
     }

     for (BlockPos pos : BodyParts.ArmsX) {
       if (placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos)) || placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos.func_177977_b()))) {
         this.rotationPlaceableX = false;
       }
     }

     for (BlockPos pos : BodyParts.ArmsZ) {
       if (placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos)) || placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos.func_177977_b()))) {
         this.rotationPlaceableZ = false;
       }
     }

     for (BlockPos pos : BodyParts.head) {
       if (placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos))) {
         noRotationPlaceable = false;
       }
     }

     return (!isShitGrass && noRotationPlaceable && (this.rotationPlaceableX || this.rotationPlaceableZ));
   }

   private boolean testSnowGolemStructure() {
     boolean noRotationPlaceable = true;
     boolean isShitGrass = false;

     if (mc.field_71441_e.func_180495_p(this.placeTarget) == null) {
       return false;
     }

     Block block = mc.field_71441_e.func_180495_p(this.placeTarget).func_177230_c();
     if (block instanceof net.minecraft.block.BlockTallGrass || block instanceof net.minecraft.block.BlockDeadBush) {
       isShitGrass = true;
     }

     if (getPlaceableSide(this.placeTarget.func_177984_a()) == null) {
       return false;
     }

     for (BlockPos pos : BodyParts.bodyBase) {
       if (placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos))) {
         noRotationPlaceable = false;
       }
     }

     for (BlockPos pos : BodyParts.head) {
       if (placingIsBlocked(this.placeTarget.func_177971_a((Vec3i)pos))) {
         noRotationPlaceable = false;
       }
     }

     return (!isShitGrass && noRotationPlaceable);
   }

   private void switchTo(int slot) {
     if (slot > -1 && slot < 9 && (
       !((Boolean)this.check.getValue()).booleanValue() || mc.field_71439_g.field_71071_by.field_70461_c != slot)) {
       if (((Boolean)this.packetSwitch.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); }
       else
       { mc.field_71439_g.field_71071_by.field_70461_c = slot; }

       mc.field_71442_b.func_78765_e();
     }
   }

   public void onUpdate() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L)
       return;
     if (((Boolean)this.nametagWithers.getValue()).booleanValue() && (((Boolean)this.party.getValue()).booleanValue() || (!((Boolean)this.party.getValue()).booleanValue() && ((String)this.entityMode.getValue()).equals("Wither")))) useNameTag();

     if (this.buildStage == 1) {
       isSneaking = false;
       this.rotationPlaceableX = false;
       this.rotationPlaceableZ = false;

       if (((Boolean)this.party.getValue()).booleanValue()) {
         this.entityMode.setValue("Wither");
       }

       if (!checkBlocksInHotbar()) {
         if (((String)this.useMode.getValue()).equals("Single")) disable();

         return;
       }
       List<BlockPos> blockPosList = EntityUtil.getSphere(mc.field_71439_g.func_180425_c().func_177977_b(), (Double)this.placeRange.getValue(), (Double)this.placeRange.getValue(), false, true, 0);

       boolean noPositionInArea = true;

       for (BlockPos pos : blockPosList) {
         this.placeTarget = pos.func_177977_b();
         if (testStructure()) {
           noPositionInArea = false;

           break;
         }
       }
       if (noPositionInArea) {
         if (((String)this.useMode.getValue()).equals("Single")) {
           disable();
         }

         return;
       }
       int oldslot = mc.field_71439_g.field_71071_by.field_70461_c;
       switchTo(this.bodySlot);

       for (BlockPos pos : BodyParts.bodyBase) BurrowUtil.placeBlock(this.placeTarget.func_177971_a((Vec3i)pos), EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());

       if (((String)this.entityMode.getValue()).equals("Wither") || ((String)this.entityMode.getValue()).equals("Iron")) {
         if (this.rotationPlaceableX) {
           for (BlockPos pos : BodyParts.ArmsX) {
             BurrowUtil.placeBlock(this.placeTarget.func_177971_a((Vec3i)pos), EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
           }
         } else if (this.rotationPlaceableZ) {
           for (BlockPos pos : BodyParts.ArmsZ) {
             BurrowUtil.placeBlock(this.placeTarget.func_177971_a((Vec3i)pos), EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
           }
         }
       }

       switchTo(oldslot);
       this.buildStage = 2;
     }
     else if (this.buildStage == 2) {
       int oldslot = mc.field_71439_g.field_71071_by.field_70461_c;
       switchTo(this.headSlot);

       if (((String)this.entityMode.getValue()).equals("Wither")) {
         if (this.rotationPlaceableX) {
           for (BlockPos pos : BodyParts.headsX) {
             BurrowUtil.placeBlock(this.placeTarget.func_177971_a((Vec3i)pos), EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
           }
         } else if (this.rotationPlaceableZ) {
           for (BlockPos pos : BodyParts.headsZ) {
             BurrowUtil.placeBlock(this.placeTarget.func_177971_a((Vec3i)pos), EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
           }
         }
       }

       if (((String)this.entityMode.getValue()).equals("Iron") || ((String)this.entityMode.getValue()).equals("Snow")) {
         for (BlockPos pos : BodyParts.head) BurrowUtil.placeBlock(this.placeTarget.func_177971_a((Vec3i)pos), EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());

       }
       if (isSneaking) {
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.STOP_SNEAKING));
         isSneaking = false;
       }

       if (((String)this.useMode.getValue()).equals("Single")) disable();
       switchTo(oldslot);
       this.buildStage = 3;
     } else if (this.buildStage == 3) {
       if (this.delayStep < ((Integer)this.delay.getValue()).intValue()) {
         this.delayStep++;
       } else {
         this.delayStep = 1;
         this.buildStage = 1;
       }
     }
   }

   private boolean placingIsBlocked(BlockPos pos) {
     Block block = mc.field_71441_e.func_180495_p(pos).func_177230_c();
     if (!(block instanceof net.minecraft.block.BlockAir)) return true;

     for (Entity entity : mc.field_71441_e.func_72839_b(null, new AxisAlignedBB(pos))) {
       if (!(entity instanceof net.minecraft.entity.item.EntityItem) && !(entity instanceof net.minecraft.entity.item.EntityXPOrb)) {
         return true;
       }
     }

     return false;
   }

   private static class BodyParts {
     private static final BlockPos[] bodyBase = new BlockPos[] { new BlockPos(0, 1, 0), new BlockPos(0, 2, 0) };

     private static final BlockPos[] ArmsX = new BlockPos[] { new BlockPos(-1, 2, 0), new BlockPos(1, 2, 0) };

     private static final BlockPos[] ArmsZ = new BlockPos[] { new BlockPos(0, 2, -1), new BlockPos(0, 2, 1) };

     private static final BlockPos[] headsX = new BlockPos[] { new BlockPos(0, 3, 0), new BlockPos(-1, 3, 0), new BlockPos(1, 3, 0) };

     private static final BlockPos[] headsZ = new BlockPos[] { new BlockPos(0, 3, 0), new BlockPos(0, 3, -1), new BlockPos(0, 3, 1) };

     private static final BlockPos[] head = new BlockPos[] { new BlockPos(0, 3, 0) };
   }
 }
