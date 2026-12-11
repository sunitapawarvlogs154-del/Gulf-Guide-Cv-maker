package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.GulfContentData
import com.example.strings.AppStrings
import com.example.ui.components.CountryCardItem
import com.example.ui.components.FeatureGridCard
import com.example.ui.components.LanguagePillSelector
import com.example.ui.components.OfficialTrustChip
import com.example.ui.components.SafetyAlertBannerCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedSoft
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyBlueAccent
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberSoft

@Composable
fun HomeScreen(
    userName: String,
    language: AppLanguage,
    checklistCompletedCount: Int,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenCvMaker: () -> Unit,
    onOpenVisaGuide: () -> Unit,
    onOpenChecklist: () -> Unit,
    onOpenJobPrep: () -> Unit,
    onOpenInterviewPractice: () -> Unit,
    onOpenScamAlert: () -> Unit,
    onOpenSalaryCalculator: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenCountryDetail: (String) -> Unit,
    onOpenGuideDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val normalizedQuery = remember(searchQuery) { searchQuery.trim().lowercase() }

    val matchingCountries = remember(normalizedQuery, language) {
        if (normalizedQuery.isEmpty()) GulfContentData.countries
        else GulfContentData.countries.filter { c ->
            c.name.en.lowercase().contains(normalizedQuery) ||
                c.name.get(language).lowercase().contains(normalizedQuery) ||
                c.currencyCode.lowercase().contains(normalizedQuery)
        }
    }

    val matchingTrades = remember(normalizedQuery, language) {
        if (normalizedQuery.isEmpty()) GulfContentData.jobCategories
        else GulfContentData.jobCategories.filter { t ->
            t.title.en.lowercase().contains(normalizedQuery) ||
                t.title.get(language).lowercase().contains(normalizedQuery) ||
                t.keySkills.en.lowercase().contains(normalizedQuery)
        }
    }

    val matchingGuides = remember(normalizedQuery, language) {
        if (normalizedQuery.isEmpty()) GulfContentData.learningGuides
        else GulfContentData.learningGuides.filter { g ->
            g.title.en.lowercase().contains(normalizedQuery) ||
                g.title.get(language).lowercase().contains(normalizedQuery) ||
                g.category.en.lowercase().contains(normalizedQuery) ||
                g.category.get(language).lowercase().contains(normalizedQuery)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Premium Welcome Header + Language Switcher
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val fallbackFriend = when (language) {
                            AppLanguage.EN -> "Friend"
                            AppLanguage.HI -> "मित्र"
                            AppLanguage.MR -> "मित्र"
                        }
                        Text(
                            text = "${AppStrings.welcomeMorning.get(language)}, ${userName.ifBlank { fallbackFriend }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "ZERO TO GULF",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LanguagePillSelector(
                        selectedLanguage = language,
                        onSelectLanguage = onSelectLanguage
                    )
                }
            }

            // 2. Gulf Career Journey Hero Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_journey_banner"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepNavy),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 192.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_gulf_journey_banner),
                            contentDescription = AppStrings.bannerTitle.get(language),
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xF2102B4B),
                                            Color(0xCC102B4B),
                                            Color(0x33102B4B)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = AppStrings.bannerBadge.get(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFCDE6FF),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = AppStrings.bannerTitle.get(language),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.fillMaxWidth(0.75f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = AppStrings.bannerSubtitle.get(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDCEBFF)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onOpenCvMaker,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoyalBlue,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("hero_create_cv_btn")
                                ) {
                                    Text(
                                        text = AppStrings.startCvCta.get(language),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "$checklistCompletedCount/${GulfContentData.checklistItems.size} Docs",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Large Interactive Search Bar + Trust Badge
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input"),
                        placeholder = {
                            Text(
                                text = AppStrings.searchPlaceholder.get(language),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = AppStrings.close.get(language)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.secondary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    OfficialTrustChip(language = language)
                }
            }

            if (normalizedQuery.isNotEmpty() && matchingCountries.isEmpty() && matchingTrades.isEmpty() && matchingGuides.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            text = AppStrings.searchNoResults.get(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            // 4. 8 Illustrated Feature Cards (hidden only if user typed a specific search)
            if (normalizedQuery.isEmpty()) {
                item {
                    SectionHeader(title = AppStrings.sectionEssentialTools.get(language))
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FeatureGridCard(
                                title = AppStrings.featCvTitle.get(language),
                                subtitle = AppStrings.featCvSub.get(language),
                                icon = Icons.Rounded.Description,
                                tintColor = RoyalBlue,
                                containerBg = SkyBlueAccent,
                                testTag = "feat_cv_maker",
                                onClick = onOpenCvMaker,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                            FeatureGridCard(
                                title = AppStrings.featVisaTitle.get(language),
                                subtitle = AppStrings.featVisaSub.get(language),
                                icon = Icons.Rounded.FlightTakeoff,
                                tintColor = DeepNavy,
                                containerBg = Color(0xFFE3ECF8),
                                testTag = "feat_visa_guide",
                                onClick = onOpenVisaGuide,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                        }
                        Row(
                            modifier = Modifier.height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FeatureGridCard(
                                title = AppStrings.featChecklistTitle.get(language),
                                subtitle = AppStrings.featChecklistSub.get(language),
                                icon = Icons.Rounded.Checklist,
                                tintColor = SuccessGreen,
                                containerBg = SuccessGreenSoft,
                                testTag = "feat_checklist",
                                onClick = onOpenChecklist,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                            FeatureGridCard(
                                title = AppStrings.featPrepTitle.get(language),
                                subtitle = AppStrings.featPrepSub.get(language),
                                icon = Icons.Rounded.Construction,
                                tintColor = WarningAmber,
                                containerBg = WarningAmberSoft,
                                testTag = "feat_job_prep",
                                onClick = onOpenJobPrep,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                        }
                        Row(
                            modifier = Modifier.height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FeatureGridCard(
                                title = AppStrings.featInterviewTitle.get(language),
                                subtitle = AppStrings.featInterviewSub.get(language),
                                icon = Icons.Rounded.RecordVoiceOver,
                                tintColor = RoyalBlue,
                                containerBg = SkyBlueAccent,
                                testTag = "feat_interview",
                                onClick = onOpenInterviewPractice,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                            FeatureGridCard(
                                title = AppStrings.featScamTitle.get(language),
                                subtitle = AppStrings.featScamSub.get(language),
                                icon = Icons.Rounded.Shield,
                                tintColor = AlertRed,
                                containerBg = AlertRedSoft,
                                testTag = "feat_scam_alert",
                                onClick = onOpenScamAlert,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                        }
                        Row(
                            modifier = Modifier.height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FeatureGridCard(
                                title = AppStrings.featSalaryTitle.get(language),
                                subtitle = AppStrings.featSalarySub.get(language),
                                icon = Icons.Rounded.Calculate,
                                tintColor = SuccessGreen,
                                containerBg = SuccessGreenSoft,
                                testTag = "feat_salary_calc",
                                onClick = onOpenSalaryCalculator,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                            FeatureGridCard(
                                title = AppStrings.featAiTitle.get(language),
                                subtitle = AppStrings.featAiSub.get(language),
                                icon = Icons.Rounded.AutoAwesome,
                                tintColor = GoldHighlight,
                                containerBg = Color(0xFFFFF6E0),
                                testTag = "feat_ai_assistant",
                                onClick = onOpenAiAssistant,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                        }
                    }
                }
            }

            // 5. Popular Job Categories
            if (matchingTrades.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = AppStrings.sectionPopularTrades.get(language),
                        actionText = AppStrings.viewAll.get(language),
                        onActionClick = onOpenJobPrep
                    )
                }
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(matchingTrades, key = { it.id }) { trade ->
                            Card(
                                onClick = onOpenJobPrep,
                                modifier = Modifier
                                    .width(210.dp)
                                    .testTag("home_trade_${trade.id}"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (trade.id.contains("driver") || trade.id.contains("jcb")) {
                                                    Icons.Rounded.WorkOutline
                                                } else {
                                                    Icons.Rounded.Build
                                                },
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = trade.title.get(language),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = trade.typicalExperience.get(language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Six Gulf Country Cards with Flags
            if (matchingCountries.isNotEmpty()) {
                item {
                    SectionHeader(title = AppStrings.sectionGulfCountries.get(language))
                }
                items(matchingCountries, key = { it.id }) { country ->
                    CountryCardItem(
                        country = country,
                        language = language,
                        onClick = { onOpenCountryDetail(country.id) }
                    )
                }
            }

            // 7. Recently Added Guides
            if (matchingGuides.isNotEmpty()) {
                item {
                    SectionHeader(title = AppStrings.sectionRecentGuides.get(language))
                }
                items(matchingGuides, key = { it.id }) { guide ->
                    Card(
                        onClick = { onOpenGuideDetail(guide.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_guide_${guide.id}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (guide.isSafetyCritical) AlertRedSoft else SkyBlueAccent
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (guide.isSafetyCritical) Icons.Rounded.Shield else Icons.Rounded.FactCheck,
                                    contentDescription = null,
                                    tint = if (guide.isSafetyCritical) AlertRed else RoyalBlue
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = guide.category.get(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (guide.isSafetyCritical) AlertRed else MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = guide.title.get(language),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = guide.subtitle.get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 8. Important Safety Alerts
            item {
                SectionHeader(title = AppStrings.sectionSafetyAlert.get(language))
            }
            item {
                SafetyAlertBannerCard(
                    language = language,
                    onClick = onOpenScamAlert
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
