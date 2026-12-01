package com.lemonclient.client.module.modules.hud;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lukflug.panelstudio.component.IFixedComponent;
 import com.lukflug.panelstudio.hud.HUDList;
 import com.lukflug.panelstudio.setting.ILabeled;
 import java.awt.Color;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.client.Minecraft;
 import net.minecraft.client.entity.EntityPlayerSP;
 import net.minecraft.entity.Entity;
 import net.minecraftforge.fml.common.gameevent.TickEvent;
import me.zero.alpine.listener.EventHandler;
 import com.lukflug.panelstudio.theme.ITheme;
 import com.lemonclient.client.module.HUDModule;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.client.module.Category;
 import com.lukflug.panelstudio.setting.Labeled;
 import com.lukflug.panelstudio.hud.ListComponent;

 @Declaration(name = "Coordinates", category = Category.HUD, drawn = false)
 @HUDModule.Declaration(posX = 0, posZ = 0)
 public class Coordinates extends HUDModule {
   BooleanSetting showNetherOverworld;
   BooleanSetting thousandsSeparator;
   IntegerSetting decimalPlaces;
   private final String[] coordinateString;
   @EventHandler
   private final Listener<TickEvent.ClientTickEvent> listener;

   public Coordinates() {
     this.showNetherOverworld = registerBoolean("Show Nether", true);
     this.thousandsSeparator = registerBoolean("Thousands Separator", true);
     this.decimalPlaces = registerInteger("Decimal Places", 1, 0, 5);

     this.coordinateString = new String[] { "", "" };

     this.listener = new Listener<>(event -> { if (event.phase != TickEvent.Phase.END) return;  Entity viewEntity = mc.func_175606_aa(); EntityPlayerSP player = mc.field_71439_g; if (viewEntity == null && player == null) return;  EntityPlayerSP entityPlayerSP1 = (EntityPlayerSP)(viewEntity == null ? player : viewEntity);   int dimension = ((Entity)entityPlayerSP1).field_71093_bK; this.coordinateString[0] = "XYZ " + getFormattedCoords(((Entity)entityPlayerSP1).field_70165_t, ((Entity)entityPlayerSP1).field_70163_u, ((Entity)entityPlayerSP1).field_70161_v); switch (dimension) { case -1: this.coordinateString[1] = "Overworld " + getFormattedCoords(((Entity)entityPlayerSP1).field_70165_t * 8.0D, ((Entity)entityPlayerSP1).field_70163_u, ((Entity)entityPlayerSP1).field_70161_v * 8.0D); break;case 0: this.coordinateString[1] = "Nether " + getFormattedCoords(((Entity)entityPlayerSP1).field_70165_t / 8.0D, ((Entity)entityPlayerSP1).field_70163_u, ((Entity)entityPlayerSP1).field_70161_v / 8.0D); break; }  });
   }

   private String getFormattedCoords(double x, double y, double z) {
     return roundOrInt(x) + ", " + roundOrInt(y) + ", " + roundOrInt(z);
   }

   private String roundOrInt(double input) {
     String separatorFormat;
     if (((Boolean)this.thousandsSeparator.getValue()).booleanValue()) {
       separatorFormat = ",";
     } else {
       separatorFormat = "";
     }

     return String.format('%' + separatorFormat + '.' + this.decimalPlaces.getValue() + 'f', new Object[] { Double.valueOf(input) });
   }

   public void populate(ITheme theme) {
     this.component = (IFixedComponent)new ListComponent((ILabeled)new Labeled(getName(), null, () -> true), this.position, getName(), new CoordinateLabel(), 9, 1);
   }

   private class CoordinateLabel implements HUDList { private CoordinateLabel() {}

     public int getSize() {
       EntityPlayerSP player = Coordinates.mc.field_71439_g;
       int dimension = (player != null) ? player.field_71093_bK : 1;

       if (((Boolean)Coordinates.this.showNetherOverworld.getValue()).booleanValue() && (dimension == -1 || dimension == 0)) {
         return 2;
       }
       return 1;
     }

     public String getItem(int index) {
       return Coordinates.this.coordinateString[index];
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
