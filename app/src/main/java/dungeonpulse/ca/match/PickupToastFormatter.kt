package dungeonpulse.ca.match

import dungeonpulse.ca.gameplay.LootKind

/** Translates collected [LootKind] items into non-spammy [HudToast] banners. */
object PickupToastFormatter {
    fun toToast(kind: LootKind, amount: Int): HudToast? = when (kind) {
        LootKind.Credits -> if (amount > 0) HudToast(HudToastKind.LootPickup, amount = amount, durationSeconds = 1.4f) else null
        LootKind.VaultKey, LootKind.BossKey -> HudToast(HudToastKind.KeyFound, amount = amount.coerceAtLeast(1), durationSeconds = 2.4f)
        LootKind.Relic -> HudToast(HudToastKind.LootPickup, amount = amount.coerceAtLeast(50), durationSeconds = 2.2f)
        LootKind.HealthOrb, LootKind.EnergyOrb -> null
    }
}
