package com.lemonclient.client.module.modules.combat;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.entity.player.EntityPlayer;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.event.events.PlayerMoveEvent;
 import net.minecraft.entity.Entity;
 import me.zero.alpine.listener.Listener;
 import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.world.World;
 import net.minecraft.util.math.Vec3i;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.network.play.client.CPacketUseEntity;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.play.client.CPacketAnimation;
 import net.minecraft.network.Packet;
 import net.minecraft.item.ItemStack;
 import net.minecraft.init.MobEffects;
 import net.minecraft.init.Blocks;
 import net.minecraft.block.BlockObsidian;
 import net.minecraft.block.BlockEnderChest;
 import java.util.stream.Collectors;
 import java.util.List;
 import java.util.Comparator;
 import java.util.Arrays;
 import java.util.ArrayList;
 import com.lemonclient.api.util.world.MotionUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.player.RotationUtil;

 @Declaration(name = "BurrowBypass", category = Category.Combat)
 public class BurrowBypass extends Module {
   BooleanSetting multiPlace;
   BooleanSetting tpCenter;
   BooleanSetting rotate;
   BooleanSetting packet;
   BooleanSetting swing;
   BooleanSetting strict;
   BooleanSetting raytrace;
   ModeSetting jumpMode;
   ModeSetting bypassMode;
   ModeSetting rubberBand;
   DoubleSetting offsetX;
   DoubleSetting offsetY;
   DoubleSetting offsetZ;
   BooleanSetting head;
   BooleanSetting breakCrystal;
   BooleanSetting onlyOnGround;
   BooleanSetting air;
   BooleanSetting antiWk;
   ModeSetting mode;
   BooleanSetting packetSwitch;
   BooleanSetting check;
   BooleanSetting testMode;
   BooleanSetting move;
   boolean moved;
   Vec3d[] offsets;
   @EventHandler
   private final Listener<PlayerMoveEvent> playerMoveListener;

   public BurrowBypass() { this.multiPlace = registerBoolean("MultiPlace", false);
     this.tpCenter = registerBoolean("TPCenter", false);
     this.rotate = registerBoolean("Rotate", true);
     this.packet = registerBoolean("Packet Place", true);
     this.swing = registerBoolean("Swing", true);
     this.strict = registerBoolean("Strict", true);
     this.raytrace = registerBoolean("RayTrace", true);
     this.jumpMode = registerMode("JumpMode", Arrays.asList(new String[] { "Normal", "Future", "Strict" }), "Normal");
     this.bypassMode = registerMode("Bypass", Arrays.asList(new String[] { "Normal", "Middle", "Test" }), "Normal");
     this.rubberBand = registerMode("RubberBand", Arrays.asList(new String[] { "Cn", "Strict", "Future", "FutureStrict", "Troll", "Void", "Auto", "Test", "Custom" }), "Cn");
     this.offsetX = registerDouble("OffsetX", -7.0D, -10.0D, 10.0D, () -> Boolean.valueOf(((String)this.rubberBand.getValue()).equals("Custom")));
     this.offsetY = registerDouble("OffsetY", -7.0D, -10.0D, 10.0D, () -> Boolean.valueOf(((String)this.rubberBand.getValue()).equals("Custom")));
     this.offsetZ = registerDouble("OffsetZ", -7.0D, -10.0D, 10.0D, () -> Boolean.valueOf(((String)this.rubberBand.getValue()).equals("Custom")));
     this.head = registerBoolean("Head", true);
     this.breakCrystal = registerBoolean("BreakCrystal", true);
     this.onlyOnGround = registerBoolean("OnGround Only", true);
     this.air = registerBoolean("NotAir", true);
     this.antiWk = registerBoolean("AntiWeak", true, () -> (Boolean)this.breakCrystal.getValue());
     this.mode = registerMode("BlockMode", Arrays.asList(new String[] { "Obsidian", "EChest", "ObbyEChest", "EChestObby" }), "ObbyEChest");
     this.packetSwitch = registerBoolean("Packet Switch", false);
     this.check = registerBoolean("Switch Check", true);
     this.testMode = registerBoolean("Test Mode", true);
     this.move = registerBoolean("Move", true, () -> (Boolean)this.testMode.getValue());

     this.offsets = new Vec3d[] { new Vec3d(0.3D, 0.0D, 0.3D), new Vec3d(-0.3D, 0.0D, 0.3D), new Vec3d(0.3D, 0.0D, -0.3D), new Vec3d(-0.3D, 0.0D, -0.3D) };

     this.playerMoveListener = new Listener<>(event -> {
           if (!mc.field_71439_g.func_70089_S() || mc.field_71439_g.func_184613_cA() || mc.field_71439_g.field_71075_bZ.field_75100_b) {
             return;
           }
           if (!this.moved)
           { BlockPos blockPos = PlayerUtil.getPlayerPos();
             for (Vec3d vec3d : new Vec3d[] { new Vec3d(0.4D, 0.0D, 0.4D), new Vec3d(0.4D, 0.0D, -0.4D), new Vec3d(-0.4D, 0.0D, 0.4D), new Vec3d(-0.4D, 0.0D, -0.4D) }) {
               BlockPos pos = new BlockPos(mc.field_71439_g.field_70165_t + vec3d.field_72450_a, mc.field_71439_g.field_70163_u, mc.field_71439_g.field_70161_v + vec3d.field_72449_c);
               if (BlockUtil.isAir(pos.func_177977_b()) && mc.field_71441_e.func_175623_d(pos) && mc.field_71441_e.func_175623_d(pos.func_177984_a()) && mc.field_71441_e.func_175623_d(pos.func_177981_b(2))) {
                 blockPos = pos;
                 break;
               }
             }
             double x = roundToClosest(mc.field_71439_g.field_70165_t, blockPos.field_177962_a + 0.02D, blockPos.field_177962_a + 0.98D);
             double y = mc.field_71439_g.field_70163_u;
             double z = roundToClosest(mc.field_71439_g.field_70161_v, blockPos.field_177961_c + 0.02D, blockPos.field_177961_c + 0.98D);
             Vec3d playerPos = mc.field_71439_g.func_174791_d();
             double yawRad = Math.toRadians((RotationUtil.getRotationTo(playerPos, new Vec3d(x, y, z))).field_189982_i);
             double dist = Math.hypot(x - playerPos.field_72450_a, z - playerPos.field_72449_c);
             if (x - playerPos.field_72450_a == 0.0D && z - playerPos.field_72449_c == 0.0D)
               this.moved = true;
             double playerSpeed = MotionUtil.getBaseMoveSpeed() * ((EntityUtil.isColliding(0.0D, -0.5D, 0.0D) instanceof net.minecraft.block.BlockLiquid && !EntityUtil.isInLiquid()) ? 0.91D : 1.0D); double speed = Math.min(dist, playerSpeed); event.setX(-Math.sin(yawRad) * speed); event.setZ(Math.cos(yawRad) * speed); if (LemonClient.speedUtil.getPlayerSpeed((EntityPlayer)mc.field_71439_g) == 0.0D)
               this.moved = true;  }  }); }
   private void switchTo(int slot) { if (slot > -1 && slot < 9 && (!((Boolean)this.check.getValue()).booleanValue() || mc.field_71439_g.field_71071_by.field_70461_c != slot))
       if (((Boolean)this.packetSwitch.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); } else { mc.field_71439_g.field_71071_by.field_70461_c = slot; mc.field_71442_b.func_78765_e(); }   }
   public void breakCrystal() { AxisAlignedBB axisAlignedBB = new AxisAlignedBB(getFlooredPosition((Entity)mc.field_71439_g)); List<Entity> l = mc.field_71441_e.func_72839_b(null, axisAlignedBB); for (Entity entity : l) { if (entity instanceof net.minecraft.entity.item.EntityEnderCrystal) { if (((Boolean)this.antiWk.getValue()).booleanValue() && mc.field_71439_g.func_70644_a(MobEffects.field_76437_t)) { int newSlot = -1; for (int i = 0; i < 9; i++) { ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(i); if (stack != ItemStack.field_190927_a) { if (stack.func_77973_b() instanceof net.minecraft.item.ItemSword) { newSlot = i; break; }  if (stack.func_77973_b() instanceof net.minecraft.item.ItemTool) { newSlot = i; break; }  }  }
            int oldSlot = mc.field_71439_g.field_71071_by.field_70461_c; if (newSlot != -1)
             switchTo(newSlot);  mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketUseEntity(entity)); mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketAnimation(EnumHand.OFF_HAND)); switchTo(oldSlot); continue; }
          mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketUseEntity(entity)); mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketAnimation(EnumHand.OFF_HAND)); }
        }
      } public void onEnable() { this.moved = !((Boolean)this.move.getValue()).booleanValue();
     if (((Boolean)this.onlyOnGround.getValue()).booleanValue() && !mc.field_71439_g.field_70122_E) {
       disable();
       return;
     }
     if (((Boolean)this.air.getValue()).booleanValue() && mc.field_71441_e.func_180495_p(getFlooredPosition((Entity)mc.field_71439_g).func_177972_a(EnumFacing.DOWN)).func_177230_c().equals(Blocks.field_150350_a))
       disable();  }
   public static void back() { for (Entity crystal : mc.field_71441_e.field_72996_f.stream().filter(e -> (e instanceof net.minecraft.entity.item.EntityEnderCrystal && !e.field_70128_L)).sorted(Comparator.comparing(e -> Float.valueOf(mc.field_71439_g.func_70032_d(e)))).collect(Collectors.toList())) { if (crystal instanceof net.minecraft.entity.item.EntityEnderCrystal) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketUseEntity(crystal)); mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketAnimation(EnumHand.OFF_HAND)); }  }
      }
   private double roundToClosest(double num, double low, double high) { double d2 = high - num; double d1 = num - low; if (d2 > d1)
       return low;  return high; }
   private boolean canGoTo(BlockPos pos) { return (isAir(pos) && isAir(pos.func_177984_a())); } public void onUpdate() { int i; BlockPos bestPos; int j; double distance; BlockPos playerPos = new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.5D, mc.field_71439_g.field_70161_v);
     Vec3d vecPos = new Vec3d(mc.field_71439_g.field_70165_t, (int)(mc.field_71439_g.field_70163_u + 0.5D), mc.field_71439_g.field_70161_v);

     int a = mc.field_71439_g.field_71071_by.field_70461_c;
     int slot = -1;
     switch ((String)this.mode.getValue()) {
       case "Obsidian":
         slot = BurrowUtil.findHotbarBlock(BlockObsidian.class);
         break;

       case "EChest":
         slot = BurrowUtil.findHotbarBlock(BlockEnderChest.class);
         break;

       case "EChestObby":
         slot = BurrowUtil.findHotbarBlock(BlockEnderChest.class);
         if (slot == -1) slot = BurrowUtil.findHotbarBlock(BlockObsidian.class);

         break;
       case "ObbyEChest":
         slot = BurrowUtil.findHotbarBlock(BlockObsidian.class);
         if (slot == -1) slot = BurrowUtil.findHotbarBlock(BlockEnderChest.class);

         break;
     }
     if (slot == -1) {
       disable();

       return;
     }
     if (((Boolean)this.testMode.getValue()).booleanValue()) {
       if (!this.moved)
         return;  boolean burrow = false;
       for (Vec3d vec3d : this.offsets) {
         if (!isPos2(new BlockPos(vecPos.func_178787_e(vec3d)), playerPos)) {
           burrow = true;
           break;
         }
       }
       if (!burrow) {
         disable();

         return;
       }
     }
     if (((Boolean)this.breakCrystal.getValue()).booleanValue()) back();

     if (!mc.field_71441_e.func_175667_e(mc.field_71439_g.func_180425_c()) || mc.field_71439_g.func_180799_ab() || mc.field_71439_g.func_70090_H() || mc.field_71439_g.field_70134_J) {
       disable();
       return;
     }
     if (((Boolean)this.tpCenter.getValue()).booleanValue()) {
       PlayerUtil.centerPlayer();
     }
     boolean bypassed = false;
     if (!fakeBBoxCheck()) {
       if ((((Boolean)this.testMode.getValue()).booleanValue() && !bypassBurrowed()) || ((!BlockUtil.canReplace(playerPos) || !BlockUtil.canReplace(playerPos.func_177984_a())) && intersect(playerPos.func_177984_a()))) {
         gotoPos(playerPos);
       } else {
         List<BlockPos> posList = new ArrayList<>();
         List<BlockPos> airList = new ArrayList<>();
         if (((Boolean)this.testMode.getValue()).booleanValue()) {
           airList.add(playerPos);
           for (Vec3d vec : this.offsets) {
             BlockPos pos = new BlockPos(vecPos.func_178787_e(vec));
             if (!BlockUtil.isAir(pos.func_177984_a())) posList.add(pos.func_177984_a());
           }
         } else {
           for (Vec3d vec : this.offsets) {
             boolean air = true;
             BlockPos pos = new BlockPos(vecPos.func_178787_e(vec));
             for (int k = 0; k < 2; k++) {
               BlockPos blockPos = pos.func_177981_b(k);
               if (!isAir(blockPos)) air = false;
             }
             if (intersect(pos) && !air) { posList.add(pos); }
             else { airList.add(pos); }

           }
         }
         BlockPos movePos = posList.isEmpty() ? airList.stream().min(Comparator.comparing(p -> Double.valueOf(mc.field_71439_g.func_70011_f(p.field_177962_a + 0.5D, mc.field_71439_g.field_70163_u, p.field_177961_c + 0.5D)))).orElse(null) : posList.stream().min(Comparator.comparing(p -> Double.valueOf(mc.field_71439_g.func_70011_f(p.field_177962_a + 0.5D, mc.field_71439_g.field_70163_u, p.field_177961_c + 0.5D)))).orElse(null);
         gotoPos(movePos);
       }
       bypassed = true;
     } else {
       switch ((String)this.jumpMode.getValue()) {
         case "Normal":
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.419999986886978D, mc.field_71439_g.field_70161_v, false));
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.7531999805212015D, mc.field_71439_g.field_70161_v, false));
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.001335979112147D, mc.field_71439_g.field_70161_v, false));
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.166109260938214D, mc.field_71439_g.field_70161_v, false));
           break;

         case "Future":
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.419997486886978D, mc.field_71439_g.field_70161_v, false));
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.7500025D, mc.field_71439_g.field_70161_v, false));
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.999995D, mc.field_71439_g.field_70161_v, false));
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.170005001788139D, mc.field_71439_g.field_70161_v, false));
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.2426050013947485D, mc.field_71439_g.field_70161_v, false));
           break;

         case "Strict":
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.419998586886978D, mc.field_71439_g.field_70161_v, false));
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.7500014D, mc.field_71439_g.field_70161_v, false));
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.9999972D, mc.field_71439_g.field_70161_v, false));
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.170002801788139D, mc.field_71439_g.field_70161_v, false));
           mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.170009801788139D, mc.field_71439_g.field_70161_v, false));
           break;
       }

     }
     switchTo(slot);
     if (!((Boolean)this.multiPlace.getValue()).booleanValue()) { placeBlock(new BlockPos((Vec3i)getPlayerPosFixY((EntityPlayer)mc.field_71439_g))); }
     else
     { for (Vec3d vec3d : this.offsets) placeBlock(vecPos.func_178787_e(vec3d));
       if (((Boolean)this.head.getValue()).booleanValue() && bypassed) for (Vec3d vec3d : this.offsets) placeBlock(vecPos.func_178787_e(vec3d).func_72441_c(0.0D, 1.0D, 0.0D));   }

     switchTo(a);

     switch ((String)this.rubberBand.getValue()) {
       case "Cn":
         distance = 0.0D;
         bestPos = null;
         for (BlockPos pos : BlockUtil.getBox(6.0F)) {
           if (!canGoTo(pos) ||
             mc.field_71439_g.func_70011_f(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D) <= 3.0D) {
             continue;
           }
           if (bestPos != null && mc.field_71439_g.func_70011_f(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D) >= distance) {
             continue;
           }
           bestPos = pos;
           distance = mc.field_71439_g.func_70011_f(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D);
         }

         if (bestPos != null) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(bestPos.func_177958_n() + 0.5D, bestPos.func_177956_o(), bestPos.func_177952_p() + 0.5D, false)); break; }
          mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, -7.0D, mc.field_71439_g.field_70161_v, false));
         break;

       case "Future":
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.242609801394749D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 2.340028003576279D, mc.field_71439_g.field_70161_v, false));
         break;

       case "FutureStrict":
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.315205001001358D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 1.315205001001358D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 2.485225002789497D, mc.field_71439_g.field_70161_v, false));
         break;

       case "Troll":
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 3.3400880035762786D, mc.field_71439_g.field_70161_v, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u - 1.0D, mc.field_71439_g.field_70161_v, false));
         break;

       case "Strict":
         distance = 0.0D;
         bestPos = null;
         for (j = 0; j < 20; j++) {
           BlockPos pos = new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.5D + j, mc.field_71439_g.field_70161_v);
           if (canGoTo(pos) &&
             mc.field_71439_g.func_70011_f(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D) > 5.0D && (
             bestPos == null || mc.field_71439_g.func_70011_f(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D) < distance)) {
             bestPos = pos;
             distance = mc.field_71439_g.func_70011_f(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D);
           }
         }

         if (bestPos != null) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(bestPos.func_177958_n() + 0.5D, bestPos.func_177956_o(), bestPos.func_177952_p() + 0.5D, false)); break; }
          mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, -7.0D, mc.field_71439_g.field_70161_v, false));
         break;

       case "Void":
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, -7.0D, mc.field_71439_g.field_70161_v, false));
         break;

       case "Auto":
         for (i = -10; i < 10; i++) {
           if (i == -1)
             i = 4;
           if (mc.field_71441_e.func_180495_p(getFlooredPosition((Entity)mc.field_71439_g).func_177982_a(0, i, 0)).func_177230_c().equals(Blocks.field_150350_a) && mc.field_71441_e.func_180495_p(getFlooredPosition((Entity)mc.field_71439_g).func_177982_a(0, i + 1, 0)).func_177230_c().equals(Blocks.field_150350_a)) {
             BlockPos pos = getFlooredPosition((Entity)mc.field_71439_g).func_177982_a(0, i, 0);
             mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(pos.func_177958_n() + 0.3D, pos.func_177956_o(), pos.func_177952_p() + 0.3D, false));
             break;
           }
         }
         break;

       case "Custom":
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t + ((Double)this.offsetX.getValue()).doubleValue(), mc.field_71439_g.field_70163_u + ((Double)this.offsetY.getValue()).doubleValue(), mc.field_71439_g.field_70161_v + ((Double)this.offsetZ.getValue()).doubleValue(), false));
         break;
     }

     disable(); }

   private void gotoPos(BlockPos pos) {
     switch ((String)this.bypassMode.getValue()) {
       case "Normal":
         if (Math.abs(pos.func_177958_n() + 0.5D - mc.field_71439_g.field_70165_t) < Math.abs(pos.func_177952_p() + 0.5D - mc.field_71439_g.field_70161_v)) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 0.2D, pos.func_177952_p() + 0.5D, true)); break; }
          mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(pos.func_177958_n() + 0.5D, mc.field_71439_g.field_70163_u + 0.2D, mc.field_71439_g.field_70161_v, true));
         break;

       case "Middle":
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(pos.func_177958_n() + 0.5D, mc.field_71439_g.field_70163_u + 0.2D, pos.func_177952_p() + 0.5D, true));
         break;

       case "Test":
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t + (pos.func_177958_n() + 0.5D - mc.field_71439_g.field_70165_t) * 0.42132D, mc.field_71439_g.field_70163_u + 0.12160004615784D, mc.field_71439_g.field_70161_v + (pos.func_177952_p() + 0.5D - mc.field_71439_g.field_70161_v) * 0.42132D, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t + (pos.func_177958_n() + 0.5D - mc.field_71439_g.field_70165_t) * 0.95D, mc.field_71439_g.field_70163_u + 0.200000047683716D, mc.field_71439_g.field_70161_v + (pos.func_177952_p() + 0.5D - mc.field_71439_g.field_70161_v) * 0.95D, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t + (pos.func_177958_n() + 0.5D - mc.field_71439_g.field_70165_t) * 1.03D, mc.field_71439_g.field_70163_u + 0.200000047683716D, mc.field_71439_g.field_70161_v + (pos.func_177952_p() + 0.5D - mc.field_71439_g.field_70161_v) * 1.03D, false));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayer.Position(mc.field_71439_g.field_70165_t + (pos.func_177958_n() + 0.5D - mc.field_71439_g.field_70165_t) * 1.0933D, mc.field_71439_g.field_70163_u + 0.12160004615784D, mc.field_71439_g.field_70161_v + (pos.func_177952_p() + 0.5D - mc.field_71439_g.field_70161_v) * 1.0933D, false));
         break;
     }
   }

   private boolean intersect(BlockPos pos) {
     return mc.field_71439_g.field_70121_D.func_72326_a(mc.field_71441_e.func_180495_p(pos).func_185918_c((World)mc.field_71441_e, pos));
   }

   public static BlockPos getFlooredPosition(Entity entity) {
     return new BlockPos(Math.floor(entity.field_70165_t), Math.round(entity.field_70163_u), Math.floor(entity.field_70161_v));
   }

   private boolean fakeBBoxCheck() {
     Vec3d playerPos = mc.field_71439_g.func_174791_d();
     playerPos = new Vec3d(playerPos.field_72450_a, (int)(playerPos.field_72448_b + 0.5D), playerPos.field_72449_c);
     for (Vec3d vec : this.offsets) {
       for (int i = 0; i < 3; i++) {
         BlockPos pos = new BlockPos(playerPos.func_178787_e(vec).func_72441_c(0.0D, i, 0.0D));
         if ((i >= 2 || intersect(pos)) &&
           !isAir(pos)) return false;
       }
     }
     return true;
   }

   public static boolean isAir(Vec3d vec3d) {
     return isAir(new BlockPos(vec3d));
   }
   public static boolean isAir(BlockPos pos) {
     return BlockUtil.canReplace(pos);
   }

   private void placeBlock(BlockPos pos) {
     BlockUtil.placeBlockBoolean(pos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), ((Boolean)this.strict.getValue()).booleanValue(), ((Boolean)this.raytrace.getValue()).booleanValue(), ((Boolean)this.swing.getValue()).booleanValue());
   }

   public static Vec3d getEyesPos() {
     return new Vec3d(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + mc.field_71439_g.func_70047_e(), mc.field_71439_g.field_70161_v);
   }

   private boolean isPos2(BlockPos pos1, BlockPos pos2) {
     if (pos1 == null || pos2 == null)
       return false;
     return (pos1.field_177962_a == pos2.field_177962_a && pos1.field_177960_b == pos2.field_177960_b && pos1.field_177961_c == pos2.field_177961_c);
   }

   private void placeBlock(Vec3d vec3d) {
     BlockPos pos = new BlockPos(vec3d);
     if (((Boolean)this.testMode.getValue()).booleanValue() && (!bypassBurrowed() || !((Boolean)this.head.getValue()).booleanValue()) && isPos2(pos, PlayerUtil.getPlayerPos()))
       return;  placeBlock(pos);
   }

   private BlockPos getPlayerPosFixY(EntityPlayer player) {
     return new BlockPos(Math.floor(player.field_70165_t), Math.round(player.field_70163_u), Math.floor(player.field_70161_v));
   }

   private boolean bypassBurrowed() {
     Vec3d pos = new Vec3d(mc.field_71439_g.field_70165_t, (int)(mc.field_71439_g.field_70163_u + 0.5D), mc.field_71439_g.field_70161_v);
     for (Vec3d vec3d : this.offsets) {
       if (!BlockUtil.isAir((new BlockPos(pos.func_178787_e(vec3d))).func_177984_a())) return true;
     }
     return false;
   }
 }
