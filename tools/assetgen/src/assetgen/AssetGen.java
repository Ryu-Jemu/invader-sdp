package assetgen;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;

/**
 * Generates every audio and background asset the game ships with.
 *
 * <p>All output is produced from code with fixed random seeds, so running the
 * generator again yields byte-identical files. Nothing here is sampled from or
 * modelled on a third-party recording or image.
 *
 * <p>Usage: {@code ./gradlew generateAssets} (writes into {@code res/}).
 */
public final class AssetGen {

	/** Sample rate the game's SoundManager converts to; using it avoids resampling. */
	static final float RATE = 44100f;

	/** Waveform shapes for the tone generator. */
	enum Wave { SQUARE, TRIANGLE, SAW, SINE }

	private AssetGen() {
	}

	public static void main(final String[] args) throws IOException {
		Path res = Paths.get(args.length > 0 ? args[0] : "res");
		Path sfx = res.resolve("audio/sfx");
		Path bgm = res.resolve("audio/bgm");
		Path backgrounds = res.resolve("backgrounds");
		Files.createDirectories(sfx);
		Files.createDirectories(bgm);
		Files.createDirectories(backgrounds);

		writeSoundEffects(sfx);
		writeMusic(bgm);
		writeBackgrounds(backgrounds);
	}

	// ------------------------------------------------------------------
	// Sound effects
	// ------------------------------------------------------------------

	static void writeSoundEffects(final Path dir) throws IOException {
		Random rnd;

		double[] b = buffer(0.09);
		tone(b, 0, 0.09, 880, 880, Wave.SQUARE, 0.5, 0.25, 0.002, 0.04);
		write(dir.resolve("menu-select.wav"), b);

		b = buffer(0.14);
		tone(b, 0, 0.14, 1400, 380, Wave.SQUARE, 0.5, 0.5, 0.002, 0.05);
		write(dir.resolve("player-shot.wav"), b);

		b = buffer(0.2);
		tone(b, 0, 0.2, 620, 180, Wave.SQUARE, 0.45, 0.5, 0.002, 0.08);
		write(dir.resolve("enemy-shot.wav"), b);

		rnd = new Random(11);
		b = buffer(0.25);
		noise(b, 0, 0.25, 0.7, 6, rnd);
		tone(b, 0, 0.08, 300, 120, Wave.SQUARE, 0.3, 0.5, 0.001, 0.05);
		write(dir.resolve("enemy-hit.wav"), b);

		rnd = new Random(12);
		b = buffer(0.6);
		noise(b, 0, 0.6, 0.8, 10, rnd);
		write(dir.resolve("enemy-explosion.wav"), b);

		rnd = new Random(13);
		b = buffer(1.2);
		noise(b, 0, 1.2, 0.8, 16, rnd);
		tone(b, 0, 0.9, 160, 45, Wave.SQUARE, 0.35, 0.5, 0.005, 0.4);
		write(dir.resolve("special-enemy-explosion.wav"), b);

		rnd = new Random(14);
		b = buffer(0.7);
		noise(b, 0, 0.7, 0.75, 22, rnd);
		write(dir.resolve("obstacle-explosion.wav"), b);

		rnd = new Random(15);
		b = buffer(0.35);
		noise(b, 0, 0.12, 0.5, 4, rnd);
		tone(b, 0, 0.35, 520, 140, Wave.SQUARE, 0.45, 0.25, 0.002, 0.12);
		write(dir.resolve("player-hit.wav"), b);

		rnd = new Random(16);
		b = buffer(0.95);
		noise(b, 0, 0.95, 0.9, 12, rnd);
		write(dir.resolve("player-explosion.wav"), b);

		b = buffer(0.85);
		tone(b, 0, 0.85, 700, 70, Wave.SQUARE, 0.45, 0.5, 0.002, 0.25);
		write(dir.resolve("player-down.wav"), b);

		b = buffer(1.3);
		for (int i = 0; i < 13; i++) {
			double f = i % 2 == 0 ? 560 : 640;
			tone(b, i * 0.1, 0.1, f, f, Wave.SQUARE, 0.3, 0.5, 0.004, 0.02);
		}
		write(dir.resolve("bonus-ship.wav"), b);

		b = buffer(0.3);
		tone(b, 0, 0.07, midi(83), midi(83), Wave.SQUARE, 0.45, 0.5, 0.002, 0.01);
		tone(b, 0.07, 0.23, midi(88), midi(88), Wave.SQUARE, 0.45, 0.5, 0.002, 0.18);
		write(dir.resolve("coin.wav"), b);

		b = buffer(0.4);
		int[] pickup = {72, 76, 79, 84};
		for (int i = 0; i < pickup.length; i++) {
			tone(b, i * 0.07, 0.12, midi(pickup[i]), midi(pickup[i]), Wave.SQUARE, 0.4, 0.25, 0.002, 0.06);
		}
		write(dir.resolve("item-pickup.wav"), b);

		b = buffer(0.75);
		int[] start = {60, 64, 67, 72};
		for (int i = 0; i < start.length; i++) {
			double len = i == start.length - 1 ? 0.39 : 0.12;
			tone(b, i * 0.12, len, midi(start[i]), midi(start[i]), Wave.SQUARE, 0.4, 0.5, 0.002, 0.08);
			tone(b, i * 0.12, len, midi(start[i] - 12), midi(start[i] - 12), Wave.TRIANGLE, 0.4, 0, 0.002, 0.08);
		}
		write(dir.resolve("game-start.wav"), b);

		b = buffer(0.8);
		int[] fanfare = {72, 76, 79, 84, 79, 84};
		double[] at = {0, 0.08, 0.16, 0.24, 0.36, 0.44};
		for (int i = 0; i < fanfare.length; i++) {
			double len = i == fanfare.length - 1 ? 0.34 : 0.1;
			tone(b, at[i], len, midi(fanfare[i]), midi(fanfare[i]), Wave.SQUARE, 0.35, 0.25, 0.002, 0.08);
		}
		write(dir.resolve("achievement.wav"), b);

		b = buffer(2.0);
		int[] fever = {69, 72, 76, 81, 76, 72};
		for (int i = 0; i < 32; i++) {
			int n = fever[i % fever.length] + (i >= 16 ? 2 : 0);
			tone(b, i * 0.0625, 0.06, midi(n), midi(n), Wave.SQUARE, 0.3, 0.25, 0.002, 0.02);
		}
		write(dir.resolve("fever-time.wav"), b);
	}

