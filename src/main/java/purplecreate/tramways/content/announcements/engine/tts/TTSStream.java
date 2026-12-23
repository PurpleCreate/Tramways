package purplecreate.tramways.content.announcements.engine.tts;

import purplecreate.tramways.Tramways;

import java.io.*;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletionStage;

public class TTSStream extends PipedInputStream {
  private static final HttpClient HTTP = HttpClient.newHttpClient();

  private static final String PATH_AUDIO = "Path:audio\r\n";

  private final WebSocket ws;
  private final String requestId = UUID.randomUUID().toString().replace("-", "").toUpperCase();
  private final PipedOutputStream out = new PipedOutputStream();

  public TTSStream(TTSVoices.Voice voice, String content) throws IOException {
    super(64*1024);
    connect(out);

    Tramways.LOGGER.debug("Created TTS Stream with ID {} for announcement \"{}\"", requestId, content);

    ws = HTTP
      .newWebSocketBuilder()
      .header("Origin", "https://speech.microsoft.com")
      .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:162.0) Gecko/20100101 Firefox/162.0")
      .buildAsync(TTSRegion.next().uri(), new TTSListener())
      .join();

    Tramways.LOGGER.debug("Connected to TTS API");

    ws.sendText(generateSpeechCfg(), true);
    ws.sendText(generateSynthCtx(), true);
    ws.sendText(generateRequest(voice, content), true);
  }

  private String generateSpeechCfg() {
    return """
      Path: speech.config\r
      X-RequestId: %s\r
      X-Timestamp: %s\r
      Content-Type: application/json\r
      \r
      {"context":{"system":{"name":"SpeechSDK","version":"1.50.0","build":"JavaScript","lang":"JavaScript"},"os":{"platform":"Browser/Win32","name":"Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:162.0) Gecko/20100101 Firefox/162.0","version":"5.0 (Windows)"}}}
      """.formatted(requestId, Instant.now().toString());
  }

  private String generateSynthCtx() {
    return """
      Path: synthesis.context\r
      X-RequestId: %s\r
      X-Timestamp: %s\r
      Content-Type: application/json\r
      \r
      {"synthesis":{"audio":{"metadataOptions":{"bookmarkEnabled":false,"punctuationBoundaryEnabled":"false","sentenceBoundaryEnabled":"false","sessionEndEnabled":true,"visemeEnabled":false,"wordBoundaryEnabled":"false"},"outputFormat":"audio-24khz-48kbitrate-mono-mp3"},"language":{"autoDetection":false}}}
      """.formatted(requestId, Instant.now().toString());
  }

  private String generateRequest(TTSVoices.Voice voice, String content) {
    return """
      Path: ssml\r
      X-RequestId: %s\r
      X-Timestamp: %s\r
      Content-Type: application/ssml+xml\r
      \r
      <speak version="1.0" xmlns="http://www.w3.org/2001/10/synthesis" xml:lang="%s">
        <voice name="%s">
          <prosody pitch="+0Hz" rate="+0%%" volume="+0%%">
            %s
          </prosody>
        </voice>
      </speak>
      """.formatted(requestId, Instant.now().toString(), voice.id().substring(0, 5), voice.id(), content);
  }

  @Override
  public void close() throws IOException {
    super.close();
    ws.sendClose(WebSocket.NORMAL_CLOSURE, "");
  }

  private class TTSListener implements WebSocket.Listener {
    @Override
    public CompletionStage<?> onBinary(WebSocket webSocket, ByteBuffer data, boolean last) {
      byte[] message = new byte[data.remaining()];
      int start = -1;

      data.get(message);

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
        try {
          out.write(message, start, message.length - start);
        } catch (IOException e) {
          throw new RuntimeException(e);
        }
      }

      return WebSocket.Listener.super.onBinary(webSocket, data, last);
    }

    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
      String message = data.toString();

      if (message.contains("Path:turn.end")) {
        Tramways.LOGGER.debug("End of TTS Stream with ID {}", requestId);

        try {
          out.close();
        } catch (IOException e) {
          throw new RuntimeException(e);
        }
      }

      return WebSocket.Listener.super.onText(webSocket, data, last);
    }

    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
      Tramways.LOGGER.debug("Disconnected from TTS API ({}, {})", statusCode, reason);
      return WebSocket.Listener.super.onClose(webSocket, statusCode, reason);
    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {
      Tramways.LOGGER.warn("An error occurred in the TTS Websocket connection", error);
    }
  }
}