package com.lemonclient.client.module.modules.dev;

 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import java.util.List;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketEntityAction;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3d;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.event.events.DeathEvent;
 import me.zero.alpine.listener.Listener;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.util.math.Vec3i;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.EnumHand;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.play.client.CPacketAnimation;
 import net.minecraft.item.ItemBlock;
 import net.minecraft.inventory.ClickType;
 import net.minecraft.entity.EntityLivingBase;
 import java.util.Comparator;
 import java.util.ArrayList;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.player.InventoryUtil;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.client.module.modules.gui.ColorMain;

 @Declaration(name = "AutoShulker", category = Category.Dev)
 public class AutoShulker extends Module {
   BooleanSetting once;
   IntegerSetting counts;
   BooleanSetting disable;
   DoubleSetting range;
   DoubleSetting yRange;
   DoubleSetting targetRange;
   IntegerSetting tickDelay;
   BooleanSetting inventory;
   IntegerSetting Slot;
   BooleanSetting packetPlace;
   BooleanSetting placeSwing;
   BooleanSetting packetSwing;
   BooleanSetting packetSwitch;
   private int delayTimeTicks;
   BlockPos playerPos;
   ShulkerPos blockAim;
   List<BlockPos> list;
   int slot;
   boolean swapped;
   @EventHandler
   private final Listener<DeathEvent> deathEventListener;

   public AutoShulker() { this.once = registerBoolean("Once", false);
     this.counts = registerInteger("EmptySlots", 6, 1, 36, () -> Boolean.valueOf(!((Boolean)this.once.getValue()).booleanValue()));
     this.disable = registerBoolean("Disable After Death", true, () -> Boolean.valueOf(!((Boolean)this.once.getValue()).booleanValue()));
     this.range = registerDouble("Range", 5.0D, 0.0D, 10.0D);
     this.yRange = registerDouble("YRange", 5.0D, 0.0D, 10.0D);
     this.targetRange = registerDouble("Target Range", 8.0D, 0.0D, 16.0D);
     this.tickDelay = registerInteger("Tick Delay", 5, 0, 10);
     this.inventory = registerBoolean("Inventory", true);
     this.Slot = registerInteger("Slot", 1, 1, 9);
     this.packetPlace = registerBoolean("Packet Place", true);
     this.placeSwing = registerBoolean("Place Swing", true);
     this.packetSwing = registerBoolean("Packet Swing", true);
     this.packetSwitch = registerBoolean("Packet Switch", true);

     this.list = new ArrayList<>();

     this.swapped = false;

     this.deathEventListener = new Listener<>(event -> { if (event.player == mc.field_71439_g && ((Boolean)this.disable.getValue()).booleanValue()) disable();  }); }
   private void switchTo(int slot, Runnable runnable) { int oldslot = mc.field_71439_g.field_71071_by.field_70461_c; if (slot < 0 || slot == oldslot) { runnable.run(); return; }  if (slot < 9) { boolean packetSwitch = ((Boolean)this.packetSwitch.getValue()).booleanValue(); if (packetSwitch) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); } else { mc.field_71439_g.field_71071_by.field_70461_c = slot; }  runnable.run(); if (packetSwitch) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(oldslot)); } else { mc.field_71439_g.field_71071_by.field_70461_c = oldslot; }  }  }
   private int getShulkerSlot() { for (int i = 0; i < mc.field_71439_g.field_71071_by.field_70462_a.size(); i++) { if (mc.field_71439_g.field_71071_by.func_70301_a(i).func_77973_b() instanceof ItemBlock && ((ItemBlock)mc.field_71439_g.field_71071_by.func_70301_a(i).func_77973_b()).func_179223_d() instanceof net.minecraft.block.BlockShulkerBox) return i;  }  return -1; }
   private boolean isPos2(BlockPos pos1, BlockPos pos2) { if (pos1 == null || pos2 == null) return false;  return (pos1.field_177962_a == pos2.field_177962_a && pos1.field_177960_b == pos2.field_177960_b && pos1.field_177961_c == pos2.field_177961_c); }
   private void initValues() { List<BlockPos> blocks = EntityUtil.getSphere(PlayerUtil.getEyesPos(), Double.valueOf(((Double)this.range.getValue()).doubleValue() + 1.0D), Double.valueOf(((Double)this.yRange.getValue()).doubleValue() + 1.0D), false, true, 0); blocks.removeIf(p -> (ColorMain.INSTANCE.breakList.contains(p) || this.list.contains(p))); List<ShulkerPos> posList = new ArrayList<>(); blocks.forEach(pos -> { EnumFacing facing = getFacing(pos); if (facing == null) return;  BlockPos neighbour = pos.func_177972_a(facing); EnumFacing opposite = facing.func_176734_d(); Vec3d hitVec = (new Vec3d((Vec3i)neighbour)).func_72441_c(0.5D, 0.5D, 0.5D).func_178787_e((new Vec3d(opposite.func_176730_m())).func_186678_a(0.5D)); if (inRange(hitVec)) posList.add(new ShulkerPos(pos, facing, neighbour, opposite, hitVec));  }); EntityPlayer target = PlayerUtil.getNearestPlayer(12.0D); if (target == null) { this.blockAim = posList.stream().min(Comparator.comparing(p -> Double.valueOf(p.getRange((EntityPlayer)mc.field_71439_g)))).orElse(null); } else { this.blockAim = posList.stream().max(Comparator.comparing(p -> Double.valueOf(getWeight(p, target)))).orElse(null); }  if (this.blockAim == null) return;  this.list.add(this.blockAim.pos); }
   private double getWeight(ShulkerPos pos, EntityPlayer target) { double range = pos.getRange(target); if (range >= ((Double)this.targetRange.getValue()).doubleValue()) { int y = 256 - pos.pos.func_177956_o(); range += (y * 100); }  return range; }
   private boolean intersectsWithEntity(BlockPos pos) { for (Entity entity : mc.field_71441_e.field_72996_f) { if (!(entity instanceof net.minecraft.entity.item.EntityItem) && (new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ())) return true;  }  return false; }
   private EnumFacing getFacing(BlockPos pos) { if (intersectsWithEntity(pos) || (!BlockUtil.canReplace(pos) && !(BlockUtil.getBlock(pos) instanceof net.minecraft.block.BlockShulkerBox))) return null;  EnumFacing[] arrayOfEnumFacing; int i; byte b; for (arrayOfEnumFacing = EnumFacing.field_82609_l, i = arrayOfEnumFacing.length, b = 0; b < i; ) { EnumFacing facing = arrayOfEnumFacing[b]; if (!BlockUtil.canBeClicked(pos.func_177972_a(facing)) || !BlockUtil.airBlocks.contains(mc.field_71441_e.func_180495_p(pos.func_177967_a(facing, -1)).func_177230_c())) { b++; continue; }  return facing; }  return null; }
   private boolean inRange(Vec3d vec) { double x = vec.field_72450_a - mc.field_71439_g.field_70165_t; double z = vec.field_72449_c - mc.field_71439_g.field_70161_v; double y = vec.field_72448_b - (PlayerUtil.getEyesPos()).field_177960_b; double add = Math.sqrt(y * y) / 2.0D; return (x * x + z * z <= (((Double)this.range.getValue()).doubleValue() - add) * (((Double)this.range.getValue()).doubleValue() - add) && y * y <= ((Double)this.yRange.getValue()).doubleValue() * ((Double)this.yRange.getValue()).doubleValue()); }
   private boolean inRange(BlockPos pos) { double x = pos.field_177962_a + 0.5D - mc.field_71439_g.field_70165_t; double z = pos.field_177961_c + 0.5D - mc.field_71439_g.field_70161_v; double y = pos.field_177960_b + 0.5D - (PlayerUtil.getEyesPos()).field_177960_b; double add = Math.sqrt(y * y) / 2.0D; return (x * x + z * z <= (((Double)this.range.getValue()).doubleValue() - add) * (((Double)this.range.getValue()).doubleValue() - add) && y * y <= ((Double)this.yRange.getValue()).doubleValue() * ((Double)this.yRange.getValue()).doubleValue()); } public void onUpdate() { if (mc.field_71439_g == null) return;  if (mc.field_71462_r instanceof net.minecraft.client.gui.inventory.GuiShulkerBox) { this.blockAim = null; return; }  if (this.delayTimeTicks < ((Integer)this.tickDelay.getValue()).intValue()) { this.delayTimeTicks++; return; }  this.delayTimeTicks = 0; if ((this.slot = getShulkerSlot()) == -1) return;  if (((Boolean)this.once.getValue()).booleanValue() || InventoryUtil.getEmptyCounts() >= ((Integer)this.counts.getValue()).intValue()) { if (this.blockAim == null) initValues();  } else { checkPos(); }  if (this.blockAim != null) { if (!inRange(this.blockAim.pos)) { this.blockAim = null; return; }  } else { if (((Boolean)this.once.getValue()).booleanValue()) disable();  return; }  if (this.slot > 8 && !this.swapped) { if (!((Boolean)this.inventory.getValue()).booleanValue()) return;  mc.field_71442_b.func_187098_a(0, this.slot, 0, ClickType.SWAP, (EntityPlayer)mc.field_71439_g); mc.field_71442_b.func_187098_a(0, ((Integer)this.Slot.getValue()).intValue() + 35, 0, ClickType.SWAP, (EntityPlayer)mc.field_71439_g); mc.field_71442_b.func_187098_a(0, this.slot, 0, ClickType.SWAP, (EntityPlayer)mc.field_71439_g); mc.field_71442_b.func_78765_e(); this.swapped = true; if (((Integer)this.tickDelay.getValue()).intValue() != 0) return;  }  if (BlockUtil.isAir(this.blockAim.pos) || BlockUtil.canReplace(this.blockAim.pos)) { switchTo(this.slot, () -> { boolean sneak = false; if (BlockUtil.blackList.contains(mc.field_71441_e.func_180495_p(this.blockAim.neighbour).func_177230_c()) && !mc.field_71439_g.func_70093_af()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.START_SNEAKING)); sneak = true; }  BurrowUtil.rightClickBlock(this.blockAim.neighbour, this.blockAim.vec, EnumHand.MAIN_HAND, this.blockAim.opposite, ((Boolean)this.packetPlace.getValue()).booleanValue()); if (sneak) mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.STOP_SNEAKING));  if (((Boolean)this.placeSwing.getValue()).booleanValue()) swing();  }); if (((Integer)this.tickDelay.getValue()).intValue() == 0) openBlock();  } else { openBlock(); }  } private void checkPos() { if (!isPos2(PlayerUtil.getPlayerPos(), this.playerPos)) { this.list = new ArrayList<>(); this.playerPos = PlayerUtil.getPlayerPos(); }  } private void swing() { if (((Boolean)this.packetSwing.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketAnimation(EnumHand.MAIN_HAND)); } else { mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND); }  } private void openBlock() { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketEntityAction((Entity)mc.field_71439_g, CPacketEntityAction.Action.STOP_SNEAKING)); EnumFacing side = EnumFacing.func_190914_a(this.blockAim.pos, (EntityLivingBase)mc.field_71439_g); BlockPos neighbour = this.blockAim.pos.func_177972_a(side); EnumFacing opposite = side.func_176734_d(); Vec3d hitVec = (new Vec3d((Vec3i)neighbour)).func_72441_c(0.5D, 0.5D, 0.5D).func_178787_e((new Vec3d(opposite.func_176730_m())).func_186678_a(0.5D)); mc.field_71442_b.func_187099_a(mc.field_71439_g, mc.field_71441_e, this.blockAim.pos, opposite, hitVec, EnumHand.MAIN_HAND); this.blockAim = null; if (((Boolean)this.once.getValue()).booleanValue()) disable();  } public void onEnable() { checkPos(); } static class ShulkerPos
   {
     BlockPos pos; EnumFacing facing; public ShulkerPos(BlockPos pos, EnumFacing facing, BlockPos neighbour, EnumFacing opposite, Vec3d vec3d) { this.pos = pos;
       this.facing = facing;
       this.neighbour = neighbour;
       this.opposite = opposite;
       this.vec = vec3d; }
      Vec3d vec; BlockPos neighbour; EnumFacing opposite;
     public double getRange(EntityPlayer player) {
       return player.func_70011_f(this.pos.field_177962_a + 0.5D, this.pos.field_177960_b + 0.5D, this.pos.field_177961_c + 0.5D);
     }
   }
 }
