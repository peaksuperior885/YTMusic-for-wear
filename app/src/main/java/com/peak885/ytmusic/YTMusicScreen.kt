package com.peak885.ytmusic

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material.*
import coil.compose.AsyncImage
import org.schabi.newpipe.extractor.stream.StreamInfoItem

@Composable
fun YTMusicScreen(
    searchResults: List<StreamInfoItem>,
    currentSongTitle: String?,
    isMediaPlaying: Boolean,
    isSearching: Boolean,
    onSearchTriggered: (String) -> Unit,
    onTogglePlay: () -> Unit,
    onPlay: (StreamInfoItem) -> Unit,
    listState: ScalingLazyListState
) {
    var textState by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Box(modifier = Modifier.fillMaxSize()) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 40.dp, bottom = 100.dp, start = 10.dp, end = 10.dp)
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // SEARCH BOX
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF202020), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            BasicTextField(
                                value = textState,
                                onValueChange = { textState = it },
                                singleLine = true,
                                maxLines = 1,
                                keyboardOptions = KeyboardOptions(
                                    imeAction = ImeAction.Search,
                                    autoCorrect = false // Helps some watch keyboards not hang
                                ),
                                keyboardActions = KeyboardActions(onSearch = {
                                    Log.d("YTMusic", "Keyboard Search Pressed") // Check Logcat for this!
                                    if(textState.isNotBlank()) {
                                        focusManager.clearFocus()
                                        onSearchTriggered(textState)
                                    }
                                }),
                                cursorBrush = SolidColor(Color.White),
                                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White),
                                decorationBox = { inner ->
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        if (textState.isEmpty()) Text("Search...", color = Color.Gray, style = MaterialTheme.typography.caption2)
                                        inner()
                                    }
                                }
                            )
                        }
                        if (isSearching) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else if (textState.isNotEmpty()) {
                            Text("✕", modifier = Modifier.clickable { textState = "" }, color = Color.White)
                        }
                    }

                    // BUTTON ROW
                    Row(
                        modifier = Modifier.padding(top = 8.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        Button(
                            onClick = {
                                if(textState.isNotBlank()) {
                                    focusManager.clearFocus()
                                    onSearchTriggered(textState)
                                }
                            },
                            modifier = Modifier.height(36.dp).weight(1f)
                        ) { Text("Search", style = MaterialTheme.typography.caption2) }

                        Button(
                            onClick = {
                                if(searchResults.isNotEmpty()) {
                                    onPlay(searchResults.random())
                                }
                            },
                            colors = ButtonDefaults.secondaryButtonColors(),
                            modifier = Modifier.height(36.dp).weight(1f)
                        ) { Text("Shuffle", style = MaterialTheme.typography.caption2) }
                    }
                }
            }

            // This is where the error was—it couldn't find the function below
            items(searchResults) { item ->
                MusicItem(item, onPlay)
            }
        }

        // BOTTOM BAR
        currentSongTitle?.let { title ->
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0xFF1DB954).copy(alpha = 0.95f))
                    .clickable { onTogglePlay() }
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isMediaPlaying) "⏸ $title" else "▶ $title",
                    maxLines = 1,
                    style = MaterialTheme.typography.caption2,
                    color = Color.Black
                )
            }
        }
    }
}

// THE MISSING FUNCTION
@Composable
fun MusicItem(item: StreamInfoItem, onPlay: (StreamInfoItem) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onPlay(item) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = item.thumbnails?.firstOrNull()?.url,
            contentDescription = null,
            modifier = Modifier.size(40.dp)
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(item.name, maxLines = 1, style = MaterialTheme.typography.caption1)
            Text(
                item.uploaderName ?: "Unknown",
                maxLines = 1,
                style = MaterialTheme.typography.caption2,
                color = Color.LightGray
            )
        }
    }
}