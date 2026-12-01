package com.lemonclient.client.module.modules.dev;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.Vec3d;
 import net.minecraftforge.client.event.InputUpdateEvent;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.api.util.misc.Timing;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import me.zero.alpine.listener.Listener;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.world.World;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.world.BlockUtil;

 @Declaration(name = "BlockMove", category = Category.Dev, priority = 120)
 public class BlockMove extends Module {
   BooleanSetting middle;
   IntegerSetting delay;
   BooleanSetting only;
   BooleanSetting avoid;
   Timing timer;
   Vec3d[] sides;
   @EventHandler
   private final Listener<InputUpdateEvent> inputUpdateEventListener;

   public BlockMove() {
     this.middle = registerBoolean("Middle", true);
     this.delay = registerInteger("Delay", 250, 0, 2000);
     this.only = registerBoolean("Only In Block", true);
     this.avoid = registerBoolean("Avoid Out", true, () -> Boolean.valueOf(!((Boolean)this.only.getValue()).booleanValue()));
     this.timer = new Timing();

     this.sides = new Vec3d[] { new Vec3d(0.24D, 0.0D, 0.24D), new Vec3d(-0.24D, 0.0D, 0.24D), new Vec3d(0.24D, 0.0D, -0.24D), new Vec3d(-0.24D, 0.0D, -0.24D) };

     this.inputUpdateEventListener = new Listener<>(event -> { Vec3d vec = mc.field_71439_g.func_174791_d(); boolean air = true; AxisAlignedBB playerBox = mc.field_71439_g.field_70121_D; for (Vec3d vec3d : this.sides) { if (!air) break;  for (int i = 0; i < 2; i++) { BlockPos pos = new BlockPos(vec.func_178787_e(vec3d).func_72441_c(0.0D, i, 0.0D)); if (!BlockUtil.isAir(pos)) { AxisAlignedBB box = mc.field_71441_e.func_180495_p(pos).func_185918_c((World)mc.field_71441_e, pos); if (playerBox.func_72326_a(box)) { air = false; break; }  }  }  }  if (air) return;  if (event.getMovementInput() instanceof net.minecraft.util.MovementInputFromOptions) { if (this.timer.passedMs(((Integer)this.delay.getValue()).intValue())) { BlockPos pos = ((Boolean)this.middle.getValue()).booleanValue() ? PlayerUtil.getPlayerPos() : new BlockPos(Math.round(vec.field_72450_a), vec.field_72448_b, Math.round(vec.field_72449_c)); EnumFacing facing = mc.field_71439_g.func_174811_aO(); int x = (pos.func_177972_a(facing)).field_177962_a - pos.field_177962_a; int z = (pos.func_177972_a(facing)).field_177961_c - pos.field_177961_c; boolean addX = (x != 0); if ((event.getMovementInput()).field_187255_c) { vec = add(pos, addX, addX ? ((x < 0)) : ((z < 0))); } else if ((event.getMovementInput()).field_187256_d) { vec = add(pos, addX, addX ? ((x > 0)) : ((z > 0))); } else if ((event.getMovementInput()).field_187257_e) { vec = add(pos, !addX, addX ? ((x > 0)) : ((z < 0))); } else if ((event.getMovementInput()).field_187258_f) { vec = add(pos, !addX, addX ? ((x < 0)) : ((z > 0))); }  if (vec != null) { mc.field_71439_g.func_70107_b(vec.field_72450_a, vec.field_72448_b, vec.field_72449_c); this.timer.reset(); }  }  (event.getMovementInput()).field_187255_c = false; (event.getMovementInput()).field_187256_d = false; (event.getMovementInput()).field_187257_e = false; (event.getMovementInput()).field_187258_f = false; (event.getMovementInput()).field_192832_b = 0.0F; (event.getMovementInput()).field_78902_a = 0.0F; }  }, 200);
   }

   private Vec3d add(BlockPos pos, boolean x, boolean negative) {
     Vec3d vec;
     if (negative)
     { if (x) { vec = pos(pos.func_177982_a(-1, 0, 0)); }
       else { vec = pos(pos.func_177982_a(0, 0, -1)); }
        }
     else if (x) { vec = pos(pos.func_177982_a(1, 0, 0)); }
     else { vec = pos(pos.func_177982_a(0, 0, 1)); }

     return vec;
   }
   private Vec3d pos(BlockPos pos) {
     if (((Boolean)this.middle.getValue()).booleanValue()) return new Vec3d(pos.field_177962_a + 0.5D, pos.field_177960_b, pos.field_177961_c + 0.5D);
     Vec3d vec = new Vec3d(pos.field_177962_a, pos.field_177960_b, pos.field_177961_c);
     Vec3d lastVec = vec;
     boolean any = (!mc.field_71441_e.func_175623_d(pos) || !mc.field_71441_e.func_175623_d(pos.func_177984_a()));

     vec = new Vec3d(pos.field_177962_a - 1.0E-8D, pos.field_177960_b, pos.field_177961_c);
     if (mc.field_71441_e.func_175623_d(new BlockPos(vec)) && mc.field_71441_e.func_175623_d((new BlockPos(vec)).func_177984_a())) { lastVec = vec; }
     else { any = true; }
      vec = new Vec3d(pos.field_177962_a, pos.field_177960_b, pos.field_177961_c - 1.0E-8D);
     if (mc.field_71441_e.func_175623_d(new BlockPos(vec)) && mc.field_71441_e.func_175623_d((new BlockPos(vec)).func_177984_a())) { lastVec = vec; }
     else { any = true; }
      vec = new Vec3d(pos.field_177962_a - 1.0E-8D, pos.field_177960_b, pos.field_177961_c - 1.0E-8D);
     if (mc.field_71441_e.func_175623_d(new BlockPos(vec)) && mc.field_71441_e.func_175623_d((new BlockPos(vec)).func_177984_a())) { lastVec = vec; }
     else { any = true; }

     if (!((Boolean)this.only.getValue()).booleanValue() && !any && ((Boolean)this.avoid.getValue()).booleanValue()) return null;

     return lastVec;
   }
 }
