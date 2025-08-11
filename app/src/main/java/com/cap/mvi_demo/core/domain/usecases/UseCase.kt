package com.cap.mvi_demo.core.domain.usecases

/**
 * Base use case interface following Clean Architecture principles
 * All use cases should implement this interface for consistency
 */
interface UseCase<in Params, out Result> {
    suspend fun execute(params: Params): kotlin.Result<Result>
}

/**
 * Use case for operations that don't require parameters
 */
interface NoParamsUseCase<out Result> : UseCase<Unit, Result> {
    suspend fun execute(): kotlin.Result<Result>

    override suspend fun execute(params: Unit): kotlin.Result<Result> = execute()
}

/**
 * Alias for NoParamsUseCase to maintain compatibility
 */
typealias NoInputUseCase<Result> = NoParamsUseCase<Result>
