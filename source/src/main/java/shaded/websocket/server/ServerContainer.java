package shaded.websocket.server;

import shaded.websocket.DeploymentException;
import shaded.websocket.WebSocketContainer;

public interface ServerContainer extends WebSocketContainer {
  void addEndpoint(Class<?> paramClass) throws DeploymentException;

  void addEndpoint(ServerEndpointConfig paramServerEndpointConfig) throws DeploymentException;
}
