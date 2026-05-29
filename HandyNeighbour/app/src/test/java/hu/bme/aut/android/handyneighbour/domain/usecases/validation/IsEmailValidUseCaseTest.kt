package hu.bme.aut.android.handyneighbour.domain.usecases.validation

import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test

class IsEmailValidUseCaseTest {

    private lateinit var isEmailValid: IsEmailValidUseCase

    @Before
    fun setUp() {
        isEmailValid = IsEmailValidUseCase()
    }

    @Test
    fun `Valid email igazat kell adjon`() {
        assertThat(isEmailValid("test@example.com")).isTrue()
        assertThat(isEmailValid("user.name@domain.hu")).isTrue()
    }

    @Test
    fun `Invalid email hamisat kell adjon`() {
        assertThat(isEmailValid("testexample.com")).isFalse()
        assertThat(isEmailValid("test@example")).isFalse()
        assertThat(isEmailValid("")).isFalse()
        assertThat(isEmailValid("   ")).isFalse()
    }
}
