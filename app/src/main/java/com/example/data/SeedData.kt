package com.example.data

import com.example.model.*

object SeedData {
    val defaultUser = User(
        id = "user_kg_001",
        username = "KhelPlayer",
        email = "player@firex24.app",
        phone = "+91 98765 43210",
        ign = "FX×STORM",
        referralCode = "FIREX24",
        wallet = Wallet(deposit = 250.0, winnings = 480.0, bonus = 75.0),
        isKycVerified = true,
        isAdmin = false,
        stats = UserStats(
            matchesPlayed = 28,
            totalWins = 6,
            totalKills = 94,
            totalWinnings = 2480
        )
    )

    val gameModes = listOf(
        GameMode("br_solo", "freefire", "BR SOLO", "Battle Royale", "Battle Royale", "br", 1, homeModeId = "home_mode_1"),
        GameMode("br_duo", "freefire", "BR DUO", "Battle Royale", "Battle Royale", "br", 2, homeModeId = "home_mode_1"),
        GameMode("br_squad", "freefire", "BR SQUAD", "Battle Royale", "Battle Royale", "br", 3, homeModeId = "home_mode_1"),
        GameMode("cs_solo", "freefire", "CS SOLO", "Clash Squad", "Clash Squad", "cs", 4, homeModeId = "home_mode_2"),
        GameMode("cs_duo", "freefire", "CS DUO", "Clash Squad", "Clash Squad", "cs", 5, homeModeId = "home_mode_2"),
        GameMode("cs_squad", "freefire", "CS SQUAD", "Clash Squad", "Clash Squad", "cs", 6, homeModeId = "home_mode_2"),
        GameMode("lone_wolf_solo", "freefire", "LONE WOLF 1V1", "Lone Wolf", "Lone Wolf", "lw", 7, homeModeId = "home_mode_1"),
        GameMode("lone_wolf_duo", "freefire", "LONE WOLF 2V2", "Lone Wolf", "Lone Wolf", "lw", 8, homeModeId = "home_mode_1")
    )

    val banners = listOf(
        BannerItem(
            id = "wp-channel-banner",
            title = "FOLLOW OUR",
            highlight = "WP CHANNEL",
            subtitle = "FOR DAILY UPDATES & REWARDS",
            isPromoWhatsapp = true,
            badgeText = "FIREX24 • 100K FOLLOWERS!"
        ),
        BannerItem(
            id = "hero-daily-cup",
            title = "PLAY & WIN",
            highlight = "DAILY TOURNAMENTS",
            subtitle = "FREE FIRE MAX CUSTOM ROOMS • INSTANT PAYOUTS",
            isPromoWhatsapp = false,
            badgeText = "LIVE ARENA"
        )
    )

