package com.lemonclient.client.module.modules.qwq;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.misc.Timing;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.ArrayList;
 import java.util.List;
 import net.minecraft.block.BlockObsidian;
 import net.minecraft.block.BlockTNT;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.init.Blocks;
 import net.minecraft.init.Items;
 import net.minecraft.item.ItemStack;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3i;

 @Declaration(name = "TNTAura", category = Category.qwq)
 public class TNTAura extends Module {
   IntegerSetting delay = registerInteger("Delay", 100, 0, 2000);
   IntegerSetting range = registerInteger("Range", 5, 0, 10);
   BooleanSetting rotate = registerBoolean("Rotate", false);
   BooleanSetting packet = registerBoolean("Packet Place", false);
   BooleanSetting swing = registerBoolean("Swing", false);
   BooleanSetting packetSwitch = registerBoolean("Packet Switch", false);
   BooleanSetting check = registerBoolean("Switch Check", true);
   BooleanSetting trap = registerBoolean("Trap", false);
   BooleanSetting doubleTnt = registerBoolean("Double", false);
   IntegerSetting maxTarget = registerInteger("Max Target", 1, 1, 10);
   IntegerSetting blocksPerTick = registerInteger("Blocks Per Tick", 8, 1, 20);
   DoubleSetting maxSpeed = registerDouble("Max Target Speed", 10.0D, 0.0D, 50.0D);
   int placed;
   Timing timer = new Timing();
   List<EntityPlayer> list = new ArrayList<>();

   BlockPos[] sides = new BlockPos[] { new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, -1), new BlockPos(0, 0, 1) };

   BlockPos[] high = new BlockPos[] { new BlockPos(0, 1, 0), new BlockPos(0, 2, 0), new BlockPos(0, 3, 0) };

   private void switchTo(int slot) {
     if (slot > -1 && slot < 9 && (
       !((Boolean)this.check.getValue()).booleanValue() || mc.field_71439_g.field_71071_by.field_70461_c != slot)) {
       if (((Boolean)this.packetSwitch.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); }
       else
       { mc.field_71439_g.field_71071_by.field_70461_c = slot;
         mc.field_71442_b.func_78765_e(); }

     }
   }

   public void onEnable() {
     this.placed = 0;
     this.timer.reset();
     this.list = new ArrayList<>();
   }

   public void fast() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) {
       return;
     }
     int tnt = BurrowUtil.findHotbarBlock(BlockTNT.class);
     int flint = BurrowUtil.findHotbarBlock(Items.field_151033_d.getClass());
     if (tnt == -1 || flint == -1)
       return;  List<EntityPlayer> targetList = PlayerUtil.getNearPlayers(((Integer)this.range.getValue()).intValue(), ((Integer)this.maxTarget.getValue()).intValue());
     if (targetList.isEmpty())
       return;  List<EntityPlayer> targets = new ArrayList<>();
     for (EntityPlayer entityPlayer : targetList) {
       if (!this.list.contains(entityPlayer)) targets.add(entityPlayer);
     }
     if (targets.isEmpty()) {
       this.list.clear();
       targets.addAll(targetList);
     }
     int count = targetList.size();

     if (!this.timer.passedMs((((Integer)this.delay.getValue()).intValue() / count)))
       return;  this.timer.reset();
     this.placed = 0;

     for (EntityPlayer target : targetList) {
       AutoEz.INSTANCE.addTargetedPlayer(target.func_70005_c_());
       this.list.add(target);
       BlockPos pos = EntityUtil.getPlayerPos(target);
       BlockPos tntPos = pos.func_177981_b(2);
       if (mc.field_71439_g.func_70032_d((Entity)target) > ((Integer)this.range.getValue()).intValue() || LemonClient.speedUtil.getPlayerSpeed(target) > ((Double)this.maxSpeed.getValue()).doubleValue() || !BlockUtil.isAir(pos.func_177984_a())) {
         return;
       }
       int obsi = BurrowUtil.findHotbarBlock(BlockObsidian.class), oldSlot = mc.field_71439_g.field_71071_by.field_70461_c;
       if (obsi != -1) {
         List<BlockPos> trap = new ArrayList<>();
         for (BlockPos side : this.sides) {
           for (BlockPos high : this.high) {
             if (((Boolean)this.doubleTnt.getValue()).booleanValue() || high.func_177956_o() != 3) {
               BlockPos blockPos = pos.func_177971_a((Vec3i)side).func_177971_a((Vec3i)high);
               if (!intersectsWithEntity(blockPos) && BlockUtil.isAir(blockPos)) trap.add(blockPos);
             }
           }
         }  if (((Boolean)this.trap.getValue()).booleanValue()) {
           BlockPos north = tntPos.func_177978_c();
           trap.add(north.func_177984_a());
           trap.add(north.func_177981_b(2));
           trap.add(tntPos.func_177981_b(2));
         }
         switchTo(obsi);
         for (BlockPos trapPos : trap) {
           ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(obsi);
           if (this.placed >= ((Integer)this.blocksPerTick.getValue()).intValue() || stack == ItemStack.field_190927_a) {
             switchTo(oldSlot);
             return;
           }
           if (BlockUtil.isAir(trapPos)) {
             BurrowUtil.placeBlock(trapPos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
             this.placed++;
           }
         }
         switchTo(oldSlot);
       } else {
         return;
       }  boolean can = canPlace(tntPos), canDouble = canPlace(tntPos.func_177984_a());
       if (!can)
         return;  switchTo(tnt);
       BurrowUtil.placeBlock(tntPos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
       if (((Boolean)this.doubleTnt.getValue()).booleanValue() && canDouble) BurrowUtil.placeBlock(tntPos.func_177984_a(), EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());

       switchTo(flint);
       EnumFacing facing = EnumFacing.DOWN;
       mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerTryUseItemOnBlock(tntPos, facing, EnumHand.MAIN_HAND, 0.0F, 0.0F, 0.0F));
       if (((Boolean)this.doubleTnt.getValue()).booleanValue() && canDouble) mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerTryUseItemOnBlock(tntPos.func_177984_a(), facing, EnumHand.MAIN_HAND, 0.0F, 0.0F, 0.0F));

       switchTo(oldSlot);
     }
   }

   private boolean canPlace(BlockPos pos) {
     return ((BlockUtil.hasNeighbour(pos) && BlockUtil.isAir(pos)) || mc.field_71441_e.func_180495_p(pos).func_177230_c() == Blocks.field_150335_W);
   }

   private boolean intersectsWithEntity(BlockPos pos) {
     for (Entity entity : mc.field_71441_e.field_72996_f) {
       if (!(entity instanceof net.minecraft.entity.item.EntityItem) && (
         new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ()))
         return true;
     }
     return false;
   }
 }
