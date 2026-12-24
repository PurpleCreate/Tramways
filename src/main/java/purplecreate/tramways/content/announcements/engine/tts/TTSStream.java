package purplecreate.tramways.content.announcements.engine.tts;

import purplecreate.tramways.Tramways;

import java.io.*;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.concurrent.CompletionStage;

public class TTSStream extends PipedInputStream {
  private static final HttpClient HTTP = HttpClient.newHttpClient();
  private static final String PATH_AUDIO = "Path:audio\r\n";

  private WebSocket ws = null;
  private final String requestId = TTSSecurity.randomUUID();
  private final PipedOutputStream out = new PipedOutputStream();

  private boolean writeNextDataDirect = false;

  public TTSStream(TTSVoices.Voice voice, String content) throws IOException {
    super();
    connect(out);

    Tramways.LOGGER.debug("Created TTS Stream with ID {} for announcement \"{}\"", requestId, content);

    Exception lastException = null;
    for (TTSHost host : TTSHost.SYNTHESIS_ORDER) {
      try {
        ws = HTTP
          .newWebSocketBuilder()
          .connectTimeout(Duration.ofSeconds(5))
          .header("Origin", TTSSecurity.EXTENSION_ORIGIN)
          .header("User-Agent", TTSSecurity.EDGE_USER_AGENT)
          .buildAsync(host.generateSynthesisURI(), new TTSListener())
          .join();

        break;
      } catch (Exception e) {
        Tramways.LOGGER.warn("Failed to connect to {}, fetching TTS", host.name(), e);
        lastException = e;
      }
    }

    if (ws == null) {
      throw new IOException("Failed to connect to TTS server. See above logs for more information.", lastException);
    }

    Tramways.LOGGER.debug("Connected to TTS API");

    ws.sendText(generateSpeechCfg(), true).join();
    ws.sendText(generateRequest(voice, content), true).join();
  }

  private String generateSpeechCfg() {
    return """
      Content-Type:application/json; charset=utf-8\r
      Path:speech.config\r
      \r
      {"context":{"synthesis":{"audio":{"metadataoptions":{"sentenceBoundaryEnabled":"false","wordBoundaryEnabled":"false"},"outputFormat":"audio-24khz-48kbitrate-mono-mp3"}}}}
      """;
  }

  private String generateRequest(TTSVoices.Voice voice, String content) {
    return """
      X-RequestId:%s\r
      Content-Type:application/ssml+xml\r
      Path:ssml\r
      \r
      <speak version="1.0" xmlns="http://www.w3.org/2001/10/synthesis" xml:lang="%s">
        <voice name="%s">
          <prosody pitch="+0Hz" rate="+0%%" volume="+0%%">
            %s
          </prosody>
        </voice>
      </speak>
      """.formatted(requestId, voice.locale(), voice.id(), content);
  }

  @Override
  public void close() throws IOException {
    super.close();
    ws.sendClose(WebSocket.NORMAL_CLOSURE, "");
  }

  private class TTSListener implements WebSocket.Listener {
    @Override
    public CompletionStage<?> onBinary(WebSocket ws, ByteBuffer data, boolean last) {
      byte[] message = new byte[data.remaining()];
      int start = -1;

      data.get(message);

      if (writeNextDataDirect) {
        writeNextDataDirect = !last;

        try {
          out.write(message);
        } catch (IOException e) {
          throw new RuntimeException(e);
        }
      } else {
        for (int i = 0; i < message.length - PATH_AUDIO.length(); i++) {
          boolean found = true;

          for (int j = 0; j < PATH_AUDIO.length(); j++) {
            if (message[i + j] != PATH_AUDIO.charAt(j)) {
              found = false;
              break;
            }
          }

          if (found) {
            start = i + PATH_AUDIO.length();
            break;
          }
        }

        if (start > -1) {
          writeNextDataDirect = !last;

          try {
            out.write(message, start, message.length - start);
          } catch (IOException e) {
            throw new RuntimeException(e);
          }
        }
      }

      ws.request(1);
      return null;
    }

    @Override
    public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
      String message = data.toString();

      if (message.contains("Path:turn.end")) {
        Tramways.LOGGER.debug("End of TTS Stream with ID {}", requestId);

        try {
          out.close();
          ws.sendClose(WebSocket.NORMAL_CLOSURE, "");
        } catch (IOException e) {
          throw new RuntimeException(e);
        }
      }

      ws.request(1);
      return null;
    }

    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
      Tramways.LOGGER.debug("Disconnected from TTS API ({}, {})", statusCode, reason);
      return null;
    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {
      Tramways.LOGGER.warn("An error occurred in the TTS Websocket connection", error);
    }
  }
}