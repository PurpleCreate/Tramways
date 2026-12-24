package purplecreate.tramways.content.announcements.engine.tts;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import purplecreate.tramways.Tramways;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TTSVoices {
  private static final Gson GSON = new Gson();

  private static boolean succeeded = false;
  private static Voice defaultVoice = null;
  private static final List<Voice> values = new ArrayList<>();

  static {
    HttpClient http = HttpClient.newHttpClient();

    for (TTSHost host : TTSHost.LIST_ORDER) {
      try {
        HttpResponse<String> res = http.send(
          HttpRequest
            .newBuilder()
            .header("Origin", TTSSecurity.EXTENSION_ORIGIN)
            .header("User-Agent", TTSSecurity.EDGE_USER_AGENT)
            .uri(host.generateListURI())
            .build(),
          HttpResponse.BodyHandlers.ofString()
        );

        if (res.statusCode() >= 400) {
          throw new IOException("HTTP Status Code = " + res.statusCode());
        }

        for (JsonElement elem : GSON.fromJson(res.body(), JsonArray.class)) {
          JsonObject obj = elem.getAsJsonObject();

          Voice voice = new Voice(
            obj.get("ShortName").getAsString(),
            obj.get("DisplayName").getAsString(),
            obj.get("Locale").getAsString(),
            obj.get("LocaleName").getAsString()
          );
          values.add(voice);

          if (voice.id().startsWith("en-GB-")) {
            defaultVoice = voice;
          }
        }

        succeeded = true;
        break;
      } catch (Exception e) {
        Tramways.LOGGER.warn("Failed to connect to {}, fetching list", host.name(), e);
      }
    }

    http.close();

    if (!succeeded) {
      defaultVoice = new Voice("en-GB-HollieNeural", "Default", "en-GB");
      values.add(defaultVoice);

      Tramways.LOGGER.warn("Failed to connect to list server. See above logs for more information.");
    }
  }

  public static Optional<Voice> fromId(String id) {
    for (Voice voice : values) {
      if (voice.id.equals(id)) {
        return Optional.of(voice);
      }
    }

    return Optional.empty();
  }

  public static boolean getSucceeded() {
    return succeeded;
  }

  public static List<Voice> getAll() {
    return values;
  }

  public static Voice getDefault() {
    return defaultVoice;
  }

  public static void init() {
  }

  public record Voice(String id, String name, String locale) {
    public Voice(String id, String friendlyName, String locale, String friendlyLocale) {
      this(id, friendlyName + " - " + friendlyLocale, locale);
    }
  }
}
