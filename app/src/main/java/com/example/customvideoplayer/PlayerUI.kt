package com.example.customvideoplayer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerUI(
    isPlaying : Boolean,
    currentPosition : Long,
    duration : Long,
    isSeeking : Boolean,
    isBuffering : Boolean,
    onSeekBarPositionChange : (Long) -> Unit,
    onSeekBarPositionFinished : (Long) -> Unit,
    onPlayPauseClick : () -> Unit,
    modifier : Modifier = Modifier,
){
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black,
                    )
                )
            )
        ,
        contentAlignment = Alignment.Center
    ){
        if(isBuffering){
            CircularProgressIndicator(
                strokeWidth = 2.dp,
                modifier = Modifier.size(200.dp)
            )
        }else {
            IconButton(
                onClick = onPlayPauseClick,
                modifier = Modifier.align(Alignment.Center)
            ) {
                Icon(
                    imageVector = if (isPlaying){
                        ImageVector.vectorResource(R.drawable.pause_24px)
                    }else{
                        ImageVector.vectorResource(R.drawable.play_arrow_24px)
                    } ,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth()
                    .align(Alignment.BottomCenter),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = formatDuration(currentPosition),
                    color = Color.White
                )
                Slider(
                    value = currentPosition.toFloat(),
                    onValueChange = {
                        onSeekBarPositionChange(it.toLong())
                    },
                    onValueChangeFinished = {
                        onSeekBarPositionFinished(currentPosition)
                    },
                    valueRange = 0f..duration.toFloat(),
                    thumb = {
                        Box(
                            modifier = Modifier.size(15.dp)
                                .shadow(4.dp, CircleShape)
                                .background(Color.White),
                        ) { }
                    },
                    track = {sliderState ->
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .height(4.dp)
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant
                                )
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth(
                                    fraction = sliderState.value / duration.toFloat()
                                )
                                    .fillMaxHeight()
                                    .background(
                                        MaterialTheme.colorScheme.primary
                                    )
                            ) { }
                        }
                    },
                    modifier = Modifier.weight(1f)

                )
                Text(
                    text = formatDuration(duration),
                    color = Color.White
                )
            }
        }
    }
}