package com.lemonclient.client.module.modules.render;
 import com.google.common.collect.Sets;
 import com.lemonclient.api.event.events.RenderEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.util.player.PlayerUtil;
 import com.lemonclient.api.util.player.RotationUtil;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.api.util.render.RenderUtil;
 import com.lemonclient.api.util.world.EntityUtil;
 import com.lemonclient.api.util.world.HoleUtil;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.Arrays;
 import java.util.HashSet;
 import java.util.List;
 import java.util.concurrent.ConcurrentHashMap;
 import net.minecraft.init.Blocks;
 import net.minecraft.util.math.AxisAlignedBB;
 import net.minecraft.util.math.BlockPos;
 import com.lemonclient.client.module.Module;

 @Declaration(name = "HoleESP", category = Category.Render)
 public class HoleESP extends Module {
   public IntegerSetting range = registerInteger("Range", 5, 1, 20);
   IntegerSetting Yrange = registerInteger("Y Range", 5, 1, 20);

   BooleanSetting single = registerBoolean("1x1", true);
   BooleanSetting Double = registerBoolean("2x1", true);
   BooleanSetting fourBlocks = registerBoolean("2x2", true);
   BooleanSetting custom = registerBoolean("Custom", true);
   ModeSetting type = registerMode("Render", Arrays.asList(new String[] { "Outline", "Fill", "Both" }), "Both");
   ModeSetting mode = registerMode("Mode", Arrays.asList(new String[] { "Air", "Ground", "Flat", "Slab", "Double" }), "Air");
   BooleanSetting hideOwn = registerBoolean("Hide Own", false);
   BooleanSetting flatOwn = registerBoolean("Flat Own", false);
   BooleanSetting fov = registerBoolean("In Fov", false);
   DoubleSetting slabHeight = registerDouble("Slab Height", 0.5D, 0.0D, 2.0D);
   DoubleSetting outslabHeight = registerDouble("Outline Height", 0.5D, 0.0D, 2.0D);
   IntegerSetting width = registerInteger("Width", 1, 1, 10);
   ColorSetting bedrockColor = registerColor("Bedrock Color", new GSColor(0, 255, 0));
   ColorSetting obsidianColor = registerColor("Obsidian Color", new GSColor(255, 0, 0));
   ColorSetting twobedrockColor = registerColor("2x1 Bedrock Color", new GSColor(0, 255, 0));
   ColorSetting twoobsidianColor = registerColor("2x1 Obsidian Color", new GSColor(255, 0, 0));
   ColorSetting fourColor = registerColor("2x2 Color", new GSColor(255, 0, 0));
   ColorSetting customColor = registerColor("Custom Color", new GSColor(0, 0, 255));
   IntegerSetting alpha = registerInteger("Alpha", 50, 0, 255);
   IntegerSetting ufoAlpha = registerInteger("UFOAlpha", 255, 0, 255);

   private ConcurrentHashMap<AxisAlignedBB, GSColor> holes;

   public void onUpdate() {
     if (mc.field_71439_g == null || mc.field_71441_e == null) {
       return;
     }

     if (this.holes == null) {
       this.holes = new ConcurrentHashMap<>();
     } else {
       this.holes.clear();
     }

     HashSet<BlockPos> possibleHoles = Sets.newHashSet();
     List<BlockPos> blockPosList = EntityUtil.getSphere(PlayerUtil.getPlayerPos(), ((Integer)this.range.getValue()).doubleValue(), ((Integer)this.Yrange.getValue()).doubleValue(), false, false, 0);

     for (BlockPos pos : blockPosList) {

       if (((Boolean)this.fov.getValue()).booleanValue() && !RotationUtil.isInFov(pos)) {
         continue;
       }

       if (!mc.field_71441_e.func_180495_p(pos).func_177230_c().equals(Blocks.field_150350_a)) {
         continue;
       }
       if (mc.field_71441_e.func_180495_p(pos.func_177982_a(0, -1, 0)).func_177230_c().equals(Blocks.field_150350_a))
         continue;
       if (!mc.field_71441_e.func_180495_p(pos.func_177982_a(0, 1, 0)).func_177230_c().equals(Blocks.field_150350_a)) {
         continue;
       }
       if (mc.field_71441_e.func_180495_p(pos.func_177982_a(0, 2, 0)).func_177230_c().equals(Blocks.field_150350_a)) {
         possibleHoles.add(pos);
       }
     }
     possibleHoles.forEach(pos -> {
           HoleUtil.HoleInfo holeInfo = HoleUtil.isHole(pos, false, false, true);
           HoleUtil.HoleType holeType = holeInfo.getType();
           if (holeType != HoleUtil.HoleType.NONE) {
             HoleUtil.BlockSafety holeSafety = holeInfo.getSafety();
             AxisAlignedBB centreBlocks = holeInfo.getCentre();
             if (centreBlocks == null) {
               return;
             }
             if (((Boolean)this.fourBlocks.getValue()).booleanValue() && holeType == HoleUtil.HoleType.FOUR) {
               GSColor colour = new GSColor(this.fourColor.getValue(), 255);
               this.holes.put(centreBlocks, colour);
             } else if (((Boolean)this.custom.getValue()).booleanValue() && holeType == HoleUtil.HoleType.CUSTOM) {
               GSColor colour = new GSColor(this.customColor.getValue(), 255);
               this.holes.put(centreBlocks, colour);
             } else if (((Boolean)this.Double.getValue()).booleanValue() && holeType == HoleUtil.HoleType.DOUBLE) {
               GSColor colour;
               if (holeSafety == HoleUtil.BlockSafety.UNBREAKABLE) {
                 colour = new GSColor(this.twobedrockColor.getValue(), 255);
               } else {
                 colour = new GSColor(this.twoobsidianColor.getValue(), 255);
               }
               this.holes.put(centreBlocks, colour);
             } else if (((Boolean)this.single.getValue()).booleanValue() && holeType == HoleUtil.HoleType.SINGLE) {
               GSColor colour;
               if (holeSafety == HoleUtil.BlockSafety.UNBREAKABLE) {
                 colour = new GSColor(this.bedrockColor.getValue(), 255);
               } else {
                 colour = new GSColor(this.obsidianColor.getValue(), 255);
               }
               this.holes.put(centreBlocks, colour);
             }
           }
         });
   }

   public void onWorldRender(RenderEvent event) {
     if (mc.field_71439_g == null || mc.field_71441_e == null || this.holes == null || this.holes.isEmpty()) {
       return;
     }

     this.holes.forEach(this::renderHoles);
   }

   private void renderHoles(AxisAlignedBB hole, GSColor color) {
     switch ((String)this.type.getValue()) {
       case "Outline":
         renderOutline(hole, color);
         break;

       case "Fill":
         renderFill(hole, color);
         break;

       case "Both":
         renderOutline(hole, color);
         renderFill(hole, color);
         break;
     }
   }

   private void renderFill(AxisAlignedBB hole, GSColor color) {
     GSColor fillColor = new GSColor(color, ((Integer)this.alpha.getValue()).intValue());
     int ufoAlpha = ((Integer)this.ufoAlpha.getValue()).intValue() * 50 / 255;

     if (((Boolean)this.hideOwn.getValue()).booleanValue() && hole.func_72326_a(mc.field_71439_g.func_174813_aQ()))
       return;
     switch ((String)this.mode.getValue()) {
       case "Air":
         if (((Boolean)this.flatOwn.getValue()).booleanValue() && hole.func_72326_a(mc.field_71439_g.func_174813_aQ())) {
           RenderUtil.drawBox(hole, true, 1.0D, fillColor, ufoAlpha, 1); break;
         }
         RenderUtil.drawBox(hole, true, 1.0D, fillColor, ufoAlpha, 63);
         break;

       case "Ground":
         RenderUtil.drawBox(hole.func_72317_d(0.0D, -1.0D, 0.0D), true, 1.0D, new GSColor(fillColor, ufoAlpha), fillColor.getAlpha(), 63);
         break;

       case "Flat":
         RenderUtil.drawBox(hole, true, 1.0D, fillColor, ufoAlpha, 1);
         break;

       case "Slab":
         if (((Boolean)this.flatOwn.getValue()).booleanValue() && hole.func_72326_a(mc.field_71439_g.func_174813_aQ())) {
           RenderUtil.drawBox(hole, true, 1.0D, fillColor, ufoAlpha, 1); break;
         }
         RenderUtil.drawBox(hole, false, ((Double)this.slabHeight.getValue()).doubleValue(), fillColor, ufoAlpha, 63);
         break;

       case "Double":
         if (((Boolean)this.flatOwn.getValue()).booleanValue() && hole.func_72326_a(mc.field_71439_g.func_174813_aQ())) {
           RenderUtil.drawBox(hole, true, 1.0D, fillColor, ufoAlpha, 1); break;
         }
         RenderUtil.drawBox(hole.func_186666_e(hole.field_72337_e + 1.0D), true, 2.0D, fillColor, ufoAlpha, 63);
         break;
     }
   }

   private void renderOutline(AxisAlignedBB hole, GSColor color) {
     GSColor outlineColor = new GSColor(color, 255);

     if (((Boolean)this.hideOwn.getValue()).booleanValue() && hole.func_72326_a(mc.field_71439_g.func_174813_aQ()))
       return;
     switch ((String)this.mode.getValue()) {
       case "Air":
         if (((Boolean)this.flatOwn.getValue()).booleanValue() && hole.func_72326_a(mc.field_71439_g.func_174813_aQ())) {
           RenderUtil.drawBoundingBoxWithSides(hole, ((Integer)this.width.getValue()).intValue(), outlineColor, ((Integer)this.ufoAlpha.getValue()).intValue(), 1); break;
         }
         RenderUtil.drawBoundingBox(hole, ((Integer)this.width.getValue()).intValue(), outlineColor, ((Integer)this.ufoAlpha.getValue()).intValue());
         break;

       case "Ground":
         RenderUtil.drawBoundingBox(hole.func_72317_d(0.0D, -1.0D, 0.0D), ((Integer)this.width.getValue()).intValue(), new GSColor(outlineColor, ((Integer)this.ufoAlpha.getValue()).intValue()), outlineColor.getAlpha());
         break;

       case "Flat":
         RenderUtil.drawBoundingBoxWithSides(hole, ((Integer)this.width.getValue()).intValue(), outlineColor, ((Integer)this.ufoAlpha.getValue()).intValue(), 1);
         break;

       case "Slab":
         if (((Boolean)this.flatOwn.getValue()).booleanValue() && hole.func_72326_a(mc.field_71439_g.func_174813_aQ())) {
           RenderUtil.drawBoundingBoxWithSides(hole, ((Integer)this.width.getValue()).intValue(), outlineColor, ((Integer)this.ufoAlpha.getValue()).intValue(), 1); break;
         }
         RenderUtil.drawBoundingBox(hole.func_186666_e(hole.field_72338_b + ((Double)this.outslabHeight.getValue()).doubleValue()), ((Integer)this.width.getValue()).intValue(), outlineColor, ((Integer)this.ufoAlpha.getValue()).intValue());
         break;

       case "Double":
         if (((Boolean)this.flatOwn.getValue()).booleanValue() && hole.func_72326_a(mc.field_71439_g.func_174813_aQ())) {
           RenderUtil.drawBoundingBoxWithSides(hole, ((Integer)this.width.getValue()).intValue(), outlineColor, ((Integer)this.ufoAlpha.getValue()).intValue(), 1); break;
         }
         RenderUtil.drawBoundingBox(hole.func_186666_e(hole.field_72337_e + 1.0D), ((Integer)this.width.getValue()).intValue(), outlineColor, ((Integer)this.ufoAlpha.getValue()).intValue());
         break;
     }
   }
 }
