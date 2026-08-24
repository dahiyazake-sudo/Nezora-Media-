package com.example.data.model

data class TicketTier(
  val name: String, // "General Access", "VIP Pass", "Media Pass"
  val price: String, // "Free", "$25", "$100"
  val benefits: String
)

data class Event(
  val id: String,
  val title: String,
  val description: String,
  val posterUrl: String,
  val category: String,
  val date: String, // "Oct 24, 2026"
  val startTime: String, // "18:00"
  val endTime: String, // "23:00"
  val venue: String,
  val city: String,
  val organizer: String,
  val contactEmail: String,
  val contactPhone: String = "",
  val websiteUrl: String = "",
  val ticketTiers: List<TicketTier> = emptyList(),
  val isFeatured: Boolean = false,
  val isPast: Boolean = false,
  val isSavedByMe: Boolean = false,
  val hasReminderSet: Boolean = false,
  val attendeesCount: Int = 0
)

data class Contestant(
  val id: String,
  val number: Int,
  val name: String,
  val age: Int = 22,
  val city: String,
  val title: String, // e.g. "Miss Nairobi", "Top Model Nominee"
  val photoUrl: String,
  val bio: String,
  val votesCount: Int = 0,
  val category: String = "Main",
  val instagramHandle: String = "",
  val talent: String = ""
)

data class Judge(
  val name: String,
  val title: String,
  val photoUrl: String = ""
)

data class Competition(
  val id: String,
  val title: String,
  val subtitle: String,
  val description: String,
  val bannerUrl: String,
  val category: String, // "Pageant", "Talent Hunt", "Creator Awards"
  val startDate: String,
  val endDate: String,
  val venue: String,
  val isVotingOpen: Boolean = true,
  val contestants: List<Contestant> = emptyList(),
  val judges: List<Judge> = emptyList(),
  val rules: List<String> = emptyList(),
  val winnersAnnounced: Boolean = false,
  val winnerContestantId: String? = null,
  val runnerUpContestantId: String? = null,
  val totalVotesCast: Int = 0,
  val isFeatured: Boolean = false
)
