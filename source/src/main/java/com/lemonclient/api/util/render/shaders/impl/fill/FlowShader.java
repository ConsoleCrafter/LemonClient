package com.lemonclient.api.util.render.shaders.impl.fill;

 import com.lemonclient.api.util.render.shaders.FramebufferShader;
 import java.awt.Color;
 import java.util.HashMap;
 import net.minecraft.client.gui.ScaledResolution;
 import net.minecraft.client.renderer.GlStateManager;
 import net.minecraft.client.renderer.RenderHelper;
 import org.lwjgl.opengl.GL11;
 import org.lwjgl.opengl.GL20;

 public class FlowShader
   extends FramebufferShader
 {
   public FlowShader() {
     super("flow.frag");
   }

   public void setupUniforms() {
     setupUniform("resolution");
     setupUniform("time");
     setupUniform("color");
     setupUniform("iterations");
     setupUniform("formuparam2");
     setupUniform("stepsize");
     setupUniform("volsteps");
     setupUniform("zoom");
     setupUniform("tile");
     setupUniform("distfading");
     setupUniform("saturation");
     setupUniform("fadeBol");
   }

   public void updateUniforms(float duplicate, float red, float green, float blue, float alpha, int iteractions, float formuparam2, float zoom, float volumSteps, float stepSize, float title, float distfading, float saturation, float cloud, int fade) {
     GL20.glUniform2f(getUniform("resolution"), (new ScaledResolution(this.mc)).func_78326_a() / duplicate, (new ScaledResolution(this.mc)).func_78328_b() / duplicate);
     GL20.glUniform1f(getUniform("time"), this.time);
     GL20.glUniform4f(getUniform("color"), red, green, blue, alpha);
     GL20.glUniform1i(getUniform("iterations"), iteractions);
     GL20.glUniform1f(getUniform("formuparam2"), formuparam2);
     GL20.glUniform1i(getUniform("volsteps"), (int)volumSteps);
     GL20.glUniform1f(getUniform("stepsize"), stepSize);
     GL20.glUniform1f(getUniform("zoom"), zoom);
     GL20.glUniform1f(getUniform("tile"), title);
     GL20.glUniform1f(getUniform("distfading"), distfading);
     GL20.glUniform1f(getUniform("saturation"), saturation);

     GL20.glUniform1i(getUniform("fadeBol"), fade);
   }

   public void stopDraw(Color color, float radius, float quality, float duplicate, float red, float green, float blue, float alpha, int iteractions, float formuparam2, float zoom, float volumSteps, float stepSize, float title, float distfading, float saturation, float cloud, int fade) {
     this.mc.field_71474_y.field_181151_V = this.entityShadows;
     this.framebuffer.func_147609_e();
     GL11.glEnable(3042);
     GL11.glBlendFunc(770, 771);
     this.mc.func_147110_a().func_147610_a(true);
     this.radius = radius;
     this.quality = quality;
     this.mc.field_71460_t.func_175072_h();
     RenderHelper.func_74518_a();
     GL11.glPushMatrix();
     startShader(duplicate, red, green, blue, alpha, iteractions, formuparam2, zoom, volumSteps, stepSize, title, distfading, saturation, cloud, fade);
     this.mc.field_71460_t.func_78478_c();
     drawFramebuffer(this.framebuffer);
     stopShader();
     this.mc.field_71460_t.func_175072_h();
     GlStateManager.func_179121_F();
     GlStateManager.func_179099_b();
   }

   public void startShader(float duplicate, float red, float green, float blue, float alpha, int iteractions, float formuparam2, float zoom, float volumSteps, float stepSize, float title, float distfading, float saturation, float cloud, int fade) {
     GL20.glUseProgram(this.program);
     if (this.uniformsMap == null) {
       this.uniformsMap = new HashMap<>();
       setupUniforms();
     }
     updateUniforms(duplicate, red, green, blue, alpha, iteractions, formuparam2, zoom, volumSteps, stepSize, title, distfading, saturation, cloud, fade);
   }

   public static final FlowShader INSTANCE = new FlowShader();
   public float time;

   public void update(double speed) {
     this.time = (float)(this.time + speed);
   }
 }
