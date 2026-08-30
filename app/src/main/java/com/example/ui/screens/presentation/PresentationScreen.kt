package com.example.ui.screens.presentation

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.DocuProDatabase
import com.example.data.engine.PresentationEngine
import com.example.data.engine.PresentationModel
import com.example.data.engine.SlideData
import com.example.data.model.DocumentFileType
import com.example.data.model.DocumentItem
import com.example.data.model.DocumentResult
import com.example.data.repository.DocumentRepository
import com.example.ui.components.SaveAsDialog
import com.example.ui.screens.docx.InfoRow
import com.example.ui.theme.ColorPptOrange
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresentationScreen(
    documentUri: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val engine = remember { PresentationEngine() }
    val db = remember { DocuProDatabase.getDatabase(context) }
    val repository = remember { DocumentRepository(context, db.documentDao(), db.annotationDao(), db.scanDao()) }
    val uri = remember(documentUri) { Uri.parse(documentUri) }

    var presentationModel by remember { mutableStateOf<PresentationModel?>(null) }
    var currentSlideIndex by remember { mutableIntStateOf(0) }
    var showNotes by remember { mutableStateOf(false) }
    var isFullScreen by remember { mutableStateOf(false) }
    var isSlideshowMode by remember { mutableStateOf(false) }
    var showSaveAsDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var fileName by remember { mutableStateOf("Presentation.pptx") }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(documentUri) {
        isLoading = true
        val result = engine.parseDocument(context, uri)
        if (result is DocumentResult.Success) {
            presentationModel = result.data.presentationData ?: engine.createSamplePresentation(fileName)
            fileName = result.data.title
        } else {
            presentationModel = engine.createSamplePresentation(fileName)
        }
        isLoading = false
    }

    val model = presentationModel ?: engine.createSamplePresentation("Presentation.pptx")
    val slides = model.slides.ifEmpty { engine.createSamplePresentation("Presentation.pptx").slides }
    val currentSlide = slides.getOrElse(currentSlideIndex.coerceIn(0, slides.size - 1)) { slides[0] }

    Scaffold(
        topBar = {
            if (!isFullScreen && !isSlideshowMode) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = fileName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.testTag("presentation_title")
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = ColorPptOrange.copy(alpha = 0.15f),
                                    modifier = Modifier.padding(end = 6.dp)
                                ) {
                                    Text(
                                        text = "PPTX",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ColorPptOrange,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                                Text(
                                    text = "Slide ${currentSlideIndex + 1} of ${slides.size}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        // Play Slideshow
                        IconButton(onClick = { isSlideshowMode = true }) {
                            Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = "Play Slideshow", tint = ColorPptOrange)
                        }
                        // Toggle Notes
                        IconButton(onClick = { showNotes = !showNotes }) {
                            Icon(
                                imageVector = Icons.Filled.Notes,
                                contentDescription = "Speaker Notes",
                                tint = if (showNotes) ColorPptOrange else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        // Fullscreen
                        IconButton(onClick = { isFullScreen = !isFullScreen }) {
                            Icon(imageVector = Icons.Filled.Fullscreen, contentDescription = "Fullscreen")
                        }
                        // Info
                        IconButton(onClick = { showInfoDialog = true }) {
                            Icon(imageVector = Icons.Filled.Info, contentDescription = "Info")
                        }
                        // Save
                        IconButton(onClick = { showSaveAsDialog = true }) {
                            Icon(imageVector = Icons.Filled.Save, contentDescription = "Save")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            }
        },
        bottomBar = {
            if (!isFullScreen && !isSlideshowMode) {
                BottomAppBar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.height(110.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Navigation controls
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { if (currentSlideIndex > 0) currentSlideIndex-- },
                                enabled = currentSlideIndex > 0
                            ) {
                                Icon(imageVector = Icons.Filled.ChevronLeft, contentDescription = "Previous Slide")
                            }

                            Text(
                                text = "Slide ${currentSlideIndex + 1} / ${slides.size}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )

                            IconButton(
                                onClick = { if (currentSlideIndex < slides.size - 1) currentSlideIndex++ },
                                enabled = currentSlideIndex < slides.size - 1
                            ) {
                                Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = "Next Slide")
                            }
                        }

                        // Slide Thumbnails Strip
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(slides) { index, slide ->
                                val isSelected = currentSlideIndex == index
                                Surface(
                                    modifier = Modifier
                                        .width(72.dp)
                                        .height(48.dp)
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) ColorPptOrange else Color(0xFFCBD5E1),
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .clickable { currentSlideIndex = index },
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (isSelected) ColorPptOrange.copy(alpha = 0.1f) else Color.White
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${index + 1}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) ColorPptOrange else Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isSlideshowMode) PaddingValues(0.dp) else innerPadding)
                .background(if (isSlideshowMode) Color.Black else Color(0xFF0F172A))
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        if (dragAmount < -30 && currentSlideIndex < slides.size - 1) {
                            currentSlideIndex++
                        } else if (dragAmount > 30 && currentSlideIndex > 0) {
                            currentSlideIndex--
                        }
                    }
                }
        ) {
            if (isLoading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = ColorPptOrange)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Loading presentation slides...", fontSize = 14.sp, color = Color.White)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (isSlideshowMode) 12.dp else 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Slide Canvas (16:9 Aspect Ratio)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .shadow(elevation = 12.dp, shape = RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Slide Title
                            Column {
                                Text(
                                    text = currentSlide.title,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    modifier = Modifier
                                        .width(48.dp)
                                        .height(3.dp),
                                    color = ColorPptOrange
                                ) {}
                            }

                            // Slide Body & Image
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (currentSlide.bulletPoints.isNotEmpty()) {
                                        for (bullet in currentSlide.bulletPoints) {
                                            Row(verticalAlignment = Alignment.Top) {
                                                Text(
                                                    text = "• ",
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ColorPptOrange
                                                )
                                                Text(
                                                    text = bullet,
                                                    fontSize = 14.sp,
                                                    color = Color(0xFF334155),
                                                    lineHeight = 20.sp
                                                )
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = currentSlide.bodyText,
                                            fontSize = 14.sp,
                                            color = Color(0xFF334155),
                                            lineHeight = 20.sp
                                        )
                                    }
                                }

                                if (currentSlide.image != null) {
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Image(
                                        bitmap = currentSlide.image.asImageBitmap(),
                                        contentDescription = "Slide Image",
                                        modifier = Modifier
                                            .size(120.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }

                            // Slide Footer
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = fileName, fontSize = 10.sp, color = Color.Gray)
                                Text(
                                    text = "Slide ${currentSlide.slideNumber} / ${slides.size}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorPptOrange
                                )
                            }
                        }
                    }

                    // Speaker Notes Panel
                    AnimatedVisibility(visible = showNotes && !isSlideshowMode) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF1E293B)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Speaker Notes",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorPptOrange
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = currentSlide.notes.ifBlank { "No speaker notes added for this slide." },
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Exit Slideshow Floating Button
            if (isSlideshowMode) {
                IconButton(
                    onClick = { isSlideshowMode = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(Color.White.copy(alpha = 0.8f), CircleShape)
                ) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = "Exit Slideshow", tint = Color.Black)
                }
            } else if (isFullScreen) {
                IconButton(
                    onClick = { isFullScreen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(Color.White.copy(alpha = 0.8f), CircleShape)
                ) {
                    Icon(imageVector = Icons.Filled.FullscreenExit, contentDescription = "Exit Fullscreen", tint = Color.Black)
                }
            }
        }
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text("Presentation Properties", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoRow("File Name", fileName)
                    InfoRow("Format", "Microsoft PowerPoint Presentation (.pptx)")
                    InfoRow("Total Slides", "${slides.size}")
                    InfoRow("Current Slide", "${currentSlideIndex + 1}")
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showSaveAsDialog) {
        SaveAsDialog(
            initialName = fileName,
            onDismiss = { showSaveAsDialog = false },
            onSave = { newNameWithExt ->
                showSaveAsDialog = false
                scope.launch {
                    val actualName = if (newNameWithExt.endsWith(".pptx") || newNameWithExt.endsWith(".ppt")) {
                        newNameWithExt
                    } else {
                        "$newNameWithExt.pptx"
                    }
                    val ext = actualName.substringAfterLast('.', "pptx")
                    val savedFile = File(context.getExternalFilesDir(null), actualName)
                    val sb = StringBuilder()
                    slides.forEachIndexed { i, s ->
                        sb.append("Slide ${i + 1}: ${s.title}\n${s.bodyText}\n\n")
                    }
                    savedFile.writeText(sb.toString())

                    val doc = DocumentItem(
                        uriString = Uri.fromFile(savedFile).toString(),
                        displayName = actualName,
                        extension = ext,
                        fileType = DocumentFileType.POWERPOINT,
                        sizeBytes = savedFile.length(),
                        dateModified = savedFile.lastModified()
                    )
                    repository.insertDocument(doc)
                    Toast.makeText(context, "Saved as $actualName", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}
