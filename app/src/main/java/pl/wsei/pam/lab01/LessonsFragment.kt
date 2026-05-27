package pl.wsei.pam.lab01

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider

class LessonsFragment : Fragment() {

    private lateinit var viewModel: QuizViewModel

    // Zmienne dla widoków
    private lateinit var tvScore: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var btnAnswer1: Button
    private lateinit var btnAnswer2: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Ładujemy nasz plik XML
        val view = inflater.inflate(R.layout.fragment_lessons, container, false)

        // Inicjalizujemy ViewModel (to on trzyma stan przy obrocie ekranu)
        viewModel = ViewModelProvider(this)[QuizViewModel::class.java]

        // Przypinamy widoki z XML
        tvScore = view.findViewById(R.id.tv_score)
        tvQuestion = view.findViewById(R.id.tv_question)
        btnAnswer1 = view.findViewById(R.id.btn_answer_1)
        btnAnswer2 = view.findViewById(R.id.btn_answer_2)

        setupListeners()
        updateUI()

        return view
    }

    private fun setupListeners() {
        btnAnswer1.setOnClickListener { handleAnswer(btnAnswer1.text.toString()) }
        btnAnswer2.setOnClickListener { handleAnswer(btnAnswer2.text.toString()) }
    }

    private fun handleAnswer(selectedAnswer: String) {
        val isCorrect = viewModel.checkAnswer(selectedAnswer)

        if (isCorrect) {
            Toast.makeText(requireContext(), "Dobrze! +10 pkt", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "Błąd, spróbuj ponownie", Toast.LENGTH_SHORT).show()
        }
        updateUI()
    }

    private fun updateUI() {
        val question = viewModel.getCurrentQuestion()
        tvScore.text = "Punkty: ${viewModel.score}"

        if (question != null) {
            // Wyświetlamy kolejne pytanie
            tvQuestion.text = question.text
            btnAnswer1.text = question.answer1
            btnAnswer2.text = question.answer2
        } else {
            // Koniec quizu - ZAPISYWANIE DANYCH LOKALNYCH (Wymóg 15%)
            // Otwieramy plik ustawień aplikacji
            val prefs = requireActivity().getSharedPreferences("MathAppPrefs", Context.MODE_PRIVATE)

            // Pobieramy stary najlepszy wynik (domyślnie 0)
            val highScore = prefs.getInt("HIGH_SCORE", 0)

            if (viewModel.score > highScore) {
                // Pobito rekord! Zapisujemy nowy wynik do pamięci telefonu
                prefs.edit().putInt("HIGH_SCORE", viewModel.score).apply()
                tvQuestion.text = "Koniec lekcji!\nNowy rekord: ${viewModel.score} pkt!"
            } else {
                // Nie pobito rekordu
                tvQuestion.text = "Koniec lekcji!\nTwój wynik: ${viewModel.score}\nNajlepszy wynik: $highScore"
            }

            // Ukrywamy przyciski po zakończeniu pytań
            btnAnswer1.visibility = View.GONE
            btnAnswer2.visibility = View.GONE
        }
    }
}