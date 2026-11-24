/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse

/**
 * Something that advances with the simulation clock each frame.
 *
 * Implement this for velocity, timers, overlap checks, or any system that is not a [dungeonpulse.ca.pulse.world.Node].
 * Attach it with [dungeonpulse.ca.pulse.world.Node.addUpdater] or [Pulse.addSystem].
 *
 * Typical use:
 * ```
 * node.addUpdater { deltaSeconds -> node.x += 40f * deltaSeconds }
 * pulse.addSystem(Timer(1f) { spawnWave() })
 * ```
 */
fun interface Updatable {
    /**
     * Advances this object by [deltaSeconds] of simulation time.
     *
     * @param deltaSeconds elapsed seconds since the last update
     */
    fun update(deltaSeconds: Float)
}
