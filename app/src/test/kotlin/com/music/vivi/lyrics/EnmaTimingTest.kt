package com.music.vivi.lyrics

import org.junit.Assert.assertEquals
import org.junit.Test

class EnmaTimingTest {
    @Test
    fun plainTextDoesNotImplyTiming() {
        assertEquals(LyricsUtils.SyncType.NONE, LyricsUtils.getSyncType("First light"))
        assertEquals(LyricsUtils.SyncType.NONE, LyricsUtils.getSyncType(""))
    }

    @Test
    fun lineSyncFollowsThePlaybackPosition() {
        val input = "[00:05.00]First light\n[00:07.50]Daybreak"
        assertEquals(LyricsUtils.SyncType.LINE, LyricsUtils.getSyncType(input))
        val lines = LyricsUtils.parseLyrics(input)
        assertEquals(listOf(5000L, 7500L), lines.map { it.time })
        assertEquals(0, LyricsUtils.findCurrentLineIndex(lines, 5200L))
        assertEquals(1, LyricsUtils.findCurrentLineIndex(lines, 7600L))
    }

    @Test
    fun wordSyncSurvivesAByteOrderMark() {
        val input = "\uFEFF[00:05.00]<00:05.00>First <00:05.50>light"
        assertEquals(LyricsUtils.SyncType.WORD, LyricsUtils.getSyncType(input))
        assertEquals(2, LyricsUtils.parseLyrics(input).single().words?.size)
    }
}
