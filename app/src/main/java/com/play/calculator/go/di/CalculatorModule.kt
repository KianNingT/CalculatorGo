package com.play.calculator.go.di

import com.play.calculator.go.data.repository.CalculatorRepositoryImpl
import com.play.calculator.go.domain.repository.CalculatorRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CalculatorModule {

    @Binds
    @Singleton
    abstract fun bindCalculatorRepository(
        impl: CalculatorRepositoryImpl
    ): CalculatorRepository
}
