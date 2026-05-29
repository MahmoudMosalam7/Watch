package com.example.customvideoplayer

import android.annotation.SuppressLint

@SuppressLint("DefaultLocale")
fun formatDuration(millis : Long):String{
    val totalSecond = millis/1000
    val hours = totalSecond/3600
    val minutes = (totalSecond%3600)/60
    val seconds = totalSecond%60
    return if(hours > 0){
        String.format("%02d:%02d:%02d",hours,minutes,seconds)
    }else{
        String.format("%02d:%02d",minutes,seconds)
    }

}