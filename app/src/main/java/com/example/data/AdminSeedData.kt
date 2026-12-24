package com.example.data

import com.example.model.*

object AdminSeedData {
    val noteReviews = listOf(
        NoteReviewItem(
            id = "nr_1",
            username = "Sk Sahidul",
            matchTitle = "CLASH SQUAD 1 VS 1",
            note = "A BOT - Room not join ❌",
            status = "Reopened",
            timestamp = "12/24/2026, 5:06:44 PM",
            matchId = "match_406",
            matchNumber = 406,
            staffName = "Sk Sahidul",
            staffPhone = "9339468056"
        ),
        NoteReviewItem(
            id = "nr_2",
            username = "Sk Sahidul",
            matchTitle = "BERMUDA EVENING CUP",
            note = "⚠️ winning screenshot send to cc",
            status = "Resolved",
            timestamp = "12/24/2026, 3:18:10 PM",
            matchId = "match_408",
            matchNumber = 408,
            staffName = "Sk Sahidul",
            staffPhone = "9339468056"
        ),
        NoteReviewItem(
            id = "nr_3",
            username = "Sk Sahidul",
            matchTitle = "PURGATORY MIDNIGHT CUP",
            note = "⚠️ Host room galat banaya tha",
            status = "Pending",
            timestamp = "12/24/2026, 1:42:00 PM",
            matchId = "match_405",
            matchNumber = 405,
            staffName = "Sk Sahidul",
            staffPhone = "9339468056"
        ),
        NoteReviewItem(
            id = "nr_4",
            username = "NXT_WARRIOR",
            matchTitle = "LONE WOLF 1 VS 1",
            note = "Player requested HUD POV check on customer support.",
            status = "Pending",
            timestamp = "12/24/2026, 12:10:00 PM",
            matchId = "match_404",
            matchNumber = 404,
            staffName = "NXT_WARRIOR",
            staffPhone = "9876543210"
        )
    )

    val refunds = listOf(
        RefundItem("rf_1", "u_2", "PRO_ARJUN", "Bermuda Squad #401", 50.0, "Match cancelled due to server lag", "Pending", "18m ago"),
        RefundItem("rf_2", "u_3", "SNIPER_RAJ", "CS 1v1 Rush #210", 30.0, "Duplicate slot deduction", "Pending", "1h ago"),
        RefundItem("rf_3", "u_1", "FireX24Pro", "Purgatory Solo #390", 20.0, "Host cancelled room", "Refunded", "Yesterday")
    )

    val paymentMethods = listOf(
        PaymentMethodConfig("pm_1", "UPI Instant", "UPI", "name@okaxis / @ybl / @paytm", 50, true),
        PaymentMethodConfig("pm_2", "Bank Transfer (IMPS)", "Bank", "Account No + IFSC required", 200, true),
        PaymentMethodConfig("pm_3", "Google Play Redeem", "Redeem", "Min ₹50 voucher code payout", 50, true),
        PaymentMethodConfig("pm_4", "FamPay Wallet", "Gateway", "firex24@fam • Zero fee", 10, true),
        PaymentMethodConfig("pm_5", "FreeCharge UPI", "Gateway", "fc.firex24@freecharge", 10, true),
        PaymentMethodConfig("pm_6", "Razorpay Auto", "Gateway", "Cards, NetBanking & UPI", 20, false)
    )

    val paymentRequests = listOf(
        PaymentRequestItem("pr_1", "FamPay", "PRO_ARJUN", "FAM84920173", 100.0, "Pending", "10m ago"),
        PaymentRequestItem("pr_2", "FamPay", "DEVIL_OP", "FAM84920554", 250.0, "Pending", "35m ago"),
        PaymentRequestItem("pr_3", "FreeCharge", "SNIPER_RAJ", "FC99201841", 150.0, "Pending", "22m ago"),
        PaymentRequestItem("pr_4", "FreeCharge", "KAVYA_FF", "FC99200120", 50.0, "Approved", "3h ago")
    )

    val redeemCodes = listOf(
        RedeemCodeItem("rc_1", "GALLI50", 50, 100, 34, true),
        RedeemCodeItem("rc_2", "WINBIG25", 25, 250, 198, true),
        RedeemCodeItem("rc_3", "PRO100", 100, 20, 20, false)
    )

    val earnTasks = listOf(
        EarnTaskItem("et_1", "Join Official Telegram", 10, "Subscribe to get room alerts & claim ₹10 bonus", true),
        EarnTaskItem("et_2", "Follow Instagram Page", 15, "Follow @firex24.official for giveaway codes", true),
        EarnTaskItem("et_3", "Play 3 Matches Today", 25, "Complete 3 paid matches to unlock daily reward", true)
    )

    val staffMembers = listOf(
        StaffMember("st_1", "Vikram Singh", "Room Manager", "vikram@firex24.app", 5, 1450, true),
        StaffMember("st_2", "Neha Verma", "Finance", "neha@firex24.app", 4, 2120, true),
        StaffMember("st_3", "Rohan Das", "Moderator", "rohan@firex24.app", 3, 680, true)
    )

    val staffActivities = listOf(
        StaffActivityLog("sa_1", "Vikram Singh", "Updated Room ID for Match #412", "5m ago"),
        StaffActivityLog("sa_2", "Neha Verma", "Approved ₹150 withdrawal for KAVYA_FF", "28m ago"),
        StaffActivityLog("sa_3", "Rohan Das", "Resolved 1v1 dispute in CS Rush #199", "1h ago")
    )

    val staffWithdrawals = listOf(
        StaffWithdrawalItem("sw_1", "Vikram Singh", 500, "vikram@okicici", "Pending", "2h ago"),
        StaffWithdrawalItem("sw_2", "Neha Verma", 1000, "neha@ybl", "Approved", "Yesterday")
    )

    val disputes = listOf(
        DisputeItem("dp_1", "CS 1v1 Rush #215", "PRO_ARJUN", "DARK_KNIGHT", "Claimed emulator / panel usage in round 5", "Open", "", "15m ago"),
        DisputeItem("dp_2", "Lone Wolf #91", "SNIPER_RAJ", "DEVIL_OP", "Both players disconnected at final circle", "Open", "", "1h ago"),
        DisputeItem("dp_3", "CS 1v1 #204", "KAVYA_FF", "TOXIC_FF", "Early zone rush claim rejected", "Resolved", "KAVYA_FF", "Yesterday")
    )

    val playerBadges = listOf(
        PlayerBadgeItem("pb_1", "FireX24Pro", "MVP Champ", 0xFFF59E0B),
        PlayerBadgeItem("pb_2", "PRO_ARJUN", "Headshot King", 0xFFEF4444),
        PlayerBadgeItem("pb_3", "SNIPER_RAJ", "Verified Pro", 0xFF3B82F6)
    )

    val homeFeaturedModes = listOf(
        HomeFeaturedMode(
            id = "home_mode_1",
            titleTop = "FREE FIRE",
            titleBottom = "MAX ARENA",
            badgeText = "FairPlay : ON",
            category = "All",
            artworkKey = "lw",
            isEnabled = true
        ),
        HomeFeaturedMode(
            id = "home_mode_2",
            titleTop = "CLASH",
            titleBottom = "SQUAD 4V4",
            badgeText = "FairPlay : ON",
            category = "Clash Squad",
            artworkKey = "br",
            isEnabled = true
        )
    )
}
