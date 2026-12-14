package com.lucky_lotto.data.repo.di

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import com.lucky_lotto.data.repo.AnalyticsRepositoryImpl
import com.lucky_lotto.data.repo.LottoRepositoryImpl
import com.lucky_lotto.data.repo.RemoteConfigRepositoryImpl
import com.lucky_lotto.data.repo.StoreRepositoryImpl
import com.lucky_lotto.data.repo.UserRepositoryImpl
import com.lucky_lotto.domain.repository.AnalyticsRepository
import com.lucky_lotto.domain.repository.LottoRepository
import com.lucky_lotto.domain.repository.RemoteConfigRepository
import com.lucky_lotto.domain.repository.StoreRepository
import com.lucky_lotto.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {
    @Binds fun bindLottoRepository(impl: LottoRepositoryImpl): LottoRepository
    @Binds fun bindUserRepository(impl: UserRepositoryImpl): UserRepository
    @Binds fun bindRemoteConfigRepository(impl: RemoteConfigRepositoryImpl): RemoteConfigRepository
    @Binds fun bindStoreRepository(impl: StoreRepositoryImpl): StoreRepository
    @Binds fun bindAnalyticsRepository(impl: AnalyticsRepositoryImpl): AnalyticsRepository

    companion object {
        @Provides
        @Singleton
        fun provideFirebaseAnalytics(@ApplicationContext context: Context): FirebaseAnalytics =
            FirebaseAnalytics.getInstance(context)
    }
}
