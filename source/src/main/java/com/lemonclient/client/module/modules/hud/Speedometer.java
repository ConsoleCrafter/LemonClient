package com.lemonclient.client.module.modules.hud;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.util.world.TimerUtils;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lukflug.panelstudio.component.IFixedComponent;
 import com.lukflug.panelstudio.hud.HUDList;
 import com.lukflug.panelstudio.setting.ILabeled;
 import java.awt.Color;
 import java.util.ArrayDeque;
 import java.util.Arrays;
 import java.util.Collection;
 import java.util.Iterator;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.client.entity.EntityPlayerSP;
 import net.minecraftforge.fml.common.gameevent.TickEvent;
import me.zero.alpine.listener.EventHandler;
 import com.lukflug.panelstudio.theme.ITheme;
 import com.lemonclient.client.module.HUDModule;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.client.module.Category;
 import com.lukflug.panelstudio.setting.Labeled;
 import com.lukflug.panelstudio.hud.ListComponent;

 @Declaration(name = "Speedometer", category = Category.HUD, drawn = false)
 @HUDModule.Declaration(posX = 0, posZ = 70)
 public class Speedometer extends HUDModule {
   private static final String MPS = "m/s";
   private static final String KMH = "km/h";
   private static final String MPH = "mph";
   ModeSetting speedUnit;
   BooleanSetting averageSpeed;
   IntegerSetting averageSpeedTicks;
   private final ArrayDeque<Double> speedDeque;
   private String speedString;
   @EventHandler
   private final Listener<TickEvent.ClientTickEvent> listener;

   public Speedometer() {
     this.speedUnit = registerMode("Unit", Arrays.asList(new String[] { "m/s", "km/h", "mph" }), "km/h");
     this.averageSpeed = registerBoolean("Average Speed", true);
     this.averageSpeedTicks = registerInteger("Average Time", 20, 5, 100);

     this.speedDeque = new ArrayDeque<>();
     this.speedString = "";

     this.listener = new Listener<>(event -> { if (event.phase != TickEvent.Phase.END) return;  EntityPlayerSP player = mc.field_71439_g; if (player == null) return;  String unit = (String)this.speedUnit.getValue(); double speed = calcSpeed(player, unit); double displaySpeed = speed; if (((Boolean)this.averageSpeed.getValue()).booleanValue()) { if (speed > 0.0D || player.field_70173_aa % 4 == 0) { this.speedDeque.add(Double.valueOf(speed)); } else { this.speedDeque.pollFirst(); }  while (!this.speedDeque.isEmpty() && this.speedDeque.size() > ((Integer)this.averageSpeedTicks.getValue()).intValue()) this.speedDeque.poll();  displaySpeed = average(this.speedDeque); }  this.speedString = String.format("%.2f", new Object[] { Double.valueOf(displaySpeed) }) + ' ' + unit; });
   }

   protected void onDisable() {
     this.speedDeque.clear();
     this.speedString = "";
   }

   private double calcSpeed(EntityPlayerSP player, String unit) {
     double tps = 1000.0D / TimerUtils.getTickLength();
     double xDiff = player.field_70165_t - player.field_70169_q;
     double zDiff = player.field_70161_v - player.field_70166_s;

     double speed = Math.hypot(xDiff, zDiff) * tps;

     switch (unit) {
       case "km/h":
         speed *= 3.6D;
         break;
       case "mph":
         speed *= 2.237D;
         break;
     }

     return speed;
   }

   private double average(Collection<Double> collection) {
     if (collection.isEmpty()) return 0.0D;

     double sum = 0.0D;
     int size = 0;

     for (Iterator<Double> iterator = collection.iterator(); iterator.hasNext(); ) { double element = ((Double)iterator.next()).doubleValue();
       sum += element;
       size++; }

     return sum / size;
   }

   public void populate(ITheme theme) {
     this.component = (IFixedComponent)new ListComponent((ILabeled)new Labeled(getName(), null, () -> true), this.position, getName(), new SpeedLabel(), 9, 1);
   }

   private class SpeedLabel implements HUDList { private SpeedLabel() {}

     public int getSize() {
       return 1;
     }

     public String getItem(int index) {
       return Speedometer.this.speedString;
     }

     public Color getItemColor(int index) {
       return new Color(255, 255, 255);
     }

     public boolean sortUp() {
       return false;
     }

     public boolean sortRight() {
       return false;
     } }

 }
