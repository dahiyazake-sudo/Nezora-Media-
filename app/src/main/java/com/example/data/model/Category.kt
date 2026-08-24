package com.example.data.model

enum class CategoryType(val displayName: String, val iconName: String) {
  ALL("All", "ic_all"),
  NEWS("News", "ic_news"),
  ENTERTAINMENT("Entertainment", "ic_ent"),
  LIFESTYLE("Lifestyle", "ic_life"),
  SPORTS("Sports", "ic_sports"),
  EDUCATION("Education", "ic_edu"),
  TECHNOLOGY("Technology", "ic_tech"),
  EVENTS("Events", "ic_events"),
  INTERVIEWS("Interviews", "ic_interview"),
  PHOTOGRAPHY("Photography", "ic_photo"),
  VIDEOS("Videos", "ic_video"),
  PAGEANTS("Pageants", "ic_pageant"),
  COMPETITIONS("Competitions", "ic_comp"),
  COMMUNITY("Community", "ic_comm");

  companion object {
    fun fromString(name: String): CategoryType {
      return values().firstOrNull { it.displayName.equals(name, ignoreCase = true) || it.name.equals(name, ignoreCase = true) } ?: NEWS
    }
  }
}

data class CategoryItem(
  val id: String,
  val name: String,
  val slug: String,
  val description: String = "",
  val isCustom: Boolean = false,
  val count: Int = 0
)