	// ------------------------------------------------------------------
	// Music
	// ------------------------------------------------------------------

	/** A short looping chiptune: a chord per bar, arpeggiated lead, bass and hi-hat. */
	static void writeMusic(final Path dir) throws IOException {
		// Chords are MIDI root notes of minor/major triads: {root, third, fifth}.
		int[][] menu = {{57, 60, 64}, {53, 57, 60}, {48, 52, 55}, {55, 59, 62}};
		write(dir.resolve("main-menu.wav"), song(120, menu, new int[] {0, 1, 2, 1, 0, 2, 1, 2}, 21));

		int[][] game = {{52, 55, 59}, {48, 52, 55}, {55, 59, 62}, {50, 54, 57}};
		write(dir.resolve("in-game.wav"), song(150, game, new int[] {0, 2, 1, 2, 0, 2, 1, 0}, 22));

		int[][] score = {{48, 52, 55}, {57, 60, 64}, {53, 57, 60}, {55, 59, 62}};
		write(dir.resolve("high-score.wav"), song(100, score, new int[] {0, 1, 2, 1}, 23));
	}

	static double[] song(final double bpm, final int[][] chords, final int[] pattern, final long seed) {
		Random rnd = new Random(seed);
		double beat = 60.0 / bpm;
		double sixteenth = beat / 4;
		double bar = beat * 4;
		double[] b = buffer(bar * chords.length);

		for (int c = 0; c < chords.length; c++) {
			double barStart = c * bar;
			int[] chord = chords[c];

			// Lead: sixteenth-note arpeggio one octave above the chord.
			for (int s = 0; s < 16; s++) {
				int n = chord[pattern[s % pattern.length]] + 12;
				tone(b, barStart + s * sixteenth, sixteenth * 0.9, midi(n), midi(n),
						Wave.SQUARE, 0.16, 0.25, 0.002, sixteenth * 0.5);
			}
			// Bass: eighth notes alternating root and octave.
			for (int e = 0; e < 8; e++) {
				int n = chord[0] - 12 + (e % 2 == 1 ? 12 : 0);
				tone(b, barStart + e * beat / 2, beat / 2 * 0.85, midi(n), midi(n),
						Wave.TRIANGLE, 0.32, 0, 0.003, 0.03);
			}
			// Hi-hat on the off-beats.
			for (int q = 0; q < 4; q++) {
				noise(b, barStart + q * beat + beat / 2, 0.04, 0.12, 1, rnd);
			}
		}
		return b;
	}

