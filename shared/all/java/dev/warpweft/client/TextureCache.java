package dev.warpweft.client;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import dev.warpweft.weave.CardChain;
import dev.warpweft.weave.Weave;

/**
 * Makes textures of cloth and cards while someone looks at them, and cleans them up after that. The same pattern in two
 * places shares one texture.
 *
 * @param <T> how this version of Minecraft calls a texture
 */
public abstract class TextureCache<T> {

	private static final int SMALLER_VERSIONS = 4;
	private static final int KEEP_SECONDS = 30;

	private final Map<Object, Entry<T>> entries = new HashMap<>();
	private long lastCleanup;
	private int counter;

	private static class Entry<T> {
		private final T texture;
		private long lastUsed;

		Entry(T texture) {
			this.texture = texture;
		}
	}

	/**
	 * Hands a picture to the video card.
	 *
	 * @param versions the picture itself, and possibly smaller versions of it
	 */
	protected abstract T upload(String name, List<Pixels> versions);

	protected abstract void release(T texture);

	public T cloth(Weave weave) {
		return get(weave, () -> Pixels.cloth(weave)
			.withSmallerVersions(SMALLER_VERSIONS));
	}

	public T cards(CardChain cards) {
		return get(cards, () -> List.of(Pixels.cards(cards)));
	}

	private T get(Object pattern, Supplier<List<Pixels>> paint) {
		long now = System.nanoTime() / 1_000_000_000;
		if (now - lastCleanup > KEEP_SECONDS)
			cleanUp(now);
		Entry<T> entry =
			entries.computeIfAbsent(pattern, p -> new Entry<>(upload("generated/" + counter++, paint.get())));
		entry.lastUsed = now;
		return entry.texture;
	}

	private void cleanUp(long now) {
		lastCleanup = now;
		for (Iterator<Entry<T>> iterator = entries.values()
			.iterator(); iterator.hasNext();) {
			Entry<T> entry = iterator.next();
			if (now - entry.lastUsed <= KEEP_SECONDS)
				continue;
			release(entry.texture);
			iterator.remove();
		}
	}
}
