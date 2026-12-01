package me.zero.alpine.bus;

 import java.lang.reflect.Field;
 import java.util.Arrays;
 import java.util.List;
 import java.util.Map;
 import java.util.Objects;
 import java.util.concurrent.ConcurrentHashMap;
 import java.util.concurrent.CopyOnWriteArrayList;
 import java.util.stream.Collectors;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listenable;
 import me.zero.alpine.listener.Listener;

 public class EventManager
   implements EventBus
 {
   private final Map<Listenable, List<Listener>> SUBSCRIPTION_CACHE = new ConcurrentHashMap<>();

   private final Map<Class<?>, List<Listener>> SUBSCRIPTION_MAP = new ConcurrentHashMap<>();

   public void subscribe(Listenable listenable) {
     List<Listener> listeners = this.SUBSCRIPTION_CACHE.computeIfAbsent(listenable, o -> (List)Arrays.<Field>stream(o.getClass().getDeclaredFields()).filter(EventManager::isValidField).map(field -> asListener(listenable, field)).filter(Objects::nonNull).collect(Collectors.toList()));

     listeners.forEach(this::subscribe);
   }

   public void subscribe(Listener listener) {
     List<Listener> listeners = this.SUBSCRIPTION_MAP.computeIfAbsent(listener.getTarget(), target -> new CopyOnWriteArrayList());

     int index = 0;
     for (; index < listeners.size() &&
       listener.getPriority() <= ((Listener)listeners.get(index)).getPriority(); index++);

     listeners.add(index, listener);
   }

   public void unsubscribe(Listenable listenable) {
     List<Listener> objectListeners = this.SUBSCRIPTION_CACHE.get(listenable);
     if (objectListeners == null) {
       return;
     }
     this.SUBSCRIPTION_MAP.values().forEach(listeners -> listeners.removeIf(objectListeners::contains));
   }

   public void unsubscribe(Listener listener) {
     ((List)this.SUBSCRIPTION_MAP.get(listener.getTarget())).removeIf(l -> l.equals(listener));
   }

   public void post(Object event) {
     List<Listener> listeners = this.SUBSCRIPTION_MAP.get(event.getClass());
     if (listeners != null) {
       listeners.forEach(listener -> listener.invoke(event));
     }
   }

   private static boolean isValidField(Field field) {
     return (field.isAnnotationPresent((Class)EventHandler.class) && Listener.class.isAssignableFrom(field.getType()));
   }

   private static Listener asListener(Listenable listenable, Field field) {
     try {
       boolean accessible = field.isAccessible();
       field.setAccessible(true);
       Listener listener = (Listener)field.get(listenable);
       field.setAccessible(accessible);

       if (listener == null) {
         return null;
       }
       return listener;
     } catch (IllegalAccessException e) {
       return null;
     }
   }
 }
