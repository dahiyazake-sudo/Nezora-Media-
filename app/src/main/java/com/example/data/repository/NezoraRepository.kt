package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.entities.ArticleEntity
import com.example.data.local.entities.EventEntity
import com.example.data.local.entities.VideoEntity
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class NezoraRepository(private val context: Context) {
  private val database = AppDatabase.getDatabase(context)
  private val articleDao = database.articleDao()
  private val eventDao = database.eventDao()
  private val videoDao = database.videoDao()
  private val scope = CoroutineScope(Dispatchers.IO)

  // Current Active User
  private val _currentUser = MutableStateFlow(
    User(
      id = "user_nezora_01",
      name = "Nezora VIP Member",
      email = "reader@nezora.media",
      avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400&q=80",
      role = UserRole.ADMIN, // Configured for full capability
      bio = "Passionate about African media, tech innovation & creative arts."
    )
  )
  val currentUser: StateFlow<User> = _currentUser.asStateFlow()

  // In-Memory state flows synchronized with Room DB
  private val _articles = MutableStateFlow<List<Article>>(emptyList())
  val articles: StateFlow<List<Article>> = _articles.asStateFlow()

  private val _videos = MutableStateFlow<List<Video>>(emptyList())
  val videos: StateFlow<List<Video>> = _videos.asStateFlow()

  private val _photoGalleries = MutableStateFlow<List<PhotoGallery>>(emptyList())
  val photoGalleries: StateFlow<List<PhotoGallery>> = _photoGalleries.asStateFlow()

  private val _events = MutableStateFlow<List<Event>>(emptyList())
  val events: StateFlow<List<Event>> = _events.asStateFlow()

  private val _competitions = MutableStateFlow<List<Competition>>(emptyList())
  val competitions: StateFlow<List<Competition>> = _competitions.asStateFlow()

  private val _categories = MutableStateFlow<List<CategoryItem>>(emptyList())
  val categories: StateFlow<List<CategoryItem>> = _categories.asStateFlow()

  private val _comments = MutableStateFlow<Map<String, List<Comment>>>(emptyMap())
  val comments: StateFlow<Map<String, List<Comment>>> = _comments.asStateFlow()

  private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
  val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

  private val _usersList = MutableStateFlow<List<User>>(emptyList())
  val usersList: StateFlow<List<User>> = _usersList.asStateFlow()

  // User voting records (competitionId -> contestantId)
  private val _votedContestants = MutableStateFlow<Map<String, String>>(emptyMap())
  val votedContestants: StateFlow<Map<String, String>> = _votedContestants.asStateFlow()

  init {
    loadSeedData()
  }

  private fun loadSeedData() {
    val initialCategories = CategoryType.values().map {
      CategoryItem(
        id = it.name.lowercase(),
        name = it.displayName,
        slug = it.name.lowercase(),
        count = when (it) {
          CategoryType.NEWS -> 24
          CategoryType.ENTERTAINMENT -> 18
          CategoryType.PAGEANTS -> 12
          CategoryType.VIDEOS -> 15
          CategoryType.EVENTS -> 8
          else -> 10
        }
      )
    }
    _categories.value = initialCategories

    val initialArticles = listOf(
      Article(
        id = "art_01",
        headline = "Nezora Media Unveils Groundbreaking Pan-African Media Production Center",
        subheadline = "A $20M state-of-the-art studio complex set to revolutionize broadcasting, digital arts, and talent discovery across the continent.",
        content = """Nezora Media today officially inaugurated its flagship Digital Production Center, marking a monumental milestone in independent broadcasting, investigative journalism, and creative arts. 

The multi-studio complex features virtual production LED soundstages, Dolby Atmos mastering suites, and automated newsroom automation systems tailored for real-time multilingual broadcasting.

Speaking at the grand opening gala in Nairobi, Nezora Media Executive Directorate highlighted the organization's core mission:
'Our purpose is to amplify authentic narratives, empower rising creators, celebrate African excellence in pageantry and culture, and provide uncompromised news journalism that earns the trust of global audiences.'

The facility will also host the Nezora Creative Fellowship, providing fully funded equipment access and mentorship to 120 aspiring filmmakers, photojournalists, and digital presenters annually.""",
        coverImageUrl = "https://images.unsplash.com/photo-1598899134739-24c46f58b8c0?w=1200&q=80",
        authorName = "Amani Omondi",
        authorAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=300&q=80",
        category = "Technology",
        tags = listOf("Broadcasting", "Innovation", "Nezora Studio", "Pan-African"),
        publishedAt = "15 mins ago",
        updatedAt = "Just now",
        readTimeMinutes = 5,
        viewCount = 14200,
        likesCount = 1840,
        commentsCount = 92,
        isFeatured = true,
        isBreaking = true,
        isTrending = true,
        embeddedImageUrls = listOf(
          "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?w=1000&q=80",
          "https://images.unsplash.com/photo-1478737270239-2f02b77fc618?w=1000&q=80"
        )
      ),
      Article(
        id = "art_02",
        headline = "Miss Nezora Continental 2026: Top 10 Finalists Announced Ahead of Grand Finale",
        subheadline = "Judges praise the extraordinary leadership, sustainability initiatives, and cultural diplomacy exhibited by contestants.",
        content = """The search for Miss Nezora Continental 2026 reached an exhilarating climax this weekend as the international adjudication panel unveiled the top 10 finalists. 

Selected from over 1,400 applicants spanning 22 nations, this year's contestants have championed impactful social advocacy platforms ranging from climate resilience in arid regions to girls' STEM mentorship.

Public voting is officially open on the Nezora Media mobile platform. Community votes will account for 40% of the preliminary scoring alongside closed-door interview ratings by the grand jury.""",
        coverImageUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=1200&q=80",
        authorName = "Zara Kimani",
        authorAvatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=300&q=80",
        category = "Pageants",
        tags = listOf("Miss Nezora", "Pageants", "Empowerment", "Culture"),
        publishedAt = "2 hours ago",
        readTimeMinutes = 4,
        viewCount = 28900,
        likesCount = 4210,
        commentsCount = 310,
        isFeatured = true,
        isTrending = true
      ),
      Article(
        id = "art_03",
        headline = "Global Tech Summit 2026: AI Infrastructure and Clean Energy Synergy",
        subheadline = "Industry leaders convene to establish sustainable compute grids and decentralized media streaming protocols.",
        content = """As digital media consumption surges across emerging markets, edge compute optimization and renewable energy data centers have become central to sustainable growth. 

During the keynote session at the Global Media & Tech Conclave, CTOs demonstrated new compression codecs that reduce streaming bandwidth by 45% without degrading high-definition video fidelity—a crucial leap for mobile-first audiences.""",
        coverImageUrl = "https://images.unsplash.com/photo-1518770660439-4636190af475?w=1200&q=80",
        authorName = "David Chen",
        authorAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=300&q=80",
        category = "Technology",
        tags = listOf("Artificial Intelligence", "CleanTech", "Streaming"),
        publishedAt = "4 hours ago",
        readTimeMinutes = 6,
        viewCount = 9800,
        likesCount = 950,
        commentsCount = 45,
        isBreaking = false,
        isTrending = true
      ),
      Article(
        id = "art_04",
        headline = "Exclusive Interview: Grammy-Nominated Afrobeats Maestro on Heritage & Global Sound",
        subheadline = "An intimate conversation on fusing traditional percussion with contemporary electronic textures.",
        content = """In an exclusive sit-down in the Nezora Media Lounge, the visionary producer and multi-instrumentalist shared insights into his upcoming studio opus. 

'Music has no linguistic borders,' he noted. 'When you respect the authenticity of folklore rhythms, the world listens with open hearts.' 

Watch the full 45-minute video interview exclusively in the Nezora Media video section.""",
        coverImageUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=1200&q=80",
        authorName = "Marcus Adebayo",
        authorAvatarUrl = "https://images.unsplash.com/photo-1492562080023-ab3db95bfbce?w=300&q=80",
        category = "Interviews",
        tags = listOf("Music", "Culture", "Afrobeats", "Exclusive"),
        publishedAt = "6 hours ago",
        readTimeMinutes = 7,
        viewCount = 18400,
        likesCount = 2300,
        commentsCount = 140,
        isFeatured = false,
        isTrending = true
      ),
      Article(
        id = "art_05",
        headline = "Championship Finals: Underdog Squad Triumphs in Thrilling Overtime Finish",
        subheadline = "A historic 98-95 comeback victory seals the national cup in front of a sold-out 40,000 stadium crowd.",
        content = """In one of the most electric sporting showdowns of the decade, the underdogs mounted a 14-point deficit in the fourth quarter to claim championship glory. 

Captain Sarah Kiprono delivered a clutch 3-pointer with only 4.2 seconds on the clock, erupting the stadium into jubilation.""",
        coverImageUrl = "https://images.unsplash.com/photo-1546519638-68e109498ffc?w=1200&q=80",
        authorName = "Brian Otieno",
        authorAvatarUrl = "https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?w=300&q=80",
        category = "Sports",
        tags = listOf("Basketball", "Finals", "Championship", "SportsNews"),
        publishedAt = "8 hours ago",
        readTimeMinutes = 4,
        viewCount = 15300,
        likesCount = 3100,
        commentsCount = 180,
        isTrending = true
      ),
      Article(
        id = "art_06",
        headline = "Next-Gen Education: Interactive Virtual Labs Empower Rural Classrooms",
        subheadline = "How solar-powered digital tablets and interactive science simulations are transforming STEM learning.",
        content = """An inspiring grassroots initiative supported by Nezora Community Foundation has equipped 85 rural schools with offline-capable digital learning libraries, giving students interactive access to biology, chemistry, and physics simulations.""",
        coverImageUrl = "https://images.unsplash.com/photo-1509062522246-3755977927d7?w=1200&q=80",
        authorName = "Elena Vance",
        authorAvatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=300&q=80",
        category = "Education",
        tags = listOf("EdTech", "STEM", "Community", "Youth"),
        publishedAt = "12 hours ago",
        readTimeMinutes = 4,
        viewCount = 7600,
        likesCount = 1120,
        commentsCount = 38
      )
    )
    _articles.value = initialArticles

    val initialVideos = listOf(
      Video(
        id = "vid_01",
        title = "Inside Nezora Studios: The Future of African Cinema & Digital Broadcast",
        description = "A behind-the-scenes documentary touring our new ultra-modern 8K production soundstage, virtual sets, and interviewing lead sound engineers.",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        thumbnailUrl = "https://images.unsplash.com/photo-1579165466741-7f35e4755660?w=1000&q=80",
        duration = "14:28",
        category = "Entertainment",
        authorName = "Nezora Originals",
        publishedAt = "1 day ago",
        viewCount = 45200,
        likesCount = 5200,
        isFeatured = true,
        tags = listOf("StudioTour", "Documentary", "Production")
      ),
      Video(
        id = "vid_02",
        title = "Miss Nezora 2026: Swimsuit & Evening Gown Preliminary Highlights",
        description = "Full 4K coverage of the preliminary runway showcases, designer spotlight, and contestant introductions from the gala venue.",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
        thumbnailUrl = "https://images.unsplash.com/photo-1509631179647-0177331693ae?w=1000&q=80",
        duration = "22:15",
        category = "Pageants",
        authorName = "Nezora Pageants",
        publishedAt = "2 days ago",
        viewCount = 89400,
        likesCount = 11200,
        isFeatured = true,
        tags = listOf("Pageants", "Runway", "Highlights")
      ),
      Video(
        id = "vid_03",
        title = "Investigative Insight: Protecting Marine Ecosystems Along the Indian Ocean",
        description = "Our investigative environmental team embeds with marine rangers to document coral restoration and community fishery sanctuaries.",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
        thumbnailUrl = "https://images.unsplash.com/photo-1544551763-46a013bb70d5?w=1000&q=80",
        duration = "18:40",
        category = "Community",
        authorName = "Nezora Earth",
        publishedAt = "3 days ago",
        viewCount = 23100,
        likesCount = 3400,
        tags = listOf("Environment", "Ocean", "Wildlife")
      ),
      Video(
        id = "vid_04",
        title = "Nezora Tech Review: The Next Generation Foldable Smartphones Tested",
        description = "Stress testing hinge durability, camera telephoto clarity, and multi-window productivity performance in real-world scenarios.",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
        thumbnailUrl = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=1000&q=80",
        duration = "10:12",
        category = "Technology",
        authorName = "Nezora Tech Lab",
        publishedAt = "4 days ago",
        viewCount = 31000,
        likesCount = 2800,
        tags = listOf("TechReview", "Smartphones", "Gadgets")
      )
    )
    _videos.value = initialVideos

    val initialGalleries = listOf(
      PhotoGallery(
        id = "gal_01",
        title = "Vibrant Traditions: Cultural Attire at the Pan-African Heritage Gala",
        description = "A visual celebration of handcrafted textiles, beaded diadems, and royal fabrics worn at the annual Nezora Heritage Gala.",
        coverImageUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=1200&q=80",
        category = "Photography",
        authorName = "Kofi Mensah (Nezora Photo Editor)",
        publishedAt = "Yesterday",
        viewCount = 18400,
        isFeatured = true,
        photos = listOf(
          PhotoItem("p1", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=1200&q=80", "Grand royal robe woven with golden threading and lapis glass beads.", "Kofi Mensah"),
          PhotoItem("p2", "https://images.unsplash.com/photo-1509631179647-0177331693ae?w=1200&q=80", "Silks and feather headpiece captured under warm ambient spotlights.", "Kofi Mensah"),
          PhotoItem("p3", "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=1200&q=80", "Celebrated artisans displaying handmade brass jewelry and royal crowns.", "Zara Kimani"),
          PhotoItem("p4", "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?w=1200&q=80", "Backstage portraits of opening performers preparing their ceremonial masks.", "Kofi Mensah")
        )
      ),
      PhotoGallery(
        id = "gal_02",
        title = "Urban Rhythm: Street Photography and Architecture of Modern Capitals",
        description = "Candid moments capturing high-speed light rails, glass towers, and sunset street markets across booming metropolitan cities.",
        coverImageUrl = "https://images.unsplash.com/photo-1477959858617-67f30bc75b82?w=1200&q=80",
        category = "Lifestyle",
        authorName = "Tariq Al-Mansoor",
        publishedAt = "3 days ago",
        viewCount = 11200,
        photos = listOf(
          PhotoItem("p21", "https://images.unsplash.com/photo-1477959858617-67f30bc75b82?w=1200&q=80", "Twilight skyline reflects off glass facades as evening traffic flows.", "Tariq Al-Mansoor"),
          PhotoItem("p22", "https://images.unsplash.com/photo-1514565131-fce0801e5785?w=1200&q=80", "Neon-lit night markets buzzing with laughter, fresh food, and artisan stalls.", "Tariq Al-Mansoor"),
          PhotoItem("p23", "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=1200&q=80", "Striking geometric angles of newly erected architectural landmarks.", "Elena Vance")
        )
      )
    )
    _photoGalleries.value = initialGalleries

    val initialEvents = listOf(
      Event(
        id = "evt_01",
        title = "Nezora Global Media & Content Creators Summit 2026",
        description = "The definitive annual gathering for 2,500+ digital broadcasters, podcasters, filmmakers, and tech innovators. Keynotes, workshops, and exclusive networking lounges.",
        posterUrl = "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=1000&q=80",
        category = "Events",
        date = "Nov 14, 2026",
        startTime = "09:00 AM",
        endTime = "07:00 PM",
        venue = "Nezora Grand Convention Center, Hall A",
        city = "Nairobi, Kenya",
        organizer = "Nezora Media Group",
        contactEmail = "events@nezora.media",
        contactPhone = "+254 700 123 456",
        websiteUrl = "https://nezora.media/summit2026",
        ticketTiers = listOf(
          TicketTier("Standard Pass", "Free", "Access to main keynotes and exhibition booths"),
          TicketTier("Creator VIP Pass", "$45", "Fast-track entry, masterclass workshops, swag bag"),
          TicketTier("Executive Media Access", "$150", "VIP lounge, speaker dinner, private studio access")
        ),
        isFeatured = true,
        attendeesCount = 1850
      ),
      Event(
        id = "evt_02",
        title = "Miss Nezora Continental Grand Coronation Ball",
        description = "Witness the crowning of the 2026 queen featuring live musical performances by superstar artists, red carpet fashion, and VIP gala banquet.",
        posterUrl = "https://images.unsplash.com/photo-1511578314322-379afb476865?w=1000&q=80",
        category = "Pageants",
        date = "Dec 05, 2026",
        startTime = "06:30 PM",
        endTime = "11:30 PM",
        venue = "The Royal Palm Ballroom",
        city = "Johannesburg, South Africa",
        organizer = "Nezora Pageant Committee",
        contactEmail = "pageants@nezora.media",
        contactPhone = "+27 11 987 6543",
        websiteUrl = "https://nezora.media/miss-nezora",
        ticketTiers = listOf(
          TicketTier("Silver Balcony", "$30", "Balcony seat with live projection screen"),
          TicketTier("Golden Table", "$85", "Floor table seating, dinner & drinks included"),
          TicketTier("Diamond Patron Table", "$250", "Front-row table with celebrity judges and after-party")
        ),
        isFeatured = true,
        attendeesCount = 1200
      ),
      Event(
        id = "evt_03",
        title = "Nezora Esports & Gaming Invitational",
        description = "16 elite teams battling for the $50,000 championship prize in tactical shooters and racing simulators.",
        posterUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=1000&q=80",
        category = "Competitions",
        date = "Oct 28, 2026",
        startTime = "11:00 AM",
        endTime = "09:00 PM",
        venue = "Arena One Cyber Arena",
        city = "Lagos, Nigeria",
        organizer = "Nezora Gaming",
        contactEmail = "gaming@nezora.media",
        ticketTiers = listOf(
          TicketTier("Spectator Ticket", "$10", "General admission + free energy drink"),
          TicketTier("VIP Gamer Pass", "$35", "Front seating + meet & greet with pro streamers")
        ),
        attendeesCount = 3400
      )
    )
    _events.value = initialEvents

    val initialCompetitions = listOf(
      Competition(
        id = "comp_01",
        title = "Miss Nezora Continental 2026",
        subtitle = "Empowerment, Elegance & Pan-African Leadership",
        description = "The premier continental beauty, intelligence and social impact pageant recognizing inspiring women who drive transformative community initiatives.",
        bannerUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=1200&q=80",
        category = "Pageants",
        startDate = "Oct 01, 2026",
        endDate = "Dec 05, 2026",
        venue = "The Royal Palm Ballroom, Johannesburg",
        isVotingOpen = true,
        isFeatured = true,
        totalVotesCast = 84920,
        rules = listOf(
          "Each verified user can cast 1 official free vote per 24 hours.",
          "Votes are verified in real time against anti-bot telemetry.",
          "Final scoring combines 40% public vote + 60% grand jury scoring.",
          "Contestants must maintain high standards of ethical advocacy."
        ),
        judges = listOf(
          Judge("Dr. Amina Touré", "Humanitarian Ambassador & Former Miss World Judge", "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=300&q=80"),
          Judge("Jean-Luc Dubois", "Haute Couture Creative Director & Stylist", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=300&q=80"),
          Judge("Vanessa Mensah", "Media Icon & Television Host", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=300&q=80")
        ),
        contestants = listOf(
          Contestant(
            id = "cont_01",
            number = 1,
            name = "Aisha Nambassa",
            age = 23,
            city = "Kampala, Uganda",
            title = "Miss Pearl of Africa",
            photoUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=800&q=80",
            bio = "Software engineer and advocate for youth digital literacy. Founder of CodeRoots Africa.",
            votesCount = 28410,
            instagramHandle = "@aisha.nambassa",
            talent = "Classical Harp & Spoken Word"
          ),
          Contestant(
            id = "cont_02",
            number = 2,
            name = "Thandiwe Khumalo",
            age = 24,
            city = "Durban, South Africa",
            title = "Miss Coastal Horizon",
            photoUrl = "https://images.unsplash.com/photo-1509631179647-0177331693ae?w=800&q=80",
            bio = "Marine conservationist and international model focusing on plastic-free ocean coastlines.",
            votesCount = 25190,
            instagramHandle = "@thandi.khumalo",
            talent = "Contemporary African Dance"
          ),
          Contestant(
            id = "cont_03",
            number = 3,
            name = "Chidimma Okafor",
            age = 22,
            city = "Enugu, Nigeria",
            title = "Miss Heritage Star",
            photoUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=800&q=80",
            bio = "Architect and cultural preservationist promoting sustainable earthen architecture.",
            votesCount = 19840,
            instagramHandle = "@chidi_okafor",
            talent = "Violin & Cultural Storytelling"
          ),
          Contestant(
            id = "cont_04",
            number = 4,
            name = "Nadia Benali",
            age = 25,
            city = "Casablanca, Morocco",
            title = "Miss Atlas Blossom",
            photoUrl = "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?w=800&q=80",
            bio = "Biomedical researcher pioneering affordable diagnostic test kits for rural health clinics.",
            votesCount = 11480,
            instagramHandle = "@nadia_benali",
            talent = "Classical Piano"
          )
        )
      ),
      Competition(
        id = "comp_02",
        title = "Nezora Digital Creator & Short Film Awards 2026",
        subtitle = "Celebrating Independent Storytellers & Filmmakers",
        description = "An annual competition rewarding groundbreaking cinematography, documentary filmmaking, and viral digital storytelling across 8 categories.",
        bannerUrl = "https://images.unsplash.com/photo-1485846234645-a62644f84728?w=1200&q=80",
        category = "Competitions",
        startDate = "Sep 15, 2026",
        endDate = "Nov 20, 2026",
        venue = "Nezora Virtual Theater & Live Broadcast",
        isVotingOpen = true,
        totalVotesCast = 42100,
        rules = listOf(
          "Films must be between 3 to 15 minutes long.",
          "Original musical score or licensed rights required.",
          "Audience Choice winner awarded $15,000 production grant."
        ),
        contestants = listOf(
          Contestant("film_01", 101, "Echoes of the Rift (Dir. Kevin Mwangi)", 28, "Nairobi", "Best Cinematography Nominee", "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=800&q=80", "A breathtaking documentary traversing the geothermal fissures of the Great Rift Valley.", 18450),
          Contestant("film_02", 102, "Neon Savannah (Dir. Sade Alabi)", 26, "Lagos", "Best Sci-Fi Short Nominee", "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800&q=80", "An Afrofuturistic cyber narrative exploring memory synthesis and ancient ancestral lore.", 14820),
          Contestant("film_03", 103, "The Rhythm of Clay (Dir. Tarek Zaki)", 30, "Cairo", "Best Cultural Short Nominee", "https://images.unsplash.com/photo-1492691527719-9d1e07e534b4?w=800&q=80", "Portraying multi-generational Nile pottery masters preserving 4,000-year techniques.", 8830)
        )
      )
    )
    _competitions.value = initialCompetitions

    val initialNotifications = listOf(
      NotificationItem(
        id = "notif_01",
        title = "🔴 Breaking News: Nezora Production Center Opens",
        message = "Watch the live broadcast as the new $20M digital soundstage opens in Nairobi.",
        timestamp = "15 mins ago",
        type = NotificationType.BREAKING_NEWS,
        targetContentId = "art_01",
        imageUrl = "https://images.unsplash.com/photo-1598899134739-24c46f58b8c0?w=400&q=80"
      ),
      NotificationItem(
        id = "notif_02",
        title = "👑 Miss Nezora 2026: Public Voting Active",
        message = "Cast your daily free vote for your favorite queen in Miss Nezora Continental.",
        timestamp = "2 hours ago",
        type = NotificationType.PAGEANT_UPDATE,
        targetContentId = "comp_01"
      ),
      NotificationItem(
        id = "notif_03",
        title = "🎟️ Event Alert: Creators Summit Tickets Released",
        message = "Early bird registration is now open for the Nezora Media Summit 2026.",
        timestamp = "1 day ago",
        type = NotificationType.EVENT_REMINDER,
        targetContentId = "evt_01"
      )
    )
    _notifications.value = initialNotifications

    // Seed Comments for articles and videos
    val seedComments = mapOf(
      "art_01" to listOf(
        Comment(
          id = "c1",
          contentId = "art_01",
          authorId = "u_1",
          authorName = "Wanjiku Mwangi",
          authorAvatar = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=200&q=80",
          content = "This is a massive leap for African media! So proud to see world-class infrastructure built on home soil.",
          timestamp = "25 mins ago",
          likesCount = 42,
          isLikedByMe = true,
          replies = listOf(
            Comment(
              id = "c1_r1",
              contentId = "art_01",
              authorId = "u_2",
              authorName = "Nezora Media Official",
              authorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&q=80",
              content = "Thank you Wanjiku! We invite you to tour the facilities during our upcoming open weekend.",
              timestamp = "10 mins ago",
              likesCount = 18
            )
          )
        ),
        Comment(
          id = "c2",
          contentId = "art_01",
          authorId = "u_3",
          authorName = "Samuel Adewale",
          authorAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200&q=80",
          content = "The fellowship initiative for 120 filmmakers is what excites me most. Real tangible investment in our youth!",
          timestamp = "40 mins ago",
          likesCount = 29
        )
      ),
      "art_02" to listOf(
        Comment(
          id = "c3",
          contentId = "art_02",
          authorId = "u_4",
          authorName = "Grace Olatunji",
          authorAvatar = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=200&q=80",
          content = "Aisha Nambassa has my vote! Her work with CodeRoots Africa is genuinely transforming lives.",
          timestamp = "1 hour ago",
          likesCount = 68
        )
      )
    )
    _comments.value = seedComments

    // Seed users list for admin user management
    val seedUsers = listOf(
      _currentUser.value,
      User("u_02", "Sarah Jenkins", "sarah@nezora.media", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=300&q=80", UserRole.EDITOR),
      User("u_03", "Kofi Mensah", "kofi@nezora.media", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=300&q=80", UserRole.AUTHOR),
      User("u_04", "Tariq Al-Mansoor", "tariq@nezora.media", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=300&q=80", UserRole.AUTHOR),
      User("u_05", "Grace Olatunji", "grace@example.com", "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=300&q=80", UserRole.USER)
    )
    _usersList.value = seedUsers

    // Cache into Room Database in background
    scope.launch {
      val articleEntities = initialArticles.map {
        ArticleEntity(
          id = it.id,
          headline = it.headline,
          subheadline = it.subheadline,
          content = it.content,
          coverImageUrl = it.coverImageUrl,
          authorName = it.authorName,
          authorAvatarUrl = it.authorAvatarUrl,
          category = it.category,
          tagsJson = it.tags.joinToString(","),
          publishedAt = it.publishedAt,
          updatedAt = it.updatedAt,
          readTimeMinutes = it.readTimeMinutes,
          viewCount = it.viewCount,
          likesCount = it.likesCount,
          commentsCount = it.commentsCount,
          isFeatured = it.isFeatured,
          isBreaking = it.isBreaking,
          isTrending = it.isTrending,
          isDraft = it.isDraft,
          isPublished = it.isPublished,
          isBookmarked = it.isBookmarkedByMe,
          isLiked = it.isLikedByMe
        )
      }
      articleDao.insertArticles(articleEntities)

      val eventEntities = initialEvents.map {
        EventEntity(
          id = it.id,
          title = it.title,
          description = it.description,
          posterUrl = it.posterUrl,
          category = it.category,
          date = it.date,
          startTime = it.startTime,
          endTime = it.endTime,
          venue = it.venue,
          city = it.city,
          organizer = it.organizer,
          contactEmail = it.contactEmail,
          isSaved = it.isSavedByMe,
          hasReminder = it.hasReminderSet,
          attendeesCount = it.attendeesCount
        )
      }
      eventDao.insertEvents(eventEntities)

      val videoEntities = initialVideos.map {
        VideoEntity(
          id = it.id,
          title = it.title,
          description = it.description,
          videoUrl = it.videoUrl,
          thumbnailUrl = it.thumbnailUrl,
          duration = it.duration,
          category = it.category,
          authorName = it.authorName,
          publishedAt = it.publishedAt,
          viewCount = it.viewCount,
          likesCount = it.likesCount,
          isFeatured = it.isFeatured,
          isLiked = it.isLikedByMe,
          isBookmarked = it.isBookmarkedByMe
        )
      }
      videoDao.insertVideos(videoEntities)
    }
  }

  // --- Article Operations ---

  fun toggleArticleBookmark(articleId: String) {
    _articles.value = _articles.value.map { article ->
      if (article.id == articleId) {
        val newStatus = !article.isBookmarkedByMe
        scope.launch { articleDao.updateBookmarkStatus(articleId, newStatus) }
        article.copy(isBookmarkedByMe = newStatus)
      } else article
    }
  }

  fun toggleArticleLike(articleId: String) {
    _articles.value = _articles.value.map { article ->
      if (article.id == articleId) {
        val isLiked = !article.isLikedByMe
        val newLikes = if (isLiked) article.likesCount + 1 else maxOf(0, article.likesCount - 1)
        val delta = if (isLiked) 1 else -1
        scope.launch { articleDao.updateLikeStatus(articleId, isLiked, delta) }
        article.copy(isLikedByMe = isLiked, likesCount = newLikes)
      } else article
    }
  }

  fun incrementArticleView(articleId: String) {
    _articles.value = _articles.value.map {
      if (it.id == articleId) it.copy(viewCount = it.viewCount + 1) else it
    }
  }

  fun addComment(contentId: String, text: String, replyToCommentId: String? = null) {
    val user = _currentUser.value
    val newComment = Comment(
      id = "c_${UUID.randomUUID().toString().take(8)}",
      contentId = contentId,
      authorId = user.id,
      authorName = user.name,
      authorAvatar = user.avatarUrl,
      content = text,
      timestamp = "Just now",
      likesCount = 0,
      isLikedByMe = false
    )

    val currentMap = _comments.value.toMutableMap()
    val list = currentMap[contentId]?.toMutableList() ?: mutableListOf()

    if (replyToCommentId != null) {
      val updatedList = list.map { parent ->
        if (parent.id == replyToCommentId) {
          parent.copy(replies = parent.replies + newComment)
        } else parent
      }
      currentMap[contentId] = updatedList
    } else {
      list.add(0, newComment)
      currentMap[contentId] = list
    }
    _comments.value = currentMap

    // update comment count on article
    _articles.value = _articles.value.map {
      if (it.id == contentId) it.copy(commentsCount = it.commentsCount + 1) else it
    }
  }

  fun toggleCommentLike(contentId: String, commentId: String) {
    val currentMap = _comments.value.toMutableMap()
    val list = currentMap[contentId] ?: return
    val updated = list.map { c ->
      if (c.id == commentId) {
        val liked = !c.isLikedByMe
        c.copy(isLikedByMe = liked, likesCount = if (liked) c.likesCount + 1 else c.likesCount - 1)
      } else {
        val updatedReplies = c.replies.map { r ->
          if (r.id == commentId) {
            val liked = !r.isLikedByMe
            r.copy(isLikedByMe = liked, likesCount = if (liked) r.likesCount + 1 else r.likesCount - 1)
          } else r
        }
        c.copy(replies = updatedReplies)
      }
    }
    currentMap[contentId] = updated
    _comments.value = currentMap
  }

  fun reportComment(contentId: String, commentId: String) {
    val currentMap = _comments.value.toMutableMap()
    val list = currentMap[contentId] ?: return
    val updated = list.map { c ->
      if (c.id == commentId) c.copy(isReported = true) else c
    }
    currentMap[contentId] = updated
    _comments.value = currentMap
  }

  // --- Video Operations ---

  fun toggleVideoLike(videoId: String) {
    _videos.value = _videos.value.map { video ->
      if (video.id == videoId) {
        val isLiked = !video.isLikedByMe
        video.copy(isLikedByMe = isLiked, likesCount = if (isLiked) video.likesCount + 1 else maxOf(0, video.likesCount - 1))
      } else video
    }
  }

  fun toggleVideoBookmark(videoId: String) {
    _videos.value = _videos.value.map { video ->
      if (video.id == videoId) {
        val isBookmarked = !video.isBookmarkedByMe
        scope.launch { videoDao.updateBookmarkStatus(videoId, isBookmarked) }
        video.copy(isBookmarkedByMe = isBookmarked)
      } else video
    }
  }

  fun incrementVideoView(videoId: String) {
    _videos.value = _videos.value.map {
      if (it.id == videoId) it.copy(viewCount = it.viewCount + 1) else it
    }
  }

  // --- Event Operations ---

  fun toggleEventSaved(eventId: String) {
    _events.value = _events.value.map { event ->
      if (event.id == eventId) {
        val saved = !event.isSavedByMe
        scope.launch { eventDao.updateSavedStatus(eventId, saved) }
        event.copy(isSavedByMe = saved)
      } else event
    }
  }

  fun toggleEventReminder(eventId: String) {
    _events.value = _events.value.map { event ->
      if (event.id == eventId) {
        val reminder = !event.hasReminderSet
        scope.launch { eventDao.updateReminderStatus(eventId, reminder) }
        event.copy(hasReminderSet = reminder)
      } else event
    }
  }

  fun registerForEvent(eventId: String) {
    _events.value = _events.value.map { event ->
      if (event.id == eventId) {
        event.copy(attendeesCount = event.attendeesCount + 1, isSavedByMe = true)
      } else event
    }
  }

  // --- Pageant & Competition Voting ---

  fun castVote(competitionId: String, contestantId: String): Boolean {
    // Check if voting is open
    val comp = _competitions.value.firstOrNull { it.id == competitionId } ?: return false
    if (!comp.isVotingOpen) return false

    // Record vote
    val updatedVoted = _votedContestants.value.toMutableMap()
    updatedVoted[competitionId] = contestantId
    _votedContestants.value = updatedVoted

    // Increment votes
    _competitions.value = _competitions.value.map { c ->
      if (c.id == competitionId) {
        val updatedContestants = c.contestants.map { contestant ->
          if (contestant.id == contestantId) {
            contestant.copy(votesCount = contestant.votesCount + 1)
          } else contestant
        }
        c.copy(
          contestants = updatedContestants,
          totalVotesCast = c.totalVotesCast + 1
        )
      } else c
    }
    return true
  }

  // --- Admin Content Management ---

  fun createOrUpdateArticle(article: Article) {
    val current = _articles.value.toMutableList()
    val index = current.indexOfFirst { it.id == article.id }
    if (index >= 0) {
      current[index] = article
    } else {
      current.add(0, article)
    }
    _articles.value = current

    scope.launch {
      articleDao.insertArticle(
        ArticleEntity(
          id = article.id,
          headline = article.headline,
          subheadline = article.subheadline,
          content = article.content,
          coverImageUrl = article.coverImageUrl,
          authorName = article.authorName,
          authorAvatarUrl = article.authorAvatarUrl,
          category = article.category,
          tagsJson = article.tags.joinToString(","),
          publishedAt = article.publishedAt,
          updatedAt = "Just now",
          readTimeMinutes = article.readTimeMinutes,
          viewCount = article.viewCount,
          likesCount = article.likesCount,
          commentsCount = article.commentsCount,
          isFeatured = article.isFeatured,
          isBreaking = article.isBreaking,
          isTrending = article.isTrending,
          isDraft = article.isDraft,
          isPublished = article.isPublished,
          isBookmarked = article.isBookmarkedByMe,
          isLiked = article.isLikedByMe
        )
      )
    }
  }

  fun deleteArticle(articleId: String) {
    _articles.value = _articles.value.filterNot { it.id == articleId }
    scope.launch { articleDao.deleteArticle(articleId) }
  }

  fun createOrUpdateEvent(event: Event) {
    val current = _events.value.toMutableList()
    val index = current.indexOfFirst { it.id == event.id }
    if (index >= 0) {
      current[index] = event
    } else {
      current.add(0, event)
    }
    _events.value = current
  }

  fun deleteEvent(eventId: String) {
    _events.value = _events.value.filterNot { it.id == eventId }
  }

  fun createOrUpdateVideo(video: Video) {
    val current = _videos.value.toMutableList()
    val index = current.indexOfFirst { it.id == video.id }
    if (index >= 0) {
      current[index] = video
    } else {
      current.add(0, video)
    }
    _videos.value = current
  }

  fun deleteVideo(videoId: String) {
    _videos.value = _videos.value.filterNot { it.id == videoId }
  }

  fun createOrUpdateCompetition(competition: Competition) {
    val current = _competitions.value.toMutableList()
    val index = current.indexOfFirst { it.id == competition.id }
    if (index >= 0) {
      current[index] = competition
    } else {
      current.add(0, competition)
    }
    _competitions.value = current
  }

  fun deleteCompetition(competitionId: String) {
    _competitions.value = _competitions.value.filterNot { it.id == competitionId }
  }

  fun addCategory(name: String) {
    val newCat = CategoryItem(
      id = "cat_${UUID.randomUUID().toString().take(6)}",
      name = name,
      slug = name.lowercase().replace(" ", "-"),
      isCustom = true,
      count = 0
    )
    _categories.value = _categories.value + newCat
  }

  fun sendBroadcastNotification(title: String, message: String, type: NotificationType, targetId: String? = null) {
    val item = NotificationItem(
      id = "notif_${UUID.randomUUID().toString().take(6)}",
      title = title,
      message = message,
      timestamp = "Just now",
      type = type,
      targetContentId = targetId,
      isRead = false
    )
    _notifications.value = listOf(item) + _notifications.value
  }

  fun markNotificationAsRead(id: String) {
    _notifications.value = _notifications.value.map {
      if (it.id == id) it.copy(isRead = true) else it
    }
  }

  fun markAllNotificationsRead() {
    _notifications.value = _notifications.value.map { it.copy(isRead = true) }
  }

  // --- User Profile & Admin Role ---

  fun updateUserProfile(name: String, bio: String, avatarUrl: String) {
    val updated = _currentUser.value.copy(
      name = name,
      bio = bio,
      avatarUrl = if (avatarUrl.isNotEmpty()) avatarUrl else _currentUser.value.avatarUrl
    )
    _currentUser.value = updated
  }

  fun toggleUserRole(userId: String) {
    _usersList.value = _usersList.value.map { u ->
      if (u.id == userId) {
        val newRole = if (u.role == UserRole.ADMIN) UserRole.USER else UserRole.ADMIN
        val updated = u.copy(role = newRole)
        if (u.id == _currentUser.value.id) {
          _currentUser.value = updated
        }
        updated
      } else u
    }
  }

  fun toggleUserSuspension(userId: String) {
    _usersList.value = _usersList.value.map { u ->
      if (u.id == userId) u.copy(isSuspended = !u.isSuspended) else u
    }
  }

  fun approveOrDeleteComment(contentId: String, commentId: String, delete: Boolean) {
    val currentMap = _comments.value.toMutableMap()
    val list = currentMap[contentId] ?: return
    if (delete) {
      currentMap[contentId] = list.filterNot { it.id == commentId }
    } else {
      currentMap[contentId] = list.map { if (it.id == commentId) it.copy(isReported = false, isApproved = true) else it }
    }
    _comments.value = currentMap
  }
}
