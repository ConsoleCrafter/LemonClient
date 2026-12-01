package com.lemonclient.client.module.modules.misc;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.init.Blocks;
 import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
 import net.minecraft.util.math.BlockPos;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;

 @Declaration(name = "AntiContainer", category = Category.Misc)
 public class AntiContainer extends Module {
   BooleanSetting Chest;
   BooleanSetting EnderChest;
   BooleanSetting Trapped_Chest;

   public AntiContainer() {
     this.Chest = registerBoolean("Chest", true);
     this.EnderChest = registerBoolean("EnderChest", true);
     this.Trapped_Chest = registerBoolean("Trapped_Chest", true);
     this.Hopper = registerBoolean("Hopper", true);
     this.Dispenser = registerBoolean("Dispenser", true);
     this.Furnace = registerBoolean("Furnace", true);
     this.Beacon = registerBoolean("Beacon", true);
     this.Crafting_Table = registerBoolean("Crafting_Table", true);
     this.Anvil = registerBoolean("Anvil", true);
     this.Enchanting_table = registerBoolean("Enchanting_table", true);
     this.Brewing_Stand = registerBoolean("Brewing_Stand", true);
     this.ShulkerBox = registerBoolean("ShulkerBox", true);

     this.listener = new Listener<>(event -> { if (event.getPacket() instanceof CPacketPlayerTryUseItemOnBlock) { BlockPos pos = ((CPacketPlayerTryUseItemOnBlock)event.getPacket()).func_187023_a(); if (check(pos)) event.cancel();  }  });
   }
   BooleanSetting Hopper; BooleanSetting Dispenser; BooleanSetting Furnace; BooleanSetting Beacon; BooleanSetting Crafting_Table; BooleanSetting Anvil; BooleanSetting Enchanting_table;
   BooleanSetting Brewing_Stand;
   BooleanSetting ShulkerBox;
   @EventHandler
   private final Listener<PacketEvent.Send> listener;

   public boolean check(BlockPos pos) {
     return ((mc.field_71441_e.func_180495_p(pos).func_177230_c() == Blocks.field_150486_ae && ((Boolean)this.Chest.getValue()).booleanValue()) || (mc.field_71441_e
       .func_180495_p(pos).func_177230_c() == Blocks.field_150477_bB && ((Boolean)this.EnderChest.getValue()).booleanValue()) || (mc.field_71441_e
       .func_180495_p(pos).func_177230_c() == Blocks.field_150447_bR && ((Boolean)this.Trapped_Chest.getValue()).booleanValue()) || (mc.field_71441_e
       .func_180495_p(pos).func_177230_c() == Blocks.field_150438_bZ && ((Boolean)this.Hopper.getValue()).booleanValue()) || (mc.field_71441_e
       .func_180495_p(pos).func_177230_c() == Blocks.field_150367_z && ((Boolean)this.Dispenser.getValue()).booleanValue()) || (mc.field_71441_e
       .func_180495_p(pos).func_177230_c() == Blocks.field_150460_al && ((Boolean)this.Furnace.getValue()).booleanValue()) || (mc.field_71441_e
       .func_180495_p(pos).func_177230_c() == Blocks.field_150461_bJ && ((Boolean)this.Beacon.getValue()).booleanValue()) || (mc.field_71441_e
       .func_180495_p(pos).func_177230_c() == Blocks.field_150462_ai && ((Boolean)this.Crafting_Table.getValue()).booleanValue()) || (mc.field_71441_e
       .func_180495_p(pos).func_177230_c() == Blocks.field_150467_bQ && ((Boolean)this.Anvil.getValue()).booleanValue()) || (mc.field_71441_e
       .func_180495_p(pos).func_177230_c() == Blocks.field_150381_bn && ((Boolean)this.Enchanting_table.getValue()).booleanValue()) || (mc.field_71441_e
       .func_180495_p(pos).func_177230_c() == Blocks.field_150382_bo && ((Boolean)this.Brewing_Stand.getValue()).booleanValue()) || (mc.field_71441_e
       .func_180495_p(pos).func_177230_c() instanceof net.minecraft.block.BlockShulkerBox && ((Boolean)this.ShulkerBox.getValue()).booleanValue()));
   }
 }
