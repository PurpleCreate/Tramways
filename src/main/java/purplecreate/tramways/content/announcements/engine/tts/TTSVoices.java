package purplecreate.tramways.content.announcements.engine.tts;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import purplecreate.tramways.Tramways;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class TTSVoices {
  private static final Gson GSON = new Gson();
  private static final String PREFERRED_VOICE_ID = "en-GB-SoniaNeural";
  private static final Voice FALLBACK_VOICE = new Voice(
    "en-US-AriaNeural",
    "Microsoft Aria Online (Natural) - English (United States)"
  );

  // Start with a usable voice so announcement configuration and playback remain
  // available while the voice list is loading, or if loading it fails.
  public static volatile Voice DEFAULT_VOICE = FALLBACK_VOICE;
  public static volatile List<Voice> VALUES = List.of(FALLBACK_VOICE);

  private static void loadVoices() {
    List<Voice> voices = fetchVoices();
    Voice defaultVoice = chooseDefaultVoice(voices);

    if (!voices.contains(defaultVoice)) {
      voices.add(defaultVoice);
    }

    VALUES = List.copyOf(voices);
    DEFAULT_VOICE = defaultVoice;
  }

  private static List<Voice> fetchVoices() {
    List<Voice> voices = new ArrayList<>();

    try {
      HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();
      HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create("https://speech.platform.bing.com/consumer/speech/synthesize/readaloud/voices/list?trustedclienttoken=" + TTSStream.TOKEN))
        .timeout(Duration.ofSeconds(15))
        .build();
      HttpResponse<String> res = client.send(request, HttpResponse.BodyHandlers.ofString());

      if (res.statusCode() < 200 || res.statusCode() >= 300) {
        Tramways.LOGGER.warn("Fetching announcement voices returned HTTP status {}", res.statusCode());
        return voices;
      }

      JsonArray voiceList = GSON.fromJson(res.body(), JsonArray.class);
      if (voiceList == null) {
        Tramways.LOGGER.warn("Fetching announcement voices returned an empty response");
        return voices;
      }

      for (JsonElement elem : voiceList) {
        JsonObject obj = elem.getAsJsonObject();
        JsonElement shortName = obj.get("ShortName");
        JsonElement friendlyName = obj.get("FriendlyName");

        if (shortName == null || friendlyName == null) {
          continue;
        }

        voices.add(new Voice(shortName.getAsString(), friendlyName.getAsString()));
      }
    } catch (Exception e) {
      Tramways.LOGGER.warn("An error occurred whilst fetching announcement voices", e);
    }

    return voices;
  }

  static Voice chooseDefaultVoice(List<Voice> voices) {
    if (voices.isEmpty()) {
      return FALLBACK_VOICE;
    }

    for (Voice voice : voices) {
      if (voice.id().equals(PREFERRED_VOICE_ID)) {
        return voice;
      }
    }

    for (Voice voice : voices) {
      if (voice.id().startsWith("en-GB-")) {
        return voice;
      }
    }

    for (Voice voice : voices) {
      if (voice.id().startsWith("en-")) {
        return voice;
      }
    }

    return voices.get(0);
  }

  public static Optional<Voice> fromId(String id) {
    for (Voice voice : VALUES) {
      if (voice.id.equals(id)) {
        return Optional.of(voice);
      }
    }

    return Optional.empty();
  }

  public static void init() {
    // Loading the list must never hold up the client setup, and the timeout
    // and exception handling keep a missing/blocked endpoint from crashing it.
    CompletableFuture.runAsync(TTSVoices::loadVoices);
  }

  public record Voice(String id, String longName) {
    public String name() {
      return longName.replaceAll("(Microsoft |Multilingual| Online \\(Natural\\)| \\(Preview\\))", "");
    }
  }
}
