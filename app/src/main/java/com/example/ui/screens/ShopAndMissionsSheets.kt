package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.Achievements
import com.example.model.BirdSkin
import com.example.model.BirdSkins
import com.example.model.MedalTier
import com.example.model.PersistentStats
import com.example.model.VoicePack
import com.example.model.VoicePacks
import com.example.ui.components.ArcadeButton
import com.example.ui.components.CoinIconBadge
import com.example.ui.components.GameIcons
import com.example.ui.components.OutlinedArcadeText
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeGreenDark
import com.example.ui.theme.ArcadeOrange
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamCardBorder
import com.example.ui.theme.DarkInk
import com.example.ui.theme.FredokaFontFamily

@Composable
fun AviaryShopDialog(
    stats: PersistentStats,
    isRewardedAdReady: Boolean,
    onWatchRewardedAd: () -> Unit,
    onSelectOrPurchase: (String) -> Unit,
    onSelectOrPurchaseVoicePack: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Characters, 1 = Voices

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .heightIn(max = 640.dp),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = CreamCard),
            border = BorderStroke(3.dp, CreamCardBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedArcadeText(
                        text = stringResource(R.string.aviary_title),
                        fontSize = 23.sp,
                        fillColor = ArcadeOrange,
                        outlineColor = Color(0xFF4E342E)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFFFECB3),
                            border = BorderStroke(1.5.dp, ArcadeGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CoinIconBadge(size = 16.dp)
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "${stats.totalCoins}",
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkInk
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.btn_close),
                                tint = DarkInk
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Characters (1-7) vs Voices (1-10) Segmented Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFEFEBE9))
                        .border(1.5.dp, Color(0xFFD7CCC8), RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShopTabButton(
                        label = stringResource(R.string.tab_characters),
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shop_tab_characters")
                    )
                    ShopTabButton(
                        label = stringResource(R.string.tab_voices),
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shop_tab_voices")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (selectedTab == 0) {
                        stringResource(R.string.shop_sequential_hint)
                    } else {
                        stringResource(R.string.voice_sequential_hint)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color(0xFF6D4C41)
                )

                Spacer(modifier = Modifier.height(8.dp))

                ArcadeButton(
                    text = if (isRewardedAdReady) {
                        stringResource(R.string.btn_shop_watch_ad)
                    } else {
                        stringResource(R.string.ad_loading)
                    },
                    onClick = onWatchRewardedAd,
                    containerColor = ArcadeGold,
                    shadowColor = Color(0xFFF57F17),
                    contentColor = DarkInk,
                    icon = GameIcons.PlayCircle,
                    fontSize = 15.sp,
                    enabled = isRewardedAdReady,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shop_rewarded_ad_button")
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    if (selectedTab == 0) {
                        items(BirdSkins.all, key = { it.id }) { skin ->
                            val isUnlocked = skin.id in stats.unlockedSkinIds
                            val isPrerequisiteMet = BirdSkins.isPrerequisiteMet(skin.id, stats.unlockedSkinIds)
                            SkinShopRow(
                                skin = skin,
                                isUnlocked = isUnlocked,
                                isEquipped = skin.id == stats.selectedSkinId,
                                isPrerequisiteMet = isPrerequisiteMet,
                                canAfford = stats.totalCoins >= skin.cost,
                                onAction = { onSelectOrPurchase(skin.id) }
                            )
                        }
                    } else {
                        items(VoicePacks.all, key = { it.id }) { pack ->
                            val isUnlocked = pack.id in stats.unlockedVoicePackIds
                            val isPrerequisiteMet = VoicePacks.isPrerequisiteMet(
                                pack.id,
                                stats.unlockedVoicePackIds
                            )
                            VoicePackShopRow(
                                pack = pack,
                                isUnlocked = isUnlocked,
                                isEquipped = pack.id == stats.selectedVoicePackId,
                                isPrerequisiteMet = isPrerequisiteMet,
                                canAfford = stats.totalCoins >= pack.cost,
                                onAction = { onSelectOrPurchaseVoicePack(pack.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(if (selected) ArcadeOrange else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = if (selected) Color.White else DarkInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SkinShopRow(
    skin: BirdSkin,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    isPrerequisiteMet: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit
) {
    val context = LocalContext.current
    val previewShape = RoundedCornerShape(14.dp)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isEquipped) Color(0xFFE8F5E9) else Color.White,
        border = BorderStroke(
            2.dp,
            when {
                isEquipped -> ArcadeGreen
                isUnlocked -> Color(0xFF90CAF9)
                isPrerequisiteMet -> ArcadeOrange.copy(alpha = 0.7f)
                else -> Color(0xFFD7CCC8)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail: crisp uncropped photo when unlocked, or ultra-heavily blurred mystery when locked
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(previewShape)
                    .background(Color(0xFFE1F5FE))
                    .border(1.5.dp, Color(0xFFB0BEC5), previewShape),
                contentAlignment = Alignment.Center
            ) {
                if (isUnlocked) {
                    val clearBitmap = ImageBitmap.imageResource(id = skin.drawableRes)
                    Image(
                        painter = BitmapPainter(clearBitmap),
                        contentDescription = skin.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp)
                    )
                } else {
                    val mysteryBitmap = remember(skin.id) {
                        createMysteryBlurredBitmap(context, skin.drawableRes)
                    }
                    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.blur(20.dp)
                    } else {
                        Modifier
                    }
                    if (mysteryBitmap != null) {
                        Image(
                            painter = BitmapPainter(mysteryBitmap),
                            contentDescription = stringResource(R.string.cd_locked_character, skin.number),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(blurModifier)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x66121A26)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Number badge (#1 .. #7, or ★ for starter)
                if (skin.number > 0) {
                    Surface(
                        shape = RoundedCornerShape(bottomEnd = 8.dp),
                        color = if (isUnlocked) ArcadeGreenDark else Color(0xFF263238),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "#${skin.number}",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isUnlocked) skin.name else skin.lockedName,
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = DarkInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        isUnlocked -> skin.tagline
                        isPrerequisiteMet -> stringResource(R.string.shop_ready_to_unlock)
                        else -> stringResource(R.string.shop_unlock_prev_first, skin.number - 1)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp,
                    color = when {
                        isUnlocked -> Color(0xFF2E7D32)
                        isPrerequisiteMet -> Color(0xFFE65100)
                        else -> Color.Gray
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            when {
                isEquipped -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ArcadeGreen
                    ) {
                        Text(
                            text = stringResource(R.string.btn_equipped),
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                isUnlocked -> {
                    ArcadeButton(
                        text = stringResource(R.string.btn_equip),
                        onClick = onAction,
                        containerColor = Color(0xFF0288D1),
                        shadowColor = Color(0xFF01579B),
                        fontSize = 13.sp,
                        modifier = Modifier.testTag("equip_skin_${skin.id}")
                    )
                }
                isPrerequisiteMet -> {
                    ArcadeButton(
                        text = "${skin.cost} C",
                        onClick = onAction,
                        containerColor = ArcadeOrange,
                        shadowColor = Color(0xFFBF360C),
                        fontSize = 14.sp,
                        enabled = canAfford,
                        modifier = Modifier.testTag("buy_skin_${skin.id}")
                    )
                }
                else -> {
                    ArcadeButton(
                        text = stringResource(R.string.shop_prev_short, skin.number - 1),
                        onClick = {},
                        containerColor = Color(0xFFB0BEC5),
                        shadowColor = Color(0xFF78909C),
                        contentColor = Color(0xFF37474F),
                        icon = Icons.Default.Lock,
                        fontSize = 12.sp,
                        enabled = false,
                        modifier = Modifier.testTag("locked_skin_${skin.id}")
                    )
                }
            }
        }
    }
}

/**
 * Produces an ultra-heavily blurred mystery gradient bitmap across ALL Android API levels (24+)
 * by aggressively downsampling to 4x5 pixels before smoothly upscaling, destroying all recognizable features.
 */
private fun createMysteryBlurredBitmap(context: Context, @DrawableRes resId: Int): ImageBitmap? {
    return try {
        val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
        val sampled = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return null
        val tiny = Bitmap.createScaledBitmap(sampled, 4, 5, true)
        if (tiny !== sampled) sampled.recycle()
        val smoothed = Bitmap.createScaledBitmap(tiny, 120, 150, true)
        if (smoothed !== tiny) tiny.recycle()
        smoothed.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun VoicePackShopRow(
    pack: VoicePack,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    isPrerequisiteMet: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit
) {
    val badgeShape = RoundedCornerShape(14.dp)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isEquipped) Color(0xFFE8F5E9) else Color.White,
        border = BorderStroke(
            2.dp,
            when {
                isEquipped -> ArcadeGreen
                isUnlocked -> Color(0xFF90CAF9)
                isPrerequisiteMet -> ArcadeOrange.copy(alpha = 0.7f)
                else -> Color(0xFFD7CCC8)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(badgeShape)
                    .background(
                        Brush.verticalGradient(
                            if (isUnlocked) {
                                listOf(Color(0xFF29B6F6), Color(0xFF0288D1))
                            } else {
                                listOf(Color(0xFF455A64), Color(0xFF263238))
                            }
                        )
                    )
                    .border(1.5.dp, Color(0xFFB0BEC5), badgeShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        !isUnlocked -> Icons.Default.Lock
                        isEquipped -> GameIcons.VolumeUp
                        else -> GameIcons.GraphicEq
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )

                if (pack.number > 0) {
                    Surface(
                        shape = RoundedCornerShape(bottomEnd = 8.dp),
                        color = if (isUnlocked) ArcadeGreenDark else Color(0xFF102027),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "#${pack.number}",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isUnlocked) pack.name else pack.lockedName,
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = DarkInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        isUnlocked -> stringResource(
                            R.string.voice_pack_tagline,
                            1,
                            pack.crashResIds.size
                        )
                        isPrerequisiteMet -> stringResource(R.string.voice_pack_ready_hint)
                        else -> stringResource(R.string.shop_unlock_prev_first, pack.number - 1)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp,
                    color = when {
                        isUnlocked -> Color(0xFF2E7D32)
                        isPrerequisiteMet -> Color(0xFFE65100)
                        else -> Color.Gray
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            when {
                isEquipped -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ArcadeGreen
                    ) {
                        Text(
                            text = stringResource(R.string.btn_equipped),
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                isUnlocked -> {
                    ArcadeButton(
                        text = stringResource(R.string.btn_equip),
                        onClick = onAction,
                        containerColor = Color(0xFF0288D1),
                        shadowColor = Color(0xFF01579B),
                        fontSize = 13.sp,
                        modifier = Modifier.testTag("equip_voice_${pack.id}")
                    )
                }
                isPrerequisiteMet -> {
                    ArcadeButton(
                        text = "${pack.cost} C",
                        onClick = onAction,
                        containerColor = ArcadeOrange,
                        shadowColor = Color(0xFFBF360C),
                        fontSize = 14.sp,
                        enabled = canAfford,
                        modifier = Modifier.testTag("buy_voice_${pack.id}")
                    )
                }
                else -> {
                    ArcadeButton(
                        text = stringResource(R.string.shop_prev_short, pack.number - 1),
                        onClick = {},
                        containerColor = Color(0xFFB0BEC5),
                        shadowColor = Color(0xFF78909C),
                        contentColor = Color(0xFF37474F),
                        icon = Icons.Default.Lock,
                        fontSize = 12.sp,
                        enabled = false,
                        modifier = Modifier.testTag("locked_voice_${pack.id}")
                    )
                }
            }
        }
    }
}

@Composable
fun MissionsDialog(
    stats: PersistentStats,
    onDismiss: () -> Unit
) {
    val bestMedal = MedalTier.entries.firstOrNull { it.tierIndex == stats.bestMedalTier } ?: MedalTier.NONE

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .heightIn(max = 590.dp),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = CreamCard),
            border = BorderStroke(3.dp, CreamCardBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedArcadeText(
                        text = stringResource(R.string.missions_title),
                        fontSize = 23.sp,
                        fillColor = Color(0xFF0288D1),
                        outlineColor = Color(0xFF01579B)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.btn_close),
                            tint = DarkInk
                        )
                    }
                }

                // Career Stats Grid
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, Color(0xFFD7CCC8)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MiniStat("Best", "${stats.highScore}")
                        MiniStat("Flights", "${stats.totalFlights}")
                        MiniStat("Pipes", "${stats.totalPipesCleared}")
                        MiniStat("Medal", bestMedal.label)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    items(Achievements.all, key = { it.id }) { ach ->
                        val unlocked = ach.id in stats.unlockedAchievementIds
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (unlocked) Color(0xFFE8F5E9) else Color.White,
                            border = BorderStroke(
                                1.5.dp,
                                if (unlocked) ArcadeGreen else Color(0xFFE0E0E0)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (unlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = if (unlocked) ArcadeGreenDark else Color.Gray,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ach.title,
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = DarkInk
                                    )
                                    Text(
                                        text = ach.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (unlocked) ArcadeGreen.copy(alpha = 0.2f) else Color(0xFFFFECB3)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CoinIconBadge(size = 14.dp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "+${ach.rewardCoins}",
                                            fontFamily = FredokaFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = DarkInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
        Text(
            text = value,
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = DarkInk
        )
    }
}
