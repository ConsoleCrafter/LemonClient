package com.lemonclient.client.module.modules.combat;

 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.world.combat.CrystalUtil;
 import java.util.ArrayList;
 import java.util.Iterator;
 import java.util.List;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.item.EntityEnderCrystal;
 import net.minecraft.item.ItemStack;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketEntityAction;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.util.math.Vec3i;
 import net.minecraftforge.client.event.InputUpdateEvent;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.EnumHand;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.init.MobEffects;
 import net.minecraft.init.Blocks;
 import net.minecraft.block.BlockObsidian;
 import net.minecraft.block.BlockEnderChest;
 import java.util.Arrays;
 import com.lemonclient.api.util.player.PlayerUtil;

 @Declaration(name = "Surround", category = Category.Combat)
 public class Surround extends Module {
   ModeSetting time;
   BooleanSetting once;
   BooleanSetting echest;
   BooleanSetting floor;
   IntegerSetting delay;
   IntegerSetting range;
   IntegerSetting bpt;
   BooleanSetting rotate;
   BooleanSetting packet;
   BooleanSetting swing;
   BooleanSetting packetSwitch;
   BooleanSetting check;
   BooleanSetting forceBase;
   BooleanSetting hit;

   public Surround() { this.time = registerMode("Time Mode", Arrays.asList(new String[] { "Tick", "onUpdate", "Fast" }), "Tick");
     this.once = registerBoolean("Once", true);
     this.echest = registerBoolean("Ender Chest", true);
     this.floor = registerBoolean("Floor", true);
     this.delay = registerInteger("Delay", 0, 0, 20);
     this.range = registerInteger("Range", 5, 0, 10);
     this.bpt = registerInteger("BlocksPerTick", 4, 0, 20);
     this.rotate = registerBoolean("Rotate", false);
     this.packet = registerBoolean("Packet Place", false);
     this.swing = registerBoolean("Swing", false);
     this.packetSwitch = registerBoolean("Packet Switch", true);
     this.check = registerBoolean("Switch Check", true);
     this.forceBase = registerBoolean("Force Base", false);
     this.hit = registerBoolean("Hit", true);
     this.packetBreak = registerBoolean("Packet Break", false);
     this.antiWeakness = registerBoolean("Anti Weakness", true);
     this.packetswitch = registerBoolean("Silent Switch", true);
     this.crystals = new ArrayList<>();
     this.surround = new ArrayList<>();
     this.hasEntity = new ArrayList<>();
     this.posList = new ArrayList<>();
     this.floorPos = new ArrayList<>();

     this.sides = new BlockPos[] { new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, -1), new BlockPos(0, 0, 1) };

     this.neighbour = new BlockPos[] { new BlockPos(0, -1, 0), new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, -1), new BlockPos(0, 0, 1), new BlockPos(0, 1, 0) };

     this.inputUpdateEventListener = new Listener<>(event -> { if (event.getMovementInput() instanceof net.minecraft.util.MovementInputFromOptions) { if ((event.getMovementInput()).field_78901_c) disable();  if ((event.getMovementInput()).field_187255_c || (event.getMovementInput()).field_187256_d || (event.getMovementInput()).field_187257_e || (event.getMovementInput()).field_187258_f) { double posY = mc.field_71439_g.field_70163_u - this.y; if (posY * posY > 0.25D) disable();  }  }  }); }
   BooleanSetting packetBreak;
   BooleanSetting antiWeakness;
   BooleanSetting packetswitch;
   List<EntityEnderCrystal> crystals; List<BlockPos> surround; List<BlockPos> hasEntity; List<BlockPos> posList; List<BlockPos> floorPos; int placed; int waited; int slot; double y; BlockPos[] sides; BlockPos[] neighbour; @EventHandler
   private final Listener<InputUpdateEvent> inputUpdateEventListener; public void onEnable() { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) {
       disable();
       return;
     }
     this.y = mc.field_71439_g.field_70163_u; } public void onUpdate() { if (((String)this.time.getValue()).equals("onUpdate"))
       doSurround();  } public void onTick() { if (((String)this.time.getValue()).equals("Tick"))
       doSurround();  } public void fast() { if (((String)this.time.getValue()).equals("Fast"))
       doSurround();  } private void doSurround() { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) {
       disable();
       return;
     }
     this.slot = BurrowUtil.findHotbarBlock(BlockObsidian.class);
     if (this.slot == -1 && ((Boolean)this.echest.getValue()).booleanValue()) this.slot = BurrowUtil.findHotbarBlock(BlockEnderChest.class);
     if (this.slot == -1)
       return;  if (this.waited++ < ((Integer)this.delay.getValue()).intValue())
       return;
     this.waited = this.placed = 0;
     calc();
     if (((Boolean)this.hit.getValue()).booleanValue() && !this.crystals.isEmpty()) {
       Iterator<EntityEnderCrystal> iterator = this.crystals.iterator(); if (iterator.hasNext()) { EntityEnderCrystal enderCrystal = iterator.next(); breakCrystal((Entity)enderCrystal); }
     }
     if (((Boolean)this.floor.getValue()).booleanValue()) for (BlockPos pos : this.floorPos) this.surround.add(pos.func_177977_b());
     if (this.surround.isEmpty())
       return;  for (BlockPos pos : this.surround) {
       if (this.placed >= ((Integer)this.bpt.getValue()).intValue())
         break;  if (!mc.field_71441_e.func_175623_d(pos) && mc.field_71441_e.func_180495_p(pos).func_177230_c() != Blocks.field_150480_ab && !(mc.field_71441_e.func_180495_p(pos).func_177230_c() instanceof net.minecraft.block.BlockLiquid))
         continue;
       EnumFacing face = BurrowUtil.getFirstFacing(pos);
       if (face == null || ((Boolean)this.forceBase.getValue()).booleanValue()) {
         boolean canPlace = false;
         for (BlockPos side : this.neighbour) {
           BlockPos blockPos = pos.func_177971_a((Vec3i)side);
           if (!intersectsWithEntity(blockPos) &&
             BlockUtil.hasNeighbour(blockPos)) {
             placeBlock(blockPos, BurrowUtil.getFirstFacing(blockPos));
             canPlace = true;
             break;
           }
         }
         if (!canPlace)
           continue;  face = BurrowUtil.getFirstFacing(pos);
       }
       placeBlock(pos, face);
     }
     if (((Boolean)this.once.getValue()).booleanValue())
       disable();  }

   private void breakCrystal(Entity crystal) {
     if (crystal == null)
       return;  int oldSlot = mc.field_71439_g.field_71071_by.field_70461_c;
     if (((Boolean)this.antiWeakness.getValue()).booleanValue() && mc.field_71439_g.func_70644_a(MobEffects.field_76437_t)) {
       int newSlot = -1;
       for (int i = 0; i < 9; i++) {
         ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(i);
         if (stack != ItemStack.field_190927_a) {
           if (stack.func_77973_b() instanceof net.minecraft.item.ItemSword) {
             newSlot = i; break;
           }
           if (stack.func_77973_b() instanceof net.minecraft.item.ItemTool) {
             newSlot = i;
           }
         }
       }
       if (newSlot != -1)
         switchTo(newSlot);
     }
     if (!((Boolean)this.packetBreak.getValue()).booleanValue()) { CrystalUtil.breakCrystal(crystal, ((Boolean)this.swing.getValue()).booleanValue()); }
     else { CrystalUtil.breakCrystalPacket(crystal, ((Boolean)this.swing.getValue()).booleanValue()); }
      if (((Boolean)this.packetswitch.getValue()).booleanValue()) {
       switchTo(oldSlot);
     }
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

   private void placeBlock(BlockPos pos, EnumFacing side) {
     if (this.placed >= ((Integer)this.bpt.getValue()).intValue())
       return;  if (intersectsWithEntity(pos))
       return;  if (side == null)
       return;  BlockPos neighbour = pos.func_177972_a(side);
     EnumFacing opposite = side.func_176734_d();

     Vec3d hitVec = (new Vec3d((Vec3i)neighbour)).func_72441_c(0.5D, 0.5D, 0.5D).func_178787_e((new Vec3d(opposite.func_176730_m())).func_186678_a(0.5D));

     if ((BlockUtil.blackList.contains(mc.field_71441_e.func_180495_p(neighbour).func_177230_c()) || BlockUtil.shulkerList.contains(mc.field_71441_e.func_180495_p(neighbour).func_177230_c())) && !mc.field_71439_g.func_70093_af()) {
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.START_SNEAKING));
       mc.field_71439_g.func_70095_a(true);
     }

     if (((Boolean)this.rotate.getValue()).booleanValue()) {
       BurrowUtil.faceVector(hitVec, true);
     }

     int oldslot = mc.field_71439_g.field_71071_by.field_70461_c;
     switchTo(this.slot);
     BurrowUtil.rightClickBlock(neighbour, hitVec, EnumHand.MAIN_HAND, opposite, ((Boolean)this.packet.getValue()).booleanValue(), ((Boolean)this.swing.getValue()).booleanValue());
     switchTo(oldslot);
     this.placed++;
   }

   private void calc() {
     this.crystals = new ArrayList<>();
     this.surround = new ArrayList<>();
     this.hasEntity = new ArrayList<>();
     this.posList = new ArrayList<>();
     this.floorPos = new ArrayList<>();
     BlockPos playerPos = PlayerUtil.getPlayerPos();
     playerPos = new BlockPos(playerPos.field_177962_a, playerPos.field_177960_b + 0.55D, playerPos.field_177961_c);
     addPos(playerPos);
     if (!this.hasEntity.isEmpty()) entityCalc();
   }

   private void entityCalc() {
     this.posList = new ArrayList<>();
     this.posList.addAll(this.hasEntity);
     this.hasEntity = new ArrayList<>();
     for (BlockPos pos : this.posList) addPos(pos);
     this.hasEntity.removeIf(blockPos -> (blockPos == null || this.floorPos.contains(blockPos) || mc.field_71439_g.func_174818_b(blockPos) > (((Integer)this.range.getValue()).intValue() * ((Integer)this.range.getValue()).intValue())));
     this.surround.removeIf(blockPos -> (blockPos == null || mc.field_71439_g.func_174818_b(blockPos) > (((Integer)this.range.getValue()).intValue() * ((Integer)this.range.getValue()).intValue())));
     if (!this.hasEntity.isEmpty()) entityCalc();
   }

   private void addPos(BlockPos pos) {
     if (this.floorPos.contains(pos))
       return;  for (BlockPos side : this.sides) {
       BlockPos blockPos = pos.func_177971_a((Vec3i)side);
       if (intersectsWithEntity(blockPos)) { this.hasEntity.add(blockPos); }
       else { this.surround.add(blockPos); }

     }  this.floorPos.add(pos);
   }

   private boolean intersectsWithEntity(BlockPos pos) {
     for (Entity entity : mc.field_71441_e.field_72996_f) {
       if (!(entity instanceof net.minecraft.entity.item.EntityItem) && (
         new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ())) {
         if (entity instanceof EntityEnderCrystal) { this.crystals.add((EntityEnderCrystal)entity); continue; }
          if (entity instanceof net.minecraft.entity.player.EntityPlayer) return true;
       }
     }
     return false;
   }
 }
