package com.lemonclient.client.module.modules.render;

 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.util.render.GSColor;
 import net.minecraft.block.state.IBlockState;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3d;
import me.zero.alpine.listener.EventHandler;
 import net.minecraft.item.ItemStack;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.event.events.DrawBlockDamageEvent;
 import me.zero.alpine.listener.Listener;
 import java.util.HashMap;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.api.event.events.RenderEvent;
 import net.minecraft.world.World;
 import net.minecraft.util.math.MathHelper;
 import net.minecraft.network.play.server.SPacketBlockBreakAnim;
 import net.minecraft.network.play.client.CPacketPlayerDigging;
 import net.minecraft.init.Enchantments;
 import net.minecraft.enchantment.EnchantmentHelper;
 import java.util.List;
 import java.util.Arrays;
 import com.lemonclient.api.util.render.RenderUtil;
 import com.lemonclient.api.util.world.BlockUtil;

 @Declaration(name = "BreakHighlight", category = Category.Render)
 public class BreakHighlight extends Module {
   public static BreakHighlight INSTANCE;
   BooleanSetting cancelAnimation;
   IntegerSetting range;
   IntegerSetting playerRange;
   BooleanSetting showProgress;
   IntegerSetting decimal;
   BooleanSetting doubleMine;
   ColorSetting nameColor;
   ModeSetting renderType;
   ColorSetting color;
   ColorSetting dColor;
   IntegerSetting alpha;
   IntegerSetting outAlpha;
   IntegerSetting width;
   DoubleSetting scale;
   HashMap<EntityPlayer, renderBlock> list;
   BlockPos lastBreak;
   @EventHandler
   private final Listener<PacketEvent.Receive> receiveListener;
   @EventHandler
   private final Listener<DrawBlockDamageEvent> drawBlockDamageEventListener;
   @EventHandler
   private final Listener<PacketEvent.PostSend> listener;

   public BreakHighlight() { this.cancelAnimation = registerBoolean("No Animation", true);
     this.range = registerInteger("Range", 64, 0, 256);
     this.playerRange = registerInteger("Player Range", 16, 0, 64);
     this.showProgress = registerBoolean("Show Progress", false);
     this.decimal = registerInteger("Decimal", 2, 0, 2, () -> (Boolean)this.showProgress.getValue());
     this.doubleMine = registerBoolean("Double Mine", true);
     this.nameColor = registerColor("Name Color", new GSColor(255, 255, 255));
     this.renderType = registerMode("Render", Arrays.asList(new String[] { "Outline", "Fill", "Both" }), "Both");
     this.color = registerColor("Color", new GSColor(0, 255, 0, 255));
     this.dColor = registerColor("Double Color", new GSColor(0, 255, 0, 255), () -> (Boolean)this.doubleMine.getValue());
     this.alpha = registerInteger("Alpha", 100, 0, 255);
     this.outAlpha = registerInteger("Outline Alpha", 255, 0, 255);
     this.width = registerInteger("Width", 1, 0, 5);
     this.scale = registerDouble("Text Scale", 0.025D, 0.01D, 0.05D);
     this.list = new HashMap<>();

     this.receiveListener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null) return;  if (event.getPacket() instanceof SPacketBlockBreakAnim) { SPacketBlockBreakAnim packet = (SPacketBlockBreakAnim)event.getPacket(); BlockPos blockPos = packet.func_179821_b(); if (mc.field_71439_g.func_174818_b(blockPos) > (((Integer)this.range.getValue()).intValue() * ((Integer)this.range.getValue()).intValue())) return;  EntityPlayer entityPlayer = (EntityPlayer)mc.field_71441_e.func_73045_a(packet.func_148845_c()); if (entityPlayer == null) return;  if (this.list.containsKey(entityPlayer)) { if (isPos2((this.list.get(entityPlayer)).pos.pos, blockPos)) return;  (this.list.get(entityPlayer)).pos.updatePos(blockPos); } else { this.list.put(entityPlayer, new renderBlock(new breakPos(blockPos), entityPlayer)); }  }  });

     this.drawBlockDamageEventListener = new Listener<>(event -> { if (((Boolean)this.cancelAnimation.getValue()).booleanValue()) event.cancel();  });

     this.listener = new Listener<>(event -> { if (event.getPacket() instanceof CPacketPlayerDigging) { CPacketPlayerDigging packet = (CPacketPlayerDigging)event.getPacket(); if (packet.func_180762_c() == CPacketPlayerDigging.Action.START_DESTROY_BLOCK) this.lastBreak = packet.func_179715_a();  }  }); INSTANCE = this; }
   private boolean isPos2(BlockPos pos1, BlockPos pos2) { if (pos1 == null || pos2 == null)
       return false;  return (pos1.field_177962_a == pos2.field_177962_a && pos1.field_177960_b == pos2.field_177960_b && pos1.field_177961_c == pos2.field_177961_c); }
   class renderBlock {
     private final BreakHighlight.breakPos pos;
     private final EntityPlayer player;
     public renderBlock(BreakHighlight.breakPos pos, EntityPlayer player) { this.pos = pos; this.player = player; } void update() { this.pos.update(); BreakHighlight.this.renderBox(this.pos, this.player); } } public void onWorldRender(RenderEvent event) { if (mc.field_71439_g == null || mc.field_71441_e == null) { this.list.clear(); return; }  List<EntityPlayer> playerList = mc.field_71441_e.field_73010_i; for (EntityPlayer player : playerList) { if (this.list.containsKey(player)) { BlockPos pos = (this.list.get(player)).pos.pos; BlockPos dPos = (this.list.get(player)).pos.dPos; if (pos != null && mc.field_71441_e.func_180495_p(pos).func_185887_b((World)mc.field_71441_e, pos) < 0.0F)
           (this.list.get(player)).pos.remove();  if (dPos != null && mc.field_71441_e.func_180495_p(dPos).func_185887_b((World)mc.field_71441_e, dPos) < 0.0F)
           (this.list.get(player)).pos.removeDouble();  if (isPos2(pos, dPos))
           dPos = null;  if (pos == null && dPos == null)
           continue;  int rangeSq = ((Integer)this.range.getValue()).intValue() * ((Integer)this.range.getValue()).intValue(); int playerSq = ((Integer)this.playerRange.getValue()).intValue() * ((Integer)this.playerRange.getValue()).intValue(); if (pos != null && mc.field_71439_g.func_174818_b(pos) > rangeSq && dPos != null && mc.field_71439_g.func_174818_b(dPos) > rangeSq)
           continue;  if (pos != null && player.func_174818_b(pos) > playerSq && dPos != null && player.func_174818_b(dPos) > playerSq) { this.list.remove(player); continue; }  ((renderBlock)this.list.get(player)).update(); }  }
      } private int calcBreakTime(BlockPos pos) { if (pos == null) return -1;
     IBlockState blockState = mc.field_71441_e.func_180495_p(pos);
     float hardness = blockState.func_185887_b((World)mc.field_71441_e, pos);
     float breakSpeed = getBreakSpeed(pos, blockState);
     if (breakSpeed == -1.0F) {
       return -1;
     }
     float relativeDamage = breakSpeed / hardness / 30.0F;
     int ticks = (int)Math.ceil((0.7F / relativeDamage));
     return ticks * 50; }
   public static GSColor getRainbowColor(int damage) { return GSColor.fromHSB(((1 + damage * 32) % 11520) / 11520.0F, 1.0F, 1.0F); }
   private void renderBox(breakPos pos, EntityPlayer player) { String[] name = { player.func_70005_c_() }; BlockPos blockPos = pos.pos; if (blockPos != null) { float mineDamage = (float)(System.currentTimeMillis() - pos.start) / (float)pos.time; if (mineDamage > 1.0F) mineDamage = 1.0F;  AxisAlignedBB getSelectedBoundingBox = new AxisAlignedBB(blockPos); Vec3d getCenter = getSelectedBoundingBox.func_189972_c(); float prognum = mineDamage * 100.0F; if (((Boolean)this.showProgress.getValue()).booleanValue()) { String[] progress = { String.format("%.0f", new Object[] { Float.valueOf(prognum) }) }; if (((Integer)this.decimal.getValue()).intValue() == 1) { progress = new String[] { String.format("%.1f", new Object[] { Float.valueOf(prognum) }) }; } else if (((Integer)this.decimal.getValue()).intValue() == 2) { progress = new String[] { String.format("%.2f", new Object[] { Float.valueOf(prognum) }) }; }  RenderUtil.drawNametag(blockPos.func_177958_n() + 0.5D, blockPos.func_177956_o() + 0.39D, blockPos.func_177952_p() + 0.5D, progress, getRainbowColor((int)prognum), 1, ((Double)this.scale.getValue()).doubleValue(), 0.0D); RenderUtil.drawNametag(blockPos.func_177958_n() + 0.5D, blockPos.func_177956_o() + 0.61D, blockPos.func_177952_p() + 0.5D, name, new GSColor(this.nameColor.getColor(), 255), 1, ((Double)this.scale.getValue()).doubleValue(), 0.0D); } else { RenderUtil.drawNametag(blockPos.func_177958_n() + 0.5D, blockPos.func_177956_o() + 0.5D, blockPos.func_177952_p() + 0.5D, name, new GSColor(this.nameColor.getColor(), 255), 1, ((Double)this.scale.getValue()).doubleValue(), 0.0D); }  renderESP((new AxisAlignedBB(getCenter.field_72450_a, getCenter.field_72448_b, getCenter.field_72449_c, getCenter.field_72450_a, getCenter.field_72448_b, getCenter.field_72449_c)).func_72314_b((getSelectedBoundingBox.field_72340_a - getSelectedBoundingBox.field_72336_d) * 0.5D * MathHelper.func_76131_a(mineDamage, 0.0F, 1.0F), (getSelectedBoundingBox.field_72338_b - getSelectedBoundingBox.field_72337_e) * 0.5D * MathHelper.func_76131_a(mineDamage, 0.0F, 1.0F), (getSelectedBoundingBox.field_72339_c - getSelectedBoundingBox.field_72334_f) * 0.5D * MathHelper.func_76131_a(mineDamage, 0.0F, 1.0F)), false); }  if (!((Boolean)this.doubleMine.getValue()).booleanValue()) return;  BlockPos doubleBlockPos = pos.dPos; if (doubleBlockPos != null) { float doubleMineDamage = (float)(System.currentTimeMillis() - pos.dStart) / (float)pos.dTime; if (doubleMineDamage > 1.0F)
         doubleMineDamage = 1.0F;  AxisAlignedBB getDoubleSelectedBoundingBox = new AxisAlignedBB(doubleBlockPos); Vec3d getDoubleCenter = getDoubleSelectedBoundingBox.func_189972_c(); float doublePrognum = doubleMineDamage * 100.0F; if (((Boolean)this.showProgress.getValue()).booleanValue()) { String[] progress = { String.format("%.0f", new Object[] { Float.valueOf(doublePrognum) }) }; if (((Integer)this.decimal.getValue()).intValue() == 1) { progress = new String[] { String.format("%.1f", new Object[] { Float.valueOf(doublePrognum) }) }; } else if (((Integer)this.decimal.getValue()).intValue() == 2) { progress = new String[] { String.format("%.2f", new Object[] { Float.valueOf(doublePrognum) }) }; }  RenderUtil.drawNametag(doubleBlockPos.func_177958_n() + 0.5D, doubleBlockPos.func_177956_o() + 0.39D, doubleBlockPos.func_177952_p() + 0.5D, progress, getRainbowColor((int)doublePrognum), 1, ((Double)this.scale.getValue()).doubleValue(), 0.0D); RenderUtil.drawNametag(doubleBlockPos.func_177958_n() + 0.5D, doubleBlockPos.func_177956_o() + 0.61D, doubleBlockPos.func_177952_p() + 0.5D, name, new GSColor(this.nameColor.getColor(), 255), 1, ((Double)this.scale.getValue()).doubleValue(), 0.0D); } else { RenderUtil.drawNametag(doubleBlockPos.func_177958_n() + 0.5D, doubleBlockPos.func_177956_o() + 0.5D, doubleBlockPos.func_177952_p() + 0.5D, name, new GSColor(this.nameColor.getColor(), 255), 1, ((Double)this.scale.getValue()).doubleValue(), 0.0D); }  renderESP((new AxisAlignedBB(getDoubleCenter.field_72450_a, getDoubleCenter.field_72448_b, getDoubleCenter.field_72449_c, getDoubleCenter.field_72450_a, getDoubleCenter.field_72448_b, getDoubleCenter.field_72449_c)).func_72314_b((getDoubleSelectedBoundingBox.field_72340_a - getDoubleSelectedBoundingBox.field_72336_d) * 0.5D * MathHelper.func_76131_a(doubleMineDamage, 0.0F, 1.0F), (getDoubleSelectedBoundingBox.field_72338_b - getDoubleSelectedBoundingBox.field_72337_e) * 0.5D * MathHelper.func_76131_a(doubleMineDamage, 0.0F, 1.0F), (getDoubleSelectedBoundingBox.field_72339_c - getDoubleSelectedBoundingBox.field_72334_f) * 0.5D * MathHelper.func_76131_a(doubleMineDamage, 0.0F, 1.0F)), true); }  }
   private void renderESP(AxisAlignedBB axisAlignedBB, boolean dm) { GSColor fillColor = new GSColor(dm ? this.dColor.getValue() : this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()); GSColor outlineColor = new GSColor(dm ? this.dColor.getValue() : this.color.getValue(), ((Integer)this.outAlpha.getValue()).intValue()); switch ((String)this.renderType.getValue()) { case "Fill": RenderUtil.drawBox(axisAlignedBB, true, 0.0D, fillColor, 63); return;case "Outline": RenderUtil.drawBoundingBox(axisAlignedBB, ((Integer)this.width.getValue()).intValue(), outlineColor); return; }  RenderUtil.drawBox(axisAlignedBB, true, 0.0D, fillColor, 63); RenderUtil.drawBoundingBox(axisAlignedBB, ((Integer)this.width.getValue()).intValue(), outlineColor); } private float getBreakSpeed(BlockPos pos, IBlockState blockState) { float maxSpeed = 1.0F;
     int slot = findItem(pos);
     float speed = mc.field_71439_g.field_71071_by.func_70301_a(slot).func_150997_a(blockState);
     if (speed <= 1.0F) {
       return maxSpeed;
     }
     int efficiency = EnchantmentHelper.func_77506_a(Enchantments.field_185305_q, mc.field_71439_g.field_71071_by.func_70301_a(slot));
     if (efficiency > 0) {
       speed += (efficiency * efficiency) + 1.0F;
     }

     if (speed > maxSpeed) {
       maxSpeed = speed;
     }
     return maxSpeed; }

   public int findItem(BlockPos pos) {
     if (pos == null) return mc.field_71439_g.field_71071_by.field_70461_c;
     return findBestTool(pos, mc.field_71441_e.func_180495_p(pos));
   }

   public static int findBestTool(BlockPos pos, IBlockState state) {
     int result = mc.field_71439_g.field_71071_by.field_70461_c;
     if (state.func_185887_b((World)mc.field_71441_e, pos) > 0.0F) {
       double speed = getSpeed(state, mc.field_71439_g.func_184614_ca());
       for (int i = 0; i < 36; i++) {
         ItemStack stack = mc.field_71439_g.field_71071_by.func_70301_a(i);
         double stackSpeed = getSpeed(state, stack);
         if (stackSpeed > speed) {
           speed = stackSpeed;
           result = i;
         }
       }
     }
     return result;
   }

   public static double getSpeed(IBlockState state, ItemStack stack) {
     double str = stack.func_150997_a(state);
     int effect = EnchantmentHelper.func_77506_a(Enchantments.field_185305_q, stack);
     return Math.max(str + ((str > 1.0D) ? ((effect * effect) + 1.0D) : 0.0D), 0.0D);
   }

   public static class breakPos {
     private BlockPos pos;
     private BlockPos dPos = null; private long start;
     private long dStart;
     private long time;
     private long dTime;

     public breakPos(BlockPos pos) {
       this.pos = pos;
       this.start = System.currentTimeMillis();
       this.time = BreakHighlight.INSTANCE.calcBreakTime(pos);
     }

     public void updatePos(BlockPos pos) {
       if (this.dPos == null) {
         this.dPos = this.pos;
         this.dStart = this.start;
         this.dTime = (long)(this.time * 1.4D);
       }
       this.pos = pos;
       this.start = System.currentTimeMillis();
       this.time = BreakHighlight.INSTANCE.calcBreakTime(pos);
     }
     public long getEnd() {
       return this.start + this.time;
     }
     public void update() {
       this.time = BreakHighlight.INSTANCE.calcBreakTime(this.pos);
       if (this.dPos != null && BlockUtil.airBlocks.contains(BreakHighlight.mc.field_71441_e.func_180495_p(this.dPos).func_177230_c()))
         removeDouble();
     }

     public void remove() {
       this.pos = null;
     }
     public void removeDouble() {
       this.dPos = null;
     }
   }
 }
