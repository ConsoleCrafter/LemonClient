package com.lemonclient.client.module.modules.render;
 import com.lemonclient.api.event.events.TransformSideFirstPersonEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.client.renderer.GlStateManager;
 import net.minecraft.util.EnumHandSide;
 import net.minecraftforge.client.event.EntityViewRenderEvent;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import java.util.Arrays;

 @Declaration(name = "ViewModel", category = Category.Render)
 public class ViewModel extends Module {
   ModeSetting type;
   public BooleanSetting cancelEating;
   DoubleSetting xLeft;
   DoubleSetting yLeft;
   DoubleSetting zLeft;

   public ViewModel() {
     this.type = registerMode("Type", Arrays.asList(new String[] { "Value", "FOV", "Both" }), "Value");
     this.cancelEating = registerBoolean("No Eat", false);
     this.xLeft = registerDouble("Left X", 0.0D, -2.0D, 2.0D);
     this.yLeft = registerDouble("Left Y", 0.2D, -2.0D, 2.0D);
     this.zLeft = registerDouble("Left Z", -1.2D, -2.0D, 2.0D);
     this.xRight = registerDouble("Right X", 0.0D, -2.0D, 2.0D);
     this.yRight = registerDouble("Right Y", 0.2D, -2.0D, 2.0D);
     this.zRight = registerDouble("Right Z", -1.2D, -2.0D, 2.0D);
     this.fov = registerDouble("Item FOV", 130.0D, 70.0D, 200.0D);

     this.eventListener = new Listener<>(event -> { if (((String)this.type.getValue()).equalsIgnoreCase("Value") || ((String)this.type.getValue()).equalsIgnoreCase("Both")) if (event.getEnumHandSide() == EnumHandSide.RIGHT) { GlStateManager.func_179137_b(((Double)this.xRight.getValue()).doubleValue(), ((Double)this.yRight.getValue()).doubleValue(), ((Double)this.zRight.getValue()).doubleValue()); } else if (event.getEnumHandSide() == EnumHandSide.LEFT) { GlStateManager.func_179137_b(((Double)this.xLeft.getValue()).doubleValue(), ((Double)this.yLeft.getValue()).doubleValue(), ((Double)this.zLeft.getValue()).doubleValue()); }   });

     this.fovModifierListener = new Listener<>(event -> { if (((String)this.type.getValue()).equalsIgnoreCase("FOV") || ((String)this.type.getValue()).equalsIgnoreCase("Both")) event.setFOV(((Double)this.fov.getValue()).floatValue());  });
   }

   DoubleSetting xRight;
   DoubleSetting yRight;
   DoubleSetting zRight;
   DoubleSetting fov;
   @EventHandler
   private final Listener<TransformSideFirstPersonEvent> eventListener;
   @EventHandler
   private final Listener<EntityViewRenderEvent.FOVModifier> fovModifierListener;
 }
