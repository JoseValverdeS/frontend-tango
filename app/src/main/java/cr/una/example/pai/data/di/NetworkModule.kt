package cr.una.example.pai.data.di

import cr.una.example.pai.data.remote.LocalDateTimeAdapter
import cr.una.example.pai.data.remote.TaskService
import cr.una.example.pai.data.remote.auth.AuthInterceptor
import cr.una.example.pai.data.remote.auth.AuthService
import cr.una.example.pai.data.remote.auth.TokenAuthenticator
import cr.una.example.pai.data.remote.security.RoleService
import cr.una.example.pai.data.remote.user.UserService
import cr.una.example.pai.data.remote.SubjectService
import cr.una.example.pai.data.remote.PeriodService
import cr.una.example.pai.data.remote.AIService
import cr.una.example.pai.data.remote.StudyBlockService
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @Named("BASE_URL")
    fun provideBaseUrl(): String = "https://backend-tango.onrender.com/api/v1/"

    @Provides
    @Singleton
    @Named("AUTH_BASE_URL")
    fun provideAuthBaseUrl(): String = "https://backend-tango.onrender.com/api/v1/"

    @Provides
    @Singleton
    @Named("mockGson")
    fun provideGson(): Gson = GsonBuilder()
        .registerTypeAdapter(LocalDateTime::class.java, LocalDateTimeAdapter())
        .create()

    // Cliente para autenticación (login/refresh): SIN authenticator ni interceptor personalizado
    @Provides
    @Singleton
    @Named("authOkHttp")
    fun provideAuthOkHttp(): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .build()

    // Cliente general: con interceptor de Authorization y authenticator para refresh en 401
    @Provides
    @Singleton
    @Named("mockOkHttp")
    fun provideOkHttp(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .build()

    @Provides
    @Singleton
    @Named("mockRetrofit")
    fun provideRetrofit(
        @Named("BASE_URL") baseUrl: String,
        @Named("mockGson") gson: Gson,
        @Named("mockOkHttp") client: OkHttpClient
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    @Named("authRetrofit")
    fun provideAuthRetrofit(
        @Named("AUTH_BASE_URL") baseUrl: String,
        @Named("mockGson") gson: Gson,
        @Named("authOkHttp") client: OkHttpClient
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    fun provideTaskService(@Named("mockRetrofit") retrofit: Retrofit): TaskService =
        retrofit.create(TaskService::class.java)

    @Provides
    @Singleton
    fun provideSubjectService(@Named("mockRetrofit") retrofit: Retrofit): SubjectService =
        retrofit.create(SubjectService::class.java)

    @Provides
    @Singleton
    fun providePeriodService(@Named("mockRetrofit") retrofit: Retrofit): PeriodService =
        retrofit.create(PeriodService::class.java)

    @Provides
    @Singleton
    fun provideAIService(@Named("mockRetrofit") retrofit: Retrofit): AIService =
        retrofit.create(AIService::class.java)

    @Provides
    @Singleton
    fun provideAuthService(@Named("authRetrofit") retrofit: Retrofit): AuthService =
        retrofit.create(AuthService::class.java)

    @Provides
    @Singleton
    fun provideRoleService(@Named("mockRetrofit") retrofit: Retrofit): RoleService =
        retrofit.create(RoleService::class.java)

    @Provides
    @Singleton
    fun provideUserService(@Named("mockRetrofit") retrofit: Retrofit): UserService =
        retrofit.create(UserService::class.java)

    @Provides
    @Singleton
    fun provideStudyBlockService(@Named("mockRetrofit") retrofit: Retrofit): StudyBlockService =
        retrofit.create(StudyBlockService::class.java)

}