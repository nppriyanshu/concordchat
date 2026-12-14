package com.example

import com.example.data.local.SecurityUtils
import com.example.domain.model.ChannelType
import com.example.domain.model.MemberRole
import com.example.domain.model.UserStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `password hashing is deterministic and salted`() {
        val h1 = SecurityUtils.hashPassword("concord123")
        val h2 = SecurityUtils.hashPassword("concord123")
        val h3 = SecurityUtils.hashPassword("otherpass")
        assertEquals(h1, h2)
        assertNotEquals(h1, h3)
        assertEquals(64, h1.length)
    }

    @Test
    fun `initials computation handles single and multi word names`() {
        assertEquals("AC", SecurityUtils.computeInitials("Aria Chen"))
        assertEquals("NO", SecurityUtils.computeInitials("Nova"))
        assertEquals("?", SecurityUtils.computeInitials("   "))
    }

    @Test
    fun `role hierarchy and status parsing safely fallback`() {
        assertTrue(MemberRole.OWNER.rank > MemberRole.ADMIN.rank)
        assertTrue(MemberRole.ADMIN.canManageRoles)
        assertEquals(MemberRole.MEMBER, MemberRole.fromRaw("UNKNOWN_ROLE"))
        assertEquals(UserStatus.OFFLINE, UserStatus.fromRaw("INVALID"))
        assertEquals(ChannelType.VOICE, ChannelType.fromRaw("voice"))
    }
}
