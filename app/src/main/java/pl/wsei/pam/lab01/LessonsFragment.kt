package pl.wsei.pam.lab01

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider

class LessonsFragment : Fragment() {

    private lateinit var viewModel: QuizViewModel

    private lateinit var tvScore: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var btnAnswer1: Button
    private lateinit var btnAnswer2: Button

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_lessons, container, false)

        viewModel = ViewModelProvider(this)[QuizViewModel::class.java]

        val prefs = requireActivity().getSharedPreferences("MathAppPrefs", Context.MODE_PRIVATE)
        val isHard = prefs.getBoolean("KEY_DIFFICULTY_HARD", false)
        viewModel.setDifficulty(isHard)

        tvScore = view.findViewById(R.id.tv_score)
        tvQuestion = view.findViewById(R.id.tv_question)
        btnAnswer1 = view.findViewById(R.id.btn_answer_1)
        btnAnswer2 = view.findViewById(R.id.btn_answer_2)

        setupListeners()
        updateUI()

        return view
    }

    private fun setupListeners() {
        btnAnswer1.setOnClickListener { handleAnswer(btnAnswer1.text.toString(), btnAnswer1) }
        btnAnswer2.setOnClickListener { handleAnswer(btnAnswer2.text.toString(), btnAnswer2) }
    }

    private fun handleAnswer(selectedAnswer: String, clickedButton: Button) {
        val isCorrect = viewModel.checkAnswer(selectedAnswer)

        if (isCorrect) {
            Toast.makeText(requireContext(), "Dobrze! +10 pkt", Toast.LENGTH_SHORT).show()
            updateUI()
        } else {
            Toast.makeText(requireContext(), "Błąd, spróbuj ponownie", Toast.LENGTH_SHORT).show()
            val shakeAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.shake)
            clickedButton.startAnimation(shakeAnimation)
        }
    }

    private fun updateUI() {
        val question = viewModel.getCurrentQuestion()
        tvScore.text = "Punkty: ${viewModel.score}"

        if (question != null) {
            tvQuestion.text = question.text
            btnAnswer1.text = question.answer1
            btnAnswer2.text = question.answer2

            btnAnswer1.visibility = View.VISIBLE
            btnAnswer2.visibility = View.VISIBLE
        } else {
            val prefs = requireActivity().getSharedPreferences("MathAppPrefs", Context.MODE_PRIVATE)
            val highScore = prefs.getInt("HIGH_SCORE", 0)

            if (viewModel.score > highScore) {
                prefs.edit().putInt("HIGH_SCORE", viewModel.score).apply()
                tvQuestion.text = "Koniec lekcji!\nNowy rekord: ${viewModel.score} pkt!"

                // --- WYSYŁANIE POWIADOMIENIA (Jeśli włączone w ustawieniach) ---
                if (prefs.getBoolean("KEY_NOTIFICATIONS", true)) {
                    sendHighScoreNotification(viewModel.score)
                }
            } else {
                tvQuestion.text = "Koniec lekcji!\nTwój wynik: ${viewModel.score}\nNajlepszy wynik: $highScore"
            }

            btnAnswer1.visibility = View.GONE
            btnAnswer2.visibility = View.GONE
        }
    }

    // Funkcja generująca powiadomienie systemowe (Wymóg 10% z projektu)
    private fun sendHighScoreNotification(newScore: Int) {
        val notificationManager = requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "math_app_channel"

        // Od Androida 8.0 (Oreo) powiadomienia wymagają utworzenia "Kanału"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Osiągnięcia", NotificationManager.IMPORTANCE_DEFAULT)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(requireContext(), channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Domyślna ikona Androida
            .setContentTitle("Nowy Rekord w MathMaster!")
            .setContentText("Gratulacje! Twój nowy rekord to $newScore punktów.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            notificationManager.notify(1, notification)
        } catch (e: SecurityException) {
            // Bezpiecznik na wypadek braku uprawnień w najnowszych Androidach
        }
    }
}