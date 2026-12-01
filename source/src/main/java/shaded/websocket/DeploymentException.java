package shaded.websocket;

 public class DeploymentException
   extends Exception
 {
   public DeploymentException(String message) {
     super(message);
   }

   public DeploymentException(String message, Throwable cause) {
     super(message, cause);
   }
 }
