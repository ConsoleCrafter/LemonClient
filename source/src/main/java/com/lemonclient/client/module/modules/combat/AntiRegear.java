package com.lemonclient.client.module.modules.combat;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.ArrayList;
 import java.util.Iterator;
 import java.util.List;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketPlayerDigging;
 import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.math.BlockPos;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Category;
 import net.minecraft.util.EnumHand;
 import net.minecraft.entity.Entity;

 @Declaration(name = "AntiRegear", category = Category.Combat)
 public class AntiRegear extends Module {
   public static AntiRegear INSTANCE;
   DoubleSetting reach;
   BooleanSetting packet;
   BooleanSetting swing;
   List<BlockPos> selfPlaced;
   public boolean working;
   @EventHandler
   private final Listener<PacketEvent.Send> listener;

   public AntiRegear() {
     this.reach = registerDouble("Range", 5.5D, 0.0D, 10.0D);
     this.packet = registerBoolean("Packet Break", false);
     this.swing = registerBoolean("Swing", true);
     this.selfPlaced = new ArrayList<>();

     this.listener = new Listener<>(event -> { if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) return;  if (event.getPacket() instanceof CPacketPlayerTryUseItemOnBlock) { CPacketPlayerTryUseItemOnBlock packet = (CPacketPlayerTryUseItemOnBlock)event.getPacket(); if (mc.field_71439_g.func_184586_b(packet.func_187022_c()).func_77973_b() instanceof net.minecraft.item.ItemShulkerBox) this.selfPlaced.add(packet.func_187023_a().func_177972_a(packet.func_187024_b()));  }  });
     INSTANCE = this;
   }

   public void fast() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) {
       this.working = false;
       return;
     }
     List<BlockPos> sphere = new ArrayList<>();
     for (EntityPlayer target : PlayerUtil.getNearPlayers(16.0D, 10)) {
       for (BlockPos pos : EntityUtil.getSphere(EntityUtil.getEntityPos((Entity)target), Double.valueOf(6.5D), Double.valueOf(6.5D), false, false, 0)) {
         if (!this.selfPlaced.contains(pos) && mc.field_71441_e.func_180495_p(pos).func_177230_c() instanceof net.minecraft.block.BlockShulkerBox && mc.field_71439_g.func_70011_f(pos.field_177962_a + 0.5D, pos.field_177960_b + 0.5D, pos.field_177961_c + 0.5D) <= ((Double)this.reach.getValue()).doubleValue())
           sphere.add(pos);
       }
     }
     this.working = !sphere.isEmpty();
     Iterator<BlockPos> iterator = sphere.iterator();
     if (iterator.hasNext()) {
       BlockPos pos = iterator.next();
       if (((Boolean)this.swing.getValue()).booleanValue())
         mc.field_71439_g.func_184609_a(EnumHand.MAIN_HAND);
       if (((Boolean)this.packet.getValue()).booleanValue()) {
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.START_DESTROY_BLOCK, pos, EnumFacing.UP));
         mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketPlayerDigging(CPacketPlayerDigging.Action.STOP_DESTROY_BLOCK, pos, EnumFacing.UP));
       } else {
         mc.field_71442_b.func_180512_c(pos, EnumFacing.UP);
       }
     }
     this.selfPlaced.removeIf(pos -> !(mc.field_71441_e.func_180495_p(pos).func_177230_c() instanceof net.minecraft.block.BlockShulkerBox));
   }
 }
