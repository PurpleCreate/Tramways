package purplecreate.tramways.content.announcements.engine.tts;

import java.net.URI;

public enum TTSHost {
  BING("speech.platform.bing.com", "/consumer/speech/synthesize/readaloud/voices/list", "/consumer/speech/synthesize/readaloud/edge/v1", "TrustedClientToken"),
  MSEDGESERVICES("api.msedgeservices.com", "/tts/cognitiveservices/voices/list", "/tts/cognitiveservices/websocket/v1", "Ocp-Apim-Subscription-Key");

  static final TTSHost[] LIST_ORDER = new TTSHost[]{MSEDGESERVICES};
  static final TTSHost[] SYNTHESIS_ORDER = new TTSHost[]{BING, MSEDGESERVICES};

  private final String host;
  private final String listPath;
  private final String synthesisPath;
  private final String tokenParam;

  TTSHost(String host, String listPath, String synthesisPath, String tokenParam) {
    this.host = host;
    this.listPath = listPath;
    this.synthesisPath = synthesisPath;
    this.tokenParam = tokenParam;
  }

  private String generateParams() {
    return "%s=%s&Sec-MS-GEC=%s&Sec-MS-GEC-Version=%s".formatted(tokenParam, TTSSecurity.TOKEN, TTSSecurity.generateSec(), TTSSecurity.EDGE_SEC_VERSION);
  }

  public URI generateListURI() {
    return URI.create("https://%s%s?%s".formatted(host, listPath, generateParams()));
  }

  public URI generateSynthesisURI() {
    return URI.create("wss://%s%s?%s&ConnectionId=%s".formatted(host, synthesisPath, generateParams(), TTSSecurity.randomUUID()));
  }
}
