import javax.sound.sampled.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SoundManager {
    private ExecutorService executor = Executors.newCachedThreadPool();
    private boolean enabled = true;

    public void playEngine() {
        if (!enabled) return;
        executor.submit(() -> generateTone(180, 60, 0.15f));
    }

    public void playCollision() {
        if (!enabled) return;
        executor.submit(() -> {
            generateNoise(200, 0.4f);
        });
    }

    public void playScore() {
        if (!enabled) return;
        executor.submit(() -> {
            generateTone(880, 80, 0.2f);
            try { Thread.sleep(80); } catch (Exception ignored) {}
            generateTone(1100, 80, 0.2f);
        });
    }

    public void playSpeedUp() {
        if (!enabled) return;
        executor.submit(() -> {
            for (int freq = 300; freq <= 800; freq += 100) {
                generateTone(freq, 40, 0.15f);
            }
        });
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    private void generateTone(int frequency, int durationMs, float volume) {
        try {
            int sampleRate = 44100;
            int samples = sampleRate * durationMs / 1000;
            byte[] buf = new byte[samples * 2];
            for (int i = 0; i < samples; i++) {
                double angle = 2.0 * Math.PI * frequency * i / sampleRate;
                // Fade out
                double fade = 1.0 - (double) i / samples;
                short val = (short) (Math.sin(angle) * Short.MAX_VALUE * volume * fade);
                buf[i * 2]     = (byte) (val & 0xFF);
                buf[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
            }
            playBuffer(buf, sampleRate);
        } catch (Exception e) {
            // Silently ignore audio errors
        }
    }

    private void generateNoise(int durationMs, float volume) {
        try {
            int sampleRate = 44100;
            int samples = sampleRate * durationMs / 1000;
            byte[] buf = new byte[samples * 2];
            java.util.Random rnd = new java.util.Random();
            for (int i = 0; i < samples; i++) {
                double fade = 1.0 - (double) i / samples;
                short val = (short) (rnd.nextGaussian() * Short.MAX_VALUE * volume * fade);
                buf[i * 2]     = (byte) (val & 0xFF);
                buf[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
            }
            playBuffer(buf, sampleRate);
        } catch (Exception e) {
            // Silently ignore
        }
    }

    private void playBuffer(byte[] buf, int sampleRate) throws LineUnavailableException {
        AudioFormat fmt = new AudioFormat(sampleRate, 16, 1, true, false);
        DataLine.Info info = new DataLine.Info(SourceDataLine.class, fmt);
        if (!AudioSystem.isLineSupported(info)) return;
        SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info);
        line.open(fmt);
        line.start();
        line.write(buf, 0, buf.length);
        line.drain();
        line.close();
    }

    public void shutdown() {
        executor.shutdownNow();
    }
}
