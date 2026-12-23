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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TTSVoices {
  private static final Gson GSON = new Gson();

  private static final String URL = "https://eastus.api.speech.microsoft.com/texttospeech/acc/v3.0-beta1/vcg/voices";
  private static final String QUERY = "{\"queryCondition\":{\"items\":[{\"name\":\"VoiceTypeList\",\"value\":\"StandardVoice,OwnBatchVoice\",\"operatorKind\":\"Contains\"}]}}";

  public static final Voice DEFAULT_VOICE;
  public static final List<Voice> VALUES;

  static {
    Optional<Voice> defaultVoice = Optional.empty();
    List<Voice> voices = new ArrayList<>();
    HttpResponse<String> res;

    try (HttpClient http = HttpClient.newHttpClient()) {
      res = http.send(
        HttpRequest
          .newBuilder()
          .uri(URI.create(URL))
          .header("Origin", "https://speech.microsoft.com")
          .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:162.0) Gecko/20100101 Firefox/162.0")
          .header("Content-Type", "application/json")
          .POST(HttpRequest.BodyPublishers.ofString(QUERY))
          .build(),
        HttpResponse.BodyHandlers.ofString()
      );

      for (JsonElement elem : GSON.fromJson(res.body(), JsonArray.class)) {
        JsonObject obj = elem.getAsJsonObject().getAsJsonObject("properties");

        if (!obj.get("FrontendVoiceType").getAsString().equals("Neural")) {
          continue;
        }

        Voice voice = new Voice(obj.get("ShortName").getAsString(), obj.get("DisplayName").getAsString(), obj.get("LocaleDescription").getAsString());
        voices.add(voice);

        if (voice.id().equals("en-GB-SoniaNeural")) {
          defaultVoice = Optional.of(voice);
        }
      }
    } catch (Throwable e) {
      throw new RuntimeException("An error occurred whilst fetching announcement voices. Check your internet connection and try again.", e);
    }

    DEFAULT_VOICE = defaultVoice.orElseThrow();
    VALUES = voices;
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
  }

  public record Voice(String id, String longName, String friendlyLocale) {
    public String name() {
      return longName + " - " + friendlyLocale;
    }
  }
}
