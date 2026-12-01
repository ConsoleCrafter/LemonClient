package com.lemonclient.client.module.modules.render;

 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.util.render.Interpolation;
 import com.lemonclient.api.util.render.animation.AnimationMode;
 import com.lemonclient.api.util.render.animation.TimeAnimation;
 import java.util.ArrayList;
 import java.util.List;
 import java.util.Map;
 import java.util.concurrent.ConcurrentHashMap;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.entity.Entity;
 import net.minecraft.network.play.server.SPacketSpawnObject;
 import net.minecraft.util.math.MathHelper;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.world.DimensionType;
 import org.lwjgl.opengl.GL11;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.event.events.RenderEvent;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.network.play.server.SPacketDestroyEntities;
 import com.lemonclient.api.util.render.GSColor;

 @Declaration(name = "Trails", category = Category.Render)
 public class Trails extends Module {
   BooleanSetting arrows;
   BooleanSetting pearls;
   BooleanSetting snowballs;
   IntegerSetting time;
   ColorSetting color;
   IntegerSetting alpha;
   DoubleSetting width;
   Map<Integer, TimeAnimation> ids;
   Map<Integer, List<Trace>> traceLists;
   Map<Integer, Trace> traces;

   public Trails() { this.arrows = registerBoolean("Arrows", false);
     this.pearls = registerBoolean("Pearls", false);
     this.snowballs = registerBoolean("Snowballs", false);
     this.time = registerInteger("Time", 1, 1, 10);
     this.color = registerColor("Color", new GSColor(255, 0, 0, 255));
     this.alpha = registerInteger("Alpha", 255, 1, 255);
     this.width = registerDouble("Width", 1.600000023841858D, 0.10000000149011612D, 10.0D);

     this.ids = new ConcurrentHashMap<>();
     this.traceLists = new ConcurrentHashMap<>();
     this.traces = new ConcurrentHashMap<>();

     this.receiveListener = new Listener<>(event -> { if (mc.field_71441_e == null) return;  if (event.getPacket() instanceof SPacketSpawnObject) { SPacketSpawnObject packet = (SPacketSpawnObject)event.getPacket(); if ((((Boolean)this.pearls.getValue()).booleanValue() && packet.func_148993_l() == 65) || (((Boolean)this.arrows.getValue()).booleanValue() && packet.func_148993_l() == 60) || (((Boolean)this.snowballs.getValue()).booleanValue() && packet.func_148993_l() == 61)) { TimeAnimation animation = new TimeAnimation((((Integer)this.time.getValue()).intValue() * 1000), 0.0D, ((Integer)this.alpha.getValue()).intValue(), false, AnimationMode.LINEAR); animation.stop(); this.ids.put(Integer.valueOf(packet.func_149001_c()), animation); this.traceLists.put(Integer.valueOf(packet.func_149001_c()), new ArrayList<>()); this.traces.put(Integer.valueOf(packet.func_149001_c()), new Trace(0, null, mc.field_71441_e.field_73011_w.func_186058_p(), new Vec3d(packet.func_186880_c(), packet.func_186882_d(), packet.func_186881_e()), new ArrayList<>())); }  }  if (event.getPacket() instanceof SPacketDestroyEntities) for (int id : ((SPacketDestroyEntities)event.getPacket()).func_149098_c()) { if (this.ids.containsKey(Integer.valueOf(id))) ((TimeAnimation)this.ids.get(Integer.valueOf(id))).play();  }   }); }

   public static final Vec3d ORIGIN = new Vec3d(8.0D, 64.0D, 8.0D);

   public void onWorldRender(RenderEvent event) {
     for (Map.Entry<Integer, List<Trace>> entry : this.traceLists.entrySet())
     { GL11.glLineWidth(((Double)this.width.getValue()).floatValue());
       TimeAnimation animation = this.ids.get(entry.getKey());
       animation.add();
       GL11.glColor4f(this.color.getColor().getRed(), this.color
           .getColor().getGreen(), this.color
           .getColor().getBlue(),
           MathHelper.func_76131_a((float)(((Integer)this.alpha.getValue()).intValue() - animation.getCurrent() / 255.0D), 0.0F, 255.0F));

       entry.getValue().forEach(trace -> {
             GL11.glBegin(3);

             trace.getTrace().forEach(this::renderVec);

             GL11.glEnd();
           });
       GL11.glColor4f(this.color.getColor().getRed(), this.color
           .getColor().getGreen(), this.color
           .getColor().getBlue(),
           MathHelper.func_76131_a((float)(((Integer)this.alpha.getValue()).intValue() - animation.getCurrent() / 255.0D), 0.0F, 255.0F));

       GL11.glBegin(3);
       Trace trace = this.traces.get(entry.getKey());
       if (trace != null) {
         trace.getTrace().forEach(this::renderVec);
       }
       GL11.glEnd(); }
   } @EventHandler private final Listener<PacketEvent.Receive> receiveListener; public void onTick() { if (mc.field_71441_e == null) return;  if (this.ids.keySet().isEmpty()) return;  for (Integer id : this.ids.keySet()) { if (id == null) continue;  if (mc.field_71441_e.field_72996_f == null)
         return;  if (mc.field_71441_e.field_72996_f.isEmpty())
         return;  Trace idTrace = this.traces.get(id); Entity entity = mc.field_71441_e.func_73045_a(id.intValue()); if (entity != null) { Vec3d vec = entity.func_174791_d(); if (vec.equals(ORIGIN))
           continue;  if (!this.traces.containsKey(id) || idTrace == null) { this.traces.put(id, new Trace(0, null, mc.field_71441_e.field_73011_w.func_186058_p(), vec, new ArrayList<>())); idTrace = this.traces.get(id); }  List<Trace.TracePos> trace = idTrace.getTrace(); Vec3d vec3d = trace.isEmpty() ? vec : ((Trace.TracePos)trace.get(trace.size() - 1)).getPos(); if (!trace.isEmpty() && (vec.func_72438_d(vec3d) > 100.0D || idTrace.getType() != mc.field_71441_e.field_73011_w.func_186058_p())) { ((List<Trace>)this.traceLists.get(id)).add(idTrace); trace = new ArrayList<>(); this.traces.put(id, new Trace(((List)this.traceLists.get(id)).size() + 1, null, mc.field_71441_e.field_73011_w.func_186058_p(), vec, new ArrayList<>())); }  if (trace.isEmpty() || !vec.equals(vec3d))
           trace.add(new Trace.TracePos(vec));  }  TimeAnimation animation = this.ids.get(id); if (entity instanceof net.minecraft.entity.projectile.EntityArrow && (entity.field_70122_E || entity.field_70132_H || !entity.field_70160_al))
         animation.play();  if (animation != null && ((Integer)this.alpha.getValue()).intValue() - animation.getCurrent() <= 0.0D) { animation.stop(); this.ids.remove(id); this.traceLists.remove(id); this.traces.remove(id); }  }  } private void renderVec(Trace.TracePos tracePos) { double x = (tracePos.getPos()).field_72450_a - Interpolation.getRenderPosX();
     double y = (tracePos.getPos()).field_72448_b - Interpolation.getRenderPosY();
     double z = (tracePos.getPos()).field_72449_c - Interpolation.getRenderPosZ();
     GL11.glVertex3d(x, y, z); }

   public static class Trace
   {
     private String name;

     private int index;

     private Vec3d pos;

     private final List<TracePos> trace;
     private DimensionType type;

     public Trace(int index, String name, DimensionType type, Vec3d pos, List<TracePos> trace) {
       this.index = index;
       this.name = name;
       this.type = type;
       this.pos = pos;
       this.trace = trace;
     }

     public int getIndex() {
       return this.index;
     }

     public DimensionType getType() {
       return this.type;
     }

     public List<TracePos> getTrace() {
       return this.trace;
     }

     public String getName() {
       return this.name;
     }

     public void setName(String name) {
       this.name = name;
     }

     public void setPos(Vec3d pos) {
       this.pos = pos;
     }

     public void setIndex(int index) {
       this.index = index;
     }

     public Vec3d getPos() {
       return this.pos;
     }

     public void setType(DimensionType type) {
       this.type = type;
     }

     public static class TracePos {
       private final Vec3d pos;

       public TracePos(Vec3d pos) {
         this.pos = pos;
       }

       public Vec3d getPos() {
         return this.pos; } } } public static class TracePos { private final Vec3d pos; public TracePos(Vec3d pos) { this.pos = pos; } public Vec3d getPos() { return this.pos; }
      }

 }
