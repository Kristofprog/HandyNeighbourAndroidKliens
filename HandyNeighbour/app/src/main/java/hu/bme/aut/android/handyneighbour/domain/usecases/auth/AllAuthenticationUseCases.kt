package hu.bme.aut.android.handyneighbour.domain.usecases.auth

data class AllAuthenticationUseCases(
    val authenticate: AuthenticateUseCase,
    val signUp: SignUpUseCase,
    val signOut: SignOutUseCase
)