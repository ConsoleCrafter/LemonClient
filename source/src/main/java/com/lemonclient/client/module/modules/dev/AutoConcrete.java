package com.lemonclient.client.module.modules.dev;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import net.minecraft.block.BlockConcretePowder;
 import net.minecraft.block.BlockObsidian;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3i;
 import net.minecraft.block.BlockAnvil;

 @Declaration(name = "AutoConcrete", category = Category.Dev)
 public class AutoConcrete extends Module {
   DoubleSetting range = registerDouble("Range", 5.5D, 0.0D, 10.0D);
   BooleanSetting packet = registerBoolean("Packet Place", true);
   BooleanSetting swing = registerBoolean("Swing", true);
   BooleanSetting rotate = registerBoolean("Rotate", false);
   BooleanSetting packetSwitch = registerBoolean("Packet Switch", true);
   BooleanSetting air = registerBoolean("Air Check", true);
   BooleanSetting disable = registerBoolean("Disable", true);
   IntegerSetting delay = registerInteger("Delay", 5, 0, 100, () -> Boolean.valueOf(!((Boolean)this.disable.getValue()).booleanValue()));
   DoubleSetting maxTargetSpeed = registerDouble("Max Target Speed", 10.0D, 0.0D, 50.0D);

   int waited;
   BlockPos[] sides = new BlockPos[] { new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, -1), new BlockPos(0, 0, 1) };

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
   public void onEnable() {
     this.waited = 100;
   }

   public void onUpdate() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) {
       if (((Boolean)this.disable.getValue()).booleanValue()) disable();
       return;
     }
     if (this.waited++ < ((Integer)this.delay.getValue()).intValue())
       return;
     this.waited = 0;

     int slot = BurrowUtil.findHotbarBlock(BlockAnvil.class);
     if (slot == -1) {
       slot = BurrowUtil.findHotbarBlock(BlockConcretePowder.class);
       if (slot == -1)
         return;
     }  EntityPlayer player = PlayerUtil.getNearestPlayer(((Double)this.range.getValue()).doubleValue());
     if (LemonClient.speedUtil.getPlayerSpeed(player) > ((Double)this.maxTargetSpeed.getValue()).doubleValue())
       return;
     if (player == null) {
       if (((Boolean)this.disable.getValue()).booleanValue()) disable();
       return;
     }
     BlockPos pos = new BlockPos(player.field_70165_t, player.field_70163_u, player.field_70161_v);
     if (!BlockUtil.airBlocks.contains(mc.field_71441_e.func_180495_p(pos).func_177230_c()) && ((Boolean)this.air.getValue()).booleanValue()) {
       if (((Boolean)this.disable.getValue()).booleanValue()) disable();
       return;
     }
     BlockPos placePos = pos.func_177981_b(2);
     if (intersectsWithEntity(placePos))
       return;  if (BurrowUtil.getFirstFacing(placePos) == null) {
       int obby = BurrowUtil.findHotbarBlock(BlockObsidian.class);
       if (obby == -1)
         return;  boolean helped = false;
       for (BlockPos side : this.sides) {
         BlockPos helpingBlock = placePos.func_177971_a((Vec3i)side);
         if (!intersectsWithEntity(helpingBlock)) {
           if (BurrowUtil.getFirstFacing(helpingBlock) != null) {
             switchTo(obby, () -> BurrowUtil.placeBlock(helpingBlock, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue()));
             helped = true; break;
           }
           if (!intersectsWithEntity(helpingBlock.func_177977_b())) {
             if (BurrowUtil.getFirstFacing(helpingBlock.func_177977_b()) != null) {
               switchTo(obby, () -> {
                     BurrowUtil.placeBlock(helpingBlock.func_177977_b(), EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
                     BurrowUtil.placeBlock(helpingBlock, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
                   });
               helped = true; break;
             }
             if (!intersectsWithEntity(helpingBlock.func_177979_c(2)) && BurrowUtil.getFirstFacing(helpingBlock.func_177979_c(2)) != null) {
               switchTo(obby, () -> {
                     BurrowUtil.placeBlock(helpingBlock.func_177979_c(2), EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
                     BurrowUtil.placeBlock(helpingBlock.func_177977_b(), EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
                     BurrowUtil.placeBlock(helpingBlock, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
                   });
               helped = true;
               break;
             }
           }
         }
       }
       if (!helped)
         return;
     }  switchTo(slot, () -> BurrowUtil.placeBlock(placePos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue()));
     if (((Boolean)this.disable.getValue()).booleanValue()) disable();
   }
   private boolean intersectsWithEntity(BlockPos pos) {
     for (Entity entity : mc.field_71441_e.field_72996_f) {
       if (!(entity instanceof net.minecraft.entity.item.EntityItem) && (
         new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ())) return true;
     }
     return false;
   }
 }
