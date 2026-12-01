package com.lemonclient.client.module.modules.combat;

 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import net.minecraft.block.state.IBlockState;
 import net.minecraft.entity.Entity;
 import net.minecraft.init.Blocks;
 import net.minecraft.init.MobEffects;
 import net.minecraft.item.ItemStack;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketPlayerDigging;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.NonNullList;
 import net.minecraft.util.math.BlockPos;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.api.util.misc.Timing;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import me.zero.alpine.listener.Listener;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.util.math.Vec3i;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.util.math.RayTraceResult;
 import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.network.play.client.CPacketClickWindow;
 import net.minecraft.inventory.ClickType;
 import net.minecraft.init.Enchantments;
 import net.minecraft.entity.EntityLivingBase;
 import net.minecraft.enchantment.EnchantmentHelper;
 import net.minecraft.block.material.Material;
 import net.minecraft.block.BlockObsidian;
 import java.util.Comparator;
 import java.util.Arrays;
 import com.lemonclient.client.module.modules.exploits.PacketMine;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.api.util.misc.Wrapper;
 import com.lemonclient.api.util.misc.CrystalUtil;

 @Declaration(name = "CevBreaker", category = Category.Combat)
 public class CevBreaker extends Module {
   public static CevBreaker INSTANCE;
   ModeSetting page;
   IntegerSetting delay;
   BooleanSetting helpBlock;
   DoubleSetting maxRange;
   BooleanSetting down;
   BooleanSetting packet;
   BooleanSetting rotate;
   BooleanSetting strictFacing;
   BooleanSetting swing;
   BooleanSetting packetSwitch;
   BooleanSetting bypassSwitch;
   BooleanSetting instantMine;
   BooleanSetting pickBypass;
   BooleanSetting strict;
   BooleanSetting packetCrystal;
   BooleanSetting crystalBypass;
   IntegerSetting breakDelay;
   ModeSetting breakCrystal;
   BooleanSetting airCheck;
   BooleanSetting antiWeakness;
   public boolean working;
   boolean offhand;
   boolean start;
   boolean anyCrystal;
   int blockSlot;
   int crystalSlot;
   int pickSlot;
   long time;
   EnumFacing facing;
   Timing timer;
   Timing breakTimer;
   BlockPos[] side;
   BlockPos placePos;
   int lastSlot;
   @EventHandler
   private final Listener<PacketEvent.PostSend> postSendListener;

   public CevBreaker() { this.page = registerMode("Page", Arrays.asList(new String[] { "General", "Place" }), "General");

     this.delay = registerInteger("Delay", 50, 0, 1000, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.helpBlock = registerBoolean("Help Block", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.maxRange = registerDouble("Max Range", 5.0D, 0.0D, 10.0D, () -> Boolean.valueOf((((Boolean)this.helpBlock.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));
     this.down = registerBoolean("Down Block", true, () -> Boolean.valueOf((((Boolean)this.helpBlock.getValue()).booleanValue() && ((String)this.page.getValue()).equals("General"))));
     this.packet = registerBoolean("Packet Place", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.rotate = registerBoolean("Rotate", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.strictFacing = registerBoolean("Strict Facing", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.swing = registerBoolean("Swing", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.packetSwitch = registerBoolean("Packet Switch", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.bypassSwitch = registerBoolean("Bypass Switch", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.instantMine = registerBoolean("Instant Mine", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.pickBypass = registerBoolean("Pick Bypass", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.strict = registerBoolean("Strict", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("General")));
     this.packetCrystal = registerBoolean("Packet Crystal", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
     this.crystalBypass = registerBoolean("Crystal Bypass", false, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
     this.breakDelay = registerInteger("Break Delay", 50, 0, 1000, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
     this.breakCrystal = registerMode("Break Crystal", Arrays.asList(new String[] { "Vanilla", "Packet" }), "Packet", () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
     this.airCheck = registerBoolean("Air Check", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));
     this.antiWeakness = registerBoolean("AntiWeakness", true, () -> Boolean.valueOf(((String)this.page.getValue()).equals("Place")));

     this.timer = new Timing();
     this.breakTimer = new Timing();
     this.side = new BlockPos[] { new BlockPos(0, 0, 1), new BlockPos(0, 0, -1), new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0) };

     this.postSendListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null) return;  if (event.getPacket() instanceof CPacketHeldItemChange) { int slot = ((CPacketHeldItemChange)event.getPacket()).func_149614_c(); if (slot != this.lastSlot) { this.lastSlot = slot; if (((Boolean)this.strict.getValue()).booleanValue()) { EnumFacing facing = BlockUtil.getRayTraceFacing(this.placePos, this.facing); mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.START_DESTROY_BLOCK, this.placePos, facing)); mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.STOP_DESTROY_BLOCK, this.placePos, facing)); if (((Boolean)this.swing.getValue()).booleanValue()) mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND);  this.time = System.currentTimeMillis() + calcBreakTime(); }  }  }  }); INSTANCE = this; }
   public void onEnable() { if (mc.field_71476_x == null || mc.field_71476_x.field_72313_a != RayTraceResult.Type.BLOCK || mc.field_71441_e.func_180495_p(mc.field_71476_x.func_178782_a()).func_177230_c() == Blocks.field_150357_h) { disable(); return; }  this.placePos = mc.field_71476_x.func_178782_a(); this.start = this.offhand = false; getItem(); doBreak(); this.timer.reset(); }
   public void fast() { this.working = false; if (mc.field_71441_e == null || mc.field_71439_g == null || this.placePos == null || mc.field_71439_g.field_70128_L) { disable(); return; }  if (!mc.field_71441_e.func_175623_d(this.placePos.func_177984_a()) || !mc.field_71441_e.func_175623_d(this.placePos.func_177984_a().func_177984_a())) { disable(); return; }  getItem(); if (!this.anyCrystal || this.blockSlot == -1 || this.pickSlot == -1) { disable(); return; }  if (this.crystalSlot == -1) return;  if (mc.field_71441_e.func_175623_d(this.placePos.func_177977_b()) && mc.field_71441_e.func_175623_d(this.placePos.func_177978_c()) && mc.field_71441_e.func_175623_d(this.placePos.func_177976_e()) && mc.field_71441_e.func_175623_d(this.placePos.func_177974_f()) && mc.field_71441_e.func_175623_d(this.placePos.func_177968_d())) { helpBlock(this.placePos); return; }  if (AntiRegear.INSTANCE.working || AntiBurrow.INSTANCE.mining) return;  BlockPos instantPos = null; if (ModuleManager.isModuleEnabled(PacketMine.class)) instantPos = PacketMine.INSTANCE.packetPos;  if (instantPos != null) { if (instantPos.equals(new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u + 2.0D, mc.field_71439_g.field_70161_v))) return;  if (instantPos.equals(new BlockPos(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u - 1.0D, mc.field_71439_g.field_70161_v)))
         return;  if (mc.field_71441_e.func_180495_p(instantPos).func_177230_c() == Blocks.field_150321_G)
         return;  }  this.working = true; if (!isPos2(instantPos, this.placePos))
       doBreak();  if (!this.start && mc.field_71441_e.func_175623_d(this.placePos)) { this.time = System.currentTimeMillis() + (((Boolean)this.instantMine.getValue()).booleanValue() ? 0L : calcBreakTime()); this.start = true; }  Entity crystal = getCrystal(); if (mc.field_71441_e.func_180495_p(this.placePos).func_177230_c() instanceof net.minecraft.block.BlockAir) { breakCrystalPiston(crystal); this.breakTimer.reset(); }  if (this.time > System.currentTimeMillis())
       return;  if (this.start && this.timer.passedMs(((Integer)this.delay.getValue()).intValue())) { run(this.blockSlot, ((Boolean)this.bypassSwitch.getValue()).booleanValue(), false, () -> BurrowUtil.placeBlock(this.placePos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue())); run(this.crystalSlot, ((Boolean)this.crystalBypass.getValue()).booleanValue(), true, () -> placeCrystal(this.offhand ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND)); run(this.pickSlot, ((Boolean)this.pickBypass.getValue()).booleanValue(), false, () -> { this.facing = EnumFacing.UP; if (((Boolean)this.strictFacing.getValue()).booleanValue())
               this.facing = BlockUtil.getRayTraceFacing(this.placePos, this.facing);  mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.STOP_DESTROY_BLOCK, this.placePos, this.facing)); if (!((Boolean)this.instantMine.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.START_DESTROY_BLOCK, this.placePos, this.facing)); mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.STOP_DESTROY_BLOCK, this.placePos, this.facing)); this.time = System.currentTimeMillis() + calcBreakTime(); }  if (((Boolean)this.swing.getValue()).booleanValue())
               mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND);  }); if (!((Boolean)this.airCheck.getValue()).booleanValue() || BlockUtil.isAir(this.placePos))
         breakCrystalPiston(getCrystal());  this.timer.reset(); }  }
   private void helpBlock(BlockPos pos) { NonNullList<BlockPos> nonNullList = NonNullList.func_191196_a(); for (BlockPos side : this.side)
       nonNullList.add(pos.func_177971_a((Vec3i)side));  if (((Boolean)this.down.getValue()).booleanValue())
       nonNullList.add(pos.func_177977_b());  BlockPos finalPos = nonNullList.stream().filter(p -> (mc.field_71439_g.func_174818_b(p) <= ((Double)this.maxRange.getValue()).doubleValue() * ((Double)this.maxRange.getValue()).doubleValue())).max(Comparator.comparing(p -> Double.valueOf(mc.field_71439_g.func_174818_b(p)))).orElse(null); run(this.blockSlot, ((Boolean)this.bypassSwitch.getValue()).booleanValue(), false, () -> BurrowUtil.placeBlock(finalPos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue())); }
   private void getItem() { this.blockSlot = this.crystalSlot = this.pickSlot = -1; this.anyCrystal = false; if (mc.field_71439_g.func_184592_cb().func_77973_b() instanceof net.minecraft.item.ItemEndCrystal) { this.crystalSlot = 11; this.offhand = true; }  for (int i = 0; i < 36; i++) { ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(i); if (stack != ItemStack.field_190927_a && stack.func_77973_b() instanceof net.minecraft.item.ItemEndCrystal) { this.anyCrystal = true; if (((Boolean)this.crystalBypass.getValue()).booleanValue() || i < 9)
           this.crystalSlot = i;  break; }  }  this.blockSlot = BurrowUtil.findHotbarBlock(BlockObsidian.class); this.pickSlot = findItem(); }
   private void breakCrystalPiston(Entity crystal) { if (crystal == null)
       return;  if (!this.breakTimer.passedMs(((Integer)this.breakDelay.getValue()).intValue()))
       return;  this.breakTimer.reset(); int newSlot = -1; if (((Boolean)this.antiWeakness.getValue()).booleanValue() && mc.field_71439_g.func_70644_a(MobEffects.field_76437_t))
       for (int i = 0; i < 9; i++) { ItemStack stack = (Wrapper.getPlayer()).field_71071_by.func_70301_a(i); if (stack != ItemStack.field_190927_a) { if (stack.func_77973_b() instanceof net.minecraft.item.ItemSword) { newSlot = i; break; }  if (stack.func_77973_b() instanceof net.minecraft.item.ItemTool)
             newSlot = i;  }  }   run(newSlot, ((Boolean)this.pickBypass.getValue()).booleanValue(), false, () -> { if (((String)this.breakCrystal.getValue()).equalsIgnoreCase("Vanilla")) { CrystalUtil.breakCrystal(crystal, ((Boolean)this.swing.getValue()).booleanValue()); } else if (((String)this.breakCrystal.getValue()).equalsIgnoreCase("Packet")) { CrystalUtil.breakCrystalPacket(crystal, ((Boolean)this.swing.getValue()).booleanValue()); }  }); } private int calcBreakTime() { return getBreakTime() * 70; }
   private Entity getCrystal() { for (Entity t : mc.field_71441_e.field_72996_f) { if (t instanceof net.minecraft.entity.item.EntityEnderCrystal && t.func_70011_f(this.placePos.field_177962_a + 0.5D, this.placePos.field_177960_b + 1.5D, this.placePos.field_177961_c + 0.5D) < 3.0D) return t;  }  return null; }
   private void doBreak() { if (this.placePos == null || mc.field_71441_e.func_175623_d(this.placePos) || mc.field_71441_e.func_180495_p(this.placePos).func_177230_c() == Blocks.field_150357_h) return;  if (((Boolean)this.swing.getValue()).booleanValue()) mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND);  mc.field_71442_b.func_180512_c(this.placePos, BlockUtil.getRayTraceFacing(this.placePos, EnumFacing.UP)); }
   private boolean isPos2(BlockPos pos1, BlockPos pos2) { if (pos1 == null || pos2 == null) return false;  return (pos1.field_177962_a == pos2.field_177962_a && pos1.field_177960_b == pos2.field_177960_b && pos1.field_177961_c == pos2.field_177961_c); }
   private void placeCrystal(EnumHand hand) { if (((Boolean)this.packetCrystal.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerTryUseItemOnBlock(this.placePos, EnumFacing.UP, hand, 0.0F, 0.0F, 0.0F)); } else { mc.field_71442_b.func_187099_a(mc.field_71439_g, mc.field_71441_e, this.placePos, EnumFacing.UP, (new Vec3d((Vec3i)this.placePos)).func_72441_c(0.5D, 0.5D, 0.5D).func_178787_e(new Vec3d(EnumFacing.UP.func_176730_m())), hand); }  if (((Boolean)this.swing.getValue()).booleanValue()) mc.field_71439_g.func_184609_a(hand);  } private void run(int slot, boolean bypass, boolean update, Runnable runnable) { int oldslot = mc.field_71439_g.field_71071_by.field_70461_c; if (slot < 0 || slot == oldslot) { runnable.run(); return; }  if (bypass || slot > 8) { ItemStack itemStack = mc.field_71439_g.field_71071_by.func_70301_a(slot); if (slot < 9) slot += 36;  mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketClickWindow(0, slot, mc.field_71439_g.field_71071_by.field_70461_c, ClickType.SWAP, ItemStack.field_190927_a, mc.field_71439_g.field_71069_bz.func_75136_a(mc.field_71439_g.field_71071_by))); runnable.run(); mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketClickWindow(0, slot, mc.field_71439_g.field_71071_by.field_70461_c, ClickType.SWAP, update ? itemStack : ItemStack.field_190927_a, mc.field_71439_g.field_71069_bz.func_75136_a(mc.field_71439_g.field_71071_by))); } else { if (((Boolean)this.packetSwitch.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); } else { mc.field_71439_g.field_71071_by.field_70461_c = slot; }  runnable.run(); if (((Boolean)this.packetSwitch.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(oldslot)); } else { mc.field_71439_g.field_71071_by.field_70461_c = oldslot; }  }  } private int getBreakTime() { float hardness = 50.0F;
     float breakSpeed = getSpeed(Blocks.field_150343_Z.func_176194_O().func_177621_b());
     if (breakSpeed < 0.0F)
       return -1;
     float relativeDamage = getSpeed(Blocks.field_150343_Z.func_176194_O().func_177621_b()) / hardness / 30.0F;
     return (int)Math.ceil((0.7F / relativeDamage)); }

   private int findItem() {
     int result = mc.field_71439_g.field_71071_by.field_70461_c;
     double speed = getSpeed(Blocks.field_150343_Z.func_176194_O().func_177621_b(), mc.field_71439_g.func_184614_ca());
     for (int i = 0; i < (((Boolean)this.pickBypass.getValue()).booleanValue() ? 36 : 9); i++) {
       ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(i);
       double stackSpeed = getSpeed(Blocks.field_150343_Z.func_176194_O().func_177621_b(), stack);
       if (stackSpeed > speed) {
         speed = stackSpeed;
         result = i;
       }
     }

     return result;
   }
   private double getSpeed(IBlockState state, ItemStack stack) {
     double str = stack.func_150997_a(state);
     int effect = EnchantmentHelper.func_77506_a(Enchantments.field_185305_q, stack);
     return Math.max(str + ((str > 1.0D) ? ((effect * effect) + 1.0D) : 0.0D), 0.0D);
   }

   private float getSpeed(IBlockState blockState) {
     ItemStack itemStack = mc.field_71439_g.field_71071_by.func_70301_a(this.pickSlot);

     float digSpeed = mc.field_71439_g.field_71071_by.func_70301_a(this.pickSlot).func_150997_a(blockState); int efficiencyModifier;
     if (!itemStack.func_190926_b() && digSpeed > 1.0D && (efficiencyModifier = EnchantmentHelper.func_77506_a(Enchantments.field_185305_q, itemStack)) > 0) {
       digSpeed += (float)(StrictMath.pow(efficiencyModifier, 2.0D) + 1.0D);
     }
     if (mc.field_71439_g.func_70644_a(MobEffects.field_76422_e)) {
       digSpeed *= 1.0F + (mc.field_71439_g.func_70660_b(MobEffects.field_76422_e).func_76458_c() + 1) * 0.2F;
     }
     if (mc.field_71439_g.func_70644_a(MobEffects.field_76419_f)) {
       float fatigueScale;
       switch (mc.field_71439_g.func_70660_b(MobEffects.field_76419_f).func_76458_c()) {
         case 0:
           fatigueScale = 0.3F;
           break;

         case 1:
           fatigueScale = 0.09F;
           break;

         case 2:
           fatigueScale = 0.0027F;
           break;

         default:
           fatigueScale = 8.1E-4F;
           break;
       }
       digSpeed *= fatigueScale;
     }
     if (mc.field_71439_g.func_70055_a(Material.field_151586_h) && !EnchantmentHelper.func_185287_i((EntityLivingBase)mc.field_71439_g)) {
       digSpeed /= 5.0F;
     }
     return digSpeed;
   }
 }
