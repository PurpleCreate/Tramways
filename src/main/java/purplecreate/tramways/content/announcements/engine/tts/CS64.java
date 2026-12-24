package purplecreate.tramways.content.announcements.engine.tts;

import net.minecraft.util.Mth;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

// port of https://github.com/Migushthe2nd/MsEdgeTTS/blob/c8722b3b3412e2a4117cddfd5547ae2f687b555a/src/SecMsGec.ts
public class CS64 {
  private record SwapMultipliers(int swappedWord, int swappedSum, int swappedProduct) {}

  private static final long UINT_MASK = 0xFFFFFFFFL;
  private static final SwapMultipliers SWAP_FIRST_WORD = new SwapMultipliers(0xEF0569FB, 0x76F50F34, 0xC3EFEA97);
  private static final SwapMultipliers SWAP_SECOND_WORD = new SwapMultipliers(0xC31713DB, 0x1881CE3C, 0x35BD1EC9);
  private static final int[] MIX_FIRST_WORD = new int[]{0xCF98B111, 0x87085B9F, 0x12CEB96D, 0x257E1D83};
  private static final int[] MIX_SECOND_WORD = new int[]{0xA27416F5, 0xD38396FF, 0x7C932B89, 0xBFA49F69};

  private static long getUInt(ByteBuffer buf) {
    return (long)buf.getInt() & UINT_MASK;
  }

  private static void putUInt(ByteBuffer buf, long value) {
    buf.putInt((int) (value & UINT_MASK));
  }

  private static long imul(long a, long b) {
    return (a * b) & UINT_MASK;
  }

  public static byte[] digest(byte[] message, byte[] digest) {
    ByteBuffer digestView = ByteBuffer.wrap(digest).order(ByteOrder.LITTLE_ENDIAN);
    long firstKey = getUInt(digestView) | 1;
    long secondKey = getUInt(digestView) | 1;

    // The message is read as little-endian 32-bit word pairs, zero-padded to a whole pair.
    ByteBuffer padded = ByteBuffer.allocate(Mth.ceil(message.length / 8.0) * 8).order(ByteOrder.LITTLE_ENDIAN);
    padded.put(message);
    padded.rewind();

    long swapSum = 0;
    long lastSwap = 0;
    long mix = 0;
    long mixSum = 0;
    for (int offset = 0; offset < padded.limit(); offset += 8) {
      long firstWord = getUInt(padded);
      long secondWord = getUInt(padded);

      long firstSwap = swapTerm(firstWord, firstKey, SWAP_FIRST_WORD);
      lastSwap = swapTerm(secondWord, secondKey, SWAP_SECOND_WORD);
      swapSum = (swapSum + firstSwap + lastSwap) & UINT_MASK;

      mix = swapAndMultiply(imul(mix + firstWord, firstKey), MIX_FIRST_WORD);
      mixSum = (mixSum + mix) & UINT_MASK;
      mix = swapAndMultiply(imul(mix + secondWord, secondKey), MIX_SECOND_WORD);
      mixSum = (mixSum + mix) & UINT_MASK;
    }

    ByteBuffer checksum = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
    putUInt(checksum, lastSwap ^ mix);
    putUInt(checksum, swapSum ^ mixSum);
    return checksum.array();
  }

  private static long swapTerm(long word, long key, SwapMultipliers multipliers) {
    long sum = imul(word, key) + imul(swapHalves(word), multipliers.swappedWord);
    long product = imul(swapHalves(sum), multipliers.swappedSum);
    return (imul(swapHalves(product), multipliers.swappedProduct) + product) & UINT_MASK;
  }

  private static long swapAndMultiply(long value, int[] multipliers) {
    for (int multiplier : multipliers) {
      value = imul(swapHalves(value), multiplier);
    }
    return value;
  }

  private static long swapHalves(long value) {
    value &= UINT_MASK;
    return ((value << 16) | (value >>> 16)) & UINT_MASK;
  }
}
