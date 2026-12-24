package purplecreate.tramways.tests;

import org.junit.jupiter.api.Test;
import purplecreate.tramways.content.announcements.engine.tts.TTSSecurity;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestTTSSecurity {
  @Test
  public void testGenerateSec() {
    long time = 1798070290000L;
    String expected = "067EA93E710DEF16-A17EDE5F3C4011C4C670C39925E73FF7A8B8BBD86C29DE8E119E42164994EE29";
    String actual = TTSSecurity.generateSec(time);
    assertEquals(expected, actual);
  }
}
