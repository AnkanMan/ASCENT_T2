package com.tirthankar.ascent.engine

/** Recovery from sleep quests and level-ups. */
object RecoveryRules {
    const val SLEEP_HP = 20

    fun sleepHp(tags: Set<String>): Int = if (QuestTags.SLEEP in tags) SLEEP_HP else 0

    fun levelUpHp(hp: Int, maxHp: Int, levels: LevelChange): Int =
        if (levels.leveledUp) maxHp else hp
}