    val tournaments = listOf(
        Tournament(
            id = "match_408",
            matchNumber = 408,
            title = "Bermuda Evening Rush",
            entryFee = 20,
            prizeLabel = "₹15/Kill",
            maxPlayers = 48,
            modeId = "br_solo",
            mode = "BR SOLO",
            section = "Battle Royale",
            map = "Bermuda",
            timeLabel = "20/12/2026 at 08:30 PM",
            status = MatchStatus.UPCOMING,
            prizeType = PrizeType.PER_KILL,
            perKillAmount = 15,
            prizePool = 720,
            prizeDistribution = mapOf(1 to 250, 2 to 150, 3 to 100),
            roomId = "88421094",
            roomPassword = "KG88",
            description = "Classic Bermuda Battle Royale solo showdown. Mobile & tablet only — no emulators or panels allowed.",
            artworkKey = "br",
            players = listOf(
                PlayerSlot("user_kg_001", "KhelPlayer", "KG×STORM", 1),
                PlayerSlot("u2", "AaravOp", "AARAV_FF", 2),
                PlayerSlot("u3", "ViperKing", "VIPER×99", 3),
                PlayerSlot("u4", "ShadowRaj", "RAJ_SNIPER", 4),
                PlayerSlot("u5", "NeonBlade", "NEON_PRO", 5),
                PlayerSlot("u6", "BlazeYT", "BLAZE×OP", 6),
                PlayerSlot("u7", "RohanFF", "ROHAN_KILL", 7),
                PlayerSlot("u8", "TusharX", "TUSHAR_FF", 8)
            )
        ),
        Tournament(
            id = "match_407",
            matchNumber = 407,
            title = "Clash Squad 4v4 Showdown",
            entryFee = 50,
            prizeLabel = "₹360 Pool",
            maxPlayers = 8,
            modeId = "cs_squad",
            mode = "CS SQUAD",
            section = "Clash Squad",
            map = "Kalahari",
            timeLabel = "20/12/2026 at 07:45 PM",
            status = MatchStatus.UPCOMING,
            prizeType = PrizeType.SURVIVAL,
            prizePool = 360,
            prizeDistribution = mapOf(1 to 260, 2 to 100),
            roomId = "55201944",
            roomPassword = "CS44",
            description = "Limited ammo Clash Squad custom room. Gun attributes off. Winning squad splits the prize instantly.",
            artworkKey = "cs",
            players = listOf(
                PlayerSlot("u2", "AaravOp", "AARAV_FF", 1),
                PlayerSlot("u3", "ViperKing", "VIPER×99", 2),
                PlayerSlot("u4", "ShadowRaj", "RAJ_SNIPER", 3)
            )
        ),
        Tournament(
            id = "match_406",
            matchNumber = 406,
            title = "Lone Wolf Sniper 1v1",
            entryFee = 30,
            prizeLabel = "₹50 Winner",
            maxPlayers = 2,
            modeId = "lone_wolf_solo",
            mode = "LONE WOLF 1V1",
            section = "Lone Wolf",
            map = "Iron Cage",
            timeLabel = "20/12/2026 at 09:00 PM",
            status = MatchStatus.UPCOMING,
            prizeType = PrizeType.SURVIVAL,
            prizePool = 50,
            prizeDistribution = mapOf(1 to 50),
            description = "Head-to-head sniper duel in Lone Wolf. Winner takes the full survival reward.",
            artworkKey = "lw",
            players = listOf(
                PlayerSlot("u5", "NeonBlade", "NEON_PRO", 1)
            )
        ),
        Tournament(
            id = "match_405",
            matchNumber = 405,
            title = "Purgatory Midnight Cup",
            entryFee = 0,
            prizeLabel = "₹10/Kill",
            maxPlayers = 48,
            modeId = "br_duo",
            mode = "BR DUO",
            section = "Battle Royale",
            map = "Purgatory",
            timeLabel = "20/12/2026 at 06:30 PM",
            status = MatchStatus.ONGOING,
            prizeType = PrizeType.PER_KILL,
            perKillAmount = 10,
            prizePool = 480,
            roomId = "77410023",
            roomPassword = "FREE",
            description = "Free community practice match currently live. Room ID & Password are open for joined players.",
            artworkKey = "br",
            players = (1..24).map { idx ->
                if (idx == 1) PlayerSlot("user_kg_001", "KhelPlayer", "KG×STORM", 1)
                else PlayerSlot("bot_$idx", "Player$idx", "FF_USER_$idx", idx)
            }
        ),
        Tournament(
            id = "match_404",
            matchNumber = 404,
            title = "Next Terra Pro Squad",
            entryFee = 40,
            prizeLabel = "₹1200 Pool",
            maxPlayers = 48,
            modeId = "br_squad",
            mode = "BR SQUAD",
            section = "Battle Royale",
            map = "NexTerra",
            timeLabel = "19/12/2026 at 09:30 PM",
            status = MatchStatus.COMPLETED,
            prizeType = PrizeType.SURVIVAL,
            prizePool = 1200,
            prizeDistribution = mapOf(1 to 600, 2 to 350, 3 to 150, 4 to 100),
            description = "Completed squad championship. Final scorecard and payouts verified by admin.",
            artworkKey = "cs",
            players = (1..48).map { idx ->
                if (idx == 5) PlayerSlot("user_kg_001", "KhelPlayer", "KG×STORM", 5)
                else PlayerSlot("p_$idx", "SquadPlayer$idx", "SQ_$idx", idx)
            },
            results = listOf(
                MatchResultRow(1, "ViperKing", "VIPER×99", 11, 600),
                MatchResultRow(2, "KhelPlayer", "KG×STORM", 8, 350),
                MatchResultRow(3, "AaravOp", "AARAV_FF", 6, 150),
                MatchResultRow(4, "NeonBlade", "NEON_PRO", 4, 100),
                MatchResultRow(5, "ShadowRaj", "RAJ_SNIPER", 3, 0)
            )
        ),
        Tournament(
            id = "match_403",
            matchNumber = 403,
            title = "CS Duo Knockouts",
            entryFee = 25,
            prizeLabel = "₹90 Pool",
            maxPlayers = 4,
            modeId = "cs_duo",
            mode = "CS DUO",
            section = "Clash Squad",
            map = "Bermuda",
            timeLabel = "19/12/2026 at 07:00 PM",
            status = MatchStatus.COMPLETED,
            prizeType = PrizeType.SURVIVAL,
            prizePool = 90,
            prizeDistribution = mapOf(1 to 90),
            artworkKey = "lw",
            players = listOf(
                PlayerSlot("u2", "AaravOp", "AARAV_FF", 1),
                PlayerSlot("u3", "ViperKing", "VIPER×99", 2),
                PlayerSlot("u4", "ShadowRaj", "RAJ_SNIPER", 3),
                PlayerSlot("u6", "BlazeYT", "BLAZE×OP", 4)
            ),
            results = listOf(
                MatchResultRow(1, "AaravOp", "AARAV_FF", 9, 90),
                MatchResultRow(2, "ShadowRaj", "RAJ_SNIPER", 5, 0)
            )
        )
    )

