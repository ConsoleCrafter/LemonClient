package com.lemonclient.api.util.render;

 public class FadeUtils
 {
   protected long start;
   protected long length;

   public FadeUtils(long ms) {
     this.length = ms;
     reset();
   }

   public void reset() {
     this.start = System.currentTimeMillis();
   }

   public boolean isEnd() {
     return (getTime() >= this.length);
   }

   public FadeUtils end() {
     this.start = System.currentTimeMillis() - this.length;
     return this;
   }

   protected long getTime() {
     return System.currentTimeMillis() - this.start;
   }

   public void setLength(long length) {
     this.length = length;
   }

   public long getLength() {
     return this.length;
   }

   public double getFadeOne() {
     return isEnd() ? 1.0D : (getTime() / this.length);
   }

   public double toDelta() {
     double value = toDelta(this.start) / this.length;
     if (value > 1.0D) value = 1.0D;
     if (value < 0.0D) value = 0.0D;
     return value;
   }

   public long toDelta(long start) {
     return System.currentTimeMillis() - start;
   }

   public double getFade(String fadeMode) {
     return getFade(fadeMode, getFadeOne());
   }

   public static double getFade(String fadeMode, double current) {
     switch (fadeMode) {
       case "FADE_IN":
         return getFadeInDefault(current);
       case "FADE_OUT":
         return getFadeOutDefault(current);
       case "FADE_EPS_IN":
         return getEpsEzFadeIn(current);
       case "FADE_EPS_OUT":
         return getEpsEzFadeOut(current);
       case "FADE_EASE_IN_QUAD":
         return easeInQuad(current);
       case "FADE_EASE_OUT_QUAD":
         return easeOutQuad(current);
     }
     return current;
   }

   public static double getFadeType(String fadeType, boolean FadeIn, double current) {
     switch (fadeType) {
       case "FADE_DEFAULT":
         return FadeIn ? getFadeInDefault(current) : getFadeOutDefault(current);
       case "FADE_EPS":
         return FadeIn ? getEpsEzFadeIn(current) : getEpsEzFadeOut(current);
       case "FADE_EASE_QUAD":
         return FadeIn ? easeInQuad(current) : easeOutQuad(current);
     }
     return FadeIn ? current : (1.0D - current);
   }

   private static double checkOne(double one) {
     return Math.max(0.0D, Math.min(1.0D, one));
   }

   public static double getFadeInDefault(double current) {
     return Math.tanh(checkOne(current) * 3.0D);
   }

   public static double getFadeOutDefault(double current) {
     return 1.0D - getFadeInDefault(current);
   }

   public static double getEpsEzFadeIn(double current) {
     return 1.0D - getEpsEzFadeOut(current);
   }

   public static double getEpsEzFadeOut(double current) {
     return Math.cos(1.5707963267948966D * checkOne(current)) * Math.cos(2.5132741228718345D * checkOne(current));
   }

   public static double easeOutQuad(double current) {
     return 1.0D - easeInQuad(current);
   }

   public static double easeInQuad(double current) {
     return checkOne(current) * checkOne(current);
   }

   public double getEpsEzFadeInGUI() {
     if (isEnd()) {
       return 1.0D;
     }
     return Math.sin(getFadeOne());
   }
 }
