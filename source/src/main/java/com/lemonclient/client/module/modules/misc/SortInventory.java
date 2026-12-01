package com.lemonclient.client.module.modules.misc;

 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.client.command.commands.AutoGearCommand;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.ArrayList;
 import java.util.HashMap;
 import java.util.Iterator;
 import java.util.Map;
 import java.util.Objects;
 import java.util.Optional;
 import net.minecraft.client.gui.GuiScreen;
 import net.minecraft.client.gui.inventory.GuiInventory;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.inventory.ClickType;
 import net.minecraft.item.ItemStack;
 import net.minecraft.util.ResourceLocation;

 @Declaration(name = "SortInventory", category = Category.Misc)
 public class SortInventory
   extends Module
 {
   IntegerSetting tickDelay = registerInteger("Tick Delay", 0, 0, 20);
   BooleanSetting confirmSort = registerBoolean("Confirm Sort", true);
   BooleanSetting instaSort = registerBoolean("Insta Sort", false);
   BooleanSetting closeAfter = registerBoolean("Close After", false);
   BooleanSetting infoMsgs = registerBoolean("Info Msgs", true);
   BooleanSetting debugMode = registerBoolean("Debug Mode", false);

   private HashMap<Integer, String> planInventory = new HashMap<>();
   private HashMap<String, Integer> nItems = new HashMap<>();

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
       MessageBus.printDebug("Config " + curConfigName + " actived", Boolean.valueOf(false));
     }
     String inventoryConfig = AutoGearCommand.getInventoryKit(curConfigName);

     if (inventoryConfig.equals("")) {
       disable();

       return;
     }
     String[] inventoryDivided = inventoryConfig.split(" ");

     this.planInventory = new HashMap<>();
     this.nItems = new HashMap<>();

     for (int i = 0; i < inventoryDivided.length; i++) {

       if (!inventoryDivided[i].contains("air")) {

         this.planInventory.put(Integer.valueOf(i), inventoryDivided[i]);

         if (this.nItems.containsKey(inventoryDivided[i])) {

           this.nItems.put(inventoryDivided[i], Integer.valueOf(((Integer)this.nItems.get(inventoryDivided[i])).intValue() + 1));
         } else {

           this.nItems.put(inventoryDivided[i], Integer.valueOf(1));
         }
       }
     }
     this.delayTimeTicks = 0;

     this.openedBefore = this.doneBefore = false;

     if (((Boolean)this.instaSort.getValue()).booleanValue())
       mc.func_147108_a((GuiScreen)new GuiInventory((EntityPlayer)mc.field_71439_g));
   }

   public void onDisable() {
     if (((Boolean)this.infoMsgs.getValue()).booleanValue() && this.planInventory.size() > 0) {
       MessageBus.printDebug("AutoSort Turned Off!", Boolean.valueOf(true));
     }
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
     if (mc.field_71462_r instanceof GuiInventory)

     { sortInventoryAlgo(); }
     else { this.openedBefore = false; }

   }

   private void sortInventoryAlgo() {
     if (!this.openedBefore) {

       if (((Boolean)this.infoMsgs.getValue()).booleanValue() && !this.doneBefore) {
         MessageBus.printDebug("Start sorting inventory...", Boolean.valueOf(false));
       }
       this.sortItems = getInventorySort();

       if (this.sortItems.size() == 0 && !this.doneBefore) {
         this.finishSort = false;

         if (((Boolean)this.infoMsgs.getValue()).booleanValue()) {
           MessageBus.printDebug("Inventory arleady sorted...", Boolean.valueOf(true));
         }
         if (((Boolean)this.instaSort.getValue()).booleanValue() || ((Boolean)this.closeAfter.getValue()).booleanValue()) {
           mc.field_71439_g.func_71053_j();
           if (((Boolean)this.instaSort.getValue()).booleanValue()) {
             disable();
           }
         }
       } else {
         this.finishSort = true;
         this.stepNow = 0;
       }
       this.openedBefore = true;
     }
     else if (this.finishSort) {

       if (this.sortItems.size() != 0) {

         int slotChange = ((Integer)this.sortItems.get(this.stepNow++)).intValue();

         mc.field_71442_b.func_187098_a(0, (slotChange < 9) ? (slotChange + 36) : slotChange, 0, ClickType.PICKUP, (EntityPlayer)mc.field_71439_g);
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

         if (((Boolean)this.instaSort.getValue()).booleanValue() || ((Boolean)this.closeAfter.getValue()).booleanValue()) {
           mc.field_71439_g.func_71053_j();
           if (((Boolean)this.instaSort.getValue()).booleanValue()) {
             disable();
           }
         }
       }
     }
   }

   private void checkLastItem() {
     if (this.sortItems.size() != 0) {

       int slotChange = ((Integer)this.sortItems.get(this.sortItems.size() - 1)).intValue();

       if (mc.field_71439_g.field_71071_by.func_70301_a(slotChange).func_190926_b())
       {
         mc.field_71442_b.func_187098_a(0, (slotChange < 9) ? (slotChange + 36) : slotChange, 0, ClickType.PICKUP, (EntityPlayer)mc.field_71439_g);
       }
     }
   }

   private ArrayList<Integer> getInventorySort() {
     ArrayList<Integer> planMove = new ArrayList<>();

     ArrayList<String> copyInventory = getInventoryCopy();

     HashMap<Integer, String> planInventoryCopy = (HashMap<Integer, String>)this.planInventory.clone();

     HashMap<String, Integer> nItemsCopy = (HashMap<String, Integer>)this.nItems.clone();

     ArrayList<Integer> ignoreValues = new ArrayList<>();

     for (int i = 0; i < this.planInventory.size(); i++) {
       int value = ((Integer)this.planInventory.keySet().toArray()[i]).intValue();

       if (((String)copyInventory.get(value)).equals(planInventoryCopy.get(Integer.valueOf(value)))) {

         ignoreValues.add(Integer.valueOf(value));

         nItemsCopy.put(planInventoryCopy.get(Integer.valueOf(value)), Integer.valueOf(((Integer)nItemsCopy.get(planInventoryCopy.get(Integer.valueOf(value)))).intValue() - 1));

         if (((Integer)nItemsCopy.get(planInventoryCopy.get(Integer.valueOf(value)))).intValue() == 0) {
           nItemsCopy.remove(planInventoryCopy.get(Integer.valueOf(value)));
         }
         planInventoryCopy.remove(Integer.valueOf(value));
       }
     }
     String pickedItem = null;

     for (int j = 0; j < copyInventory.size(); j++) {

       if (!ignoreValues.contains(Integer.valueOf(j))) {

         String itemCheck = copyInventory.get(j);

         Optional<Map.Entry<Integer, String>> momentAim = planInventoryCopy.entrySet().stream().filter(x -> ((String)x.getValue()).equals(itemCheck)).findFirst();

         if (momentAim.isPresent()) {

           if (pickedItem == null) {
             planMove.add(Integer.valueOf(j));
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
           copyInventory.set(j, copyInventory.get(aimKey));
           copyInventory.set(aimKey, itemCheck);

           if (!((String)copyInventory.get(aimKey)).equals("minecraft:air0")) {

             if (j >= copyInventory.size()) {
               continue;
             }

             pickedItem = copyInventory.get(j);
             j--;
           } else {

             pickedItem = null;
           }

           planInventoryCopy.remove(Integer.valueOf(aimKey));
           continue;
         }
         if (pickedItem != null) {

           planMove.add(Integer.valueOf(j));
           copyInventory.set(j, pickedItem);

           pickedItem = null;
         }
       }

       continue;
     }
     if (planMove.size() != 0 && ((Integer)planMove.get(planMove.size() - 1)).equals(planMove.get(planMove.size() - 2))) {
       planMove.remove(planMove.size() - 1);
     }

     if (((Boolean)this.debugMode.getValue()).booleanValue())
     {
       for (Iterator<Integer> iterator = planMove.iterator(); iterator.hasNext(); ) { int valuePath = ((Integer)iterator.next()).intValue();
         MessageBus.printDebug(Integer.toString(valuePath), Boolean.valueOf(false)); }

     }

     return planMove;
   }

   private ArrayList<String> getInventoryCopy() {
     ArrayList<String> output = new ArrayList<>();
     for (ItemStack i : mc.field_71439_g.field_71071_by.field_70462_a) {
       output.add(((ResourceLocation)Objects.<ResourceLocation>requireNonNull(i.func_77973_b().getRegistryName())).toString() + i.func_77960_j());
     }
     return output;
   }
 }
