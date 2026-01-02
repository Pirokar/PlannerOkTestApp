package com.example.planneroktest.di

import com.example.planneroktest.data.chat.ChatRepository
import com.example.planneroktest.data.chat.InMemoryChatRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ChatModule {

    @Binds
    @Singleton
    abstract fun bindChatRepository(impl: InMemoryChatRepository): ChatRepository
}