    val transactions = listOf(
        WalletTransaction("tx_1", "user_kg_001", TransactionType.WIN, 350.0, TransactionStatus.COMPLETED, "Match #404 Winnings", "Next Terra Pro Squad • Rank #2", "19 Dec, 10:15 PM"),
        WalletTransaction("tx_2", "user_kg_001", TransactionType.ENTRY, 20.0, TransactionStatus.COMPLETED, "Joined Match #408", "Bermuda Evening Rush", "20 Dec, 05:10 PM"),
        WalletTransaction("tx_3", "user_kg_001", TransactionType.DEPOSIT, 200.0, TransactionStatus.COMPLETED, "Wallet Top-Up", "Cashfree UPI ••••4321", "19 Dec, 02:40 PM"),
        WalletTransaction("tx_4", "user_kg_001", TransactionType.WITHDRAW, 150.0, TransactionStatus.PENDING, "UPI Withdrawal", "player@okaxis", "18 Dec, 09:05 PM"),
        WalletTransaction("tx_5", "user_kg_001", TransactionType.REFUND, 30.0, TransactionStatus.COMPLETED, "Match #401 Refund", "Room cancelled by admin", "17 Dec, 06:20 PM")
    )

    val notifications = listOf(
        AppNotification(
            id = "notif_1",
            title = "Room ID & Password Live",
            message = "Match #405 (Purgatory Midnight Cup) is ongoing. Open your match card to copy Room ID: 77410023.",
            type = NotificationType.ROOM_CREDS,
            timestampLabel = "5m ago",
            isRead = false,
            targetMatchId = "match_405"
        ),
        AppNotification(
            id = "notif_2",
            title = "Match #404 Winnings Credited",
            message = "Congratulations! ₹350 has been added to your Winnings wallet for finishing Rank #2.",
            type = NotificationType.WALLET,
            timestampLabel = "Yesterday",
            isRead = false
        ),
        AppNotification(
            id = "notif_3",
            title = "Fair Play Reminder",
            message = "Strictly no emulators, scripts, or panel apps. Violators will be permanently banned without refund.",
            type = NotificationType.FAIRPLAY,
            timestampLabel = "2 days ago",
            isRead = true
        )
    )

    val ruleSections = listOf(
        RuleSection(
            key = "battle_royale",
            title = "Battle Royale",
            rules = listOf(
                "Fair Play: No hacking, scripts, or third-party panel tools allowed.",
                "Device Requirements: Mobile and Tablet players only. Strictly no emulators.",
                "Verification: Screenshot of victory or final scorecard is mandatory in disputes.",
                "Late Entry: Room closes right before match starts. Late entry is not refunded.",
                "Admin Decision: Admin decision is final and binding for all participants."
            )
        ),
        RuleSection(
            key = "clash_squad",
            title = "Clash Squad",
            rules = listOf(
                "No Grenades, Flash Freeze, or Double Vector unless explicitly allowed.",
                "Do not climb rooftops or use gloo-wall bug exploits.",
                "Gun attributes remain OFF for fair competitive balance.",
                "Stay inside your assigned room slot — random slot jumpers are kicked."
            )
        ),
        RuleSection(
            key = "lone_wolf",
            title = "Lone Wolf",
            rules = listOf(
                "Respect the weapon choice set by the room host.",
                "No teaming, camping outside the safe zone, or emulator usage.",
                "Record gameplay if you suspect unfair play from your opponent."
            )
        )
    )

    val leaderboard = listOf(
        LeaderboardEntry("lb_1", "ViperKing", "VIPER×99", 9450, 312, 24, 78),
        LeaderboardEntry("lb_2", "AaravOp", "AARAV_FF", 7820, 265, 19, 64),
        LeaderboardEntry("lb_3", "NeonBlade", "NEON_PRO", 6240, 228, 15, 59),
        LeaderboardEntry("lb_4", "ShadowRaj", "RAJ_SNIPER", 4910, 189, 11, 52),
        LeaderboardEntry("lb_5", "BlazeYT", "BLAZE×OP", 3760, 144, 8, 45),
        LeaderboardEntry("lb_6", "KhelPlayer", "KG×STORM", 2480, 94, 6, 28),
        LeaderboardEntry("lb_7", "RohanFF", "ROHAN_KILL", 1920, 77, 4, 31)
    )

