package shaded.websocket;

import java.util.List;

public interface Extension {
  String getName();

  List<Parameter> getParameters();

  public static interface Parameter {
    String getName();

    String getValue();
  }
}
