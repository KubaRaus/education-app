package pl.wsei.pam.lab01

import androidx.lifecycle.ViewModel

class QuizViewModel : ViewModel() {
    var score = 0
    var currentQuestionIndex = 0

    // Zmienna trzymająca informację o tym, czy wybraliśmy trudny tryb
    private var isHardMode = false

    // Zestaw 1: Łatwe pytania
    private val easyQuestions = listOf(
        Question("Ile to jest 2 + 2 * 2?", "6", "8", "6"),
        Question("Pierwiastek kwadratowy z 144?", "12", "14", "12"),
        Question("2 do potęgi 3 to:", "6", "8", "8")
    )

    // Zestaw 2: Trudniejsze pytania
    private val hardQuestions = listOf(
        Question("Rozwiąż równanie: 2x - 4 = 10", "x = 7", "x = 6", "x = 7"),
        Question("Logarytm przy podstawie 2 z 8 wynosi:", "3", "4", "3"),
        Question("Pochodna funkcji f(x) = x^2 to:", "2x", "x", "2x")
    )

    // Zmienna przechowująca aktualnie wybraną listę (domyślnie łatwe)
    private var activeQuestions = easyQuestions

    // Funkcja do ustawiania poziomu trudności z fragmentu
    fun setDifficulty(isHard: Boolean) {
        // Ustawiamy poziom tylko na początku quizu, żeby rotacja ekranu go nie zresetowała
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