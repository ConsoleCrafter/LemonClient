package shaded.websocket.server;

 import java.util.Collections;
 import java.util.HashMap;
 import java.util.List;
 import java.util.Map;
 import shaded.websocket.Decoder;
 import shaded.websocket.Encoder;
 import shaded.websocket.Endpoint;
 import shaded.websocket.Extension;

 final class DefaultServerEndpointConfig
   implements ServerEndpointConfig
 {
   private String path;
   private Class<?> endpointClass;
   private List<String> subprotocols;
   private List<Extension> extensions;
   private List<Class<? extends Encoder>> encoders;
   private List<Class<? extends Decoder>> decoders;
   private Map<String, Object> userProperties = new HashMap<String, Object>();

   private ServerEndpointConfig.Configurator serverEndpointConfigurator;

   DefaultServerEndpointConfig(Class<?> endpointClass, String path, List<String> subprotocols, List<Extension> extensions, List<Class<? extends Encoder>> encoders, List<Class<? extends Decoder>> decoders, ServerEndpointConfig.Configurator serverEndpointConfigurator) {
     this.path = path;
     this.endpointClass = endpointClass;
     this.subprotocols = Collections.unmodifiableList(subprotocols);
     this.extensions = Collections.unmodifiableList(extensions);
     this.encoders = Collections.unmodifiableList(encoders);
     this.decoders = Collections.unmodifiableList(decoders);
     if (serverEndpointConfigurator == null) {
       this.serverEndpointConfigurator = ServerEndpointConfig.Configurator.fetchContainerDefaultConfigurator();
     } else {
       this.serverEndpointConfigurator = serverEndpointConfigurator;
     }
   }

   public Class<?> getEndpointClass() {
     return this.endpointClass;
   }

   DefaultServerEndpointConfig(Class<? extends Endpoint> endpointClass, String path) {
     this.path = path;
     this.endpointClass = endpointClass;
   }

   public List<Class<? extends Encoder>> getEncoders() {
     return this.encoders;
   }

   public List<Class<? extends Decoder>> getDecoders() {
     return this.decoders;
   }

   public String getPath() {
     return this.path;
   }

   public ServerEndpointConfig.Configurator getConfigurator() {
     return this.serverEndpointConfigurator;
   }

   public final Map<String, Object> getUserProperties() {
     return this.userProperties;
   }

   public final List<String> getSubprotocols() {
     return this.subprotocols;
   }

   public final List<Extension> getExtensions() {
     return this.extensions;
   }
 }
