package com.tirthankar.ascent.data

import androidx.room.withTransaction
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tirthankar.ascent.data.db.XpSource
import com.tirthankar.ascent.data.repo.XpLog
import com.tirthankar.ascent.data.repo.grantXp
import com.tirthankar.ascent.data.repo.toStatBlock
import com.tirthankar.ascent.engine.DerivedStats
import com.tirthankar.ascent.engine.XpCurve
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class XpGrantTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun `all shared XP sources refill HP only when a level is gained`() = runTest {
        val g = TestGame(folder.newFolder(), backgroundScope)
        try {
            g.awaken()
            val initial = g.db.playerDao().getPlayer()!!
            val maxHp = DerivedStats.maxHp(g.db.playerDao().getAttributes().toStatBlock())
            for (source in XpSource.entries.filter { it != XpSource.QUEST }) {
                for (targetLevel in listOf(2, 5)) {
                    g.db.playerDao().upsertPlayer(initial.copy(hp = 0))
                    val emitted = mutableListOf<GameEvent>()
                    g.db.withTransaction {
                        val updated = assertNotNull(g.db.grantXp(
                            XpCurve.totalXpToReach(targetLevel), emitted,
                            XpLog(source, initial.currentDay, g.time.now().toEpochMilli()),
                        ))
                        assertEquals(targetLevel, updated.level)
                        assertEquals(maxHp, updated.hp)
                    }
                    assertEquals(maxHp, g.db.playerDao().getPlayer()!!.hp)
                    assertEquals(1, emitted.filterIsInstance<GameEvent.LevelUp>().size)
                }
                g.db.playerDao().upsertPlayer(initial.copy(hp = 50))
                val emitted = mutableListOf<GameEvent>()
                g.db.withTransaction {
                    for (amount in listOf(0L, -1L, 1L)) {
                        val updated = assertNotNull(g.db.grantXp(
                            amount, emitted, XpLog(source, initial.currentDay, g.time.now().toEpochMilli()),
                        ))
                        assertEquals(50, updated.hp)
                    }
                }
                assertTrue(emitted.isEmpty())
            }
        } finally {
            g.close()
        }
    }
}
