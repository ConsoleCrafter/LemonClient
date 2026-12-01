package com.lemonclient.api.util.misc;
 import java.net.URI;
 import shaded.websocket.ClientEndpoint;
 import shaded.websocket.RemoteEndpoint;
 import shaded.websocket.Session;
 import shaded.websocket.WebSocketContainer;
 import shaded.websocket.OnOpen;
 import shaded.websocket.OnMessage;
 import shaded.websocket.OnClose;
 import shaded.websocket.ContainerProvider;
 import shaded.websocket.CloseReason;
 import java.io.IOException;

 @ClientEndpoint
 public class WebsocketClientEndpoint {
   Session userSession = null;
   private MessageHandler messageHandler;

   public int getUserSession() {
     return (this.userSession == null) ? 0 : 1;
   }
   public void close() {
     try {
       if (this.userSession != null)
         this.userSession.close();
     } catch (IOException|NullPointerException iOException) {}
   }

   public WebsocketClientEndpoint(URI endpointURI) {
     try {
       Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
       WebSocketContainer container = ContainerProvider.getWebSocketContainer();
       this.userSession = container.connectToServer(this, endpointURI);
     } catch (Exception exception) {}
   }

   @OnOpen
   public void onOpen(Session userSession) {
     System.out.println("opening websocket");
     this.userSession = userSession;
   }

   @OnClose
   public void onClose(Session userSession, CloseReason reason) {
     System.out.println("closing websocket");
     this.userSession = null;
   }

   @OnMessage
   public void onMessage(String message) {
     if (this.messageHandler != null) {
       this.messageHandler.handleMessage(message);
     }
   }

   public void addMessageHandler(MessageHandler msgHandler) {
     this.messageHandler = msgHandler;
   }

   public void sendMessage(String message) {
     RemoteEndpoint.Async remoteEndpoint = this.userSession.getAsyncRemote();
     remoteEndpoint.sendText(message);
   }

   public static interface MessageHandler {
     void handleMessage(String param1String);
   }
 }
