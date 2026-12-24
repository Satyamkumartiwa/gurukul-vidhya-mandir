package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FeatureHighlight
import com.example.data.QuickLinkItem
import com.example.data.SchoolHubTab
import com.example.data.SchoolNotice
import com.example.data.SchoolRepository
import com.example.data.SchoolScreen
import com.example.data.SchoolSettings
import com.example.ui.components.NewBadge
import com.example.ui.components.SchoolAsyncImage
import com.example.ui.components.SchoolBrandHeader
import com.example.ui.components.SchoolFooterBanner
import com.example.ui.components.SectionHeaderBar
import com.example.ui.components.TopContactStrip
import com.example.ui.components.launchDialer
import com.example.ui.components.launchEmail
import com.example.ui.components.launchMaps
import com.example.ui.theme.GurukulCrimson
import com.example.ui.theme.GurukulHeroSkyLeft
import com.example.ui.theme.GurukulNavy
import com.example.ui.theme.GurukulNavyDark
import com.example.ui.theme.GurukulSkyBorder
import com.example.ui.theme.GurukulSkySurface
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PoppinsFontFamily

private data class NavPillItem(
    val label: String,
    val icon: ImageVector,
    val isActive: Boolean,
    val target: SchoolScreen,
)

@Composable
fun HomeScreen(
    settings: SchoolSettings,
    notices: List<SchoolNotice>,
    isAdminLoggedIn: Boolean,
    onNavigate: (SchoolScreen) -> Unit,
    onOpenNotice: (SchoolNotice) -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val navItems = listOf(
        NavPillItem("Home", Icons.Rounded.Home, true, SchoolScreen.Home),
        NavPillItem("About Us", Icons.Rounded.Groups, false, SchoolScreen.SchoolHub(SchoolHubTab.ABOUT)),
        NavPillItem("Academics", Icons.Rounded.School, false, SchoolScreen.SchoolHub(SchoolHubTab.ACADEMICS)),
        NavPillItem("Facilities", Icons.Rounded.Business, false, SchoolScreen.SchoolHub(SchoolHubTab.FACILITIES)),
        NavPillItem("Our Gallery", Icons.Rounded.PhotoLibrary, false, SchoolScreen.Gallery),
        NavPillItem("Notices", Icons.Rounded.Campaign, false, SchoolScreen.Notices),
        NavPillItem("Admission", Icons.Rounded.Assignment, false, SchoolScreen.Admission),
        NavPillItem("Contact Us", Icons.Rounded.Email, false, SchoolScreen.ContactUs),
        NavPillItem(
            if (isAdminLoggedIn) "Admin Panel" else "Admin Login",
            Icons.Rounded.AdminPanelSettings,
            false,
            if (isAdminLoggedIn) SchoolScreen.AdminDashboard else SchoolScreen.AdminLogin,
        ),
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item {
            TopContactStrip(
                phone = settings.phonePrimary,
                isAdminLoggedIn = isAdminLoggedIn,
                onEmailClick = {
                    context.launchEmail(
                        email = settings.email,
                        subject = "Admission / General Inquiry - ${settings.schoolName}",
                        onFallback = onMessage,
                    )
                },
                onCallClick = {
                    context.launchDialer(settings.phonePrimary, onMessage)
                },
                onLocationClick = {
                    context.launchMaps(settings.addressFull, onMessage)
                },
                onAdminClick = {
                    onNavigate(if (isAdminLoggedIn) SchoolScreen.AdminDashboard else SchoolScreen.AdminLogin)
                },
            )
        }

        item {
            SchoolBrandHeader(settings = settings)
        }

        item {
            // Iconic Navy Website Navigation Bar Strip
            Surface(
                color = GurukulNavy,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    navItems.forEach { item ->
                        Surface(
                            color = if (item.isActive) GurukulCrimson else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onNavigate(item.target) }
                                .testTag("home_nav_pill_${item.label.lowercase().replace(" ", "_")}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontSize = 13.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            HeroBannerSection(
                settings = settings,
                onAdmissionClick = { onNavigate(SchoolScreen.Admission) },
            )
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            HighlightsStrip(
                highlights = SchoolRepository.featureHighlights,
                modifier = Modifier.padding(horizontal = 14.dp),
            )
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
            ) {
                if (maxWidth >= 820.dp) {
                    // Canonical wide tablet/desktop layout mirroring the website's 3-column showcase
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        AboutSchoolCard(
                            onKnowMoreClick = { onNavigate(SchoolScreen.SchoolHub(SchoolHubTab.ABOUT)) },
                            modifier = Modifier.weight(1f),
                        )
                        LatestNoticesCard(
                            notices = notices.take(4),
                            onViewAllClick = { onNavigate(SchoolScreen.Notices) },
                            onNoticeClick = { notice ->
                                if (notice.id == "n2") {
                                    onNavigate(SchoolScreen.TeacherAttendance)
                                } else {
                                    onOpenNotice(notice)
                                }
                            },
                            modifier = Modifier.weight(1.15f),
                        )
                        QuickLinksCard(
                            links = SchoolRepository.quickLinks,
                            onLinkClick = { onNavigate(it.targetScreen) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        LatestNoticesCard(
                            notices = notices.take(4),
                            onViewAllClick = { onNavigate(SchoolScreen.Notices) },
                            onNoticeClick = { notice ->
                                if (notice.id == "n2") {
                                    onNavigate(SchoolScreen.TeacherAttendance)
                                } else {
                                    onOpenNotice(notice)
                                }
                            },
                        )
                        QuickLinksCard(
                            links = SchoolRepository.quickLinks,
                            onLinkClick = { onNavigate(it.targetScreen) },
                        )
                        AboutSchoolCard(
                            onKnowMoreClick = { onNavigate(SchoolScreen.SchoolHub(SchoolHubTab.ABOUT)) },
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(18.dp))
            SchoolFooterBanner(settings = settings)
        }
    }
}

@Composable
private fun HeroBannerSection(
    settings: SchoolSettings,
    onAdmissionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(GurukulHeroSkyLeft),
    ) {
        val isWide = maxWidth >= 600.dp
        val bannerHeight = if (isWide) 310.dp else 290.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bannerHeight),
        ) {
            SchoolAsyncImage(
                resId = R.drawable.img_school_hero,
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            // Readable sky-blue gradient scrim on left side so overlaid typography stays crisp & faithful
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color(0xF5D9ECFF),
                            0.45f to Color(0xE0E5F2FF),
                            0.72f to Color(0x66D9ECFF),
                            1.0f to Color.Transparent,
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(if (isWide) 0.56f else 0.78f)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = "Welcome to",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    fontSize = if (isWide) 24.sp else 20.sp,
                    color = GurukulNavyDark,
                )
                Text(
                    text = settings.schoolName,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (isWide) 28.sp else 22.sp,
                    lineHeight = if (isWide) 32.sp else 26.sp,
                    color = GurukulCrimson,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "A Premier CBSE School in Nariyar, Muzaffarpur",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = GurukulNavyDark,
                    fontSize = if (isWide) 14.sp else 12.sp,
                )
                Spacer(modifier = Modifier.height(10.dp))

                SchoolRepository.heroCheckpoints.forEach { point ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = GurukulNavy,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = point,
                            style = MaterialTheme.typography.labelLarge,
                            color = GurukulNavyDark,
                            fontSize = 13.sp,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onAdmissionClick,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (settings.admissionOpen) GurukulCrimson else GurukulNavy,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    modifier = Modifier.testTag("hero_admission_open_button"),
                ) {
                    Text(
                        text = if (settings.admissionOpen) "Admission Open" else "Admission Inquiry",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = GurukulCrimson,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Build a Bright Future with Us...",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    fontSize = 12.sp,
                    color = GurukulNavyDark,
                )
            }
        }
    }
}

@Composable
private fun HighlightsStrip(
    highlights: List<FeatureHighlight>,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= 700.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    highlights.forEachIndexed { idx, item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp),
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = GurukulNavy,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = GurukulNavyDark,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (idx < highlights.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(34.dp)
                                    .background(GurukulSkyBorder),
                            )
                        }
                    }
                }
            } else {
                // Crisp 2x3 compact grid on phones so zero text gets squeezed
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    highlights.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { item ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(GurukulSkySurface.copy(alpha = 0.7f))
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color.White),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = null,
                                            tint = GurukulNavy,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        lineHeight = 15.sp,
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

@Composable
private fun AboutSchoolCard(
    onKnowMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
    ) {
        SectionHeaderBar(
            title = "About Our School",
            icon = Icons.Rounded.School,
            backgroundColor = GurukulNavy,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SchoolAsyncImage(
                resId = R.drawable.img_campus_building,
                contentDescription = stringResource(R.string.cd_campus_building),
                modifier = Modifier
                    .width(126.dp)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Gurukul Vidya Mandir is committed to provide quality education with Indian values and modern learning techniques. Our mission is to build a better future for every child.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onKnowMoreClick,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, GurukulNavy),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("about_know_more_button"),
                ) {
                    Text(
                        text = "Know More",
                        style = MaterialTheme.typography.labelMedium,
                        color = GurukulNavy,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = GurukulNavy,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LatestNoticesCard(
    notices: List<SchoolNotice>,
    onViewAllClick: () -> Unit,
    onNoticeClick: (SchoolNotice) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .clip(RoundedCornerShape(16.dp)),
    ) {
        SectionHeaderBar(
            title = "Latest Notices",
            icon = Icons.Rounded.Campaign,
            backgroundColor = GurukulCrimson,
            actionLabel = "View All",
            onActionClick = onViewAllClick,
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            notices.forEachIndexed { idx, notice ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { onNoticeClick(notice) }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("home_notice_item_${notice.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (notice.isNew) {
                        NewBadge()
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = notice.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = notice.date,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
                if (idx < notices.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(horizontal = 14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickLinksCard(
    links: List<QuickLinkItem>,
    onLinkClick: (QuickLinkItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
    ) {
        SectionHeaderBar(
            title = "Quick Links",
            icon = Icons.Rounded.Link,
            backgroundColor = GurukulNavy,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            links.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pair.forEach { link ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onLinkClick(link) }
                                .testTag("quick_link_${link.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = link.icon,
                                        contentDescription = null,
                                        tint = GurukulNavy,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = link.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = link.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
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
