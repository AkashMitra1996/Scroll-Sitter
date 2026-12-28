package com.scrollsitter.app

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import androidx.room.Room
import com.scrollsitter.app.data.DayDatabase
import com.scrollsitter.app.data.DayRepository
import com.scrollsitter.app.data.SettingsStore

class ScrollsitterApp : Application() {
    val settings by lazy { SettingsStore(this) }
    val days by lazy {
        DayRepository(Room.databaseBuilder(this, DayDatabase::class.java, "scrollsitter.db").build().days(), settings)
    }

    override fun onCreate() {
        super.onCreate()
        val dateChanges = IntentFilter().apply {
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = days.refreshDate()
        }
        ContextCompat.registerReceiver(this, receiver, dateChanges, ContextCompat.RECEIVER_NOT_EXPORTED)
    }
}

val Context.app get() = applicationContext as ScrollsitterApp
