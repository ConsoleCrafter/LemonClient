package com.lemonclient.api.util.misc;

 public class Timing {
   private long time = -1L;

   public boolean passedS(double s) {
     return passedMs((long)s * 1000L);
   }

   public boolean passedDms(double dms) {
     return passedMs((long)dms * 10L);
   }

   public boolean passedDs(double ds) {
     return passedMs((long)ds * 100L);
   }

   public boolean passedMs(long ms) {
     return passedNS(convertToNS(ms));
   }

   public boolean passedNS(long ns) {
     return (System.nanoTime() - this.time >= ns);
   }

   public boolean passedX(double dms) {
     return (getMs(System.nanoTime() - this.time) >= (long)(dms * 3.0D));
   }

   public long getPassedTimeMs() {
     return getMs(System.nanoTime() - this.time);
   }

   public void reset() {
     this.time = System.nanoTime();
   }

   public void set() {
     this.time = System.currentTimeMillis();
   }

   public void setMs(long ms) {
     this.time = System.nanoTime() - convertToNS(ms);
   }

   public long getTime() {
     return System.nanoTime() - this.time;
   }
   public void setTime(long set) {
     this.time = System.nanoTime() - set;
   }

   public long getMs(long time) {
     return time / 1000000L;
   }

   public long convertToNS(long time) {
     return time * 1000000L;
   }

   public boolean passedTick(double tick) {
     return passedMs((long)tick * 50L);
   }
 }
