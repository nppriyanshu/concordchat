package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.UserEntity
import com.example.domain.model.MemberRole
import com.example.domain.model.UserStatus
import com.example.ui.theme.ChatCanvasBg
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.HighestSurface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UserAvatarWithStatus(
    user: UserEntity?,
    size: Dp = 40.dp,
    showStatus: Boolean = true,
    statusCutoutColor: Color = ChatCanvasBg,
    isSpeaking: Boolean = false,
    modifier: Modifier = Modifier
) {
    val baseColor = Color(user?.avatarColorHex ?: 0xFF5865F2)
    val initials = user?.avatarInitials ?: "?"
    val status = UserStatus.fromRaw(user?.status ?: "OFFLINE")

    val ringModifier = if (isSpeaking) {
        Modifier
            .border(2.5.dp, UserStatus.ONLINE.color, CircleShape)
            .padding(3.dp)
    } else {
        Modifier
    }

    Box(modifier = modifier.size(size + if (isSpeaking) 6.dp else 0.dp)) {
        Box(
            modifier = Modifier
                .size(size)
                .align(Alignment.Center)
                .then(ringModifier)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(baseColor, baseColor.copy(alpha = 0.72f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.36f).sp
            )
        }

        if (showStatus) {
            val dotSize = (size.value * 0.32f).coerceIn(10f, 16f).dp
            Box(
                modifier = Modifier
                    .size(dotSize + 4.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(statusCutoutColor)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                if (status == UserStatus.OFFLINE) {
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .clip(CircleShape)
                            .background(statusCutoutColor)
                            .border(2.dp, status.color, CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .clip(CircleShape)
                            .background(status.color),
                        contentAlignment = Alignment.Center
                    ) {
                        if (status == UserStatus.DND) {
                            Box(
                                modifier = Modifier
                                    .width(dotSize * 0.55f)
                                    .height(2.dp)
                                    .background(statusCutoutColor, RoundedCornerShape(1.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoleBadgePill(
    role: MemberRole,
    modifier: Modifier = Modifier
) {
    if (role == MemberRole.MEMBER) return
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = role.color.copy(alpha = 0.16f),
        border = androidx.compose.foundation.BorderStroke(1.dp, role.color.copy(alpha = 0.45f))
    ) {
        Text(
            text = role.label.uppercase(),
            color = role.color,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

object EmojiCatalog {
    val quickReactions = listOf("🔥", "❤️", "👍", "😂", "🚀", "👀", "🎉", "✨")
    val categories = listOf(
        "Reactions" to listOf("👍", "👎", "❤️", "🔥", "🚀", "👀", "🎉", "✨", "💯", "🙌", "👏", "🤝", "⚡", "💎", "🏆", "🎯"),
        "Faces" to listOf("😀", "😄", "😁", "😅", "😂", "🤣", "😊", "😇", "😉", "😍", "🤩", "🥳", "😎", "🤔", "🤯", "😭"),
        "Tech & Vibes" to listOf("💻", "🖥️", "📱", "🎧", "🎮", "🎨", "🎵", "🛠️", "⚙️", "📡", "🛡️", "🔒", "🌙", "☕", "🍕", "🌿")
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmojiPickerSheet(
    title: String = "Choose Emoji",
    onEmojiSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            ) {
                EmojiCatalog.categories.forEachIndexed { index, (catName, _) ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = catName,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            val emojis = EmojiCatalog.categories[selectedTab].second
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 52.dp),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(220.dp)
            ) {
                items(emojis) { emoji ->
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(HighestSurface)
                            .clickable {
                                onEmojiSelected(emoji)
                                onDismiss()
                            }
                            .testTag("emoji_cell_$emoji"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = emoji,
                            fontSize = 24.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickReactionStrip(
    onEmojiSelected: (String) -> Unit,
    onMoreEmojis: () -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        EmojiCatalog.quickReactions.forEach { emoji ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = HighestSurface,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onEmojiSelected(emoji) }
                    .testTag("quick_react_$emoji")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(text = emoji, fontSize = 20.sp)
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = HighestSurface,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onMoreEmojis() }
                .testTag("quick_react_more")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

fun formatMessageTime(epochMillis: Long): String {
    val diff = System.currentTimeMillis() - epochMillis
    val fmt = if (diff < 24 * 3_600_000L) {
        SimpleDateFormat("h:mm a", Locale.getDefault())
    } else {
        SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    }
    return fmt.format(Date(epochMillis))
}
