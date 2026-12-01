package com.lemonclient.client.module.modules.hud;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.HUDModule;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lukflug.panelstudio.component.IFixedComponent;
 import com.lukflug.panelstudio.hud.HUDList;
 import com.lukflug.panelstudio.setting.ILabeled;
 import com.lukflug.panelstudio.setting.Labeled;
 import com.lukflug.panelstudio.theme.ITheme;
 import java.awt.Color;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import com.lukflug.panelstudio.hud.ListComponent;
 import com.lemonclient.api.util.render.GSColor;

 @Declaration(name = "LagNotifier", category = Category.HUD, drawn = false)
 @HUDModule.Declaration(posX = 50, posZ = 50)
 public class LagNotifier extends HUDModule {
   public boolean lag;
   int tmr;
   boolean lagB;
   IntegerSetting delay;
   @EventHandler
   private final Listener<PacketEvent.Receive> receiveListener;

   public LagNotifier() {
     this.delay = registerInteger("Hide Delay Ticks", 20, 0, 60);

     this.receiveListener = new Listener<>(event -> { if (event.getPacket() instanceof net.minecraft.network.play.server.SPacketPlayerPosLook) { this.lagB = true; this.tmr = 0; }  });
   }

   public void populate(ITheme theme) {
     this.component = (IFixedComponent)new ListComponent((ILabeled)new Labeled(getName(), null, () -> true), this.position, getName(), new LagNotifierList(), 9, 1);
   }

   public void onUpdate() {
     this.tmr++;
     this.lag = (this.tmr < ((Integer)this.delay.getValue()).intValue());
   }

   private class LagNotifierList implements HUDList {
     private LagNotifierList() {}

     public int getSize() {
       return 1;
     }

     public String getItem(int index) {
       if (LagNotifier.this.lag) {
         return "Rubberband Detected [" + (((Integer)LagNotifier.this.delay.getValue()).intValue() - LagNotifier.this.tmr) + "]";
       }
       return "";
     }

     public Color getItemColor(int index) {
       return GSColor.red;
     }

     public boolean sortUp() {
       return false;
     }

     public boolean sortRight() {
       return false;
     }
   }
 }
