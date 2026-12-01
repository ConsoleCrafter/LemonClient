package com.lemonclient.client.module.modules.render;

 import com.lemonclient.api.event.events.RenderEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.ArrayList;
 import net.minecraft.client.renderer.GlStateManager;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.util.math.Vec3d;
 import org.lwjgl.opengl.GL11;

 @Declaration(name = "PlayerTrails", category = Category.Render)
 public class zTrails
   extends Module {
   BooleanSetting self = registerBoolean("Self", true);
   BooleanSetting others = registerBoolean("Others", false);
   ColorSetting color = registerColor("Color", new GSColor(255, 255, 255, 255), () -> Boolean.valueOf(true),
       Boolean.valueOf(true));
   IntegerSetting life = registerInteger("Life", 300, 0, 1000);
   IntegerSetting lineWidth = registerInteger("Line Width", 1, 1, 5);
   DoubleSetting distance = registerDouble("Distance", 10.0D, 0.0D, 20.0D);
   BooleanSetting desyncColor = registerBoolean("Desync Color", false);
   IntegerSetting speedDesyncColor = registerInteger("Speed Desync Color", 1, 0, 1000);
   long count = 0L;

   ArrayList<EntityPlayer> players = new ArrayList<>();
   ArrayList<ArrayList<Vec3d>> points = new ArrayList<>();
   ArrayList<ArrayList<GSColor>> colors = new ArrayList<>();
   ArrayList<ArrayList<Long>> lifeSpan = new ArrayList<>();

   public void onUpdate() {
     this.count += ((Integer)this.speedDesyncColor.getValue()).intValue();
     if (mc.field_71441_e == null || mc.field_71439_g == null)
       return;
     for (int i = 0; i < this.points.size(); i++) {
       if (!((ArrayList)this.points.get(i)).isEmpty()) {

         while (!((ArrayList)this.lifeSpan.get(i)).isEmpty() &&
           System.currentTimeMillis() - ((Long)((ArrayList<Long>)this.lifeSpan.get(i)).get(0)).longValue() > ((Integer)this.life.getValue()).intValue()) {
           ((ArrayList)this.lifeSpan.get(i)).remove(0);
           ((ArrayList)this.colors.get(i)).remove(0);
           ((ArrayList)this.points.get(i)).remove(0);

         }

       }
       else {

         this.points.remove(i);
         this.colors.remove(i);
         this.players.remove(i);
         this.lifeSpan.remove(i);
         i--;
       }
     }
     mc.field_71441_e.field_73010_i.forEach(e -> {
           boolean add = false;
           if (e == mc.field_71439_g) {
             if (((Boolean)this.self.getValue()).booleanValue()) {
               add = true;
             }
           } else if (((Boolean)this.others.getValue()).booleanValue()) {
             add = true;
           }
           if (add && mc.field_71439_g.func_70068_e((Entity)e) < ((Double)this.distance.getValue()).doubleValue() * ((Double)this.distance.getValue()).doubleValue()) {
             int found = -1;
             for (int i = 0; i < this.players.size(); i++) {
               if (this.players.get(i) == e) {
                 found = i;
                 break;
               }
             }
             if (found == -1) {
               this.players.add(e);
               this.points.add(new ArrayList<>());
               this.colors.add(new ArrayList<>());
               this.lifeSpan.add(new ArrayList<>());
               found = this.points.size() - 1;
             }
             ((ArrayList<Vec3d>)this.points.get(found)).add(new Vec3d(e.field_70165_t, e.field_70163_u, e.field_70161_v));
             if (((Boolean)this.desyncColor.getValue()).booleanValue()) {
               ((ArrayList<GSColor>)this.colors.get(found)).add(new GSColor(ColorSetting.getRainbowColor(this.count), this.color.getValue().getAlpha()));
             } else {
               ((ArrayList<GSColor>)this.colors.get(found)).add(new GSColor(this.color.getValue(), this.color.getValue().getAlpha()));
             }
             ((ArrayList<Long>)this.lifeSpan.get(found)).add(Long.valueOf(System.currentTimeMillis()));
           }
         });
   }

   public void onWorldRender(RenderEvent event) {
     if (mc.field_71441_e == null || mc.field_71439_g == null)
       return;
     GlStateManager.func_179094_E();
     GL11.glLineWidth(1.0F);
     GL11.glEnable(2848);
     GL11.glEnable(34383);
     GL11.glHint(3154, 4354);
     GlStateManager.func_179118_c();
     GlStateManager.func_179103_j(7425);
     GlStateManager.func_179129_p();
     GlStateManager.func_179147_l();
     GlStateManager.func_179132_a(false);
     GlStateManager.func_179090_x();
     GlStateManager.func_179140_f();

     for (int i = 0; i < this.points.size(); i++) {
       ArrayList<Vec3d> externalVec3 = this.points.get(i);
       ArrayList<GSColor> externalColor = this.colors.get(i);
       GlStateManager.func_187441_d(((Integer)this.lineWidth.getValue()).intValue());
       GlStateManager.func_187447_r(3);
       for (int j = 0; j < ((ArrayList)this.points.get(i)).size(); j++) {
         Vec3d pos = externalVec3.get(j);
         ((GSColor)externalColor.get(j)).glColor();
         GL11.glVertex3d(pos.field_72450_a - (mc.func_175598_ae()).field_78730_l, pos.field_72448_b - (mc.func_175598_ae()).field_78731_m, pos.field_72449_c - (mc.func_175598_ae()).field_78728_n);
       }
       GlStateManager.func_187437_J();
     }
     GlStateManager.func_179098_w();
     GlStateManager.func_179126_j();
     GlStateManager.func_179084_k();
     GlStateManager.func_179089_o();
     GlStateManager.func_179103_j(7424);
     GlStateManager.func_179141_d();
     GlStateManager.func_179132_a(true);
     GL11.glDisable(34383);
     GL11.glDisable(2848);
     GlStateManager.func_179124_c(1.0F, 1.0F, 1.0F);
     GL11.glLineWidth(1.0F);
     GlStateManager.func_179121_F();
   }
 }