	// ------------------------------------------------------------------
	// Synthesis helpers
	// ------------------------------------------------------------------

	static double midi(final int note) {
		return 440.0 * StrictMath.pow(2, (note - 69) / 12.0);
	}

	static double[] buffer(final double seconds) {
		return new double[(int) Math.round(seconds * RATE)];
	}

	/**
	 * Adds a tone whose pitch glides exponentially from f0 to f1.
	 *
	 * @param duty    pulse width for {@link Wave#SQUARE} (0..1)
	 * @param attack  seconds to reach full volume
	 * @param release seconds of linear fade-out at the end
	 */
	static void tone(final double[] buf, final double start, final double dur, final double f0,
			final double f1, final Wave wave, final double amp, final double duty,
			final double attack, final double release) {
		int from = (int) Math.round(start * RATE);
		int len = (int) Math.round(dur * RATE);
		double phase = 0;
		for (int i = 0; i < len && from + i < buf.length; i++) {
			double t = i / RATE;
			double f = f0 * StrictMath.pow(f1 / f0, t / dur);
			phase += f / RATE;
			double p = phase - StrictMath.floor(phase);
			double v;
			switch (wave) {
			case SQUARE:
				v = p < duty ? 1 : -1;
				break;
			case TRIANGLE:
				v = 4 * Math.abs(p - 0.5) - 1;
				break;
			case SAW:
				v = 2 * p - 1;
				break;
			default:
				v = StrictMath.sin(2 * Math.PI * p);
			}
			buf[from + i] += v * amp * envelope(t, dur, attack, release);
		}
	}

	/**
	 * Adds sample-and-hold noise that fades out over its length.
	 *
	 * @param hold number of samples each random value is held; larger is lower-pitched
	 */
	static void noise(final double[] buf, final double start, final double dur, final double amp,
			final int hold, final Random rnd) {
		int from = (int) Math.round(start * RATE);
		int len = (int) Math.round(dur * RATE);
		double v = 0;
		for (int i = 0; i < len && from + i < buf.length; i++) {
			if (i % hold == 0) {
				v = rnd.nextDouble() * 2 - 1;
			}
			double t = i / RATE;
			double fade = StrictMath.pow(1 - t / dur, 2);
			buf[from + i] += v * amp * fade * envelope(t, dur, 0.001, 0.005);
		}
	}

	static double envelope(final double t, final double dur, final double attack, final double release) {
		double a = attack > 0 ? Math.min(1, t / attack) : 1;
		double r = release > 0 && t > dur - release ? Math.max(0, (dur - t) / release) : 1;
		return a * r;
	}

	/** Normalises to a fixed peak and writes 16-bit mono PCM WAV at {@link #RATE}. */
	static void write(final Path file, final double[] buf) throws IOException {
		double peak = 1e-9;
		for (double v : buf) {
			peak = Math.max(peak, Math.abs(v));
		}
		double gain = 0.8 / peak;
		byte[] pcm = new byte[buf.length * 2];
		for (int i = 0; i < buf.length; i++) {
			int s = (int) Math.round(Math.max(-1, Math.min(1, buf[i] * gain)) * 32767);
			pcm[2 * i] = (byte) s;
			pcm[2 * i + 1] = (byte) (s >> 8);
		}
		AudioFormat format = new AudioFormat(RATE, 16, 1, true, false);
		try (AudioInputStream in = new AudioInputStream(new ByteArrayInputStream(pcm), format, buf.length)) {
			AudioSystem.write(in, AudioFileFormat.Type.WAVE, file.toFile());
		}
	}

	// ------------------------------------------------------------------
	// Backgrounds
	// ------------------------------------------------------------------

