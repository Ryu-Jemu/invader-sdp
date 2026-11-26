package engine;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks that every asset the game loads is present and readable
 * without a display or an extra audio decoder.
 */
class AssetSmokeTest {

	private static InputStream resource(final String path) {
		return AssetSmokeTest.class.getClassLoader().getResourceAsStream(path);
	}

	private static List<String[]> soundTable() throws Exception {
		List<String[]> rows = new ArrayList<>();
		try (BufferedReader br = new BufferedReader(
				new InputStreamReader(resource("sound"), StandardCharsets.UTF_8))) {
			String line;
			while ((line = br.readLine()) != null) {
				if (!line.isBlank()) {
					rows.add(line.split(";"));
				}
			}
		}
		return rows;
	}

	@Test
	@DisplayName("Every entry in res/sound opens as 44.1kHz 16-bit PCM")
	void soundFilesOpen() throws Exception {
		List<String[]> rows = soundTable();
		assertFalse(rows.isEmpty(), "res/sound is empty");
		for (String[] row : rows) {
			assertEquals(4, row.length, "malformed line: " + String.join(";", row));
			String dir = row[0].equals("bgm") ? "audio/bgm/" : "audio/sfx/";
			InputStream in = resource(dir + row[2]);
			assertNotNull(in, "missing sound file for " + row[1] + ": " + dir + row[2]);
			try (AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(in))) {
				AudioFormat format = audio.getFormat();
				assertEquals(44100f, format.getSampleRate(), row[2]);
				assertEquals(16, format.getSampleSizeInBits(), row[2]);
			}
			float volume = Float.parseFloat(row[3]);
			assertEquals(true, volume >= -80f && volume <= 6f, "volume out of range: " + row[1]);
		}
	}

	@Test
	@DisplayName("Every level has a readable background wider than the screen")
	void backgroundsLoad() throws Exception {
		for (int level = 1; level <= Globals.NUM_LEVELS; level++) {
			try (InputStream in = Background.getBackgroundImageStream(level)) {
				assertNotNull(in, "missing background for level " + level);
				BufferedImage image = ImageIO.read(in);
				assertNotNull(image, "unreadable background for level " + level);
				assertEquals(Globals.WIDTH * 3, image.getWidth());
				assertEquals(true, image.getHeight() >= Globals.HEIGHT, "background too short: " + level);
			}
		}
	}

	@Test
	@DisplayName("The bundled font loads")
	void fontLoads() throws Exception {
		try (InputStream in = resource("fonts/PressStart2P-Regular.ttf")) {
			assertNotNull(in, "missing res/fonts/PressStart2P-Regular.ttf");
			Font font = Font.createFont(Font.TRUETYPE_FONT, in);
			assertNotNull(font);
		}
		assertNotNull(resource("fonts/OFL.txt"), "the font's licence must ship with it");
	}
}
