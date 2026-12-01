package com.lemonclient.client.module.modules.misc;

 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.Arrays;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.item.Item;
 import net.minecraft.item.ItemStack;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.util.EnumHand;

 @Declaration(name = "AutoNametag", category = Category.Misc)
 public class AutoNametag
   extends Module
 {
   ModeSetting modeSetting = registerMode("Mode", Arrays.asList(new String[] { "Any", "Wither" }), "Wither");
   DoubleSetting range = registerDouble("Range", 3.5D, 0.0D, 10.0D);
   BooleanSetting packetSwitch = registerBoolean("Packet Switch", true);
   BooleanSetting check = registerBoolean("Switch Check", true);
   BooleanSetting disable = registerBoolean("Auto Disable", true);

   private String currentName = "";
   private int currentSlot = -1;

   public void onUpdate() {
     findNameTags();
     useNameTag();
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

   private void useNameTag() {
     int originalSlot = mc.field_71439_g.field_71071_by.field_70461_c;
     for (Entity w : mc.field_71441_e.func_72910_y()) {
       switch ((String)this.modeSetting.getValue()) {
         case "Wither":
           if (w instanceof net.minecraft.entity.boss.EntityWither && !w.func_145748_c_().func_150260_c().equals(this.currentName) &&
             mc.field_71439_g.func_70032_d(w) <= ((Double)this.range.getValue()).doubleValue()) {
             int oldslot = mc.field_71439_g.field_71071_by.field_70461_c;
             selectNameTags();
             mc.field_71442_b.func_187097_a((EntityPlayer)mc.field_71439_g, w, EnumHand.MAIN_HAND);
             switchTo(oldslot);
           }

         case "Any":
           if ((w instanceof net.minecraft.entity.monster.EntityMob || w instanceof net.minecraft.entity.passive.EntityAnimal) && !w.func_145748_c_().func_150260_c().equals(this.currentName) &&
             mc.field_71439_g.func_70032_d(w) <= ((Double)this.range.getValue()).doubleValue()) {
             int oldslot = mc.field_71439_g.field_71071_by.field_70461_c;
             selectNameTags();
             mc.field_71442_b.func_187097_a((EntityPlayer)mc.field_71439_g, w, EnumHand.MAIN_HAND);
             switchTo(oldslot);
           }
       }

     }
     mc.field_71439_g.field_71071_by.field_70461_c = originalSlot;
   }

   private void selectNameTags() {
     if (this.currentSlot == -1 || !isNametag(this.currentSlot)) {
       if (((Boolean)this.disable.getValue()).booleanValue()) disable();

       return;
     }
     switchTo(this.currentSlot);
   }

   private void findNameTags() {
     for (int i = 0; i < 9; i++) {
       ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(i);
       if (stack != ItemStack.field_190927_a && !(stack.func_77973_b() instanceof net.minecraft.item.ItemBlock) &&
         isNametag(i)) {
         this.currentName = stack.func_82833_r();
         this.currentSlot = i;
       }
     }
   }

   private boolean isNametag(int i) {
     ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(i);
     Item tag = stack.func_77973_b();
     return (tag instanceof net.minecraft.item.ItemNameTag && !stack.func_82833_r().equals("Name Tag"));
   }
 }
