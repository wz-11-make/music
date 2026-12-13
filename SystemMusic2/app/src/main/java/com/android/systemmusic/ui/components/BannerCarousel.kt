package com.android.systemmusic.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.android.systemmusic.model.BannerItem
import com.android.systemmusic.model.bannerItems
import com.android.systemmusic.ui.theme.Primary
import com.android.systemmusic.ui.theme.SystemMusicTheme
import com.android.systemmusic.ui.theme.TextInverse
import kotlinx.coroutines.delay

@Composable
fun BannerCarousel(
    items: List<BannerItem>,
    modifier: Modifier = Modifier
) {
    var currentIndex by remember { mutableIntStateOf(0) }

    // Auto-play
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            currentIndex = (currentIndex + 1) % items.size
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        val item = items[currentIndex]

        Box(
            modifier = Modifier.fillMaxSize()
                .background(Brush.horizontalGradient(listOf(item.color1, item.color2, item.color3)))
        ) {
            // Background image
            if (item.imageUrl.isNotEmpty()) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            // Gradient overlay
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.6f),
                                Color.Black.copy(alpha = 0.2f),
                                Color.Black.copy(alpha = 0.1f)
                            )
                        )
                    )
            )

            // Content
            Column(
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 48.dp, end = 48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Primary)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(item.tag, color = TextInverse, fontSize = 10.sp, fontWeight = FontWeight.W500)
                }
                Spacer(Modifier.height(8.dp))
                Text(item.title, color = TextInverse, fontSize = 18.sp,
                    fontWeight = FontWeight.W700, lineHeight = 22.sp)
                Spacer(Modifier.height(4.dp))
                Text(item.subtitle, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
            }

            // Arrow buttons — positioned at vertical center, left/right edges
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 10.dp)
                    .size(28.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.15f))
                    .clickable { currentIndex = if (currentIndex > 0) currentIndex - 1 else items.size - 1 },
                contentAlignment = Alignment.Center
            ) {
                Text("‹", color = TextInverse, fontSize = 12.sp)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
                    .size(28.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.15f))
                    .clickable { currentIndex = (currentIndex + 1) % items.size },
                contentAlignment = Alignment.Center
            ) {
                Text("›", color = TextInverse, fontSize = 12.sp)
            }

            // Dots
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                items.forEachIndexed { index, _ ->
                    val isActive = index == currentIndex
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 2.5.dp)
                            .size(
                                width = if (isActive) 14.dp else 5.dp,
                                height = 5.dp
                            )
                            .clip(if (isActive) RoundedCornerShape(3.dp) else CircleShape)
                            .background(if (isActive) Color.White else Color.White.copy(alpha = 0.4f))
                    )
                }
            }
        }
    }
}

/**
 * 轮播图 - 使用图片 URL 列表
 */
@Composable
fun BannerImageCarousel(
    imageUrls: List<String>,
    modifier: Modifier = Modifier
) {
    var currentIndex by remember { mutableIntStateOf(0) }

    // Auto-play
    LaunchedEffect(imageUrls.size) {
        while (imageUrls.isNotEmpty()) {
            delay(4000)
            currentIndex = (currentIndex + 1) % imageUrls.size
        }
    }

    if (imageUrls.isEmpty()) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        // Background image
        AsyncImage(
            model = imageUrls[currentIndex],
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Gradient overlay
        Box(
            modifier = Modifier.fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.1f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Arrow buttons
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 10.dp)
                .size(28.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.15f))
                .clickable { currentIndex = if (currentIndex > 0) currentIndex - 1 else imageUrls.size - 1 },
            contentAlignment = Alignment.Center
        ) {
            Text("‹", color = TextInverse, fontSize = 12.sp)
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
                .size(28.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.15f))
                .clickable { currentIndex = (currentIndex + 1) % imageUrls.size },
            contentAlignment = Alignment.Center
        ) {
            Text("›", color = TextInverse, fontSize = 12.sp)
        }

        // Dots
        Row(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            imageUrls.forEachIndexed { index, _ ->
                val isActive = index == currentIndex
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.5.dp)
                        .size(
                            width = if (isActive) 14.dp else 5.dp,
                            height = 5.dp
                        )
                        .clip(if (isActive) RoundedCornerShape(3.dp) else CircleShape)
                        .background(if (isActive) Color.White else Color.White.copy(alpha = 0.4f))
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F5F5, widthDp = 720)
@Composable
private fun BannerCarouselPreview() {
    SystemMusicTheme {
        BannerCarousel(items = bannerItems)
    }
}
