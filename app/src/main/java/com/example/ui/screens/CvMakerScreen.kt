package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CvPdfExporter
import com.example.model.AppLanguage
import com.example.model.GulfContentData
import com.example.model.WorkerCv
import com.example.strings.AppStrings
import com.example.ui.components.ErrorStateCard
import com.example.ui.theme.DeepNavy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CvMakerScreen(
    language: AppLanguage,
    initialCv: WorkerCv?,
    isSaving: Boolean,
    isPolishingSummary: Boolean,
    onPolishSummary: (String, String, String, String, (String) -> Unit) -> Unit,
    onSaveCv: (WorkerCv, (String) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var currentCvId by rememberSaveable(initialCv?.id) { mutableStateOf(initialCv?.id ?: "") }
    var fullName by rememberSaveable(initialCv?.id) { mutableStateOf(initialCv?.fullName ?: "") }
    var phone by rememberSaveable(initialCv?.id) { mutableStateOf(initialCv?.phone ?: "") }
    var email by rememberSaveable(initialCv?.id) { mutableStateOf(initialCv?.email ?: "") }
    var jobRole by rememberSaveable(initialCv?.id) { mutableStateOf(initialCv?.jobRole ?: "Electrician") }
    var experienceYears by rememberSaveable(initialCv?.id) { mutableStateOf(initialCv?.experienceYears ?: "3 Years") }
    var education by rememberSaveable(initialCv?.id) { mutableStateOf(initialCv?.education ?: "10th / ITI") }
    var preferredCountry by rememberSaveable(initialCv?.id) { mutableStateOf(initialCv?.preferredCountry ?: "UAE") }
    var languagesSpoken by rememberSaveable(initialCv?.id) { mutableStateOf(initialCv?.languagesSpoken ?: "Hindi, Basic English") }
    var skills by rememberSaveable(initialCv?.id) { mutableStateOf(initialCv?.skills ?: "PPE Safety, Wiring, Maintenance") }
    var summary by rememberSaveable(initialCv?.id) { mutableStateOf(initialCv?.summary ?: "") }
    var passportReady by rememberSaveable(initialCv?.id) { mutableStateOf(initialCv?.passportReady ?: true) }

    var showPreview by rememberSaveable { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var savedBanner by remember { mutableStateOf(false) }

    val draftCv = WorkerCv(
        id = currentCvId,
        fullName = fullName,
        phone = phone,
        email = email,
        jobRole = jobRole,
        experienceYears = experienceYears,
        education = education,
        passportReady = passportReady,
        languagesSpoken = languagesSpoken,
        skills = skills,
        preferredCountry = preferredCountry,
        summary = summary
    )

    val quickRoles = listOf("JCB Operator", "Heavy Driver", "Electrician", "Mechanic", "Welder", "Helper")
    val countryOptions = GulfContentData.countries.map { it.name.en }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = AppStrings.featCvTitle.get(language),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = AppStrings.back.get(language)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Image(
                        painter = painterResource(id = R.drawable.img_cv_maker_banner),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                // Form / Preview toggle
                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = !showPreview,
                            onClick = { showPreview = false },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                        ) {
                            Text(AppStrings.form.get(language))
                        }
                        SegmentedButton(
                            selected = showPreview,
                            onClick = { showPreview = true },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                        ) {
                            Text(AppStrings.preview.get(language))
                        }
                    }
                }

                if (validationError != null) {
                    item {
                        ErrorStateCard(message = validationError!!)
                    }
                }

                if (savedBanner) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = AppStrings.cvSaveSuccess.get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }

                if (!showPreview) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it; validationError = null; savedBanner = false },
                                label = { Text(AppStrings.cvFullName.get(language)) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cv_fullname_input")
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it; validationError = null; savedBanner = false },
                                label = { Text(AppStrings.cvPhone.get(language)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cv_phone_input")
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text(AppStrings.cvEmail.get(language)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = AppStrings.cvJobRole.get(language),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                quickRoles.take(3).forEach { role ->
                                    FilterChip(
                                        selected = jobRole == role,
                                        onClick = { jobRole = role },
                                        label = { Text(role, maxLines = 1) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                quickRoles.drop(3).forEach { role ->
                                    FilterChip(
                                        selected = jobRole == role,
                                        onClick = { jobRole = role },
                                        label = { Text(role, maxLines = 1) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = jobRole,
                                onValueChange = { jobRole = it },
                                label = { Text(AppStrings.cvJobRole.get(language)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = experienceYears,
                                    onValueChange = { experienceYears = it },
                                    label = { Text(AppStrings.cvExperience.get(language)) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = education,
                                    onValueChange = { education = it },
                                    label = { Text(AppStrings.cvEducation.get(language)) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Text(
                                text = AppStrings.cvCountry.get(language),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                countryOptions.take(3).forEach { c ->
                                    val shortLabel = when {
                                        c.contains("Saudi") -> "Saudi"
                                        c.contains("Emirates") -> "UAE"
                                        else -> c
                                    }
                                    FilterChip(
                                        selected = preferredCountry == c,
                                        onClick = { preferredCountry = c },
                                        label = { Text(shortLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                countryOptions.drop(3).forEach { c ->
                                    FilterChip(
                                        selected = preferredCountry == c,
                                        onClick = { preferredCountry = c },
                                        label = { Text(c, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = languagesSpoken,
                                onValueChange = { languagesSpoken = it },
                                label = { Text(AppStrings.cvLanguages.get(language)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = skills,
                                onValueChange = { skills = it },
                                label = { Text(AppStrings.cvSkills.get(language)) },
                                minLines = 2,
                                maxLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = AppStrings.cvSummary.get(language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                FilledTonalButton(
                                    onClick = {
                                        onPolishSummary(jobRole, experienceYears, skills, preferredCountry) { aiText ->
                                            summary = aiText
                                        }
                                    },
                                    enabled = !isPolishingSummary,
                                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                                ) {
                                    if (isPolishingSummary) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(AppStrings.cvAiPolish.get(language))
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = summary,
                                onValueChange = { summary = it },
                                minLines = 3,
                                maxLines = 5,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = AppStrings.cvPassportReady.get(language),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Switch(
                                        checked = passportReady,
                                        onCheckedChange = { passportReady = it }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Live Gulf CV Preview Card
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(DeepNavy)
                                        .padding(18.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = fullName.ifBlank { "YOUR FULL NAME" }.uppercase(),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = jobRole.ifBlank { "Skilled Gulf Candidate" },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color(0xFFBFE0FF),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Tel: ${phone.ifBlank { "+91 ..." }} ${if (email.isNotBlank()) " • $email" else ""}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Passport: ${if (passportReady) "Ready" else "Applying"} • Target: $preferredCountry",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFDCEBFF)
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "CAREER SUMMARY",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepNavy
                                    )
                                    Text(
                                        text = summary.ifBlank {
                                            "Dedicated $jobRole with $experienceYears experience, safety-conscious and ready to contribute in $preferredCountry."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF1E293B)
                                    )
                                    HorizontalDivider()
                                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("EXPERIENCE", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                                            Text(experienceYears, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("EDUCATION", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                                            Text(education, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))
                                        }
                                    }
                                    HorizontalDivider()
                                    Text(
                                        text = "SKILLS & LANGUAGES",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepNavy
                                    )
                                    Text(
                                        text = "$skills\nLanguages: $languagesSpoken",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF1E293B)
                                    )
                                }
                            }
                        }
                    }
                }

                // Action Buttons: Save, Print/Save PDF, Share PDF
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (fullName.isBlank() || phone.isBlank()) {
                                    validationError = "Please enter your Full Name and Phone Number before saving."
                                    return@Button
                                }
                                onSaveCv(draftCv) { savedId ->
                                    currentCvId = savedId
                                    savedBanner = true
                                }
                            },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("cv_save_button")
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(AppStrings.save.get(language), fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    if (fullName.isBlank()) {
                                        validationError = "Please enter your Full Name to generate a PDF."
                                        return@OutlinedButton
                                    }
                                    CvPdfExporter.printOrSaveCvPdf(context, draftCv).onFailure { err ->
                                        validationError = err.localizedMessage ?: "Unable to open print preview."
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 50.dp)
                                    .testTag("cv_print_pdf_button")
                            ) {
                                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(AppStrings.printSavePdf.get(language), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }

                            FilledTonalButton(
                                onClick = {
                                    if (fullName.isBlank()) {
                                        validationError = "Please enter your Full Name to share your CV PDF."
                                        return@FilledTonalButton
                                    }
                                    CvPdfExporter.shareCvPdf(context, draftCv).onFailure { err ->
                                        validationError = err.localizedMessage ?: "No app available to share PDF."
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 50.dp)
                                    .testTag("cv_share_pdf_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(AppStrings.sharePdf.get(language), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
