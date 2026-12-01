package com.lemonclient.client.module.modules.render;

 import com.lemonclient.api.setting.values.BooleanSetting;
 import me.zero.alpine.listener.Listener;
 import net.minecraftforge.client.event.RenderBlockOverlayEvent;
 import net.minecraftforge.client.event.RenderGameOverlayEvent;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.event.events.BossbarEvent;
 import com.lemonclient.client.module.Module;
 import net.minecraftforge.client.event.EntityViewRenderEvent;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.Category;
 import net.minecraft.init.MobEffects;
 import net.minecraft.block.material.Material;

 @Declaration(name = "NoRender", category = Category.Render)
 public class NoRender extends Module {
   public BooleanSetting armor;
   BooleanSetting fire;
   BooleanSetting blind;
   BooleanSetting nausea;
   public BooleanSetting hurtCam;
   public BooleanSetting noSkylight;
   public BooleanSetting noOverlay;
   BooleanSetting noBossBar;

   public NoRender() { this.armor = registerBoolean("Armor", false);
     this.fire = registerBoolean("Fire", false);
     this.blind = registerBoolean("Blind", false);
     this.nausea = registerBoolean("Nausea", false);
     this.hurtCam = registerBoolean("HurtCam", false);
     this.noSkylight = registerBoolean("Skylight", false);
     this.noOverlay = registerBoolean("No Overlay", false);
     this.noBossBar = registerBoolean("No Boss Bar", false);
     this.nameTag = registerBoolean("No NameTag", false);
     this.noCluster = registerBoolean("No Cluster", false);
     this.maxNoClusterRender = registerInteger("No Cluster Max", 5, 1, 25);

     this.currentClusterAmount = 0;

     this.blockOverlayEventListener = new Listener<>(event -> { if (((Boolean)this.fire.getValue()).booleanValue() && event.getOverlayType() == RenderBlockOverlayEvent.OverlayType.FIRE) event.setCanceled(true);  if (((Boolean)this.noOverlay.getValue()).booleanValue() && event.getOverlayType() == RenderBlockOverlayEvent.OverlayType.WATER) event.setCanceled(true);  if (((Boolean)this.noOverlay.getValue()).booleanValue() && event.getOverlayType() == RenderBlockOverlayEvent.OverlayType.BLOCK) event.setCanceled(true);  });

     this.fogDensityListener = new Listener<>(event -> { if (((Boolean)this.noOverlay.getValue()).booleanValue() && (event.getState().func_185904_a().equals(Material.field_151586_h) || event.getState().func_185904_a().equals(Material.field_151587_i))) { event.setDensity(0.0F); event.setCanceled(true); }  });

     this.renderBlockOverlayEventListener = new Listener<>(event -> { if (((Boolean)this.noOverlay.getValue()).booleanValue()) event.setCanceled(true);  });

     this.renderGameOverlayEventListener = new Listener<>(event -> { if (((Boolean)this.noOverlay.getValue()).booleanValue()) { if (event.getType().equals(RenderGameOverlayEvent.ElementType.HELMET)) event.setCanceled(true);  if (event.getType().equals(RenderGameOverlayEvent.ElementType.PORTAL)) event.setCanceled(true);  }  });

     this.bossbarEventListener = new Listener<>(event -> { if (((Boolean)this.noBossBar.getValue()).booleanValue()) event.cancel();  }); }
   public BooleanSetting nameTag;
   public BooleanSetting noCluster; IntegerSetting maxNoClusterRender; public int currentClusterAmount; @EventHandler public Listener<RenderBlockOverlayEvent> blockOverlayEventListener; @EventHandler
   private final Listener<EntityViewRenderEvent.FogDensity> fogDensityListener; @EventHandler
   private final Listener<RenderBlockOverlayEvent> renderBlockOverlayEventListener; @EventHandler
   private final Listener<RenderGameOverlayEvent> renderGameOverlayEventListener; @EventHandler
   private final Listener<BossbarEvent> bossbarEventListener; public void onUpdate() { if (((Boolean)this.blind.getValue()).booleanValue() && mc.field_71439_g.func_70644_a(MobEffects.field_76440_q))
       mc.field_71439_g.func_184589_d(MobEffects.field_76440_q);
     if (((Boolean)this.nausea.getValue()).booleanValue() && mc.field_71439_g.func_70644_a(MobEffects.field_76431_k))
       mc.field_71439_g.func_184589_d(MobEffects.field_76431_k);  } public void onRender() { this.currentClusterAmount = 0; } public boolean incrementNoClusterRender() { this.currentClusterAmount++;
     return (this.currentClusterAmount > ((Integer)this.maxNoClusterRender.getValue()).intValue()); }

   public boolean getNoClusterRender() {
     return (this.currentClusterAmount <= ((Integer)this.maxNoClusterRender.getValue()).intValue());
   }
 }
