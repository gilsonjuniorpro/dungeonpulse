package dungeonpulse.ca.model

/** Core dungeon enemy archetypes. */
enum class EnemyKind {
    /** Standard melee skeleton/crypt bruiser. */
    Bruiser,

    /** Ranged cultist firing aimed shadow bolts. */
    Cultist,

    /** Fast lunging rusher with low HP. */
    Runner,

    /** Heavy armored tank with telegraphed ground slam. */
    Golem,

    /** Elite shielded guardian with triple-bolt volley and light telegraph. */
    Warden,

    /** Floor boss archetype. */
    Boss,
}
