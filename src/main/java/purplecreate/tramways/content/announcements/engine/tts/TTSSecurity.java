package purplecreate.tramways.content.announcements.engine.tts;

import purplecreate.tramways.content.announcements.engine.files.FileInfo.Hash;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.UUID;

public class TTSSecurity {
  private static final String EDGE_VERSION = "159.0.4402.78";
  private static final String EDGE_MAJOR_VERSION = EDGE_VERSION.substring(0, EDGE_VERSION.indexOf('.'));
  private static final long EDGE_EPOCH = -11644473600000L;
  private static final String EDGE_COPYRIGHT = "Copyright (C) Microsoft Corporation. All rights reserved.";

  static final String TOKEN = "6A5AA1D4EAFF4E9FB37E23D68491D6F4";
  static final String EDGE_SEC_VERSION = "2-" + EDGE_VERSION;
  static final String EXTENSION_ORIGIN = "chrome-extension://jdiccldimpdaibmpdkjnbmckianbfold";
  static final String EDGE_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/%1$s.0.0.0 Safari/537.36 Edg/%1$s.0.0.0".formatted(EDGE_MAJOR_VERSION);

  private static String toHexString(byte[] bytes) {
    return HexFormat.of().withUpperCase().formatHex(bytes);
  }

  public static String randomUUID() {
    return UUID.randomUUID().toString().replace("-", "");
  }

  public static String generateSec(long time) {
    long ticks = (time - EDGE_EPOCH) * 10000;
    long roundedTicks = ticks - (ticks % 3000000000L);
    byte[] plaintext = (EDGE_COPYRIGHT + roundedTicks + TOKEN).getBytes(StandardCharsets.UTF_8);
    byte[] part2 = Hash.SHA256.get().digest(plaintext);
    byte[] part1 = CS64.digest(plaintext, part2);
    return toHexString(part1) + "-" + toHexString(part2);
  }

  public static String generateSec() {
    return generateSec(System.currentTimeMillis());
  }
}
