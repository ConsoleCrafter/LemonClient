package com.lemonclient.api.util.render.shaders.impl.outline;

 import com.lemonclient.api.util.render.shaders.FramebufferShader;
 import java.awt.Color;
 import java.util.HashMap;
 import java.util.function.Predicate;
 import net.minecraft.client.renderer.GlStateManager;
 import net.minecraft.client.renderer.RenderHelper;
 import org.lwjgl.opengl.GL11;
 import org.lwjgl.opengl.GL20;

 public final class GlowShader
   extends FramebufferShader
 {
   public float time = 0.0F;

   public GlowShader() {
     super("glow.frag");
   }

   public void setupUniforms() {
     setupUniform("texture");
     setupUniform("texelSize");
     setupUniform("color");
     setupUniform("divider");
     setupUniform("radius");
     setupUniform("maxSample");
     setupUniform("alpha0");
   }

   public void updateUniforms(Color color, float radius, float quality, boolean gradientAlpha, int alpha) {
     GL20.glUniform1i(getUniform("texture"), 0);
     GL20.glUniform2f(getUniform("texelSize"), 1.0F / this.mc.field_71443_c * radius * quality, 1.0F / this.mc.field_71440_d * radius * quality);
     GL20.glUniform3f(getUniform("color"), color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F);
     GL20.glUniform1f(getUniform("divider"), 140.0F);
     GL20.glUniform1f(getUniform("radius"), radius);
     GL20.glUniform1f(getUniform("maxSample"), 10.0F);
     GL20.glUniform1f(getUniform("alpha0"), gradientAlpha ? -1.0F : (alpha / 255.0F));
   }

   public void stopDraw(Color color, float radius, float quality, boolean gradientAlpha, int alpha) {
     this.mc.field_71474_y.field_181151_V = this.entityShadows;
     this.framebuffer.func_147609_e();
     GL11.glEnable(3042);
     GL11.glBlendFunc(770, 771);
     this.mc.func_147110_a().func_147610_a(true);
     this.mc.field_71460_t.func_175072_h();
     RenderHelper.func_74518_a();
     startShader(color, radius, quality, gradientAlpha, alpha);
     this.mc.field_71460_t.func_78478_c();
     drawFramebuffer(this.framebuffer);
     stopShader();
     this.mc.field_71460_t.func_175072_h();
     GlStateManager.func_179121_F();
     GlStateManager.func_179099_b();
   }

   public void stopDraw(Color color, float radius, float quality, boolean gradientAlpha, int alpha, Predicate<Boolean> fill) {
     this.mc.field_71474_y.field_181151_V = this.entityShadows;
     this.framebuffer.func_147609_e();
     GL11.glEnable(3042);
     GL11.glBlendFunc(770, 771);
     this.mc.func_147110_a().func_147610_a(true);
     this.mc.field_71460_t.func_175072_h();
     RenderHelper.func_74518_a();
     startShader(color, radius, quality, gradientAlpha, alpha);
     this.mc.field_71460_t.func_78478_c();
     drawFramebuffer(this.framebuffer);
     fill.test(Boolean.valueOf(true));
     drawFramebuffer(this.framebuffer);
     stopShader();
     this.mc.field_71460_t.func_175072_h();
     GlStateManager.func_179121_F();
     GlStateManager.func_179099_b();
   }

   public void startShader(Color color, float radius, float quality, boolean gradientAlpha, int alpha) {
     GL11.glPushMatrix();
     GL20.glUseProgram(this.program);
     if (this.uniformsMap == null) {
       this.uniformsMap = new HashMap<>();
       setupUniforms();
     }
     updateUniforms(color, radius, quality, gradientAlpha, alpha);
   }

   public static final GlowShader INSTANCE = new GlowShader();
 }
