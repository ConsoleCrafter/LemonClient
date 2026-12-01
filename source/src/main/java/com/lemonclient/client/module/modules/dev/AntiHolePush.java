package com.lemonclient.client.module.modules.dev;
 import com.google.common.collect.ImmutableMap;
 import com.google.common.collect.UnmodifiableIterator;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.ArrayList;
 import java.util.Arrays;
 import java.util.List;
 import net.minecraft.block.BlockObsidian;
 import net.minecraft.block.properties.IProperty;
 import net.minecraft.block.state.IBlockState;
 import net.minecraft.entity.Entity;
 import net.minecraft.init.Blocks;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;

 @Declaration(name = "AntiHolePush", category = Category.Dev)
 public class AntiHolePush extends Module {
   ModeSetting timeMode = registerMode("Time Mode", Arrays.asList(new String[] { "onUpdate", "Tick", "Both", "Fast" }), "Fast");
   BooleanSetting packet = registerBoolean("Packet Place", false);
   BooleanSetting swing = registerBoolean("Swing", false);
   BooleanSetting rotate = registerBoolean("Rotate", true);
   BooleanSetting strict = registerBoolean("Strict", true);
   BooleanSetting raytrace = registerBoolean("RayTrace", true);
   BooleanSetting trap = registerBoolean("Trap", true);
   BooleanSetting packetSwitch = registerBoolean("Packet Switch", false);
   BooleanSetting entityCheck = registerBoolean("Entity Check", true);
   BooleanSetting breakPiston = registerBoolean("Break Piston", false);

   private void switchTo(int slot, Runnable runnable) {
     int oldslot = mc.field_71439_g.field_71071_by.field_70461_c;
     if (slot < 0 || slot == oldslot) {
       runnable.run();
       return;
     }
     if (slot < 9) {
       boolean packetSwitch = ((Boolean)this.packetSwitch.getValue()).booleanValue();
       if (packetSwitch) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); }
       else { mc.field_71439_g.field_71071_by.field_70461_c = slot; }
        runnable.run();
       if (packetSwitch) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(oldslot)); }
       else { mc.field_71439_g.field_71071_by.field_70461_c = oldslot; }

     }
   }
   private boolean intersectsWithEntity(BlockPos pos) {
     for (Entity entity : mc.field_71441_e.field_72996_f) {
       if (!(entity instanceof net.minecraft.entity.item.EntityItem) && (
         new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ()))
         return true;
     }
     return false;
   }

   public void onUpdate() {
     if (((String)this.timeMode.getValue()).equalsIgnoreCase("onUpdate") || ((String)this.timeMode.getValue()).equalsIgnoreCase("Both")) {
       block();
     }
   }

   public void onTick() {
     if (((String)this.timeMode.getValue()).equalsIgnoreCase("Tick") || ((String)this.timeMode.getValue()).equalsIgnoreCase("Both")) {
       block();
     }
   }

   public void fast() {
     if (((String)this.timeMode.getValue()).equalsIgnoreCase("Fast"))
       block();
   }

   private void block() {
     if (mc.field_71439_g == null || mc.field_71441_e == null)
       return;  BlockPos pos = new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u, mc.field_71439_g.field_70161_v);
     int obsidian = BurrowUtil.findHotbarBlock(BlockObsidian.class);
     if (obsidian == -1)
       return;  BlockPos head = pos.func_177982_a(0, 2, 0);
     BlockPos pos1 = pos.func_177982_a(1, 1, 0);
     BlockPos pos2 = pos.func_177982_a(-1, 1, 0);
     BlockPos pos3 = pos.func_177982_a(0, 1, 1);
     BlockPos pos4 = pos.func_177982_a(0, 1, -1);
     if (!airBlock(head))
       return;  List<BlockPos> posList = new ArrayList<>();
     if (isPiston(pos1) &&
       isFacing(pos1, EnumFacing.WEST)) {
       BlockPos pos5 = pos.func_177982_a(-1, 2, 0);
       if (airBlock(pos2) && airBlock(pos5)) posList.add(pos2);
       if (((Boolean)this.trap.getValue()).booleanValue() && airBlock(head)) {
         posList.add(pos2.func_177984_a());
         posList.add(head);
       }
       if (((Boolean)this.breakPiston.getValue()).booleanValue()) mc.field_71442_b.func_180512_c(pos1, BlockUtil.getRayTraceFacing(pos3));

     }
     if (isPiston(pos2) &&
       isFacing(pos2, EnumFacing.EAST)) {
       BlockPos pos6 = pos.func_177982_a(1, 2, 0);
       if (airBlock(pos1) && airBlock(pos6)) posList.add(pos1);
       if (((Boolean)this.trap.getValue()).booleanValue() && airBlock(head)) {
         posList.add(pos1.func_177984_a());
         posList.add(head);
       }
       if (((Boolean)this.breakPiston.getValue()).booleanValue()) mc.field_71442_b.func_180512_c(pos2, BlockUtil.getRayTraceFacing(pos3));

     }
     if (isPiston(pos3) &&
       isFacing(pos3, EnumFacing.NORTH)) {
       BlockPos pos7 = pos.func_177982_a(0, 2, -1);
       if (airBlock(pos4) && airBlock(pos7)) posList.add(pos4);
       if (((Boolean)this.trap.getValue()).booleanValue() && airBlock(head)) {
         posList.add(pos4.func_177984_a());
         posList.add(head);
       }
       if (((Boolean)this.breakPiston.getValue()).booleanValue()) mc.field_71442_b.func_180512_c(pos3, BlockUtil.getRayTraceFacing(pos3));

     }
     if (isPiston(pos4) &&
       isFacing(pos4, EnumFacing.SOUTH)) {
       BlockPos pos8 = pos.func_177982_a(0, 2, 1);
       if (airBlock(pos3) && airBlock(pos8)) posList.add(pos3);
       if (((Boolean)this.trap.getValue()).booleanValue() && airBlock(head)) {
         posList.add(pos3.func_177984_a());
         posList.add(head);
       }
       if (((Boolean)this.breakPiston.getValue()).booleanValue()) mc.field_71442_b.func_180512_c(pos4, BlockUtil.getRayTraceFacing(pos3));

     }
     if (!posList.isEmpty())
       switchTo(obsidian, () -> {
             for (BlockPos placePos : posList)
               perform(placePos);
           });
   }

   private IBlockState getBlock(BlockPos block) {
     return mc.field_71441_e.func_180495_p(block);
   }

   private boolean airBlock(BlockPos pos) {
     return BlockUtil.airBlocks.contains(getBlock(pos).func_177230_c());
   }

   private void perform(BlockPos pos) {
     if ((((Boolean)this.entityCheck.getValue()).booleanValue() && intersectsWithEntity(pos)) || !BlockUtil.canPlace(pos, ((Boolean)this.strict.getValue()).booleanValue(), ((Boolean)this.raytrace.getValue()).booleanValue()))
       return;  BlockUtil.placeBlock(pos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), ((Boolean)this.strict.getValue()).booleanValue(), ((Boolean)this.raytrace.getValue()).booleanValue(), ((Boolean)this.swing.getValue()).booleanValue());
   }

   public static boolean isFacing(BlockPos pos, EnumFacing enumFacing) {
     ImmutableMap<IProperty<?>, Comparable<?>> properties = mc.field_71441_e.func_180495_p(pos).func_177228_b();
     for (UnmodifiableIterator<IProperty<?>> unmodifiableIterator = properties.keySet().iterator(); unmodifiableIterator.hasNext(); ) { IProperty<?> prop = unmodifiableIterator.next();
       if (prop.func_177699_b() == EnumFacing.class && (prop.func_177701_a().equals("facing") || prop.func_177701_a().equals("rotation")) && properties.get(prop) == enumFacing) {
         return true;
       } }

     return false;
   }
   private boolean isPiston(BlockPos pos) {
     return (mc.field_71441_e.func_180495_p(pos).func_177230_c() instanceof net.minecraft.block.BlockPistonMoving || mc.field_71441_e.func_180495_p(pos).func_177230_c() instanceof net.minecraft.block.BlockPistonBase || mc.field_71441_e.func_180495_p(pos).func_177230_c() == Blocks.field_150331_J || mc.field_71441_e.func_180495_p(pos).func_177230_c() == Blocks.field_150320_F);
   }
 }
