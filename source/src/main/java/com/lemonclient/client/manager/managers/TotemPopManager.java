package com.lemonclient.client.manager.managers;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.event.events.TotemPopEvent;
 import com.lemonclient.api.util.chat.Notification;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.api.util.player.social.SocialManager;
 import com.mojang.realmsclient.gui.ChatFormatting;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.client.Minecraft;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.network.play.server.SPacketEntityStatus;
import me.zero.alpine.listener.EventHandler;
 import com.lemonclient.client.manager.Manager;
 import java.util.HashMap;
 import net.minecraft.world.World;
 import net.minecraft.entity.Entity;
 import com.lemonclient.client.LemonClient;

 public enum TotemPopManager implements Manager {
   INSTANCE;
   @EventHandler
   private final Listener<TotemPopEvent> totemPopEventListener;
   @EventHandler
   private final Listener<PacketEvent.Receive> packetEventListener;
   private final HashMap<String, Integer> playerPopCount;
   public String type4;
   public String self;
   public boolean friend;
   public ChatFormatting numberFormatting; public ChatFormatting friFormatting; public ChatFormatting nameFormatting; public ChatFormatting chatFormatting; public boolean sendMsgs;
   TotemPopManager() {
     this.sendMsgs = false;
     this.chatFormatting = ChatFormatting.WHITE;
     this.nameFormatting = ChatFormatting.WHITE;
     this.friFormatting = ChatFormatting.WHITE;
     this.numberFormatting = ChatFormatting.WHITE;

     this.playerPopCount = new HashMap<>();

     this.packetEventListener = new Listener<>(event -> { if (getPlayer() == null || getWorld() == null) return;  if (event.getPacket() instanceof SPacketEntityStatus) { SPacketEntityStatus packet = (SPacketEntityStatus)event.getPacket(); Entity entity = packet.func_149161_a((World)getWorld()); if (packet.func_149160_c() == 35) LemonClient.EVENT_BUS.post(new TotemPopEvent(entity));  }  });

     this.totemPopEventListener = new Listener<>(event -> {
           if (getPlayer() == null || getWorld() == null) {
             return;
           }
           if (event.getEntity() == null)
             return;
           String entityName = event.getEntity().func_70005_c_();
           if (this.playerPopCount.get(entityName) == null) {
             this.playerPopCount.put(entityName, Integer.valueOf(1));
             if (this.sendMsgs) {
               if ((Minecraft.func_71410_x()).field_71439_g.func_70005_c_().equals(entityName) && this.self.equals("Disable"))
                 return;
               String name = (entityName.equals((Minecraft.func_71410_x()).field_71439_g.func_70005_c_()) && this.self.equals("I")) ? "I" : entityName;
               if (name.equals("") || name.equals(" "))
                 return;
               if (name.equals("I") || (SocialManager.isFriend(name) && !this.type4.equals("Enemy"))) {
                 if (this.friend)
                   name = "My Friend " + name;
                 MessageBus.sendClientDeleteMessage(this.friFormatting + name + this.chatFormatting + " popped " + this.numberFormatting + '\001' + this.chatFormatting + " totem.", Notification.Type.INFO, "TotemPopCounter" + name, 1000);
               }
               if (!name.equals("I") && !SocialManager.isFriend(name) && !this.type4.equals("Friend"))
                 MessageBus.sendClientDeleteMessage(this.nameFormatting + name + this.chatFormatting + " popped " + this.numberFormatting + '\001' + this.chatFormatting + " totem.", Notification.Type.INFO, "TotemPopCounter" + name, 1000);
             }
           } else {
             int popCounter = ((Integer)this.playerPopCount.get(entityName)).intValue() + 1;
             this.playerPopCount.put(entityName, Integer.valueOf(popCounter));
             if (this.sendMsgs) {
               if ((Minecraft.func_71410_x()).field_71439_g.func_70005_c_().equals(entityName) && this.self.equals("Disable"))
                 return;
               String name = (entityName.equals((Minecraft.func_71410_x()).field_71439_g.func_70005_c_()) && this.self.equals("I")) ? "I" : entityName;
               if (name.equals("") || name.equals(" "))
                 return;
               if (name.equals("I") || (SocialManager.isFriend(name) && !this.type4.equals("Enemy"))) {
                 if (this.friend)
                   name = "My Friend " + name;
                 MessageBus.sendClientDeleteMessage(this.friFormatting + name + this.chatFormatting + " popped " + this.numberFormatting + popCounter + this.chatFormatting + " totems.", Notification.Type.INFO, "TotemPopCounter" + name, 1000);
               }
               if (!name.equals("I") && !SocialManager.isFriend(name) && !this.type4.equals("Friend"))
                 MessageBus.sendClientDeleteMessage(this.nameFormatting + name + this.chatFormatting + " popped " + this.numberFormatting + popCounter + this.chatFormatting + " totems.", Notification.Type.INFO, "TotemPopCounter" + name, 1000);
             }
           }
         });
   }
   public int getPlayerPopCount(String name) {
     if (this.playerPopCount.containsKey(name)) {
       return ((Integer)this.playerPopCount.get(name)).intValue();
     }

     return 0;
   }

   public void death(EntityPlayer entityPlayer) {
     if (!this.playerPopCount.containsKey(entityPlayer.func_70005_c_()))
       return;
     int pop = getPlayerPopCount(entityPlayer.func_70005_c_());
     if (this.sendMsgs) {
       if ((Minecraft.func_71410_x()).field_71439_g.func_70005_c_().equals(entityPlayer.func_70005_c_()) && this.self.equals("Disable"))
         return;
       String name = (entityPlayer.func_70005_c_().equals((Minecraft.func_71410_x()).field_71439_g.func_70005_c_()) && this.self.equals("I")) ? "I" : entityPlayer.func_70005_c_();
       if (name.equals("") || name.equals(" "))
         return;
       if (name.equals("I") || (SocialManager.isFriend(name) && !this.type4.equals("Enemy"))) {
         if (this.friend)
           name = "My Friend " + name;
         MessageBus.sendClientPrefixMessage(this.friFormatting + name + this.chatFormatting + " died after popping " + this.numberFormatting + getPlayerPopCount(entityPlayer.func_70005_c_()) + this.chatFormatting + " totem" + ((pop > 1) ? "s." : "."), Notification.Type.INFO);
       }
       if (!name.equals("I") && !SocialManager.isFriend(name) && !this.type4.equals("Friend"))
         MessageBus.sendClientPrefixMessage(this.nameFormatting + name + this.chatFormatting + " died after popping " + this.numberFormatting + getPlayerPopCount(entityPlayer.func_70005_c_()) + this.chatFormatting + " totem" + ((pop > 1) ? "s." : "."), Notification.Type.INFO);
     }
     this.playerPopCount.remove(entityPlayer.func_70005_c_());
   }
 }
