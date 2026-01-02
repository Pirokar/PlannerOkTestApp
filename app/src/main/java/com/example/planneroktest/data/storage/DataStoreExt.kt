package com.example.planneroktest.data.storage

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.appDataStore by preferencesDataStore(name = "plannerok_test_app")
