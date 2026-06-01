package cr.una.example.pai.data

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MockNetworkModule {

    @Provides
    @Singleton
    @Named("mock")
    fun provideApiService(@Named("mockRetrofit") retrofit: Retrofit): ApiService = retrofit.create(ApiService::class.java)
}
