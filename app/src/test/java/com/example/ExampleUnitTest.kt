package com.example

import com.example.data.local.SeedData
import com.example.domain.model.BloodGroup
import com.example.domain.model.UrgencyLevel
import com.example.ui.components.ContactUtils
import com.example.ui.components.formatRelativeTimeBn
import com.example.ui.components.toBengaliDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun sampleSeedData_has8DonorsAnd3Requests() {
    val now = 1_700_000_000_000L
    val donors = SeedData.sampleDonors(now)
    val requests = SeedData.sampleRequests(now)

    assertEquals(8, donors.size)
    assertEquals(3, requests.size)
    assertTrue(donors.all { it.id.startsWith("RS-") && it.pin.length == 4 })
    assertTrue(requests.all { !it.isFulfilled && it.bagsNeeded >= 1 })
  }

  @Test
  fun bloodGroup_parsesAllEightGroups() {
    val labels = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
    labels.forEach { label ->
      assertEquals(label, BloodGroup.fromLabel(label).label)
    }
    assertEquals(UrgencyLevel.CRITICAL, UrgencyLevel.fromLabel("অতি জরুরি"))
  }

  @Test
  fun bengaliHelpers_formatDigitsAndRelativeTime() {
    assertEquals("১২", toBengaliDigits(12))
    assertEquals("১০০", toBengaliDigits(100))
    val now = 1_700_000_000_000L
    assertEquals("এইমাত্র", formatRelativeTimeBn(now - 30_000L, now))
    assertEquals("৩০ মিনিট আগে", formatRelativeTimeBn(now - 1_800_000L, now))
    assertEquals("২ ঘণ্টা আগে", formatRelativeTimeBn(now - 7_200_000L, now))
  }

  @Test
  fun facebookUrl_normalizesValidInputsAndRejectsUnsafeInputs() {
    assertEquals("", ContactUtils.normalizeFacebookUrl("   "))
    assertEquals(
      "https://www.facebook.com/ariful.islam",
      ContactUtils.normalizeFacebookUrl("ariful.islam"),
    )
    assertEquals(
      "https://www.facebook.com/ariful.islam",
      ContactUtils.normalizeFacebookUrl("@ariful.islam"),
    )
    assertEquals(
      "https://facebook.com/profile.php?id=100012345",
      ContactUtils.normalizeFacebookUrl("facebook.com/profile.php?id=100012345"),
    )
    assertEquals(
      "https://m.me/ariful.islam",
      ContactUtils.normalizeFacebookUrl("http://m.me/ariful.islam"),
    )
    assertNull(ContactUtils.normalizeFacebookUrl("javascript:alert(1)"))
    assertNull(ContactUtils.normalizeFacebookUrl("https://evil.example.com/phish"))
  }
}
