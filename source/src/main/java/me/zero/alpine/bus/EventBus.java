package me.zero.alpine.bus;

 import java.util.Arrays;
 import me.zero.alpine.listener.Listenable;
 import me.zero.alpine.listener.Listener;

 public interface EventBus
 {
   void subscribe(Listenable paramListenable);

   void subscribe(Listener paramListener);

   default void subscribeAll(Listenable... listenables) {
     Arrays.<Listenable>stream(listenables).forEach(this::subscribe);
   }

   default void subscribeAll(Iterable<Listenable> listenables) {
     listenables.forEach(this::subscribe);
   }

   default void subscribeAll(Listener... listeners) {
     Arrays.<Listener>stream(listeners).forEach(this::subscribe);
   }

   void unsubscribe(Listenable paramListenable);

   void unsubscribe(Listener paramListener);

   default void unsubscribeAll(Listenable... listenables) {
     Arrays.<Listenable>stream(listenables).forEach(this::unsubscribe);
   }

   default void unsubscribeAll(Iterable<Listenable> listenables) {
     listenables.forEach(this::unsubscribe);
   }

   default void unsubscribeAll(Listener... listeners) {
     Arrays.<Listener>stream(listeners).forEach(this::unsubscribe);
   }

   void post(Object paramObject);
 }
