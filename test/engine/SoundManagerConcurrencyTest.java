package engine;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Regression test: the statistics scheduler thread can ask for the sound manager
 * (to play an achievement sound) while the main thread is still creating it.
 * Both threads used to run the constructor, which resets the shared sound tables,
 * and the in-game BGM could go missing.
 */
class SoundManagerConcurrencyTest {

	private static final int THREADS = 8;
	private static final int ROUNDS = 5;

	private static void resetSingleton() throws Exception {
		Field instance = SoundManager.class.getDeclaredField("instance");
		instance.setAccessible(true);
		instance.set(null, null);
	}

	@Test
	@DisplayName("Concurrent first calls create one SoundManager with every sound registered")
	void concurrentInitialisation() throws Exception {
		ExecutorService pool = Executors.newFixedThreadPool(THREADS);
		try {
			for (int round = 0; round < ROUNDS; round++) {
				resetSingleton();
				CountDownLatch start = new CountDownLatch(1);
				List<Future<SoundManager>> results = new ArrayList<>();
				for (int t = 0; t < THREADS; t++) {
					results.add(pool.submit(() -> {
						start.await();
						return SoundManager.getInstance();
					}));
				}
				start.countDown();

				Set<SoundManager> instances = ConcurrentHashMap.newKeySet();
				for (Future<SoundManager> result : results) {
					instances.add(result.get(30, TimeUnit.SECONDS));
				}
				assertEquals(1, instances.size(), "more than one SoundManager was created");
				assertEquals(3, SoundManager.BGMFiles.size(), "BGM table is incomplete");
				assertEquals(16, SoundManager.ESFiles.size(), "effect table is incomplete");
				assertEquals(16, SoundManager.EffectSounds.size(), "effect sounds are missing");
			}
		} finally {
			pool.shutdownNow();
		}
	}
}