    val otherUsers = listOf(
        User("u2", "AaravOp", "aarav@example.com", "+91 98111 22334", "AARAV_FF", "AARAV99", Wallet(120.0, 640.0, 20.0), stats = UserStats(64, 19, 265, 7820)),
        User("u3", "ViperKing", "viper@example.com", "+91 98222 33445", "VIPER×99", "VIPER01", Wallet(400.0, 1250.0, 50.0), stats = UserStats(78, 24, 312, 9450)),
        User("u4", "ShadowRaj", "raj@example.com", "+91 98333 44556", "RAJ_SNIPER", "RAJ44", Wallet(80.0, 220.0, 15.0), stats = UserStats(52, 11, 189, 4910)),
        User("u5", "NeonBlade", "neon@example.com", "+91 98444 55667", "NEON_PRO", "NEON77", Wallet(150.0, 410.0, 30.0), stats = UserStats(59, 15, 228, 6240)),
        User("u6", "BlazeYT", "blaze@example.com", "+91 98555 66778", "BLAZE×OP", "BLAZE55", Wallet(90.0, 300.0, 25.0), stats = UserStats(45, 8, 144, 3760))
    )

    val topUpDeals = listOf(
        TopUpDeal("deal_200", totalCoins = 220, baseRupees = 200, extraBonus = 20, badge = "BEST"),
        TopUpDeal("deal_400", totalCoins = 440, baseRupees = 400, extraBonus = 40, badge = "BEST"),
        TopUpDeal("deal_1000", totalCoins = 1150, baseRupees = 1000, extraBonus = 150, badge = "HOT")
    )

    val announcements = listOf(
        AnnouncementItem(
            id = "ann_1",
            text = "Withdrawal Complete ✅ In Just 24 Hours 📌",
            isActive = true,
            updatedLabel = "Today",
            detailTitle = "Withdrawal Complete ✅ In 24 Hours 📌",
            detailBody = "Withdrawal Complete ✅ In Just 24 Hours 📌"
        ),
        AnnouncementItem(
            id = "ann_2",
            text = "Read rules properly before joining any match.",
            isActive = false,
            updatedLabel = "Yesterday",
            detailTitle = "Read rules properly before joining any match.",
            detailBody = "Please make sure to follow fair-play rules in every room."
        )
    )

    val gameHubs = listOf(
        GameHubItem("hub_ff", "FREE FIRE MAX ARENA", "Battle Royale, Clash Squad & Lone Wolf custom rooms", "br", true),
        GameHubItem("hub_cs", "CLASH SQUAD 4V4", "Fast 4v4, 2v2 & 1v1 limited-ammo rooms", "cs", true),
        GameHubItem("hub_lw", "LONE WOLF DUELS", "Head-to-head sniper & headshot duels", "lw", true)
    )

    val matchBanners = listOf(
        MatchBannerItem("mb_1", "Bermuda Mega Cup", "₹15 Per Kill • Instant Payout", "LIVE NOW", "br", true),
        MatchBannerItem("mb_2", "CS 4v4 Night Showdown", "Win ₹360 Prize Pool", "TRENDING", "cs", true)
    )

    val challenges = listOf(
        ChallengeItem("ch_1", "Headshot Only 1v1", "Lone Wolf 1V1", 50, 90, "ViperKing", "Open"),
        ChallengeItem("ch_2", "Deagle King Challenge", "CS 1V1", 30, 54, "AaravOp", "Accepted"),
        ChallengeItem("ch_3", "Squad Rush Custom", "CS 4V4", 100, 180, "NeonBlade", "Open")
    )

    val supportTickets = listOf(
        SupportTicket("tk_1", "AaravOp", "Room ID not visible", "Joined Match #407 10 mins ago, waiting for Room ID.", "", false, "15m ago"),
        SupportTicket("tk_2", "ShadowRaj", "Withdrawal delay", "My ₹150 withdrawal is pending since yesterday.", "Checking with payment desk, will clear shortly.", true, "2h ago")
    )

    val adminExtraTransactions = listOf(
        WalletTransaction("tx_6", "u2", TransactionType.DEPOSIT, 400.0, TransactionStatus.COMPLETED, "Wallet Top-Up", "Cashfree UPI ••••8821", "20 Dec, 11:20 AM"),
        WalletTransaction("tx_7", "u3", TransactionType.DEPOSIT, 150.0, TransactionStatus.PENDING, "Wallet Top-Up", "ZapUPI • Waiting confirmation", "20 Dec, 01:05 PM"),
        WalletTransaction("tx_8", "u4", TransactionType.DEPOSIT, 100.0, TransactionStatus.FAILED, "Wallet Top-Up", "UPI timeout • Failed", "19 Dec, 04:40 PM"),
        WalletTransaction("tx_9", "u3", TransactionType.WITHDRAW, 100.0, TransactionStatus.COMPLETED, "UPI Withdrawal", "viper@okicici", "18 Dec, 03:15 PM")
    )
}

