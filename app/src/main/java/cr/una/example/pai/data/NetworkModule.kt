package cr.una.example.pai.data

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @Named("realGson")
    fun provideGson(): Gson = GsonBuilder().create()

    @Provides
    @Singleton
    @Named("realOkHttp")
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder().build()

    @Provides
    @Singleton
    @Named("realRetrofit")
    fun provideRetrofit(
        @Named("realGson") gson: Gson,
        @Named("realOkHttp") okHttpClient: OkHttpClient
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://example.com/") // <-- cámbialo cuando tengas backend real
            .addConverterFactory(GsonConverterFactory.create(gson))
            .client(okHttpClient)
            .build()

    // Nota: este binding queda calificado como "real" para no chocar con el mock
    @Provides
    @Singleton
    @Named("real")
    fun provideRealApiService(@Named("realRetrofit") retrofit: Retrofit): ApiService =
        retrofit.create(ApiService::class.java)
}
