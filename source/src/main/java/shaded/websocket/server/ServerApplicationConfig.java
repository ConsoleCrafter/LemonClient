package shaded.websocket.server;

import java.util.Set;
import shaded.websocket.Endpoint;

public interface ServerApplicationConfig {
  Set<ServerEndpointConfig> getEndpointConfigs(Set<Class<? extends Endpoint>> paramSet);

  Set<Class<?>> getAnnotatedEndpointClasses(Set<Class<?>> paramSet);
}
