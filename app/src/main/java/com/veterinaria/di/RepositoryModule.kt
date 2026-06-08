package com.veterinaria.vetapp.di


import com.veterinaria.data.repository.MascotaRepositoryImpl
import com.veterinaria.domain.repository.MascotaRepository
import com.veterinaria.vetapp.domain.repository.ServicioRepository
import com.veterinaria.vetapp.data.repository.ServicioRepositoryImpl
import com.veterinaria.vetapp.data.repository.*
import com.veterinaria.vetapp.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(impl: OrderRepositoryImpl): OrderRepository

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindTicketRepository(impl: TicketRepositoryImpl): TicketRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(userRepositoryImpl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindServicioRepository(servicioRepositoryImpl: ServicioRepositoryImpl): ServicioRepository

    @Binds @Singleton
    abstract fun bindMascotaRepository(impl: MascotaRepositoryImpl): MascotaRepository
}