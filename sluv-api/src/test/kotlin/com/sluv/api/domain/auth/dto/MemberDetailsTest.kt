package com.sluv.api.domain.auth.dto

import com.sluv.api.auth.security.MemberDetails
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.io.ObjectStreamClass
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class MemberDetailsTest {
    @Test
    fun preservesIdentifiersAndCredentials() {
        // given
        val details = MemberDetails(7L)

        // when
        val username = details.getUsername()

        // then
        assertEquals(7L, details.memberId)
        assertEquals("7", username)
        assertNull(details.getPassword())
        assertNull(details.getAuthorities())
    }

    @Test
    fun preservesAccountFlags() {
        // given
        val details = MemberDetails(7L)

        // when
        val enabled = details.isEnabled()

        // then
        assertFalse(enabled)
        assertFalse(details.isAccountNonExpired())
        assertFalse(details.isAccountNonLocked())
        assertFalse(details.isCredentialsNonExpired())
    }

    @Test
    fun preservesDefaultConstructorNullId() {
        // given
        val details = MemberDetails()

        // when
        val id = details.memberId

        // then
        assertNull(id)
        assertThrows(NullPointerException::class.java) { details.getUsername() }
    }

    @Test
    fun preservesExplicitNullId() {
        // given
        val details = MemberDetails(null)

        // when
        val id = details.memberId

        // then
        assertNull(id)
        assertThrows(NullPointerException::class.java) { details.getUsername() }
    }

    @Test
    fun preservesSerializedIdentity() {
        // given
        val details = MemberDetails(7L)

        // when
        val restored = roundTrip(details)

        // then
        val descriptor = ObjectStreamClass.lookup(MemberDetails::class.java)
        assertEquals(-3165642839032701348L, descriptor.serialVersionUID)
        assertEquals(7L, restored.memberId)
        assertEquals("7", restored.getUsername())
    }

    private fun roundTrip(details: MemberDetails): MemberDetails {
        val buffer = ByteArrayOutputStream()
        ObjectOutputStream(buffer).use { output -> output.writeObject(details) }
        val payload = buffer.toByteArray()
        val input = ByteArrayInputStream(payload)

        return ObjectInputStream(input).use { stream -> stream.readObject() as MemberDetails }
    }
}
