package com.lemonclient.client.module.modules.misc;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.misc.Pair;
 import com.lemonclient.api.util.player.InventoryUtil;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.Comparator;
 import java.util.Iterator;
 import java.util.List;
 import java.util.stream.Collectors;
 import net.minecraft.block.Block;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.init.Items;
 import net.minecraft.inventory.ClickType;
 import net.minecraft.item.Item;
 import net.minecraft.item.ItemBlock;
 import net.minecraft.item.ItemStack;
 import net.minecraft.util.NonNullList;

 @Declaration(name = "HotbarRefill", category = Category.Misc)
 public class HotbarRefill extends Module {
   IntegerSetting threshold = registerInteger("Threshold", 32, 1, 63);
   IntegerSetting tickDelay = registerInteger("Tick Delay", 2, 1, 10);

   private int delayStep = 0;

   public void onUpdate() {
     if (mc.field_71439_g == null) {
       return;
     }

     if (mc.field_71462_r instanceof net.minecraft.client.gui.inventory.GuiContainer) {
       return;
     }

     if (this.delayStep < ((Integer)this.tickDelay.getValue()).intValue()) {
       this.delayStep++;
       return;
     }
     this.delayStep = 0;

     Pair<Integer, Integer> slots = findReplenishableHotbarSlot();

     if (slots == null) {
       return;
     }

     int inventorySlot = ((Integer)slots.getKey()).intValue();
     int hotbarSlot = ((Integer)slots.getValue()).intValue();

     mc.field_71442_b.func_187098_a(0, inventorySlot, 0, ClickType.QUICK_MOVE, (EntityPlayer)mc.field_71439_g);
   }

   private Pair<Integer, Integer> findReplenishableHotbarSlot() {
     NonNullList<ItemStack> nonNullList = mc.field_71439_g.field_71071_by.field_70462_a;

     for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
       ItemStack stack = nonNullList.get(hotbarSlot);

       if (stack.func_77985_e())
       {

         if (!stack.field_190928_g && stack.func_77973_b() != Items.field_190931_a)
         {

           if (stack.field_77994_a < stack.func_77976_d() && stack.field_77994_a <= ((Integer)this.threshold.getValue()).intValue()) {

             int inventorySlot = findCompatibleInventorySlot(stack);

             if (inventorySlot != -1)
             {

               return new Pair(Integer.valueOf(inventorySlot), Integer.valueOf(hotbarSlot)); }
           }  }  }
     }  return null;
   }

   private int findCompatibleInventorySlot(ItemStack hotbarStack) {
     Item item = hotbarStack.func_77973_b();
     List<Integer> potentialSlots;
     if (item instanceof ItemBlock) {
       potentialSlots = InventoryUtil.findAllBlockSlots(((ItemBlock)item).func_179223_d().getClass());
     } else {
       potentialSlots = InventoryUtil.findAllItemSlots(item.getClass());
     }

     potentialSlots = (List<Integer>)potentialSlots.stream().filter(integer -> (integer.intValue() > 8 && integer.intValue() < 36)).sorted(Comparator.comparingInt(interger -> -interger.intValue())).collect(Collectors.toList());

     for (Iterator<Integer> iterator = potentialSlots.iterator(); iterator.hasNext(); ) { int slot = ((Integer)iterator.next()).intValue();
       if (isCompatibleStacks(hotbarStack, mc.field_71439_g.field_71071_by.func_70301_a(slot))) {
         return slot;
       } }

     return -1;
   }

   private boolean isCompatibleStacks(ItemStack stack1, ItemStack stack2) {
     if (!stack1.func_77973_b().equals(stack2.func_77973_b())) {
       return false;
     }

     if (stack1.func_77973_b() instanceof ItemBlock && stack2.func_77973_b() instanceof ItemBlock) {
       Block block1 = ((ItemBlock)stack1.func_77973_b()).func_179223_d();
       Block block2 = ((ItemBlock)stack2.func_77973_b()).func_179223_d();
       if (!block1.field_149764_J.equals(block2.field_149764_J)) {
         return false;
       }
     }

     if (!stack1.func_82833_r().equals(stack2.func_82833_r())) {
       return false;
     }

     if (stack1.func_77952_i() != stack2.func_77952_i()) {
       return false;
     }
     return true;
   }
 }
