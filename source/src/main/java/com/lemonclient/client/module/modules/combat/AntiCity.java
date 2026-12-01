package com.lemonclient.client.module.modules.combat;

 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.util.world.EntityUtil;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.item.ItemStack;
 import net.minecraft.network.play.client.CPacketPlayerDigging;
 import net.minecraft.network.play.server.SPacketBlockBreakAnim;
 import net.minecraft.util.math.BlockPos;
import me.zero.alpine.listener.EventHandler;
 import net.minecraft.block.state.IBlockState;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import me.zero.alpine.listener.Listener;
 import com.lemonclient.client.module.Module;
 import net.minecraft.block.Block;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.Packet;
 import net.minecraft.init.MobEffects;
 import net.minecraft.init.Blocks;
 import net.minecraft.block.BlockObsidian;
 import java.util.Arrays;
 import com.lemonclient.client.module.modules.exploits.PacketMine;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.misc.MathUtil;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.misc.CrystalUtil;

 @Declaration(name = "AntiCity", category = Category.Combat)
 public class AntiCity extends Module {
   ModeSetting time;
   IntegerSetting bpt;
   BooleanSetting self;
   BooleanSetting smart;
   BooleanSetting breakCrystal;
   BooleanSetting rotate;
   BooleanSetting packet;
   BooleanSetting swing;
   BooleanSetting packetSwitch;
   BooleanSetting check;
   BooleanSetting packetBreak;
   BooleanSetting antiWeakness;
   BooleanSetting silentSwitch;
   BlockPos breakPos;
   private int obsidian;
   private int placeID;
   @EventHandler
   private final Listener<PacketEvent.PostSend> sendListener;
   @EventHandler
   private final Listener<PacketEvent.Receive> receiveListener;
   int placed;

   public AntiCity() { this.time = registerMode("Time Mode", Arrays.asList(new String[] { "Tick", "onUpdate", "Fast" }), "Tick");
     this.bpt = registerInteger("Blocks Per Tick", 4, 0, 20);
     this.self = registerBoolean("Self", false);
     this.smart = registerBoolean("Smart", false);
     this.breakCrystal = registerBoolean("Break Crystal", true);
     this.rotate = registerBoolean("Rotate", true);
     this.packet = registerBoolean("Packet", true);
     this.swing = registerBoolean("Swing", true);
     this.packetSwitch = registerBoolean("Packet Switch", true);
     this.check = registerBoolean("Switch Check", true);
     this.packetBreak = registerBoolean("Packet Break", false);
     this.antiWeakness = registerBoolean("Anti Weakness", true);
     this.silentSwitch = registerBoolean("Silent Switch", true);

     this.obsidian = -1;

     this.sendListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null) return;  if (!((Boolean)this.self.getValue()).booleanValue()) return;  if (event.getPacket() instanceof CPacketPlayerDigging && ((CPacketPlayerDigging)event.getPacket()).func_180762_c() == CPacketPlayerDigging.Action.START_DESTROY_BLOCK) { CPacketPlayerDigging packet = (CPacketPlayerDigging)event.getPacket(); BlockPos ab = packet.func_179715_a(); this.breakPos = packet.func_179715_a(); BlockPos player = EntityUtil.getPlayerPos((EntityPlayer)mc.field_71439_g); if (ab.equals(player.func_177982_a(1, 0, 0))) this.placeID = 1;  if (ab.equals(player.func_177982_a(-1, 0, 0))) this.placeID = 2;  if (ab.equals(player.func_177982_a(0, 0, 1))) this.placeID = 3;  if (ab.equals(player.func_177982_a(0, 0, -1))) this.placeID = 4;  if (ab.equals(player.func_177982_a(2, 0, 0))) this.placeID = 5;  if (ab.equals(player.func_177982_a(-2, 0, 0))) this.placeID = 6;  if (ab.equals(player.func_177982_a(0, 0, 2))) this.placeID = 7;  if (ab.equals(player.func_177982_a(0, 0, -2))) this.placeID = 8;  if (ab.equals(player.func_177982_a(1, 1, 0))) this.placeID = 9;  if (ab.equals(player.func_177982_a(-1, 1, 0))) this.placeID = 10;  if (ab.equals(player.func_177982_a(0, 1, 1))) this.placeID = 11;  if (ab.equals(player.func_177982_a(0, 1, -1))) this.placeID = 12;  if (ab.equals(player.func_177982_a(1, 0, 1))) this.placeID = 13;  if (ab.equals(player.func_177982_a(1, 0, -1))) this.placeID = 14;  if (ab.equals(player.func_177982_a(-1, 0, 1))) this.placeID = 15;  if (ab.equals(player.func_177982_a(-1, 0, -1))) this.placeID = 16;  }  });

     this.receiveListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null) return;  if (event.getPacket() instanceof SPacketBlockBreakAnim) { SPacketBlockBreakAnim packet = (SPacketBlockBreakAnim)event.getPacket(); BlockPos ab = packet.func_179821_b(); this.breakPos = packet.func_179821_b(); BlockPos player = EntityUtil.getPlayerPos((EntityPlayer)mc.field_71439_g); if (ab.equals(player.func_177982_a(1, 0, 0))) this.placeID = 1;  if (ab.equals(player.func_177982_a(-1, 0, 0))) this.placeID = 2;  if (ab.equals(player.func_177982_a(0, 0, 1))) this.placeID = 3;  if (ab.equals(player.func_177982_a(0, 0, -1))) this.placeID = 4;  if (ab.equals(player.func_177982_a(2, 0, 0))) this.placeID = 5;  if (ab.equals(player.func_177982_a(-2, 0, 0))) this.placeID = 6;  if (ab.equals(player.func_177982_a(0, 0, 2))) this.placeID = 7;  if (ab.equals(player.func_177982_a(0, 0, -2))) this.placeID = 8;  if (ab.equals(player.func_177982_a(1, 1, 0))) this.placeID = 9;  if (ab.equals(player.func_177982_a(-1, 1, 0))) this.placeID = 10;  if (ab.equals(player.func_177982_a(0, 1, 1))) this.placeID = 11;  if (ab.equals(player.func_177982_a(0, 1, -1))) this.placeID = 12;  if (ab.equals(player.func_177982_a(1, 0, 1))) this.placeID = 13;  if (ab.equals(player.func_177982_a(1, 0, -1))) this.placeID = 14;  if (ab.equals(player.func_177982_a(-1, 0, 1))) this.placeID = 15;  if (ab.equals(player.func_177982_a(-1, 0, -1))) this.placeID = 16;  }  }); }

   private void switchTo(int slot) {
     if (slot > -1 && slot < 9 && (!((Boolean)this.check.getValue()).booleanValue() || mc.field_71439_g.field_71071_by.field_70461_c != slot)) {
       if (((Boolean)this.packetSwitch.getValue()).booleanValue()) {
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot));
       } else {
         mc.field_71439_g.field_71071_by.field_70461_c = slot;
       }
       mc.field_71442_b.func_78765_e();
     }
   }

   public static boolean noHard(Block block) {
     return (block != Blocks.field_150357_h);
   }

   public void onUpdate() {
     if (((String)this.time.getValue()).equals("onUpdate")) {
       antiCity();
     }
     this.placed = 0;
   }

   private IBlockState getBlock(BlockPos block) {
     if (block == null) return null;
     return mc.field_71441_e.func_180495_p(block);
   }
   public void onTick() { if (((String)this.time.getValue()).equals("Tick")) antiCity();  }
   public void fast() { if (((String)this.time.getValue()).equals("Fast")) antiCity();  }
   public void antiCity() { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) return;  if (LemonClient.speedUtil.getPlayerSpeed((EntityPlayer)mc.field_71439_g) >= 15.0D) return;  this.obsidian = BurrowUtil.findHotbarBlock(BlockObsidian.class); if (this.obsidian == -1) return;  BlockPos pos = EntityUtil.getPlayerPos((EntityPlayer)mc.field_71439_g); if (pos == null) return;  pos = new BlockPos(pos.field_177962_a, pos.field_177960_b + 0.2D, pos.field_177961_c); if (this.breakPos != null) { if ((this.breakPos.equals(pos.func_177982_a(1, 0, 0)) || this.breakPos.equals(pos.func_177982_a(1, 1, 0))) && isAir(pos.func_177982_a(1, 0, 0)) && isAir(pos.func_177982_a(1, 1, 0))) if (this.breakPos.equals(pos.func_177982_a(1, 0, 0))) { perform(pos.func_177982_a(1, 1, 0)); } else { perform(pos.func_177982_a(1, 0, 0)); }   if ((this.breakPos.equals(pos.func_177982_a(-1, 0, 0)) || this.breakPos.equals(pos.func_177982_a(-1, 1, 0))) && isAir(pos.func_177982_a(-1, 0, 0)) && isAir(pos.func_177982_a(-1, 1, 0))) if (this.breakPos.equals(pos.func_177982_a(-1, 0, 0))) { perform(pos.func_177982_a(-1, 1, 0)); } else { perform(pos.func_177982_a(-1, 0, 0)); }   if ((this.breakPos.equals(pos.func_177982_a(0, 0, 1)) || this.breakPos.equals(pos.func_177982_a(0, 1, 1))) && isAir(pos.func_177982_a(0, 0, 1)) && isAir(pos.func_177982_a(0, 1, 1))) if (this.breakPos.equals(pos.func_177982_a(0, 0, 1))) { perform(pos.func_177982_a(0, 1, 1)); } else { perform(pos.func_177982_a(0, 0, 1)); }   if ((this.breakPos.equals(pos.func_177982_a(0, 0, -1)) || this.breakPos.equals(pos.func_177982_a(0, 1, -1))) && isAir(pos.func_177982_a(0, 0, -1)) && isAir(pos.func_177982_a(0, 1, -1))) if (this.breakPos.equals(pos.func_177982_a(0, 0, -1))) { perform(pos.func_177982_a(0, 1, -1)); } else { perform(pos.func_177982_a(0, 0, -1)); }   }  if (noHard(getBlock(pos.func_177982_a(1, 0, 0)).func_177230_c())) { if (this.placeID == 1) { perform(pos.func_177982_a(2, 0, 0)); perform(pos.func_177982_a(1, 0, 1)); perform(pos.func_177982_a(1, 0, -1)); perform(pos.func_177982_a(1, 1, 0)); if (EntityCheck(pos.func_177982_a(2, 0, 0))) { perform(pos.func_177982_a(3, 0, 0)); perform(pos.func_177982_a(3, 1, 0)); }  }  if (this.placeID == 5) { perform(pos.func_177982_a(1, 0, 0)); perform(pos.func_177982_a(2, 1, 0)); perform(pos.func_177982_a(3, 0, 0)); }  if (this.placeID == 9) { perform(pos.func_177982_a(1, 0, 0)); perform(pos.func_177982_a(2, 1, 0)); }  if (this.placeID == 13 || this.placeID == 14) perform(pos.func_177982_a(1, 0, 0));  }  if (noHard(getBlock(pos.func_177982_a(-1, 0, 0)).func_177230_c())) { if (this.placeID == 2) { perform(pos.func_177982_a(-2, 0, 0)); perform(pos.func_177982_a(-1, 0, 1)); perform(pos.func_177982_a(-1, 0, -1)); perform(pos.func_177982_a(-1, 1, 0)); if (EntityCheck(pos.func_177982_a(-2, 0, 0))) { perform(pos.func_177982_a(-3, 0, 0)); perform(pos.func_177982_a(-3, 1, 0)); }  }  if (this.placeID == 6) { perform(pos.func_177982_a(-1, 0, 0)); perform(pos.func_177982_a(-2, 1, 0)); perform(pos.func_177982_a(-3, 0, 0)); }  if (this.placeID == 10) { perform(pos.func_177982_a(-1, 0, 0)); perform(pos.func_177982_a(-2, 1, 0)); }  if (this.placeID == 15 || this.placeID == 16) perform(pos.func_177982_a(-1, 0, 0));  }  if (noHard(getBlock(pos.func_177982_a(0, 0, 1)).func_177230_c())) { if (this.placeID == 3) { perform(pos.func_177982_a(0, 0, 2)); perform(pos.func_177982_a(1, 0, 1)); perform(pos.func_177982_a(-1, 0, 1)); perform(pos.func_177982_a(0, 1, 1)); if (EntityCheck(pos.func_177982_a(0, 0, 2))) { perform(pos.func_177982_a(0, 0, 3)); perform(pos.func_177982_a(0, 1, 3)); }  }  if (this.placeID == 7) { perform(pos.func_177982_a(0, 0, 1)); perform(pos.func_177982_a(0, 1, 2)); perform(pos.func_177982_a(0, 0, 3)); }  if (this.placeID == 11) { perform(pos.func_177982_a(0, 0, 1)); perform(pos.func_177982_a(0, 1, 2)); }  if (this.placeID == 13 || this.placeID == 15) perform(pos.func_177982_a(0, 0, 1));  }  if (noHard(getBlock(pos.func_177982_a(0, 0, -1)).func_177230_c())) { if (this.placeID == 4) { perform(pos.func_177982_a(0, 0, -2)); perform(pos.func_177982_a(1, 0, -1)); perform(pos.func_177982_a(-1, 0, -1)); perform(pos.func_177982_a(0, 1, -1)); if (EntityCheck(pos.func_177982_a(0, 0, -2))) { perform(pos.func_177982_a(0, 0, -3)); perform(pos.func_177982_a(0, 1, -3)); }  }  if (this.placeID == 8) { perform(pos.func_177982_a(0, 0, -1)); perform(pos.func_177982_a(0, 1, -2)); perform(pos.func_177982_a(0, 0, -3)); }  if (this.placeID == 12) { perform(pos.func_177982_a(0, 0, -1)); perform(pos.func_177982_a(0, 1, -2)); }  if (this.placeID == 14 || this.placeID == 16) perform(pos.func_177982_a(0, 0, -1));  }  this.placeID = 0; } public static boolean EntityCheck(BlockPos pos) { for (Entity entity : mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(pos))) { if (entity instanceof net.minecraft.entity.item.EntityItem || entity instanceof net.minecraft.entity.item.EntityXPOrb) continue;  if (entity != null)
         return true;  }  return false; } private void breakCrystal(Entity crystal) { if (crystal == null)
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
      if (((Boolean)this.silentSwitch.getValue()).booleanValue())
       switchTo(oldSlot);  }

   private boolean isPos2(BlockPos pos1, BlockPos pos2) {
     if (pos1 == null || pos2 == null)
       return false;
     return (pos1.field_177962_a == pos2.field_177962_a && pos1.field_177960_b == pos2.field_177960_b && pos1.field_177961_c == pos2.field_177961_c);
   }

   private void perform(BlockPos pos) {
     if (this.placed >= ((Integer)this.bpt.getValue()).intValue())
       return;  BlockPos instantPos = null;
     if (ModuleManager.isModuleEnabled(PacketMine.class)) {
       instantPos = PacketMine.INSTANCE.packetPos;
     }
     if (PlayerCheck(pos) || !CanPlace(pos) || (((Boolean)this.smart.getValue()).booleanValue() && isPos2(pos, instantPos))) {
       return;
     }
     if (((Boolean)this.breakCrystal.getValue()).booleanValue()) {
       for (Entity entity : mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(pos))) {
         if (entity instanceof net.minecraft.entity.item.EntityEnderCrystal) {
           breakCrystal(entity);
         }
       }
     }
     int old = mc.field_71439_g.field_71071_by.field_70461_c;
     switchTo(this.obsidian);
     BurrowUtil.placeBlock(pos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue());
     switchTo(old);
     this.placed++;
   }
   public boolean CanPlace(BlockPos block) {
     for (EnumFacing face : EnumFacing.field_82609_l) {
       if (isReplaceable(block) && !BlockUtil.airBlocks.contains(getBlock(block.func_177972_a(face))) && mc.field_71439_g.func_174818_b(block) <= MathUtil.square(5.0D)) {
         return true;
       }
     }
     return false;
   }

   public static boolean isReplaceable(BlockPos pos) {
     return BlockUtil.getState(pos).func_185904_a().func_76222_j();
   }

   private boolean isAir(BlockPos block) {
     return (mc.field_71441_e.func_180495_p(block).func_177230_c() == Blocks.field_150350_a);
   }

   public static boolean PlayerCheck(BlockPos pos) {
     for (Entity entity : mc.field_71441_e.func_72872_a(Entity.class, new AxisAlignedBB(pos))) {
       if (entity instanceof EntityPlayer) {
         return true;
       }
     }
     return false;
   }
 }
