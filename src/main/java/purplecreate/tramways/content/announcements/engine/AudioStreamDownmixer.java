package purplecreate.tramways.content.announcements.engine;

import net.minecraft.client.sounds.AudioStream;

import javax.sound.sampled.AudioFormat;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/*

From https://github.com/FugginBeenus/etched-refabricated/blob/1324a8fabe7cf31b0639d3c7bf7364f2af253afc/src/main/java/gg/moonflower/etched/api/sound/stream/MonoWrapper.java
GPL-3.0, a copy of the license is available at https://github.com/FugginBeenus/etched-refabricated/blob/1324a8fabe7cf31b0639d3c7bf7364f2af253afc/LICENSE

*/

public class AudioStreamDownmixer implements AudioStream {
  private final AudioStream source;
  private final AudioFormat format;
  private final int sourceChannels;

  public AudioStreamDownmixer(AudioStream source) {
    AudioFormat sourceFormat = source.getFormat();

    this.source = source;
    this.sourceChannels = sourceFormat.getChannels();
    this.format = sourceFormat.getChannels() == 1
      ? sourceFormat
      : new AudioFormat(
          sourceFormat.getEncoding(),
          sourceFormat.getSampleRate(),
          sourceFormat.getSampleSizeInBits(),
          1,
          sourceFormat.getFrameSize() / sourceChannels,
          sourceFormat.getFrameRate(),
          sourceFormat.isBigEndian()
        );
  }

  @Override
  public AudioFormat getFormat() {
    return this.format;
  }

  @Override
  public ByteBuffer read(int size) throws IOException {
    ByteBuffer buf = this.source.read(size * this.sourceChannels);
    if (this.sourceChannels == 1) {
      return buf;
    }

    boolean wide = this.format.getSampleSizeInBits() == Short.SIZE;
    ByteBuffer mixed = ByteBuffer.allocateDirect(buf.remaining() / this.sourceChannels);
    mixed.order(format.isBigEndian() ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN);
    while (buf.remaining() >= this.sourceChannels * (wide ? Short.BYTES : 1)) {
      int sum = 0;
      for (int i = 0; i < this.sourceChannels; i++) {
        sum += wide ? buf.getShort() : buf.get() & 0xFF;
      }
      if (wide) {
        mixed.putShort((short) (sum / this.sourceChannels));
      } else {
        mixed.put((byte) (sum / this.sourceChannels));
      }
    }
    mixed.flip();
    return mixed;
  }

  @Override
  public void close() throws IOException {
    source.close();
  }
}
