package com.cacaofarm.assistant.presentation.knowledge

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.cacaofarm.assistant.data.local.entity.KnowledgeArticleEntity
import com.cacaofarm.assistant.presentation.CacaoAppViewModel
import com.cacaofarm.assistant.presentation.components.*
import com.cacaofarm.assistant.presentation.theme.*
import com.example.R
import kotlinx.coroutines.launch

@Composable
fun KnowledgeLibraryScreen(vm: CacaoAppViewModel, onBack: () -> Unit) {
    val articles by vm.knowledgeArticles.collectAsStateWithLifecycle()
    val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val bookmarkedIds = bookmarks.map { it.articleId }.toSet()
    var query by remember { mutableStateOf("") }
    var filterTab by remember { mutableIntStateOf(0) } // 0 All, 1 Bookmarks, 2 Recent
    var openArticle by remember { mutableStateOf<KnowledgeArticleEntity?>(null) }

    if (openArticle != null) {
        val art = openArticle!!
        val isSaved = art.id in bookmarkedIds
        val scale = prefs.knowledgeFontScale
        Scaffold(
            topBar = {
                SubScreenTopBar(
                    title = "Field Guide",
                    onBack = { openArticle = null },
                    actions = {
                        IconButton(onClick = { scope.launch { vm.repository.toggleBookmark(art.id, isSaved) } }) {
                            Icon(if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, contentDescription = "Bookmark")
                        }
                    }
                )
            }
        ) { pad ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(pad)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsyncImage(
                    model = R.drawable.img_cacao_beans_harvest,
                    contentDescription = art.title,
                    placeholder = if (LocalInspectionMode.current) painterResource(R.drawable.img_cacao_beans_harvest) else null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(MaterialTheme.shapes.large)
                )
                StatusPill(art.category, ForestGreen)
                Text(art.title, style = MaterialTheme.typography.headlineMedium.copy(fontSize = (22 * scale).sp, lineHeight = (28 * scale).sp))
                Text(art.summary, style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14 * scale).sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider()
                Text(art.content, style = MaterialTheme.typography.bodyLarge.copy(fontSize = (16 * scale).sp, lineHeight = (24 * scale).sp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Text Size", style = MaterialTheme.typography.labelMedium)
                    Slider(value = scale, onValueChange = { vm.setKnowledgeFontScale(it) }, valueRange = 0.85f..1.4f, modifier = Modifier.weight(1f))
                }
                if (art.requiresEditorialReview) {
                    InfoBanner("Marked for editorial review: verify localized practices and regulatory guidance with your local DA/ATI office.")
                }
                Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Reference: ${art.sourceReference} • Reviewed ${art.reviewDate}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    val filtered = articles.filter { a ->
        val matchesTab = when (filterTab) {
            1 -> a.id in bookmarkedIds
            2 -> a.lastViewedAtMillis > 0L
            else -> true
        }
        matchesTab && (query.isBlank() || a.title.contains(query, true) || a.category.contains(query, true) || a.summary.contains(query, true))
    }.let { list -> if (filterTab == 2) list.sortedByDescending { it.lastViewedAtMillis } else list }

    Scaffold(topBar = { SubScreenTopBar("Cacao Knowledge Library", onBack) }) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search 22 cacao farming topics…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )
            PrimaryTabRow(selectedTabIndex = filterTab) {
                Tab(selected = filterTab == 0, onClick = { filterTab = 0 }, text = { Text("All (${articles.size})") })
                Tab(selected = filterTab == 1, onClick = { filterTab = 1 }, text = { Text("Saved (${bookmarkedIds.size})") })
                Tab(selected = filterTab == 2, onClick = { filterTab = 2 }, text = { Text("Recent") })
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { a ->
                    val isSaved = a.id in bookmarkedIds
                    Surface(
                        onClick = {
                            scope.launch { vm.repository.markArticleViewed(a.id) }
                            openArticle = a
                        },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(a.category, style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                                Text(a.title, style = MaterialTheme.typography.titleSmall)
                                Text(a.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { scope.launch { vm.repository.toggleBookmark(a.id, isSaved) } }) {
                                Icon(if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, contentDescription = "Save article", tint = HarvestGold)
                            }
                        }
                    }
                }
            }
        }
    }
}
