package com.example.planneroktest.data.storage

import com.example.planneroktest.data.model.UserProfile

interface ProfileCache {
    suspend fun get(): UserProfile?
    suspend fun save(profile: UserProfile)
    suspend fun clear()
}
