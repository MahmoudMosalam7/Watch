package com.example.customvideoplayer

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.RetainedEffect
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.ContentFrame
import com.example.customvideoplayer.ui.theme.CustomVideoPlayerTheme
import kotlinx.coroutines.delay

@Composable
fun MediaPickerScreen(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val player = retain {
        ExoPlayer.Builder(context.applicationContext).build()
    }
    /*
    * “Keep this player alive while it is retained, and when Compose permanently destroys it, release its resources.”
    * RetainedEffect:This attaches lifecycle cleanup logic to that retained object.
    * onRetire:This is called when the retained object is permanently removed.
        That means:
            user fully leaves the screen stack
            retained state destroyed
            app no longer needs the player*/

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        uri?.let{
            player.setMediaItem(MediaItem.fromUri(it))
            player.prepare()
            player.play()
        }
    }
    var isPlaying by retain {
        mutableStateOf(false)
    }
    var currentPosition by retain {
        mutableLongStateOf(0L)
    }
    var duration by retain {
        mutableLongStateOf(0L)
    }
    var isSeeking by retain {
        mutableStateOf(false)
    }
    var isBuffering by retain {
        mutableStateOf(false)
    }
    var isPlayerUIVisible by retain {
        mutableStateOf(true)
    }
    RetainedEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if(playbackState == Player.STATE_READY){
                    duration = player.duration.coerceAtLeast(0L)

                }
            }

        }
        player.addListener(listener)
        onRetire {
            player.removeListener(listener)
            player.release()
        }
    }

    LaunchedEffect(isPlayerUIVisible,isSeeking,isPlaying){
        delay(5000L)
        if (!isSeeking) {
            isPlayerUIVisible = true
        }
    }
    LaunchedEffect(player,isSeeking,isPlaying) {
        while (isPlaying){
            if(!isSeeking){
                currentPosition = player.currentPosition.coerceAtLeast(0L)
            }
            delay(16L)
            }

    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically)
    ) {
        Button(
            onClick = {
                videoPickerLauncher.launch(
                    PickVisualMediaRequest(
                        mediaType = ActivityResultContracts.PickVisualMedia.VideoOnly
                    )
                )
            },
        ) {
            Text(text = "Pick Video")
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),

        ){
            ContentFrame(
                modifier = Modifier.fillMaxSize(),
                player = player,
            )
            androidx.compose.animation.AnimatedVisibility(
                visible = isPlayerUIVisible,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                PlayerUI(
                    isPlaying = isPlaying,
                    currentPosition = currentPosition,
                    duration = duration,
                    isSeeking = isSeeking,
                    isBuffering = isBuffering,
                    onSeekBarPositionChange = {
                        isSeeking = true
                        currentPosition = it
                    },
                    onSeekBarPositionFinished = {
                        isSeeking = false
                        player.seekTo(it)
                    },
                    onPlayPauseClick = {
                        when {
                            !isPlaying && player.playbackState == Player.STATE_ENDED -> {
                                player.seekTo(0)
                                player.play()
                            }

                            !isPlaying -> {
                                player.play()
                            }

                            isPlaying -> {
                                player.pause()
                            }
                        }
                    }
                )
            }
        }

    }
}

@Preview
@Composable
fun PlayerPreview() {
    CustomVideoPlayerTheme {
        MediaPickerScreen()
    }
}