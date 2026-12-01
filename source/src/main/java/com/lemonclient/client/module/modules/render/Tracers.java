package com.lemonclient.client.module.modules.render;

 import com.lemonclient.api.event.events.RenderEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.util.player.social.SocialManager;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.api.util.render.RenderUtil;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.client.module.modules.gui.ColorMain;
 import java.util.Arrays;
 import net.minecraft.client.renderer.ActiveRenderInfo;
 import net.minecraft.entity.Entity;
 import net.minecraft.util.math.Vec3d;

 @Declaration(name = "Tracers", category = Category.Render)
 public class Tracers
   extends Module
 {
   IntegerSetting renderDistance = registerInteger("Distance", 100, 10, 260);
   ModeSetting pointsTo = registerMode("Draw To", Arrays.asList(new String[] { "Head", "Feet" }), "Feet");
   BooleanSetting colorType = registerBoolean("Color Sync", true);
   ColorSetting nearColor = registerColor("Near Color", new GSColor(255, 0, 0, 255));
   ColorSetting midColor = registerColor("Middle Color", new GSColor(255, 255, 0, 255));
   ColorSetting farColor = registerColor("Far Color", new GSColor(0, 255, 0, 255));

   GSColor tracerColor;

   public void onWorldRender(RenderEvent event) {
     ColorMain colorMain = (ColorMain)ModuleManager.getModule(ColorMain.class);
     mc.field_71441_e.field_72996_f.stream()
       .filter(e -> e instanceof net.minecraft.entity.player.EntityPlayer)
       .filter(e -> (e != mc.field_71439_g))
       .forEach(e -> {
           if (mc.field_71439_g.func_70032_d(e) > ((Integer)this.renderDistance.getValue()).intValue()) {
             return;
           }
           if (SocialManager.isFriend(e.func_70005_c_())) {
             this.tracerColor = colorMain.getFriendGSColor();
           } else if (SocialManager.isEnemy(e.func_70005_c_())) {
             this.tracerColor = colorMain.getEnemyGSColor();
           } else {
             if (mc.field_71439_g.func_70032_d(e) < 20.0F) {
               this.tracerColor = this.nearColor.getValue();
             }
             if (mc.field_71439_g.func_70032_d(e) >= 20.0F && mc.field_71439_g.func_70032_d(e) < 50.0F) {
               this.tracerColor = this.midColor.getValue();
             }
             if (mc.field_71439_g.func_70032_d(e) >= 50.0F) {
               this.tracerColor = this.farColor.getValue();
             }
             if (((Boolean)this.colorType.getValue()).booleanValue()) {
               this.tracerColor = getDistanceColor((int)mc.field_71439_g.func_70032_d(e));
             }
           }
           drawLineToEntityPlayer(e, this.tracerColor);
         });
   }

   public void drawLineToEntityPlayer(Entity e, GSColor color) {
     double[] xyz = interpolate(e);
     drawLine1(xyz[0], xyz[1], xyz[2], e.field_70131_O, color);
   }

   public static double[] interpolate(Entity entity) {
     double posX = interpolate(entity.field_70165_t, entity.field_70142_S);
     double posY = interpolate(entity.field_70163_u, entity.field_70137_T);
     double posZ = interpolate(entity.field_70161_v, entity.field_70136_U);
     return new double[] { posX, posY, posZ };
   }

   public static double interpolate(double now, double then) {
     return then + (now - then) * mc.func_184121_ak();
   }

   public void drawLine1(double posx, double posy, double posz, double up, GSColor color) {
     Vec3d eyes = ActiveRenderInfo.getCameraPosition().func_72441_c((mc.func_175598_ae()).field_78730_l, (mc.func_175598_ae()).field_78731_m, (mc.func_175598_ae()).field_78728_n);
     RenderUtil.prepare();
     if (((String)this.pointsTo.getValue()).equalsIgnoreCase("Head")) {
       RenderUtil.drawLine(eyes.field_72450_a, eyes.field_72448_b, eyes.field_72449_c, posx, posy + up, posz, color);
     } else {
       RenderUtil.drawLine(eyes.field_72450_a, eyes.field_72448_b, eyes.field_72449_c, posx, posy, posz, color);
     }
     RenderUtil.release();
   }

   private GSColor getDistanceColor(int distance) {
     if (distance > 50) {
       distance = 50;
     }

     int red = (int)(255.0D - distance * 5.1D);
     int green = 255 - red;

     return new GSColor(red, green, 0, 255);
   }
 }
