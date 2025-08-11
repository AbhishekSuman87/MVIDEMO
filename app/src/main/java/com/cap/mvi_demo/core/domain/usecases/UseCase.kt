/**
 * Base use case interface following Single Responsibility Principle
 * Generic interface for all business logic operations
 */
package com.cap.mvi_demo.core.domain.usecases

/**
 * Generic use case interface for type-safe business operations
 */
interface UseCase<in Input, out Output> {
    suspend fun execute(input: Input): Result<Output>
}

/**
 * Use case for operations without input parameters
 */
interface NoInputUseCase<out Output> {
    suspend fun execute(): Result<Output>
}
