package shaded.websocket;

public interface MessageHandler {
  public static interface Partial<T> extends MessageHandler {
    void onMessage(T param1T, boolean param1Boolean);
  }

  public static interface Whole<T> extends MessageHandler {
    void onMessage(T param1T);
  }
}
