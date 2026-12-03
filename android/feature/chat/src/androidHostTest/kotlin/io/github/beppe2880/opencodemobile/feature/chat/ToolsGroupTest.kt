package io.github.beppe2880.opencodemobile.feature.chat

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the manual-collapse behaviour of a tool group while its command keeps running
 * (issue #306). Live follow opens groups that are only closed by default, but it must never undo
 * a tap: a group the user closed stays closed for as long as that choice is recorded.
 */
class ToolsGroupTest {

    private fun open(
        expanded: Boolean = false,
        pinnedOpen: Boolean? = null,
        live: Boolean = false,
    ): Boolean = isExpandedToolGroup(expanded, pinnedOpen, live)

    @Test
    fun `live work opens a group that is closed by default`() {
        assertTrue(open(expanded = false, pinnedOpen = null, live = true))
    }

    @Test
    fun `a group closed by default stays closed with no live work`() {
        assertFalse(open(expanded = false, pinnedOpen = null, live = false))
    }

    @Test
    fun `an expanded group stays open`() {
        assertTrue(open(expanded = true, pinnedOpen = null, live = false))
    }

    @Test
    fun `live work does not reopen a group the user closed`() {
        assertFalse(open(expanded = false, pinnedOpen = false, live = true))
    }

    @Test
    fun `the user's collapse wins over a group expanded by default`() {
        assertFalse(open(expanded = true, pinnedOpen = false, live = true))
    }

    @Test
    fun `a group the user opened stays open without live work`() {
        assertTrue(open(expanded = false, pinnedOpen = true, live = false))
    }

    @Test
    fun `a closed group stays closed after the command finishes`() {
        assertFalse(open(expanded = false, pinnedOpen = false, live = false))
    }

    @Test
    fun `a group the user never tapped has no pinned choice`() {
        assertNull(ChatState().pinnedGroupOpen("g:step-1"))
        assertTrue(ChatState(groupOpen = mapOf("g:step-1" to true)).pinnedGroupOpen("g:step-1") == true)
    }
}
