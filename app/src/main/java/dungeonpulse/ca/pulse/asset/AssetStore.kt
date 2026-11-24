/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.asset

import dungeonpulse.ca.pulse.Disposable

/**
 * Named bag of loaded resources. [dispose] releases every [Disposable] entry.
 *
 * Use [Pulse.assets] so the activity teardown path is automatic. Keys are your own strings.
 *
 * Typical use:
 * ```
 * pulse.assets.put("font", BitmapFont(glyphs, 16f))
 * val font = pulse.assets.get<BitmapFont>("font")
 * ```
 */
class AssetStore : Disposable {
    private val items = LinkedHashMap<String, Any>()

    /** How many assets are currently stored. */
    val size: Int get() = items.size

    /**
     * Stores [asset] under [key], replacing any previous value.
     *
     * @param key lookup name
     * @param asset resource to keep
     * @return [asset]
     */
    fun <T : Any> put(key: String, asset: T): T {
        items[key] = asset
        return asset
    }

    /**
     * Returns the asset stored as [key].
     *
     * @param key lookup name
     * @throws IllegalStateException when the key is missing or the type does not match
     */
    inline fun <reified T : Any> get(key: String): T =
        getOrNull<T>(key) ?: error("No ${T::class.simpleName} asset named '$key'")

    /**
     * Returns the asset stored as [key], or null when missing or of the wrong type.
     *
     * @param key lookup name
     */
    inline fun <reified T : Any> getOrNull(key: String): T? = raw(key) as? T

    /**
     * Returns true when [key] is present.
     *
     * @param key lookup name
     */
    fun contains(key: String): Boolean = items.containsKey(key)

    /**
     * Removes [key] and disposes it when it is a [Disposable].
     *
     * @param key lookup name
     */
    fun unload(key: String) {
        val removed = items.remove(key)
        if (removed is Disposable) removed.dispose()
    }

    /**
     * Untyped lookup used by the inline helpers.
     *
     * @param key lookup name
     */
    fun raw(key: String): Any? = items[key]

    override fun dispose() {
        for (item in items.values) {
            if (item is Disposable) item.dispose()
        }
        items.clear()
    }
}
