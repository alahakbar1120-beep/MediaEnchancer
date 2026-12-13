package com.mediaenchancer

import android.app.Application
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

val Application.dataStore by preferencesDataStore(name = "settings")

class MediaEnchancerApp : Application()