package pl.wsei.pam.lab01

import androidx.lifecycle.ViewModel

enum class StepType { THEORY, EXAMPLE, QUIZ, SUMMARY }

data class LessonStep(
    val type: StepType,
    val title: String,
    val content: String,
    val answer1: String? = null,
    val answer2: String? = null,
    val correctAnswer: String? = null
)

class QuizViewModel : ViewModel() {

    var currentStepIndex = 0

    // --- LEKCJA 1: DODAWANIE ---
    private val additionSteps = listOf(
        LessonStep(StepType.THEORY, "Dodawanie", "Dodawanie to łączenie dwóch lub więcej liczb w jedną sumę. Znak dodawania to '+'."),
        LessonStep(StepType.QUIZ, "Sprawdź się", "Ile to jest 15 + 7?", "22", "21", "22"),
        LessonStep(StepType.QUIZ, "Trudniejsze", "Ile to jest 120 + 45?", "155", "165", "165"),
        LessonStep(StepType.SUMMARY, "Koniec!", "Świetnie! Znasz już podstawy dodawania.")
    )

    // --- LEKCJA 2: ODEJMOWANIE ---
    private val subtractionSteps = listOf(
        LessonStep(StepType.THEORY, "Odejmowanie", "Odejmowanie to działanie odwrotne do dodawania. Pozwala obliczyć różnicę między liczbami."),
        LessonStep(StepType.QUIZ, "Sprawdź się", "Ile to jest 20 - 8?", "12", "14", "12"),
        LessonStep(StepType.QUIZ, "Trudniejsze", "Ile to jest 100 - 37?", "63", "73", "63"),
        LessonStep(StepType.SUMMARY, "Koniec!", "Super! Odejmowanie nie ma przed Tobą tajemnic.")
    )

    // --- LEKCJA 3: MNOŻENIE ---
    private val multiplicationSteps = listOf(
        LessonStep(StepType.THEORY, "Mnożenie", "Mnożenie to wielokrotne dodawanie tej samej liczby. Na przykład 3 * 4 to to samo co 4 + 4 + 4."),
        LessonStep(StepType.EXAMPLE, "Zasada", "Kolejność w mnożeniu nie ma znaczenia! 2 * 5 to dokładnie to samo co 5 * 2 (wynik to 10)."),
        LessonStep(StepType.QUIZ, "Sprawdź się", "Ile to jest 6 * 7?", "42", "48", "42"),
        LessonStep(StepType.SUMMARY, "Koniec!", "Brawo! Mnożenie opanowane.")
    )

    // --- LEKCJA 4: DZIELENIE ---
    private val divisionSteps = listOf(
        LessonStep(StepType.THEORY, "Dzielenie", "Dzielenie pozwala sprawdzić, ile razy jedna liczba mieści się w drugiej. Pamiętaj: NIE WOLNO DZIELIĆ PRZEZ ZERO!"),
        LessonStep(StepType.QUIZ, "Sprawdź się", "Ile to jest 24 / 4?", "6", "8", "6"),
        LessonStep(StepType.QUIZ, "Trudniejsze", "Ile to jest 81 / 9?", "9", "7", "9"),
        LessonStep(StepType.SUMMARY, "Koniec!", "Doskonale! Rozumiesz już dzielenie.")
    )

    private var activeLessonSteps = additionSteps

    // Ustawienie odpowiedniej listy na podstawie wybranego tematu z ustawień
    fun setTopic(topic: String) {
        activeLessonSteps = when (topic) {
            "ADDITION" -> additionSteps
            "SUBTRACTION" -> subtractionSteps
            "MULTIPLICATION" -> multiplicationSteps
            "DIVISION" -> divisionSteps
            else -> additionSteps
        }
    }

    fun loadSavedStep(savedStep: Int) {
        currentStepIndex = if (savedStep < activeLessonSteps.size) savedStep else activeLessonSteps.size - 1
        if (currentStepIndex < 0) currentStepIndex = 0
    }

    fun getCurrentStep(): LessonStep {
        return activeLessonSteps[currentStepIndex]
    }

    fun getProgressPercent(): Int {
        return ((currentStepIndex + 1).toFloat() / activeLessonSteps.size * 100).toInt()
    }

    fun nextStep() {
        if (currentStepIndex < activeLessonSteps.size - 1) {
            currentStepIndex++
        }
    }

    fun checkAnswer(selectedAnswer: String): Boolean {
        val step = getCurrentStep()
        if (step.type == StepType.QUIZ && selectedAnswer == step.correctAnswer) {
            nextStep()
            return true
        }
        return false
    }

    fun resetLesson() {
        currentStepIndex = 0
    }
}