package com.lemonclient.client.module.modules.render;

 import com.lemonclient.api.event.events.RenderEvent;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.api.util.render.RenderUtil;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.Arrays;
 import net.minecraft.block.material.Material;
 import net.minecraft.util.EnumFacing;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import net.minecraft.util.math.RayTraceResult;
 import net.minecraft.world.World;

 @Declaration(name = "BlockHighlight", category = Category.Render)
 public class BlockHighlight
   extends Module {
   ModeSetting renderLook = registerMode("Render", Arrays.asList(new String[] { "Block", "Side" }), "Block");
   ModeSetting renderType = registerMode("Type", Arrays.asList(new String[] { "Outline", "Fill", "Both" }), "Outline");
   IntegerSetting lineWidth = registerInteger("Width", 1, 1, 5);
   ColorSetting renderColor = registerColor("Color", new GSColor(255, 0, 0, 255));

   private int lookInt;

   public void onWorldRender(RenderEvent event) {
     RayTraceResult rayTraceResult = mc.field_71476_x;

     if (rayTraceResult == null) {
       return;
     }

     EnumFacing enumFacing = mc.field_71476_x.field_178784_b;

     if (enumFacing == null) {
       return;
     }

     GSColor colorWithOpacity = new GSColor(this.renderColor.getValue(), 50);

     switch ((String)this.renderLook.getValue()) {
       case "Block":
         this.lookInt = 0;
         break;

       case "Side":
         this.lookInt = 1;
         break;
     }

     if (rayTraceResult.field_72313_a == RayTraceResult.Type.BLOCK) {
       BlockPos blockPos = rayTraceResult.func_178782_a();
       AxisAlignedBB axisAlignedBB = mc.field_71441_e.func_180495_p(blockPos).func_185918_c((World)mc.field_71441_e, blockPos);

       if (mc.field_71441_e.func_180495_p(blockPos).func_185904_a() != Material.field_151579_a) {
         switch ((String)this.renderType.getValue()) {
           case "Outline":
             renderOutline(axisAlignedBB, ((Integer)this.lineWidth.getValue()).intValue(), this.renderColor.getValue(), enumFacing, this.lookInt);
             break;

           case "Fill":
             renderFill(axisAlignedBB, colorWithOpacity, enumFacing, this.lookInt);
             break;

           case "Both":
             renderOutline(axisAlignedBB, ((Integer)this.lineWidth.getValue()).intValue(), this.renderColor.getValue(), enumFacing, this.lookInt);
             renderFill(axisAlignedBB, colorWithOpacity, enumFacing, this.lookInt);
             break;
         }
       }
     }
   }

   public void renderOutline(AxisAlignedBB axisAlignedBB, int width, GSColor color, EnumFacing enumFacing, int lookInt) {
     if (lookInt == 0) {
       RenderUtil.drawBoundingBox(axisAlignedBB, width, color);
     } else if (lookInt == 1) {
       RenderUtil.drawBoundingBoxWithSides(axisAlignedBB, width, color, findRenderingSide(enumFacing));
     }
   }

   public void renderFill(AxisAlignedBB axisAlignedBB, GSColor color, EnumFacing enumFacing, int lookInt) {
     int facing = 0;

     if (lookInt == 0) {
       facing = 63;
     } else if (lookInt == 1) {
       facing = findRenderingSide(enumFacing);
     }

     RenderUtil.drawBox(axisAlignedBB, true, 1.0D, color, facing);
   }

   private int findRenderingSide(EnumFacing enumFacing) {
     int facing = 0;

     if (enumFacing == EnumFacing.EAST) {
       facing = 32;
     } else if (enumFacing == EnumFacing.WEST) {
       facing = 16;
     } else if (enumFacing == EnumFacing.NORTH) {
       facing = 4;
     } else if (enumFacing == EnumFacing.SOUTH) {
       facing = 8;
     } else if (enumFacing == EnumFacing.UP) {
       facing = 2;
     } else if (enumFacing == EnumFacing.DOWN) {
       facing = 1;
     }

     return facing;
   }
 }
