package com.lemonclient.client.module.modules.combat;

 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.world.HoleUtil;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.modules.dev.PistonAura;
 import java.util.ArrayList;
 import java.util.Comparator;
 import java.util.List;
 import net.minecraft.block.BlockObsidian;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.init.Blocks;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3i;

 @Declaration(name = "BlockHead", category = Category.Combat)
 public class BlockHead extends Module {
   IntegerSetting delay = registerInteger("Delay", 0, 0, 20);
   DoubleSetting range = registerDouble("Range", 5.0D, 0.0D, 10.0D);
   IntegerSetting maxTarget = registerInteger("Max Target", 1, 1, 10);
   DoubleSetting maxSpeed = registerDouble("Max Target Speed", 10.0D, 0.0D, 50.0D);
   IntegerSetting bpt = registerInteger("BlocksPerTick", 4, 0, 20);
   BooleanSetting rotate = registerBoolean("Rotate", false);
   BooleanSetting packet = registerBoolean("Packet Place", false);
   BooleanSetting swing = registerBoolean("Swing", false);
   BooleanSetting packetSwitch = registerBoolean("Packet Switch", true);
   BooleanSetting check = registerBoolean("Switch Check", true);
   BooleanSetting pause = registerBoolean("BedrockHole", true); int ob;

   public static boolean isPlayerInHole(EntityPlayer target) {
     BlockPos blockPos = getLocalPlayerPosFloored(target);
     HoleUtil.HoleInfo holeInfo = HoleUtil.isHole(blockPos, true, true, false);
     HoleUtil.HoleType holeType = holeInfo.getType();
     return (holeType == HoleUtil.HoleType.SINGLE);
   }
   int waited; int placed;

   private void switchTo(int slot) {
     if (slot > -1 && slot < 9 && (
       !((Boolean)this.check.getValue()).booleanValue() || mc.field_71439_g.field_71071_by.field_70461_c != slot)) {
       if (((Boolean)this.packetSwitch.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); }
       else
       { mc.field_71439_g.field_71071_by.field_70461_c = slot;
         mc.field_71442_b.func_78765_e(); }

     }
   }

   public static BlockPos getLocalPlayerPosFloored(EntityPlayer target) {
     return new BlockPos(target.func_174791_d());
   }

   BlockPos[] block = new BlockPos[] { new BlockPos(0, 0, 0), new BlockPos(0, 1, 0) };

   BlockPos[] sides = new BlockPos[] { new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, -1), new BlockPos(0, 0, 1) };

   private boolean intersectsWithEntity(BlockPos pos) {
     for (Entity entity : mc.field_71441_e.field_72996_f) {
       if (!(entity instanceof net.minecraft.entity.item.EntityItem) &&
         !(entity instanceof net.minecraft.entity.item.EntityArmorStand) && (
         new AxisAlignedBB(pos)).func_72326_a(entity.func_174813_aQ()))
         return true;
     }
     return false;
   }

   public void onUpdate() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L)
       return;  this.placed = 0;
     if (this.waited++ < ((Integer)this.delay.getValue()).intValue())
       return;
     this.waited = 0;
     this.ob = BurrowUtil.findHotbarBlock(BlockObsidian.class);
     if (this.ob == -1)
       return;  int oldSlot = mc.field_71439_g.field_71071_by.field_70461_c;
     for (EntityPlayer target : PlayerUtil.getNearPlayers(((Double)this.range.getValue()).doubleValue(), ((Integer)this.maxTarget.getValue()).intValue())) {
       if (target == null || EntityUtil.isDead((Entity)target) ||
         LemonClient.speedUtil.getPlayerSpeed(target) > ((Double)this.maxSpeed.getValue()).doubleValue() ||
         !isPlayerInHole(target))
         continue;  BlockPos pos = new BlockPos(target.field_70165_t, target.field_70163_u + 0.5D, target.field_70161_v);

       int bedrock = 0;
       for (BlockPos side : this.sides) {
         if (mc.field_71441_e.func_180495_p(pos.func_177971_a((Vec3i)side)).func_177230_c() == Blocks.field_150357_h)
           bedrock++;
       }
       if (bedrock >= 4 && !((Boolean)this.pause.getValue()).booleanValue())
         continue;
       if (!mc.field_71441_e.func_175623_d(pos.func_177981_b(2)) ||
         intersectsWithEntity(pos.func_177981_b(2)))
         continue;
       if (BurrowUtil.getFirstFacing(pos.func_177981_b(2)) == null) {
         List<BlockPos> posList = new ArrayList<>(), list = new ArrayList<>();
         for (BlockPos blockPos1 : this.sides) {
           BlockPos crystalPos = pos.func_177971_a((Vec3i)blockPos1);
           if (!PistonAura.INSTANCE.canPistonCrystal(crystalPos, pos))
             posList.add(crystalPos);
           list.add(crystalPos);
         }
         if (posList.isEmpty()) {
           for (BlockPos blockPos1 : this.sides) {
             BlockPos crystalPos = pos.func_177971_a((Vec3i)blockPos1);
             if (!PistonAura.INSTANCE.canPistonCrystal(crystalPos.func_177984_a(), pos))
               posList.add(crystalPos);
             list.add(crystalPos);
           }
         }
         if (posList.isEmpty()) posList.addAll(list);
         BlockPos side = posList.stream().max(Comparator.comparing(PlayerUtil::getDistance)).orElse(null);
         if (side == null)
           continue;
         for (BlockPos add : this.block) {
           if (this.placed > ((Integer)this.bpt.getValue()).intValue())
             return;
           BlockPos obsi = side.func_177984_a().func_177971_a((Vec3i)add);
           if (!intersectsWithEntity(obsi) && BlockUtil.canReplace(obsi)) {
             switchTo(this.ob);
             BurrowUtil.placeBlock(obsi, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
             switchTo(oldSlot);
             this.placed++;
           }
         }
       }

       if (this.placed > ((Integer)this.bpt.getValue()).intValue())
         return;  switchTo(this.ob);
       BurrowUtil.placeBlock(pos.func_177981_b(2), EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
       switchTo(oldSlot);
       this.placed++;
     }
   }
 }
