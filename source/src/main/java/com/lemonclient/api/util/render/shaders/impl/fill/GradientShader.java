package com.lemonclient.api.util.render.shaders.impl.fill;

 import com.lemonclient.api.util.render.shaders.FramebufferShader;
 import java.awt.Color;
 import java.util.HashMap;
 import net.minecraft.client.gui.ScaledResolution;
 import net.minecraft.client.renderer.GlStateManager;
 import net.minecraft.client.renderer.RenderHelper;
 import org.lwjgl.opengl.GL11;
 import org.lwjgl.opengl.GL20;

 public class GradientShader
   extends FramebufferShader
 {
   public GradientShader() {
     super("gradient.frag");
   }

   public void setupUniforms() {
     setupUniform("resolution");
     setupUniform("time");
     setupUniform("moreGradient");
     setupUniform("Creepy");
     setupUniform("alpha");
     setupUniform("NUM_OCTAVES");
   }

   public void updateUniforms(float duplicate, float moreGradient, float creepy, float alpha, int numOctaves) {
     GL20.glUniform2f(getUniform("resolution"), (new ScaledResolution(this.mc)).func_78326_a() / duplicate, (new ScaledResolution(this.mc)).func_78328_b() / duplicate);
     GL20.glUniform1f(getUniform("time"), this.time);
     GL20.glUniform1f(getUniform("moreGradient"), moreGradient);
     GL20.glUniform1f(getUniform("Creepy"), creepy);
     GL20.glUniform1f(getUniform("alpha"), alpha);
     GL20.glUniform1i(getUniform("NUM_OCTAVES"), numOctaves);
   }

   public static final GradientShader INSTANCE = new GradientShader();
   public float time;

   public void stopDraw(Color color, float radius, float quality, float duplicate, float moreGradient, float creepy, float alpha, int numOctaves) {
     this.mc.field_71474_y.field_181151_V = this.entityShadows;
     this.framebuffer.func_147609_e();
     GL11.glEnable(3042);
     GL11.glBlendFunc(770, 771);
     this.mc.func_147110_a().func_147610_a(true);
     this.red = color.getRed() / 255.0F;
     this.green = color.getGreen() / 255.0F;
     this.blue = color.getBlue() / 255.0F;
     this.radius = radius;
     this.quality = quality;
     this.mc.field_71460_t.func_175072_h();
     RenderHelper.func_74518_a();
     GL11.glPushMatrix();
     startShader(duplicate, moreGradient, creepy, alpha, numOctaves);
     this.mc.field_71460_t.func_78478_c();
     drawFramebuffer(this.framebuffer);
     stopShader();
     this.mc.field_71460_t.func_175072_h();
     GlStateManager.func_179121_F();
     GlStateManager.func_179099_b();
   }

   public void startShader(float duplicate, float moreGradient, float creepy, float alpha, int numOctaves) {
     GL20.glUseProgram(this.program);
     if (this.uniformsMap == null) {
       this.uniformsMap = new HashMap<>();
       setupUniforms();
     }
     updateUniforms(duplicate, moreGradient, creepy, alpha, numOctaves);
   }

   public void update(double speed) {
     this.time = (float)(this.time + speed);
   }
 }
