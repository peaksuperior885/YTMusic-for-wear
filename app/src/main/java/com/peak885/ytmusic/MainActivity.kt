package com.peak885.ytmusic

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Player.REPEAT_MODE_ALL
import androidx.media3.common.Player.REPEAT_MODE_OFF
import androidx.media3.exoplayer.ExoPlayer
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import coil.compose.AsyncImage
import com.peak885.ytmusic.utils.AppDownloader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.search.SearchExtractor
import org.schabi.newpipe.extractor.search.SearchInfo
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem

class MainActivity : ComponentActivity() {
    private var exoPlayer: ExoPlayer? = null
    private val fullListFromApi = mutableStateListOf<StreamInfoItem>()
    private var itemsToDisplayCount = mutableIntStateOf(1)
    private var isLoadingState = mutableStateOf(false)

    private var currentPlayingTitle = mutableStateOf<String?>(null)
    private var isMediaPlaying = mutableStateOf(false)
    private var isLooping = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            NewPipe.init(AppDownloader(OkHttpClient()))
        } catch (e: Exception) { Log.d("YTMusic", "Init skip") }

        exoPlayer = ExoPlayer.Builder(this).build()
        exoPlayer?.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                isMediaPlaying.value = isPlaying
            }
        })

        setContent {
            val listState = rememberScalingLazyListState()
            val focusRequester = remember { FocusRequester() }
            val focusManager = LocalFocusManager.current
            val scope = rememberCoroutineScope()
            val visibleResults = fullListFromApi.take(itemsToDisplayCount.intValue)
            var searchText by remember { mutableStateOf("") }

            MaterialTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    positionIndicator = { PositionIndicator(scalingLazyListState = listState) }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ScalingLazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .onRotaryScrollEvent {
                                    scope.launch { listState.scrollBy(it.verticalScrollPixels) }
                                    true
                                }
                                .focusRequester(focusRequester)
                                .focusable(),
                            state = listState,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            item { Spacer(modifier = Modifier.height(20.dp)) }

                            // ONE-LINE SEARCH BAR
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .height(42.dp)
                                        .background(Color(0xFF262626), CircleShape)
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("🔍", fontSize = 14.sp)
                                        Spacer(Modifier.width(8.dp))
                                        BasicTextField(
                                            value = searchText,
                                            onValueChange = { searchText = it },
                                            singleLine = true,
                                            cursorBrush = SolidColor(Color.White),
                                            textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                            keyboardActions = KeyboardActions(onSearch = {
                                                if (searchText.isNotBlank()) performSearch(searchText)
                                                focusManager.clearFocus() // Closes keyboard
                                            }),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            items(visibleResults) { item ->
                                SongCard(item) { playSong(item) }
                            }

                            if (fullListFromApi.size > visibleResults.size && !isLoadingState.value) {
                                item {
                                    Chip(
                                        onClick = { itemsToDisplayCount.intValue += 2 },
                                        label = { Text("Load 2 More") },
                                        modifier = Modifier.padding(top = 10.dp),
                                        colors = ChipDefaults.secondaryChipColors()
                                    )
                                }
                            }

                            if (isLoadingState.value) {
                                item { CircularProgressIndicator(modifier = Modifier.padding(10.dp)) }
                            }

                            item { Spacer(modifier = Modifier.height(100.dp)) }
                        }

                        // BOTTOM CONTROLS
                        if (currentPlayingTitle.value != null) {
                            NowPlayingBar(
                                title = currentPlayingTitle.value!!,
                                isPlaying = isMediaPlaying.value,
                                isLooping = isLooping.value,
                                onTogglePlay = {
                                    if (isMediaPlaying.value) exoPlayer?.pause() else exoPlayer?.play()
                                },
                                onToggleLoop = {
                                    isLooping.value = !isLooping.value
                                    exoPlayer?.repeatMode = if (isLooping.value) REPEAT_MODE_ALL else REPEAT_MODE_OFF
                                }
                            )
                        }
                    }
                }
                LaunchedEffect(Unit) { focusRequester.requestFocus() }
            }
        }
        performSearch("Top Hits")
    }

    @Composable
    fun SongCard(item: StreamInfoItem, onClick: () -> Unit) {
        TitleCard(
            onClick = onClick,
            title = { Text(item.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            backgroundPainter = CardDefaults.cardBackgroundPainter(startBackgroundColor = Color(0xFF1A1A1A)),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            AsyncImage(
                model = item.thumbnails.firstOrNull()?.url,
                contentDescription = null,
                modifier = Modifier.size(30.dp).background(Color.DarkGray, CircleShape)
            )
        }
    }

    @Composable
    fun NowPlayingBar(title: String, isPlaying: Boolean, isLooping: Boolean, onTogglePlay: () -> Unit, onToggleLoop: () -> Unit) {
        Box(modifier = Modifier.fillMaxSize().padding(bottom = 4.dp), contentAlignment = Alignment.BottomCenter) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Chip(
                    onClick = onToggleLoop,
                    label = { Text(if (isLooping) "Repeat On" else "Repeat Off", fontSize = 10.sp) },
                    colors = if (isLooping) ChipDefaults.gradientBackgroundChipColors() else ChipDefaults.secondaryChipColors(),
                    modifier = Modifier.height(20.dp).width(85.dp)
                )
                Spacer(Modifier.height(4.dp))
                Chip(
                    onClick = onTogglePlay,
                    label = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    icon = { Text(if (isPlaying) "⏸" else "▶") },
                    modifier = Modifier.fillMaxWidth(0.96f).height(48.dp)
                )
            }
        }
    }

    private fun performSearch(query: String) {
        lifecycleScope.launch {
            isLoadingState.value = true
            try {
                val fetched = withContext(Dispatchers.IO) {
                    val extractor = ServiceList.YouTube.getSearchExtractor(query) as SearchExtractor
                    extractor.fetchPage()
                    SearchInfo.getInfo(extractor).relatedItems.filterIsInstance<StreamInfoItem>()
                }
                fullListFromApi.clear()
                fullListFromApi.addAll(fetched)
                itemsToDisplayCount.intValue = 1
            } finally { isLoadingState.value = false }
        }
    }

    private fun playSong(item: StreamInfoItem) {
        lifecycleScope.launch {
            currentPlayingTitle.value = item.name
            val streamUrl = withContext(Dispatchers.IO) {
                try {
                    val info = StreamInfo.getInfo(ServiceList.YouTube, item.url)
                    info.audioStreams.firstOrNull()?.content
                } catch (e: Exception) { null }
            }
            streamUrl?.let {
                exoPlayer?.setMediaItem(MediaItem.fromUri(it))
                exoPlayer?.prepare()
                exoPlayer?.play()
            }
        }
    }
}