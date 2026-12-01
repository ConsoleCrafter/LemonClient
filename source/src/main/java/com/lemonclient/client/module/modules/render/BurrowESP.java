package com.lemonclient.client.module.modules.render;

 import com.lemonclient.api.event.events.RenderEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.player.social.SocialManager;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.api.util.render.RenderUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import net.minecraft.entity.Entity;
 import net.minecraft.init.Blocks;
 import net.minecraft.util.math.BlockPos;

 @Declaration(name = "BurrowESP", category = Category.Render)
 public class BurrowESP extends Module {
   BooleanSetting self = registerBoolean("Self", true);
   ColorSetting selfColor = registerColor("Self Color", new GSColor(0, 255, 0, 50));
   BooleanSetting friend = registerBoolean("Friend", true);
   ColorSetting friendColor = registerColor("Friend Color", new GSColor(0, 0, 255, 50));
   BooleanSetting enemy = registerBoolean("Enemy", true);
   ColorSetting enemyColor = registerColor("Enemy Color", new GSColor(255, 0, 0));
   IntegerSetting ufoAlpha = registerInteger("Alpha", 120, 0, 255);
   IntegerSetting Alpha = registerInteger("Outline Alpha", 255, 0, 255);

   public void onWorldRender(RenderEvent event) {
     for (Entity entity : mc.field_71441_e.field_73010_i) {
       BlockPos pos = EntityUtil.getEntityPos(entity);
       if (BlockUtil.getBlock(pos) != Blocks.field_150350_a) {
         String name = entity.func_70005_c_();
         if (entity == mc.field_71439_g) {
           if (((Boolean)this.self.getValue()).booleanValue()) {
             RenderUtil.drawBox(pos, 1.0D, new GSColor(this.selfColor.getValue(), ((Integer)this.ufoAlpha.getValue()).intValue()), 63);
             RenderUtil.drawBoundingBox(pos, 1.0D, 1.0F, new GSColor(this.selfColor.getValue(), ((Integer)this.Alpha.getValue()).intValue()));
           }  continue;
         }  if (SocialManager.isFriend(name)) {
           if (((Boolean)this.friend.getValue()).booleanValue()) {
             RenderUtil.drawBox(pos, 1.0D, new GSColor(this.friendColor.getValue(), ((Integer)this.ufoAlpha.getValue()).intValue()), 63);
             RenderUtil.drawBoundingBox(pos, 1.0D, 1.0F, new GSColor(this.friendColor.getValue(), ((Integer)this.Alpha.getValue()).intValue()));
           }  continue;
         }
         if (((Boolean)this.enemy.getValue()).booleanValue()) {
           RenderUtil.drawBox(pos, 1.0D, new GSColor(this.enemyColor.getValue(), ((Integer)this.ufoAlpha.getValue()).intValue()), 63);
           RenderUtil.drawBoundingBox(pos, 1.0D, 1.0F, new GSColor(this.enemyColor.getValue(), ((Integer)this.Alpha.getValue()).intValue()));
         }
       }
     }
   }
 }
