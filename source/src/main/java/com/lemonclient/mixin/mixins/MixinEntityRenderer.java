package com.lemonclient.mixin.mixins;

 import com.lemonclient.api.util.chat.notification.NotificationsManager;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.client.module.modules.render.NoRender;
 import com.lemonclient.client.module.modules.render.RenderTweaks;
 import net.minecraft.client.multiplayer.WorldClient;
 import net.minecraft.client.renderer.EntityRenderer;
 import net.minecraft.util.math.RayTraceResult;
 import net.minecraft.util.math.Vec3d;
 import org.spongepowered.asm.mixin.Mixin;
 import org.spongepowered.asm.mixin.Shadow;
 import org.spongepowered.asm.mixin.injection.At;
 import org.spongepowered.asm.mixin.injection.Inject;
 import org.spongepowered.asm.mixin.injection.Redirect;
 import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

 @Mixin({EntityRenderer.class})
 public abstract class MixinEntityRenderer
 {
   @Inject(method = {"updateCameraAndRender"}, at = {@At("RETURN")})
   public void updateCameraAndRender$Inject$RETURN(float partialTicks, long nanoTime, CallbackInfo ci) {
     NotificationsManager.render();
     NotificationsManager.drawNotifications();
   }

   @Redirect(method = {"orientCamera"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/WorldClient;rayTraceBlocks(Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/RayTraceResult;"))
   public RayTraceResult rayTraceBlocks(WorldClient world, Vec3d start, Vec3d end) {
     RenderTweaks renderTweaks = (RenderTweaks)ModuleManager.getModule(RenderTweaks.class);

     if (renderTweaks.isEnabled() && ((Boolean)renderTweaks.viewClip.getValue()).booleanValue()) {
       return null;
     }
     return world.func_72933_a(start, end);
   }

   @Shadow
   public abstract void func_175072_h();

   @Inject(method = {"hurtCameraEffect"}, at = {@At("HEAD")}, cancellable = true)
   public void hurtCameraEffect(float ticks, CallbackInfo callbackInfo) {
     NoRender noRender = (NoRender)ModuleManager.getModule(NoRender.class);

     if (noRender.isEnabled() && ((Boolean)noRender.hurtCam.getValue()).booleanValue())
       callbackInfo.cancel();
   }
 }
