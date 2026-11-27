package com.tirthankar.ascent.engine

import kotlin.test.Test
import kotlin.test.assertEquals

class RecoveryRulesTest {
    @Test
    fun `level-ups refill HP including when multiple levels are gained`() {
        assertEquals(250, RecoveryRules.levelUpHp(0, 250, LevelChange(1, 2)))
        assertEquals(260, RecoveryRules.levelUpHp(100, 260, LevelChange(1, 5)))
        assertEquals(250, RecoveryRules.levelUpHp(250, 250, LevelChange(1, 2)))
        assertEquals(100, RecoveryRules.levelUpHp(100, 250, LevelChange(2, 2)))
    }

    @Test
    fun `sleep restores 20 HP without requiring a skill`() {
        assertEquals(20, RecoveryRules.sleepHp(setOf(QuestTags.SLEEP)))
        assertEquals(20, RecoveryRules.sleepHp(setOf(QuestTags.SLEEP, QuestTags.REST_DAY)))
    }

    @Test
    fun `other quests do not grant sleep recovery`() {
        assertEquals(0, RecoveryRules.sleepHp(emptySet()))
        assertEquals(0, RecoveryRules.sleepHp(setOf(QuestTags.REST_DAY)))
    }
}
