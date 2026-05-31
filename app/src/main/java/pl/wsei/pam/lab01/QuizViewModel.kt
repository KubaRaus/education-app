package pl.wsei.pam.lab01

import androidx.lifecycle.ViewModel

class QuizViewModel : ViewModel() {
    var score = 0
    var currentQuestionIndex = 0

    private var isHardMode = false

    // Zestaw 1: 5 Łatwych pytań
    private val easyQuestions = listOf(
        Question("Ile to jest 2 + 2 * 2?", "6", "8", "6"),
        Question("Pierwiastek kwadratowy z 144?", "12", "14", "12"),
        Question("2 do potęgi 3 to:", "6", "8", "8"),
        Question("50% z liczby 80 to:", "40", "60", "40"),
        Question("Ile to jest 15 - 7 + 2?", "10", "6", "10")
    )

    // Zestaw 2: 5 Trudniejszych pytań
    private val hardQuestions = listOf(
        Question("Rozwiąż równanie: 2x - 4 = 10", "x = 7", "x = 6", "x = 7"),
        Question("Logarytm przy podstawie 2 z 8 wynosi:", "3", "4", "3"),
        Question("Pochodna funkcji f(x) = x^2 to:", "2x", "x", "2x"),
        Question("Sinus kąta 30 stopni wynosi:", "1/2", "1", "1/2"),
        Question("Pole trójkąta o podstawie 4 i wysokości 5 to:", "10", "20", "10")
    )

    private var activeQuestions = easyQuestions

    fun setDifficulty(isHard: Boolean) {
        if (currentQuestionIndex == 0 && score == 0) {
            isHardMode = isHard
            activeQuestions = if (isHardMode) hardQuestions else easyQuestions
        }
    }

    fun getCurrentQuestion(): Question? {
        return if (currentQuestionIndex < activeQuestions.size) activeQuestions[currentQuestionIndex] else null
    }

    fun checkAnswer(selectedAnswer: String): Boolean {
        val question = getCurrentQuestion() ?: return false

        if (selectedAnswer == question.correctAnswer) {
            score += 10
            currentQuestionIndex++
            return true
        }
        return false
    }

    data class Question(
        val text: String,
        val answer1: String,
        val answer2: String,
        val correctAnswer: String
    )
}