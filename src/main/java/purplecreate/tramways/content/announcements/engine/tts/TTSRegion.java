package purplecreate.tramways.content.announcements.engine.tts;

import java.net.URI;
import java.util.UUID;

public enum TTSRegion {
  AUSTRALIAEAST,
  BRAZILSOUTH,
  CANADACENTRAL,
  CANADAEAST,
  CENTRALUS,
  EASTASIA,
  EASTUS,
  EASTUS2,
  FRANCECENTRAL,
  GERMANYWESTCENTRAL,
  CENTRALINDIA,
  ITALYNORTH,
  JAPANEAST,
  JAPANWEST,
  KOREACENTRAL,
  NORTHCENTRALUS,
  NORTHEUROPE,
  NORWAYEAST,
  QATARCENTRAL,
  SOUTHAFRICANORTH,
  SOUTHCENTRALUS,
  SOUTHEASTASIA,
  SWEDENCENTRAL,
  SWITZERLANDNORTH,
  SWITZERLANDWEST,
  UAENORTH,
  UKSOUTH,
  UKWEST,
  WESTCENTRALUS,
  WESTEUROPE,
  WESTUS,
  WESTUS2,
  WESTUS3;

  private static int current = 0;

  public static TTSRegion next() {
    TTSRegion[] values = TTSRegion.values();
    int ordinal = current++;
    if (ordinal >= values.length) {
      ordinal = current = 0;
    }
    return values[ordinal];
  }

  public URI uri() {
    return uri(UUID.randomUUID());
  }

  public URI uri(UUID connectionId) {
    return URI.create("wss://%s.api.speech.microsoft.com/cognitiveservices/websocket/v1?X-ConnectionId=%s".formatted(
      name().toLowerCase(),
      connectionId.toString().replace("-", "").toUpperCase()
    ));
  }
}
