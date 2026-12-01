package com.lemonclient.client.manager.managers;

 import com.lemonclient.api.event.Phase;
 import com.lemonclient.api.event.events.OnUpdateWalkingPlayerEvent;
 import com.lemonclient.api.event.events.PacketEvent;
 import com.lemonclient.api.event.events.RenderEntityEvent;
 import com.lemonclient.api.util.misc.CollectionUtil;
 import com.lemonclient.api.util.player.PlayerPacket;
 import com.lemonclient.client.manager.Manager;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.client.module.modules.render.F5Fix;
 import java.util.ArrayList;
 import java.util.List;
 import me.zero.alpine.listener.EventHandler;
 import me.zero.alpine.listener.Listener;
 import net.minecraft.client.entity.EntityPlayerSP;
 import net.minecraft.network.Packet;
 import net.minecraft.network.play.client.CPacketPlayer;
 import net.minecraft.util.math.Vec2f;
 import net.minecraft.util.math.Vec3d;
 import net.minecraftforge.fml.common.gameevent.TickEvent;

 public enum PlayerPacketManager
   implements Manager
 {
   INSTANCE; @EventHandler private final Listener<RenderEntityEvent.Return> renderEntityEventReturnListener; @EventHandler private final Listener<RenderEntityEvent.Head> renderEntityEventHeadListener; @EventHandler private final Listener<TickEvent.ClientTickEvent> tickEventListener; @EventHandler
   private final Listener<PacketEvent.PostSend> postSendListener; @EventHandler
   private final Listener<OnUpdateWalkingPlayerEvent> onUpdateWalkingPlayerEventListener; PlayerPacketManager() { this.packets = new ArrayList<>();

     this.prevServerSidePosition = Vec3d.field_186680_a;
     this.serverSidePosition = Vec3d.field_186680_a;

     this.prevServerSideRotation = Vec2f.field_189974_a;
     this.serverSideRotation = Vec2f.field_189974_a;
     this.clientSidePitch = Vec2f.field_189974_a;

     this.onUpdateWalkingPlayerEventListener = new Listener<>(event -> { if (event.getPhase() != Phase.BY || this.packets.isEmpty()) return;  PlayerPacket packet = (PlayerPacket)CollectionUtil.maxOrNull(this.packets, PlayerPacket::getPriority); if (packet != null) { event.cancel(); event.apply(packet); }  this.packets.clear(); });

     this.postSendListener = new Listener<>(event -> { if (event.isCancelled()) return;  Packet<?> rawPacket = event.getPacket(); EntityPlayerSP player = getPlayer(); if (player != null && rawPacket instanceof CPacketPlayer) { CPacketPlayer packet = (CPacketPlayer)rawPacket; if (packet.field_149480_h) this.serverSidePosition = new Vec3d(packet.field_149479_a, packet.field_149477_b, packet.field_149478_c);  if (packet.field_149481_i) { this.serverSideRotation = new Vec2f(packet.field_149476_e, packet.field_149473_f); player.field_70759_as = packet.field_149476_e; }  }  }, -200);

     this.tickEventListener = new Listener<>(event -> { if (event.phase != TickEvent.Phase.START) return;  this.prevServerSidePosition = this.serverSidePosition; this.prevServerSideRotation = this.serverSideRotation; });

     this.renderEntityEventHeadListener = new Listener<>(event -> { if (!ModuleManager.isModuleEnabled(F5Fix.class)) return;  EntityPlayerSP player = getPlayer(); if (player == null || player.func_184218_aH() || event.getType() != RenderEntityEvent.Type.TEXTURE || event.getEntity() != player) return;  this.clientSidePitch = new Vec2f(player.field_70127_C, player.field_70125_A); player.field_70127_C = this.prevServerSideRotation.field_189983_j; player.field_70125_A = this.serverSideRotation.field_189983_j; });

     this.renderEntityEventReturnListener = new Listener<>(event -> { if (!ModuleManager.isModuleEnabled(F5Fix.class)) return;  EntityPlayerSP player = getPlayer(); if (player == null || player.func_184218_aH() || event.getType() != RenderEntityEvent.Type.TEXTURE || event.getEntity() != player) return;  player.field_70127_C = this.clientSidePitch.field_189982_i; player.field_70125_A = this.clientSidePitch.field_189983_j; }); }

   private Vec2f clientSidePitch;

   private Vec2f serverSideRotation;

   private Vec2f prevServerSideRotation;
   private Vec3d serverSidePosition;
   private Vec3d prevServerSidePosition;
   private final List<PlayerPacket> packets;

   public void addPacket(PlayerPacket packet) {
     this.packets.add(packet);
   }

   public Vec3d getPrevServerSidePosition() {
     return this.prevServerSidePosition;
   }

   public Vec3d getServerSidePosition() {
     return this.serverSidePosition;
   }

   public Vec2f getPrevServerSideRotation() {
     return this.prevServerSideRotation;
   }

   public Vec2f getServerSideRotation() {
     return this.serverSideRotation;
   }
 }
