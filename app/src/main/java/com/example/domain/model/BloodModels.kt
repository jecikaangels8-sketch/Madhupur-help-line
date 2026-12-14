package com.example.domain.model

enum class BloodGroup(val label: String, val bengaliTitle: String) {
  A_POS("A+", "A+ (এ পজিটিভ)"),
  A_NEG("A-", "A- (এ নেগেটিভ)"),
  B_POS("B+", "B+ (বি পজিটিভ)"),
  B_NEG("B-", "B- (বি নেগেটিভ)"),
  O_POS("O+", "O+ (ও পজিটিভ)"),
  O_NEG("O-", "O- (ও নেগেটিভ)"),
  AB_POS("AB+", "AB+ (এবি পজিটিভ)"),
  AB_NEG("AB-", "AB- (এবি নেগেটিভ)");

  companion object {
    fun fromLabel(label: String): BloodGroup {
      return entries.firstOrNull { it.label.equals(label.trim(), ignoreCase = true) } ?: O_POS
    }
  }
}

enum class UrgencyLevel(val labelBn: String) {
  CRITICAL("অতি জরুরি"),
  URGENT("জরুরি"),
  NORMAL("সাধারণ");

  companion object {
    fun fromLabel(label: String): UrgencyLevel {
      return entries.firstOrNull { it.labelBn == label || it.name == label } ?: URGENT
    }
  }
}

object MadhupurAreas {
  val suggestedAreas =
    listOf(
      "মধুপুর, টাঙ্গাইল",
      "মধুপুর সদর",
      "জলছত্র, মধুপুর",
      "অরণখোলা, মধুপুর",
      "ধনবাড়ী, টাঙ্গাইল",
      "ঘাটাইল, টাঙ্গাইল",
      "গোপালপুর, টাঙ্গাইল",
      "টাঙ্গাইল সদর",
      "মির্জাপুর, টাঙ্গাইল",
      "মুক্তাগাছা, ময়মনসিংহ",
      "ময়মনসিংহ সদর",
    )
}
