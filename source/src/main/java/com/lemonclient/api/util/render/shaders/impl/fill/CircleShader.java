package com.lemonclient.api.util.render.shaders.impl.fill;

 import com.lemonclient.api.util.render.shaders.FramebufferShader;
 import java.awt.Color;
 import java.util.HashMap;
 import net.minecraft.client.gui.ScaledResolution;
 import net.minecraft.client.renderer.GlStateManager;
 import net.minecraft.client.renderer.RenderHelper;
 import org.lwjgl.opengl.GL11;
 import org.lwjgl.opengl.GL20;

 public class CircleShader
   extends FramebufferShader
 {
   public CircleShader() {
     super("circle.frag");
   }

   public void setupUniforms() {
     setupUniform("resolution");
     setupUniform("time");
     setupUniform("colors");
     setupUniform("PI");
     setupUniform("rad");
   }

   public void updateUniforms(float duplicate, Color color, Double PI, Double rad) {
     GL20.glUniform2f(getUniform("resolution"), (new ScaledResolution(this.mc)).func_78326_a() / duplicate, (new ScaledResolution(this.mc)).func_78328_b() / duplicate);
     GL20.glUniform1f(getUniform("time"), this.time);
     GL20.glUniform1f(getUniform("PI"), PI.floatValue());
     GL20.glUniform1f(getUniform("rad"), rad.floatValue());
     GL20.glUniform4f(getUniform("colors"), color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
   }

   public void stopDraw(float duplicate, Color color, Double PI, Double rad) {
     this.mc.field_71474_y.field_181151_V = this.entityShadows;
     this.framebuffer.func_147609_e();
     GL11.glEnable(3042);
     GL11.glBlendFunc(770, 771);
     this.mc.func_147110_a().func_147610_a(true);
     this.mc.field_71460_t.func_175072_h();
     RenderHelper.func_74518_a();
     GL11.glPushMatrix();
     startShader(duplicate, color, PI, rad);
     this.mc.field_71460_t.func_78478_c();
     drawFramebuffer(this.framebuffer);
     stopShader();
     this.mc.field_71460_t.func_175072_h();
     GlStateManager.func_179121_F();
     GlStateManager.func_179099_b();
   }

   public void startShader(float duplicate, Color color, Double PI, Double rad) {
     GL20.glUseProgram(this.program);
     if (this.uniformsMap == null) {
       this.uniformsMap = new HashMap<>();
       setupUniforms();
     }
     updateUniforms(duplicate, color, PI, rad);
   }

   public static final CircleShader INSTANCE = new CircleShader();
   public float time;

   public void update(double speed) {
     this.time = (float)(this.time + speed);
   }
 }
