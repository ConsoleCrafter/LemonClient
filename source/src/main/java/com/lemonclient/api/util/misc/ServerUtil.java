package com.lemonclient.api.util.misc;

 import java.util.Arrays;
 import java.util.Objects;
 import net.minecraft.client.Minecraft;
 import net.minecraft.client.network.NetHandlerPlayClient;

 public class ServerUtil
 {
   static Minecraft mc = Minecraft.func_71410_x();
   private static String serverBrand;
   private static Timing timer;
   private static float[] tpsCounts;
   private static long lastUpdate;
   private static String format = "%.3f";
   private static float TPS;

   public static float getTpsFactor() {
     return 20.0F / TPS;
   }

   public static long serverRespondingTime() {
     return timer.getPassedTimeMs();
   }

   public static String getServerBrand() {
     return serverBrand;
   }

   public boolean isServerNotResponding() {
     return timer.passedMs(500L);
   }

   public ServerUtil() {
     tpsCounts = new float[10];
     format = "%.3f";
     timer = new Timing();
     TPS = 20.0F;
     lastUpdate = -1L;
     serverBrand = "";
   }

   public void update() {
     long currentTimeMillis = System.currentTimeMillis();
     if (lastUpdate == -1L) {
       lastUpdate = currentTimeMillis;
       return;
     }
     float n = (float)(currentTimeMillis - lastUpdate) / 20.0F;
     if (n == 0.0F) {
       n = 50.0F;
     }
     float n2;
     if ((n2 = 1000.0F / n) > 20.0F) {
       n2 = 20.0F;
     }
     System.arraycopy(ServerUtil.tpsCounts, 0, ServerUtil.tpsCounts, 1, ServerUtil.tpsCounts.length - 1);
     ServerUtil.tpsCounts[0] = n2;
     double n3 = 0.0D;
     float[] tpsCounts = ServerUtil.tpsCounts;
     for (int length = tpsCounts.length, i = 0; i < length; i++) {
       n3 += tpsCounts[i];
     }
     double number;
     if ((number = n3 / tpsCounts.length) > 20.0D) {
       number = 20.0D;
     }
     TPS = Float.parseFloat(String.format(format, new Object[] { Double.valueOf(number) }));
     lastUpdate = currentTimeMillis;
   }

   public static int getPing() {
     if (mc.field_71441_e == null || mc.field_71439_g == null)
       return 0;
     try {
       return ((NetHandlerPlayClient)Objects.<NetHandlerPlayClient>requireNonNull(mc.func_147114_u())).func_175102_a(mc.func_147114_u().func_175105_e().getId()).func_178853_c();
     }
     catch (Exception ex) {
       return 0;
     }
   }

   public static float getTPS() {
     return TPS;
   }

   public void setServerBrand(String serverBrand) {
     serverBrand = serverBrand;
   }

   public static void reset() {
     Arrays.fill(tpsCounts, 20.0F);
     TPS = 20.0F;
   }

   public static void onPacketReceived() {
     timer.reset();
   }
 }
