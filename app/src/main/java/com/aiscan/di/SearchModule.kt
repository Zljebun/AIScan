package com.aiscan.di

import com.aiscan.BuildConfig
import com.aiscan.data.api.PimEyesApiClient
import com.aiscan.data.api.SerpApiClient
import com.aiscan.data.search.FallbackSearchChain
import com.aiscan.data.search.PimEyesSearchService
import com.aiscan.data.search.PlaceholderSearchService
import com.aiscan.data.search.SerpApiSearchService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SearchModule {

    @Provides
    @Singleton
    fun provideSerpApiClient(retrofit: Retrofit): SerpApiClient =
        retrofit.create(SerpApiClient::class.java)

    @Provides
    @Singleton
    fun providePimEyesApiClient(okHttpClient: OkHttpClient): PimEyesApiClient {
        return Retrofit.Builder()
            .baseUrl("https://pimeyes.com/api/")
            .client(okHttpClient)
            .build()
            .create(PimEyesApiClient::class.java)
    }

    @Provides
    @Singleton
    fun provideSerpApiSearchService(
        serpApiClient: SerpApiClient,
        okHttpClient: OkHttpClient
    ): SerpApiSearchService = SerpApiSearchService(
        serpApiClient = serpApiClient,
        okHttpClient = okHttpClient,
        apiKey = BuildConfig.SERP_API_KEY
    )

    @Provides
    @Singleton
    fun providePimEyesSearchService(
        pimEyesApiClient: PimEyesApiClient
    ): PimEyesSearchService = PimEyesSearchService(
        pimEyesApiClient = pimEyesApiClient,
        apiKey = BuildConfig.PIMEYES_API_KEY
    )

    @Provides
    @Singleton
    fun provideFallbackSearchChain(
        serpApi: SerpApiSearchService,
        pimEyes: PimEyesSearchService,
        placeholder: PlaceholderSearchService
    ): FallbackSearchChain = FallbackSearchChain(
        listOf(serpApi, pimEyes, placeholder)
    )
}
