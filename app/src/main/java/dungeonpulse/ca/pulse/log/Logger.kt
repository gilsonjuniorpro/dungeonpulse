/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.log

/**
 * Tiny logger with levels, used instead of scattering `println` through the engine.
 *
 * [Pulse.logger] is tagged `"Pulse"`. Create extra loggers per system. Raise [level] to silence
 * debug noise in release.
 *
 * Typical use:
 * ```
 * pulse.logger.info("wave 3")
 * val ai = Logger("Ai", Logger.Level.Debug)
 * ai.debug("target lost")
 * ```
 *
 * @param tag source name printed with each line
 * @param level minimum level that is emitted
 * @param sink where lines go; defaults to stdout
 */
class Logger(
    val tag: String,
    var level: Level = Level.Info,
    private val sink: (String) -> Unit = { line -> println(line) },
) {
    /**
     * Severity of a log line. [Logger.level] is the minimum that is printed
     * ([Debug] shows everything, [Error] shows only failures, [None] is silent).
     */
    enum class Level {
        /** Extra detail for development. */
        Debug,

        /** Normal operational messages. */
        Info,

        /** Recoverable problems. */
        Warn,

        /** Failures. */
        Error,

        /** Silence every line. */
        None,
    }

    /**
     * Writes a debug line when [level] allows it.
     *
     * @param message text to print
     */
    fun debug(message: String) = log(Level.Debug, message)

    /**
     * Writes an info line when [level] allows it.
     *
     * @param message text to print
     */
    fun info(message: String) = log(Level.Info, message)

    /**
     * Writes a warning line when [level] allows it.
     *
     * @param message text to print
     */
    fun warn(message: String) = log(Level.Warn, message)

    /**
     * Writes an error line when [level] allows it.
     *
     * @param message text to print
     */
    fun error(message: String) = log(Level.Error, message)

    /**
     * Writes [message] when [messageLevel] is at least as severe as [level].
     *
     * @param messageLevel line severity
     * @param message text to print
     */
    fun log(messageLevel: Level, message: String) {
        if (messageLevel.ordinal >= level.ordinal && level != Level.None && messageLevel != Level.None) {
            sink("${messageLevel.name.uppercase()} [$tag] $message")
        }
    }
}
