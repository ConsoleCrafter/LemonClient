package com.lemonclient.client.module.modules.render;

 import com.lemonclient.api.event.events.RenderEvent;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.api.util.render.RenderUtil;
 import com.lemonclient.api.util.world.BlockUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.List;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;

 @Declaration(name = "ShulkerESP", category = Category.Render)
 public class ShulkerESP
   extends Module {
   IntegerSetting range = registerInteger("Range", 24, 0, 256);
   ColorSetting color = registerColor("Color", new GSColor(255, 255, 255));
   IntegerSetting alpha = registerInteger("Alpha", 75, 0, 255);
   IntegerSetting outlineAlpha = registerInteger("Outline Alpha", 125, 0, 255);

   public void onWorldRender(RenderEvent event) {
     List<BlockPos> storage = EntityUtil.getSphere(PlayerUtil.getPlayerPos(), Double.valueOf(((Integer)this.range.getValue()).doubleValue()), Double.valueOf(((Integer)this.range.getValue()).doubleValue()), false, false, 0);
     storage.removeIf(p -> (!(BlockUtil.getBlock(p) instanceof net.minecraft.block.BlockShulkerBox) || mc.field_71439_g.func_70011_f(p.func_177958_n() + 0.5D, p.func_177956_o() + 0.5D, p.func_177952_p() + 0.5D) > ((Integer)this.range.getValue()).intValue()));
     for (BlockPos pos : storage) {
       RenderUtil.drawBox(pos, 1.0D, new GSColor(this.color.getValue(), ((Integer)this.alpha.getValue()).intValue()), 63);
       RenderUtil.drawBoundingBox(new AxisAlignedBB(pos), 1.0D, new GSColor(this.color.getValue(), ((Integer)this.outlineAlpha.getValue()).intValue()), ((Integer)this.outlineAlpha.getValue()).intValue());
     }
   }
 }