	/** Width is three screens (630px each) so the background can pan left and right. */
	static final int BG_WIDTH = 1890;
	static final int[] BG_HEIGHTS = {1063, 1418, 1418, 1100, 1057, 1107, 1300};
	/** Top and bottom gradient colours for each level. */
	static final int[][] BG_PALETTE = {
			{0x05060f, 0x141a3a}, {0x07040f, 0x2a1240}, {0x02080c, 0x0b2f3a},
			{0x0c0505, 0x3a1414}, {0x030a05, 0x123a1e}, {0x0a0a0a, 0x2c2c38},
			{0x060312, 0x3a1a46}};

	static void writeBackgrounds(final Path dir) throws IOException {
		for (int level = 1; level <= BG_HEIGHTS.length; level++) {
			BufferedImage img = background(level);
			ImageIO.write(img, "png", dir.resolve("level-" + level + ".png").toFile());
		}
	}

	static BufferedImage background(final int level) {
		int w = BG_WIDTH;
		int h = BG_HEIGHTS[level - 1];
		int top = BG_PALETTE[level - 1][0];
		int bottom = BG_PALETTE[level - 1][1];
		Random rnd = new Random(100 + level);
		int[] px = new int[w * h];

		// Vertical gradient in 8px bands keeps the PNG small.
		for (int y = 0; y < h; y++) {
			int band = mix(top, bottom, (double) (y / 8 * 8) / h);
			for (int x = 0; x < w; x++) {
				px[y * w + x] = band;
			}
		}

		// Two soft glows give each level a distinct tint. Computed per pixel with
		// plain arithmetic (no Java2D) so the output is identical on every platform.
		int glowColor = brighter(bottom);
		for (int i = 0; i < 2; i++) {
			int cx = rnd.nextInt(w);
			int cy = rnd.nextInt(h);
			int radius = 220 + rnd.nextInt(260);
			for (int y = Math.max(0, cy - radius); y < Math.min(h, cy + radius); y++) {
				for (int x = Math.max(0, cx - radius); x < Math.min(w, cx + radius); x++) {
					double d = Math.sqrt((double) (x - cx) * (x - cx) + (double) (y - cy) * (y - cy));
					if (d < radius) {
						double alpha = 0.27 * (1 - d / radius);
						px[y * w + x] = mix(px[y * w + x], glowColor, alpha);
					}
				}
			}
		}

		// Stars: mostly single pixels, a few larger ones with a cross flare.
		int stars = w * h / 1400;
		for (int i = 0; i < stars; i++) {
			int x = rnd.nextInt(w);
			int y = rnd.nextInt(h);
			int lum = 90 + rnd.nextInt(166);
			int star = (lum << 16) | (lum << 8) | Math.min(255, lum + 20);
			if (rnd.nextInt(40) == 0) {
				for (int k = -4; k <= 4; k++) {
					blend(px, w, h, x + k, y, star, 0.35);
					blend(px, w, h, x, y + k, star, 0.35);
				}
				for (int dy = -1; dy <= 1; dy++) {
					for (int dx = -1; dx <= 1; dx++) {
						blend(px, w, h, x + dx, y + dy, star, 1);
					}
				}
			} else {
				blend(px, w, h, x, y, star, 1);
			}
		}

		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		img.setRGB(0, 0, w, h, px, 0, w);
		return img;
	}

	static void blend(final int[] px, final int w, final int h, final int x, final int y,
			final int rgb, final double alpha) {
		if (x >= 0 && y >= 0 && x < w && y < h) {
			px[y * w + x] = mix(px[y * w + x], rgb, alpha);
		}
	}

	/** Linear blend of two 0xRRGGBB colours; t = 0 gives a, t = 1 gives b. */
	static int mix(final int a, final int b, final double t) {
		int r = (int) Math.round(((a >> 16) & 0xff) + (((b >> 16) & 0xff) - ((a >> 16) & 0xff)) * t);
		int g = (int) Math.round(((a >> 8) & 0xff) + (((b >> 8) & 0xff) - ((a >> 8) & 0xff)) * t);
		int bl = (int) Math.round((a & 0xff) + ((b & 0xff) - (a & 0xff)) * t);
		return (r << 16) | (g << 8) | bl;
	}

	static int brighter(final int c) {
		return (Math.min(255, ((c >> 16) & 0xff) + 40) << 16)
				| (Math.min(255, ((c >> 8) & 0xff) + 40) << 8)
				| Math.min(255, (c & 0xff) + 60);
	}
}
