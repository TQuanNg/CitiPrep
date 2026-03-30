package com.wesleyng.citizenapp.domain.usecase.writing

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ValidateWritingAnswerUseCaseTest {

    private lateinit var useCase: ValidateWritingAnswerUseCase

    @Before
    fun setup() {
        useCase = ValidateWritingAnswerUseCase()
    }

    @Test
    fun `exact match returns perfect score`() {
        // Given
        val userAnswer = "George Washington"
        val correctAnswer = "George Washington"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertTrue(result.isCorrect)
        assertEquals(1.0, result.similarityScore, 0.01)
        assertEquals("Perfect!", result.feedback)
    }

    @Test
    fun `case insensitive match is correct`() {
        // Given
        val userAnswer = "george washington"
        val correctAnswer = "George Washington"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertTrue(result.isCorrect)
        assertEquals(1.0, result.similarityScore, 0.01)
    }

    @Test
    fun `punctuation differences are ignored`() {
        // Given
        val userAnswer = "George Washington."
        val correctAnswer = "George Washington"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertTrue(result.isCorrect)
        assertEquals(1.0, result.similarityScore, 0.01)
    }

    @Test
    fun `extra spaces are normalized`() {
        // Given
        val userAnswer = "George  Washington"
        val correctAnswer = "George Washington"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertTrue(result.isCorrect)
        assertEquals(1.0, result.similarityScore, 0.01)
    }

    @Test
    fun `leading and trailing spaces are trimmed`() {
        // Given
        val userAnswer = "  George Washington  "
        val correctAnswer = "George Washington"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertTrue(result.isCorrect)
        assertEquals(1.0, result.similarityScore, 0.01)
    }

    @Test
    fun `minor typo has high similarity but might not be correct`() {
        // Given
        val userAnswer = "George Washingtn"  // Missing 'o'
        val correctAnswer = "George Washington"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        // Similarity should be high (>0.9) so it's marked correct
        assertTrue(result.similarityScore > 0.85)
    }

    @Test
    fun `major differences return low similarity`() {
        // Given
        val userAnswer = "Abraham Lincoln"
        val correctAnswer = "George Washington"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertFalse(result.isCorrect)
        assertTrue(result.similarityScore < 0.5)
    }

    @Test
    fun `empty answer is incorrect`() {
        // Given
        val userAnswer = ""
        val correctAnswer = "George Washington"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertFalse(result.isCorrect)
        assertEquals(0.0, result.similarityScore, 0.01)
        assertEquals("Answer is empty", result.feedback)
    }

    @Test
    fun `blank answer is incorrect`() {
        // Given
        val userAnswer = "   "
        val correctAnswer = "George Washington"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertFalse(result.isCorrect)
        assertEquals(0.0, result.similarityScore, 0.01)
        assertEquals("Answer is empty", result.feedback)
    }

    @Test
    fun `partial answer has medium similarity`() {
        // Given
        val userAnswer = "George"
        val correctAnswer = "George Washington"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertFalse(result.isCorrect)
        assertTrue(result.similarityScore > 0.3)
        assertTrue(result.similarityScore < 0.9)
    }

    @Test
    fun `number validation works correctly`() {
        // Given
        val userAnswer = "27"
        val correctAnswer = "27"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertTrue(result.isCorrect)
        assertEquals(1.0, result.similarityScore, 0.01)
    }

    @Test
    fun `validates multi-word answers`() {
        // Given
        val userAnswer = "Freedom of speech"
        val correctAnswer = "Freedom of speech"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertTrue(result.isCorrect)
        assertEquals(1.0, result.similarityScore, 0.01)
    }

    @Test
    fun `validates answers with special characters`() {
        // Given
        val userAnswer = "U.S. citizens"
        val correctAnswer = "U.S. citizens"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertTrue(result.isCorrect)
        assertEquals(1.0, result.similarityScore, 0.01)
    }

    @Test
    fun `word order differences affect similarity`() {
        // Given
        val userAnswer = "Washington George"
        val correctAnswer = "George Washington"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        // Should have lower similarity due to word order
        assertFalse(result.isCorrect)
        assertTrue(result.similarityScore < 1.0)
    }

    @Test
    fun `feedback for high similarity`() {
        // Given - assuming 95% similarity
        val userAnswer = "George Washingto"
        val correctAnswer = "George Washington"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertTrue(result.similarityScore >= 0.9 || result.feedback == "Excellent!")
    }

    @Test
    fun `feedback for medium similarity`() {
        // Given - assuming 70-89% similarity
        val userAnswer = "Georg Washington"
        val correctAnswer = "George Washington"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertTrue(result.similarityScore >= 0.5)
    }

    @Test
    fun `validates long text answers`() {
        // Given
        val userAnswer = "We the People of the United States"
        val correctAnswer = "We the People of the United States"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        assertTrue(result.isCorrect)
        assertEquals(1.0, result.similarityScore, 0.01)
    }

    @Test
    fun `handles accented characters`() {
        // Given
        val userAnswer = "José"
        val correctAnswer = "Jose"

        // When
        val result = useCase(userAnswer, correctAnswer)

        // Then
        // Depending on implementation, should handle accents gracefully
        assertTrue(result.similarityScore > 0.7)
    }
}

