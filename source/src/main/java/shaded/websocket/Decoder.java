package shaded.websocket;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.ByteBuffer;

public interface Decoder {
  void init(EndpointConfig paramEndpointConfig);

  void destroy();

  public static interface TextStream<T> extends Decoder {
    T decode(Reader param1Reader) throws DecodeException, IOException;
  }

  public static interface Text<T> extends Decoder {
    T decode(String param1String) throws DecodeException;

    boolean willDecode(String param1String);
  }

  public static interface BinaryStream<T> extends Decoder {
    T decode(InputStream param1InputStream) throws DecodeException, IOException;
  }

  public static interface Binary<T> extends Decoder {
    T decode(ByteBuffer param1ByteBuffer) throws DecodeException;

    boolean willDecode(ByteBuffer param1ByteBuffer);
  }
}
