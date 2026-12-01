package com.lemonclient.client.module.modules.misc;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.client.command.commands.AutoGearCommand;
 import java.util.ArrayList;
 import java.util.HashMap;
 import java.util.Iterator;
 import java.util.Map;
 import java.util.Optional;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.inventory.ClickType;
 import net.minecraft.inventory.ContainerChest;
 import net.minecraft.item.ItemStack;
 import net.minecraft.util.ResourceLocation;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import java.util.Objects;

 @Declaration(name = "AutoGear", category = Category.Misc)
 public class AutoGear extends Module {
   IntegerSetting tickDelay = registerInteger("Tick Delay", 0, 0, 20);
   IntegerSetting switchForTick = registerInteger("Switch Per Tick", 1, 1, 100);

   BooleanSetting enderChest = registerBoolean("EnderChest", false);
   BooleanSetting confirmSort = registerBoolean("Confirm Sort", true);
   BooleanSetting invasive = registerBoolean("Invasive", false);
   BooleanSetting closeAfter = registerBoolean("Close After", false);
   BooleanSetting infoMsgs = registerBoolean("Info Msgs", true);
   BooleanSetting debugMode = registerBoolean("Debug Mode", false);

   private HashMap<Integer, String> planInventory = new HashMap<>();
   private final HashMap<Integer, String> containerInv = new HashMap<>();
   private ArrayList<Integer> sortItems = new ArrayList<>();

   private int delayTimeTicks;
   private int stepNow;
   private boolean openedBefore;
   private boolean finishSort;
   private boolean doneBefore;

   public void onEnable() {
     String curConfigName = AutoGearCommand.getCurrentSet();

     if (curConfigName.equals("")) {
       disable();

       return;
     }
     if (((Boolean)this.infoMsgs.getValue()).booleanValue()) {
       MessageBus.printDebug("Config " + curConfigName + " activated", Boolean.valueOf(false));
     }
     String inventoryConfig = AutoGearCommand.getInventoryKit(curConfigName);

     if (inventoryConfig.equals("")) {
       disable();

       return;
     }
     String[] inventoryDivided = inventoryConfig.split(" ");

     this.planInventory = new HashMap<>();
     HashMap<String, Integer> nItems = new HashMap<>();

     for (int i = 0; i < inventoryDivided.length; i++) {

       if (!inventoryDivided[i].contains("air")) {

         this.planInventory.put(Integer.valueOf(i), inventoryDivided[i]);

         if (nItems.containsKey(inventoryDivided[i])) {

           nItems.put(inventoryDivided[i], Integer.valueOf(((Integer)nItems.get(inventoryDivided[i])).intValue() + 1));
         } else {

           nItems.put(inventoryDivided[i], Integer.valueOf(1));
         }
       }
     }
     this.delayTimeTicks = 0;

     this.openedBefore = this.doneBefore = false;
   }

   public void onUpdate() {
     if (this.delayTimeTicks < ((Integer)this.tickDelay.getValue()).intValue()) {
       this.delayTimeTicks++;
       return;
     }
     this.delayTimeTicks = 0;

     if (this.planInventory.size() == 0) {
       disable();
     }

     if ((mc.field_71439_g.field_71070_bA instanceof ContainerChest && (((Boolean)this.enderChest.getValue()).booleanValue() || !((ContainerChest)mc.field_71439_g.field_71070_bA).func_85151_d().func_145748_c_().func_150260_c().equals("Ender Chest"))) || mc.field_71439_g.field_71070_bA instanceof net.minecraft.inventory.ContainerShulkerBox)

     {

       sortInventoryAlgo(); }
     else { this.openedBefore = false; }

   }

   private void sortInventoryAlgo() {
     if (!this.openedBefore) {

       int maxValue = (mc.field_71439_g.field_71070_bA instanceof ContainerChest) ? ((ContainerChest)mc.field_71439_g.field_71070_bA).func_85151_d().func_70302_i_() : 27;

       for (int i = 0; i < maxValue; i++) {
         ItemStack item = (ItemStack)mc.field_71439_g.field_71070_bA.func_75138_a().get(i);
         this.containerInv.put(Integer.valueOf(i), ((ResourceLocation)Objects.<ResourceLocation>requireNonNull(item.func_77973_b().getRegistryName())).toString() + item.func_77960_j());
       }
       this.openedBefore = true;

       HashMap<Integer, String> inventoryCopy = getInventoryCopy(maxValue);

       HashMap<Integer, String> aimInventory = getInventoryCopy(maxValue, this.planInventory);

       this.sortItems = getInventorySort(inventoryCopy, aimInventory, maxValue);

       if (this.sortItems.size() == 0 && !this.doneBefore) {

         this.finishSort = false;

         if (((Boolean)this.closeAfter.getValue()).booleanValue()) {
           mc.field_71439_g.func_71053_j();
         }
       } else {
         this.finishSort = true;
         this.stepNow = 0;
       }
       this.openedBefore = true;
     } else if (this.finishSort) {
       for (int i = 0; i < ((Integer)this.switchForTick.getValue()).intValue(); i++) {

         if (this.sortItems.size() != 0) {

           int slotChange = ((Integer)this.sortItems.get(this.stepNow++)).intValue();

           mc.field_71442_b.func_187098_a(mc.field_71439_g.field_71070_bA.field_75152_c, slotChange, 0, ClickType.PICKUP, (EntityPlayer)mc.field_71439_g);
         }

         if (this.stepNow == this.sortItems.size()) {

           if (((Boolean)this.confirmSort.getValue()).booleanValue() &&
             !this.doneBefore) {

             this.openedBefore = false;
             this.finishSort = false;
             this.doneBefore = true;

             checkLastItem();

             return;
           }

           this.finishSort = false;

           if (((Boolean)this.infoMsgs.getValue()).booleanValue()) {
             MessageBus.printDebug("Inventory sorted", Boolean.valueOf(false));
           }

           checkLastItem();
           this.doneBefore = false;

           if (((Boolean)this.closeAfter.getValue()).booleanValue()) {
             mc.field_71439_g.func_71053_j();
           }
           return;
         }
       }
     }
   }

   private void checkLastItem() {
     if (this.sortItems.size() != 0) {

       int slotChange = ((Integer)this.sortItems.get(this.sortItems.size() - 1)).intValue();

       if (((ItemStack)mc.field_71439_g.field_71070_bA.func_75138_a().get(slotChange)).func_190926_b())
       {
         mc.field_71442_b.func_187098_a(0, slotChange, 0, ClickType.PICKUP, (EntityPlayer)mc.field_71439_g);
       }
     }
   }

   private ArrayList<Integer> getInventorySort(HashMap<Integer, String> copyInventory, HashMap<Integer, String> planInventoryCopy, int startValues) {
     ArrayList<Integer> planMove = new ArrayList<>();

     HashMap<String, Integer> nItemsCopy = new HashMap<>();

     for (String value : planInventoryCopy.values()) {
       if (nItemsCopy.containsKey(value)) {
         nItemsCopy.put(value, Integer.valueOf(((Integer)nItemsCopy.get(value)).intValue() + 1)); continue;
       }
       nItemsCopy.put(value, Integer.valueOf(1));
     }

     ArrayList<Integer> ignoreValues = new ArrayList<>();

     int[] listValue = new int[planInventoryCopy.size()];

     int id = 0;
     for (Iterator<Integer> iterator = planInventoryCopy.keySet().iterator(); iterator.hasNext(); ) { int idx = ((Integer)iterator.next()).intValue();
       listValue[id++] = idx; }

     for (int item : listValue) {

       if (((String)copyInventory.get(Integer.valueOf(item))).equals(planInventoryCopy.get(Integer.valueOf(item)))) {

         ignoreValues.add(Integer.valueOf(item));

         nItemsCopy.put(planInventoryCopy.get(Integer.valueOf(item)), Integer.valueOf(((Integer)nItemsCopy.get(planInventoryCopy.get(Integer.valueOf(item)))).intValue() - 1));

         if (((Integer)nItemsCopy.get(planInventoryCopy.get(Integer.valueOf(item)))).intValue() == 0) {
           nItemsCopy.remove(planInventoryCopy.get(Integer.valueOf(item)));
         }
         planInventoryCopy.remove(Integer.valueOf(item));
       }
     }

     String pickedItem = null;

     for (int i = startValues; i < startValues + copyInventory.size(); i++) {

       if (!ignoreValues.contains(Integer.valueOf(i))) {

         String itemCheck = copyInventory.get(Integer.valueOf(i));

         Optional<Map.Entry<Integer, String>> momentAim = planInventoryCopy.entrySet().stream().filter(x -> ((String)x.getValue()).equals(itemCheck)).findFirst();

         if (momentAim.isPresent()) {

           if (pickedItem == null) {
             planMove.add(Integer.valueOf(i));
           }
           int aimKey = ((Integer)((Map.Entry)momentAim.get()).getKey()).intValue();
           planMove.add(Integer.valueOf(aimKey));

           if (pickedItem == null || !pickedItem.equals(itemCheck)) {
             ignoreValues.add(Integer.valueOf(aimKey));
           }

           nItemsCopy.put(itemCheck, Integer.valueOf(((Integer)nItemsCopy.get(itemCheck)).intValue() - 1));

           if (((Integer)nItemsCopy.get(itemCheck)).intValue() == 0) {
             nItemsCopy.remove(itemCheck);
           }
           copyInventory.put(Integer.valueOf(i), copyInventory.get(Integer.valueOf(aimKey)));
           copyInventory.put(Integer.valueOf(aimKey), itemCheck);

           if (!((String)copyInventory.get(Integer.valueOf(aimKey))).equals("minecraft:air0")) {

             if (i >= startValues + copyInventory.size()) {
               continue;
             }

             pickedItem = copyInventory.get(Integer.valueOf(i));
             i--;
           } else {

             pickedItem = null;
           }

           planInventoryCopy.remove(Integer.valueOf(aimKey));
           continue;
         }
         if (pickedItem != null) {

           planMove.add(Integer.valueOf(i));
           copyInventory.put(Integer.valueOf(i), pickedItem);

           pickedItem = null;
         }
       }

       continue;
     }

     if (planMove.size() != 0 && ((Integer)planMove.get(planMove.size() - 1)).equals(planMove.get(planMove.size() - 2))) {
       planMove.remove(planMove.size() - 1);
     }

     Object[] keyList = this.containerInv.keySet().toArray();

     for (int values = 0; values < keyList.length; values++) {

       int itemC = ((Integer)keyList[values]).intValue();

       if (nItemsCopy.containsKey(this.containerInv.get(Integer.valueOf(itemC)))) {

         int start = ((Integer)((Map.Entry)planInventoryCopy.entrySet().stream().filter(x -> ((String)x.getValue()).equals(this.containerInv.get(Integer.valueOf(itemC)))).findFirst().get()).getKey()).intValue();

         if (((Boolean)this.invasive.getValue()).booleanValue() || ((ItemStack)mc.field_71439_g.field_71070_bA.func_75138_a().get(start)).func_190926_b()) {

           planMove.add(Integer.valueOf(start));
           planMove.add(Integer.valueOf(itemC));
           planMove.add(Integer.valueOf(start));

           nItemsCopy.put(planInventoryCopy.get(Integer.valueOf(start)), Integer.valueOf(((Integer)nItemsCopy.get(planInventoryCopy.get(Integer.valueOf(start)))).intValue() - 1));
           if (((Integer)nItemsCopy.get(planInventoryCopy.get(Integer.valueOf(start)))).intValue() == 0) {
             nItemsCopy.remove(planInventoryCopy.get(Integer.valueOf(start)));
           }
           planInventoryCopy.remove(Integer.valueOf(start));
         }
       }
     }

     if (((Boolean)this.debugMode.getValue()).booleanValue())
     {
       for (Iterator<Integer> iterator1 = planMove.iterator(); iterator1.hasNext(); ) { int valuePath = ((Integer)iterator1.next()).intValue();
         MessageBus.printDebug(Integer.toString(valuePath), Boolean.valueOf(false)); }

     }

     return planMove;
   }

   private HashMap<Integer, String> getInventoryCopy(int startPoint) {
     HashMap<Integer, String> output = new HashMap<>();

     int sizeInventory = mc.field_71439_g.field_71071_by.field_70462_a.size();

     for (int i = 0; i < sizeInventory; i++) {

       int value = i + startPoint + ((i < 9) ? (sizeInventory - 9) : -9);

       ItemStack item = (ItemStack)mc.field_71439_g.field_71070_bA.func_75138_a().get(value);

       output.put(Integer.valueOf(value), ((ResourceLocation)Objects.<ResourceLocation>requireNonNull(item.func_77973_b().getRegistryName())).toString() + item.func_77960_j());
     }

     return output;
   }

   private HashMap<Integer, String> getInventoryCopy(int startPoint, HashMap<Integer, String> inventory) {
     HashMap<Integer, String> output = new HashMap<>();

     int sizeInventory = mc.field_71439_g.field_71071_by.field_70462_a.size();
     for (Iterator<Integer> iterator = inventory.keySet().iterator(); iterator.hasNext(); ) { int val = ((Integer)iterator.next()).intValue();

       output.put(Integer.valueOf(val + startPoint + ((val < 9) ? (sizeInventory - 9) : -9)), inventory.get(Integer.valueOf(val))); }

     return output;
   }
 }
