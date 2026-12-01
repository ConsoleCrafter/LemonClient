package com.lemonclient.api.util.chat;

 import java.util.Map;
 import java.util.concurrent.ConcurrentHashMap;
 import java.util.function.Consumer;
 import net.minecraft.client.Minecraft;
 import net.minecraft.client.gui.GuiNewChat;
 import net.minecraft.util.text.ITextComponent;
 import net.minecraft.util.text.TextComponentString;

 public class ChatUtil
   extends SubscriberImpl {
   public static Minecraft mc = Minecraft.func_71410_x();
   private static final Map<Integer, Map<String, Integer>> message_ids = new ConcurrentHashMap<>(); static {
     counter = new SkippingCounter(1337, i -> (i.intValue() != -1));
   }
   private static final SkippingCounter counter;
   public void clear() {
     if (mc.field_71456_v != null)
     {
       message_ids.values().forEach(m -> m.values().forEach(id -> deleteMessage(id.intValue())));
     }

     message_ids.clear();
     counter.reset();
   }

   public static void sendMessage(String message) {
     sendMessage(message, 0);
   }

   public static void sendClientMessage(String append, String modulename) {
     sendDeleteMessage(append, modulename, 1000);
   }

   public static void sendMessage(String message, int id) {
     sendComponent((ITextComponent)new TextComponentString((message == null) ? "null" : message), id);
   }

   public static void sendComponent(ITextComponent component) {
     sendComponent(component, 0);
   }

   public static void sendComponent(ITextComponent c, int id) {
     applyIfPresent(g -> g.func_146234_a(c, id));
   }

   public void sendDeleteMessageScheduled(String message, String uniqueWord, int senderID) {
     Integer id = ((Map<String, Integer>)message_ids.computeIfAbsent(Integer.valueOf(senderID), v -> new ConcurrentHashMap<>())).computeIfAbsent(uniqueWord, v -> Integer.valueOf(counter.next()));

     mc.func_152344_a(() -> sendMessage(message, id.intValue()));
   }

   public static void sendDeleteMessage(String message, String uniqueWord, int senderID) {
     Integer id = ((Map<String, Integer>)message_ids.computeIfAbsent(Integer.valueOf(senderID), v -> new ConcurrentHashMap<>())).computeIfAbsent(uniqueWord, v -> Integer.valueOf(counter.next()));

     sendMessage(message, id.intValue());
   }

   public void deleteMessage(String uniqueWord, int senderID) {
     Map<String, Integer> map = message_ids.get(Integer.valueOf(senderID));
     if (map != null) {

       Integer id = map.remove(uniqueWord);
       if (id != null)
       {
         deleteMessage(id.intValue());
       }
     }
   }

   public static void deleteMessage(int id) {
     applyIfPresent(g -> g.func_146242_c(id));
   }

   public static void applyIfPresent(Consumer<GuiNewChat> consumer) {
     GuiNewChat chat = getChatGui();
     if (chat != null)
     {
       consumer.accept(chat);
     }
   }

   public static GuiNewChat getChatGui() {
     if (mc.field_71456_v != null)
     {
       return mc.field_71456_v.func_146158_b();
     }

     return null;
   }
 }
