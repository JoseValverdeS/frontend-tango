package cr.una.example.pai.data.di

import cr.una.example.pai.data.repository.RemoteAuthRepository
import cr.una.example.pai.data.repository.RemoteSubjectRepository
import cr.una.example.pai.data.repository.RemoteTaskRepository
import cr.una.example.pai.data.repository.RemoteUserRepository
import cr.una.example.pai.data.repository.RemoteAIRepository
import cr.una.example.pai.data.repository.RemoteStudyBlockRepository
import cr.una.example.pai.domain.repository.TaskRepository
import cr.una.example.pai.domain.repository.AuthRepository
import cr.una.example.pai.domain.repository.SubjectRepository
import cr.una.example.pai.domain.repository.UserRepository
import cr.una.example.pai.domain.repository.AIRepository
import cr.una.example.pai.domain.repository.StudyBlockRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: RemoteAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindTaskRepository(impl: RemoteTaskRepository): TaskRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: RemoteUserRepository): UserRepository

    @Binds
    @Singleton
    abstract fun bindSubjectRepository(impl: RemoteSubjectRepository): SubjectRepository

    @Binds
    @Singleton
    abstract fun bindAIRepository(impl: RemoteAIRepository): AIRepository

    @Binds
    @Singleton
    abstract fun bindStudyBlockRepository(impl: RemoteStudyBlockRepository): StudyBlockRepository

}
