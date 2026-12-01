package com.lemonclient.client.module.modules.combat;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.util.misc.Timing;
 import com.lemonclient.api.util.player.BurrowUtil;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.client.module.Module.Declaration;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketHeldItemChange;
 import net.minecraft.util.EnumHand;
 import net.minecraft.util.math.BlockPos;
 import net.minecraftforge.client.event.InputUpdateEvent;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Category;
 import net.minecraft.entity.EntityLivingBase;
 import net.minecraft.entity.Entity;
 import com.lemonclient.api.util.world.MotionUtil;
 import com.lemonclient.api.util.world.HoleUtil;
 import com.lemonclient.api.util.player.InventoryUtil;
 import com.lemonclient.api.util.world.BlockUtil;

 @Declaration(name = "AutoSkull", category = Category.Combat)
 public class AutoSkull extends Module {
   BooleanSetting moving;
   IntegerSetting delay;
   BooleanSetting packet;
   BooleanSetting rotate;
   BooleanSetting swing;
   BooleanSetting onlyHoles;

   public AutoSkull() {
     this.moving = registerBoolean("Moving", false);
     this.delay = registerInteger("Delay", 50, 0, 1000);
     this.packet = registerBoolean("Packet Place", true);
     this.rotate = registerBoolean("Rotate", false);
     this.swing = registerBoolean("Swing", true);
     this.onlyHoles = registerBoolean("Only Holes", false);
     this.packetSwitch = registerBoolean("Packet Switch", true);
     this.disableAfter = registerBoolean("Disable After", true);
     this.disable = registerBoolean("Auto Disable", true);
     this.timer = new Timing();

     this.inputUpdateEventListener = new Listener<>(event -> { if (!((Boolean)this.disable.getValue()).booleanValue()) return;  if (event.getMovementInput() instanceof net.minecraft.util.MovementInputFromOptions) { if ((event.getMovementInput()).field_78901_c) disable();  if ((event.getMovementInput()).field_187255_c || (event.getMovementInput()).field_187256_d || (event.getMovementInput()).field_187257_e || (event.getMovementInput()).field_187258_f) { double posY = mc.field_71439_g.field_70163_u - this.y; if (posY * posY > 0.25D) disable();  }  }  });
   }

   BooleanSetting packetSwitch;
   BooleanSetting disableAfter;
   BooleanSetting disable;
   Timing timer;
   double y;
   @EventHandler
   private final Listener<InputUpdateEvent> inputUpdateEventListener;

   public void onEnable() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) {
       disable();
       return;
     }
     this.y = mc.field_71439_g.field_70163_u;
   }

   public void fast() {
     if (mc.field_71441_e == null || mc.field_71439_g == null || mc.field_71439_g.field_70128_L) {
       return;
     }
     if (((Boolean)this.onlyHoles.getValue()).booleanValue() && !HoleUtil.isInHole((Entity)mc.field_71439_g, true, true, false)) {
       return;
     }
     if (!((Boolean)this.moving.getValue()).booleanValue() && MotionUtil.isMoving((EntityLivingBase)mc.field_71439_g))
       return;
     int slot = InventoryUtil.findSkullSlot();
     if (slot == -1)
       return;  BlockPos pos = PlayerUtil.getPlayerPos();
     if (BurrowUtil.getFirstFacing(pos) == null || !BlockUtil.isAir(pos))
       return;
     if (this.timer.passedMs(((Integer)this.delay.getValue()).intValue())) {
       run(slot, () -> BurrowUtil.placeBlock(pos, EnumHand.MAIN_HAND, ((Boolean)this.rotate.getValue()).booleanValue(), ((Boolean)this.packet.getValue()).booleanValue(), false, ((Boolean)this.swing.getValue()).booleanValue()));
       if (((Boolean)this.disableAfter.getValue()).booleanValue()) disable();
       this.timer.reset();
     }
   }

   private void run(int slot, Runnable runnable) {
     int oldslot = mc.field_71439_g.field_71071_by.field_70461_c;
     if (slot < 0 || slot == oldslot) {
       runnable.run();
       return;
     }
     if (((Boolean)this.packetSwitch.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(slot)); }
     else { mc.field_71439_g.field_71071_by.field_70461_c = slot; }
      runnable.run();
     if (((Boolean)this.packetSwitch.getValue()).booleanValue()) { mc.field_71439_g.field_71174_a.func_147297_a((Packet)new CPacketHeldItemChange(oldslot)); }
     else { mc.field_71439_g.field_71071_by.field_70461_c = oldslot; }

   }
 }
