package com.example.data.local

import com.example.data.local.entity.ChannelEntity
import com.example.data.local.entity.DirectThreadEntity
import com.example.data.local.entity.MessageEntity
import com.example.data.local.entity.MessageReactionEntity
import com.example.data.local.entity.ServerEntity
import com.example.data.local.entity.ServerMemberEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.VoiceParticipantEntity

object ConcordDatabaseSeeder {
    suspend fun seedIfEmpty(db: ConcordDatabase) {
        if (db.userDao().countUsers() > 0) return

        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val min = 60_000L
        val defaultPass = SecurityUtils.hashPassword("concord123")

        val users = listOf(
            UserEntity(
                id = "u_aria",
                username = "ariachen",
                displayName = "Aria Chen",
                email = "aria@concord.app",
                passwordHash = defaultPass,
                avatarColorHex = 0xFF5865F2,
                avatarInitials = "AC",
                status = "ONLINE",
                customStatus = "Shipping dark mode UI",
                bio = "Product designer & Jetpack Compose enthusiast.",
                createdAt = now - 30 * hour
            ),
            UserEntity(
                id = "u_marcus",
                username = "mvance",
                displayName = "Marcus Vance",
                email = "marcus@concord.app",
                passwordHash = defaultPass,
                avatarColorHex = 0xFF0EA5E9,
                avatarInitials = "MV",
                status = "ONLINE",
                customStatus = "In Studio Lounge",
                bio = "Audio systems engineer and late-night gamer.",
                createdAt = now - 29 * hour
            ),
            UserEntity(
                id = "u_kai",
                username = "kainak",
                displayName = "Kai Nakamura",
                email = "kai@concord.app",
                passwordHash = defaultPass,
                avatarColorHex = 0xFFA855F7,
                avatarInitials = "KN",
                status = "IDLE",
                customStatus = "Tweaking shaders",
                bio = "Graphics dev & pixel art hobbyist.",
                createdAt = now - 28 * hour
            ),
            UserEntity(
                id = "u_elena",
                username = "elena_r",
                displayName = "Elena Rostova",
                email = "elena@concord.app",
                passwordHash = defaultPass,
                avatarColorHex = 0xFFF43F5E,
                avatarInitials = "ER",
                status = "DND",
                customStatus = "Deep focus sprint",
                bio = "Systems architect. Ping me only if prod is on fire.",
                createdAt = now - 27 * hour
            ),
            UserEntity(
                id = "u_devon",
                username = "dbrooks",
                displayName = "Devon Brooks",
                email = "devon@concord.app",
                passwordHash = defaultPass,
                avatarColorHex = 0xFF10B981,
                avatarInitials = "DB",
                status = "OFFLINE",
                customStatus = "",
                bio = "Sound designer and synth collector.",
                createdAt = now - 26 * hour
            )
        )
        db.userDao().upsertUsers(users)

        val servers = listOf(
            ServerEntity(
                id = "srv_design",
                name = "Design & Devs",
                description = "Android craft, dark UI systems, and live pair-programming.",
                iconEmoji = "⚡",
                accentColorHex = 0xFF5865F2,
                inviteCode = "DEVLAB",
                ownerId = "u_aria",
                createdAt = now - 24 * hour
            ),
            ServerEntity(
                id = "srv_gaming",
                name = "Nightfall Squad",
                description = "Co-op raids, indie spotlights, and late-night voice lobbies.",
                iconEmoji = "🎮",
                accentColorHex = 0xFFA855F7,
                inviteCode = "NIGHT8",
                ownerId = "u_marcus",
                createdAt = now - 20 * hour
            ),
            ServerEntity(
                id = "srv_synth",
                name = "Synth & Sound",
                description = "Ambient modular patches, stems, and listening sessions.",
                iconEmoji = "🎧",
                accentColorHex = 0xFF0EA5E9,
                inviteCode = "SYNTH26",
                ownerId = "u_elena",
                createdAt = now - 16 * hour
            )
        )
        db.serverDao().upsertServers(servers)

        val memberships = listOf(
            // Design & Devs
            ServerMemberEntity("srv_design", "u_aria", "OWNER", now - 24 * hour),
            ServerMemberEntity("srv_design", "u_marcus", "ADMIN", now - 23 * hour),
            ServerMemberEntity("srv_design", "u_kai", "MODERATOR", now - 22 * hour),
            ServerMemberEntity("srv_design", "u_elena", "VIP", now - 21 * hour),
            ServerMemberEntity("srv_design", "u_devon", "MEMBER", now - 20 * hour),
            // Nightfall Squad
            ServerMemberEntity("srv_gaming", "u_marcus", "OWNER", now - 20 * hour),
            ServerMemberEntity("srv_gaming", "u_aria", "MODERATOR", now - 19 * hour),
            ServerMemberEntity("srv_gaming", "u_elena", "ADMIN", now - 18 * hour),
            ServerMemberEntity("srv_gaming", "u_kai", "MEMBER", now - 17 * hour),
            // Synth & Sound
            ServerMemberEntity("srv_synth", "u_elena", "OWNER", now - 16 * hour),
            ServerMemberEntity("srv_synth", "u_aria", "VIP", now - 15 * hour),
            ServerMemberEntity("srv_synth", "u_devon", "MODERATOR", now - 14 * hour)
        )
        db.serverDao().upsertMemberships(memberships)

        val channels = listOf(
            // Design & Devs
            ChannelEntity("ch_design_general", "srv_design", "general", "Daily ship logs, UI critiques & team check-ins", "TEXT", 0, now - 24 * hour),
            ChannelEntity("ch_design_showcase", "srv_design", "showcase", "Drop screenshots, prototypes, and motion tests", "TEXT", 1, now - 23 * hour),
            ChannelEntity("ch_design_announce", "srv_design", "announcements", "Release notes and sprint milestones", "TEXT", 2, now - 22 * hour),
            ChannelEntity("ch_design_voice_lounge", "srv_design", "Studio Lounge", "Drop in for casual coworking", "VOICE", 0, now - 21 * hour),
            ChannelEntity("ch_design_voice_pair", "srv_design", "Pair Programming", "Screen share & debugging room", "VOICE", 1, now - 20 * hour),
            // Nightfall Squad
            ChannelEntity("ch_gaming_lobby", "srv_gaming", "lobby-chat", "Squad up for tonight's co-op run", "TEXT", 0, now - 20 * hour),
            ChannelEntity("ch_gaming_clips", "srv_gaming", "clips-and-memes", "Best highlights from the week", "TEXT", 1, now - 19 * hour),
            ChannelEntity("ch_gaming_voice_alpha", "srv_gaming", "Squad Alpha", "Ranked comms — push to talk", "VOICE", 0, now - 18 * hour),
            ChannelEntity("ch_gaming_voice_chill", "srv_gaming", "Chill Stream", "Hangout & watch streams", "VOICE", 1, now - 17 * hour),
            // Synth & Sound
            ChannelEntity("ch_synth_feedback", "srv_synth", "track-feedback", "Share WIP mixes and patches", "TEXT", 0, now - 16 * hour),
            ChannelEntity("ch_synth_gear", "srv_synth", "gear-talk", "Analog synths, DSP, and plugins", "TEXT", 1, now - 15 * hour),
            ChannelEntity("ch_synth_voice_jam", "srv_synth", "Live Jam", "Low-latency listening session", "VOICE", 0, now - 14 * hour)
        )
        db.serverDao().upsertChannels(channels)

        val voiceParticipants = listOf(
            VoiceParticipantEntity("ch_design_voice_lounge", "srv_design", "u_marcus", isMuted = false, isDeafened = false, isSpeaking = true, joinedAt = now - 15 * min),
            VoiceParticipantEntity("ch_design_voice_lounge", "srv_design", "u_kai", isMuted = true, isDeafened = false, isSpeaking = false, joinedAt = now - 10 * min),
            VoiceParticipantEntity("ch_gaming_voice_alpha", "srv_gaming", "u_elena", isMuted = false, isDeafened = false, isSpeaking = false, joinedAt = now - 8 * min)
        )
        db.voiceDao().insertParticipants(voiceParticipants)

        val messages = listOf(
            MessageEntity("m_1", "ch_design_general", "CHANNEL", "u_aria", "Welcome to the revamped Design & Devs workspace! Check out the new obsidian surface contrast and status indicators.", null, null, null, null, false, now - 120 * min),
            MessageEntity("m_2", "ch_design_general", "CHANNEL", "u_marcus", "The dark palette looks super crisp. Just hopped into Studio Lounge if anyone wants to review the audio pipeline.", null, null, null, null, false, now - 95 * min),
            MessageEntity("m_3", "ch_design_general", "CHANNEL", "u_kai", "Count me in! Give me 5 mins to wrap up this shader pass 🎨", null, "m_2", "Marcus Vance", "The dark palette looks super crisp. Just hopped into Studio Lounge...", false, now - 90 * min),
            MessageEntity("m_4", "ch_design_general", "CHANNEL", "u_elena", "Reminder: Role permissions are live — Owners and Admins can promote moderators directly from the Members panel.", null, null, null, null, false, now - 40 * min),
            MessageEntity("m_5", "ch_design_showcase", "CHANNEL", "u_kai", "Testing out the new geometric header art for our Studio server.", "android.resource://com.aistudio.concord.kxzqvm/drawable/img_server_banner", null, null, null, false, now - 70 * min),
            MessageEntity("m_6", "ch_design_announce", "CHANNEL", "u_aria", "v1.0 Launch Checklist: ✅ Real-time messaging, ✅ Media picker, ✅ Emoji reactions, ✅ Voice channels, ✅ Role badges.", null, null, null, null, false, now - 180 * min),
            MessageEntity("m_7", "ch_gaming_lobby", "CHANNEL", "u_marcus", "Who's ready for Nightfall co-op at 9 PM? Squad Alpha voice channel is open.", null, null, null, null, false, now - 55 * min),
            MessageEntity("m_8", "ch_gaming_lobby", "CHANNEL", "u_elena", "Already queued up in Squad Alpha. Bring your best loadout 🔥", null, null, null, null, false, now - 30 * min),
            MessageEntity("m_9", "ch_synth_feedback", "CHANNEL", "u_devon", "Uploaded a warm pad sketch to test the frequency balance. Feedback welcome!", null, null, null, null, false, now - 200 * min)
        )
        db.messageDao().insertMessages(messages)

        val reactions = listOf(
            MessageReactionEntity("m_1", "u_marcus", "🔥", now - 110 * min),
            MessageReactionEntity("m_1", "u_kai", "🔥", now - 108 * min),
            MessageReactionEntity("m_1", "u_elena", "🚀", now - 105 * min),
            MessageReactionEntity("m_5", "u_aria", "❤️", now - 65 * min),
            MessageReactionEntity("m_5", "u_marcus", "👀", now - 60 * min),
            MessageReactionEntity("m_6", "u_marcus", "🎉", now - 170 * min)
        )
        db.messageDao().addReactions(reactions)

        val dmThreads = listOf(
            DirectThreadEntity("dm_u_aria_u_marcus", "u_aria", "u_marcus", "Meet me in Studio Lounge after lunch?", now - 25 * min),
            DirectThreadEntity("dm_u_aria_u_kai", "u_aria", "u_kai", "Love the new geometric banner!", now - 60 * min)
        )
        db.directThreadDao().upsertThreads(dmThreads)

        val dmMessages = listOf(
            MessageEntity("dm_m1", "dm_u_aria_u_marcus", "DM", "u_marcus", "Hey Aria! The new server rail animations feel buttery smooth.", null, null, null, null, false, now - 35 * min),
            MessageEntity("dm_m2", "dm_u_aria_u_marcus", "DM", "u_aria", "Thanks Marcus! Meet me in Studio Lounge after lunch?", null, null, null, null, false, now - 25 * min),
            MessageEntity("dm_m3", "dm_u_aria_u_kai", "DM", "u_aria", "Love the new geometric banner!", null, null, null, null, false, now - 60 * min)
        )
        db.messageDao().insertMessages(dmMessages)
    }
}
