package pl.wsei.pam.lab01

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment

class SettingsFragment : Fragment() {

    private lateinit var rgDifficulty: RadioGroup
    private lateinit var rbEasy: RadioButton
    private lateinit var rbHard: RadioButton
    private lateinit var switchNotifications: SwitchCompat

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Ładujemy przygotowany układ XML
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        // Wiążemy elementy interfejsu
        rgDifficulty = view.findViewById(R.id.rg_difficulty)
        rbEasy = view.findViewById(R.id.rb_easy)
        rbHard = view.findViewById(R.id.rb_hard)
        switchNotifications = view.findViewById(R.id.switch_notifications)

        // Wczytujemy zapisany wcześniej stan z pamięci urządzenia
        loadSettings()

        // Definiujemy akcje na zmianę opcji przez użytkownika
        setupListeners()

        return view
    }

    private fun loadSettings() {
        val prefs = requireActivity().getSharedPreferences("MathAppPrefs", Context.MODE_PRIVATE)

        // Pobieramy poziom trudności (domyślnie false -> Łatwy)
        val isHard = prefs.getBoolean("KEY_DIFFICULTY_HARD", false)
        if (isHard) {
            rbHard.isChecked = true
        } else {
            rbEasy.isChecked = true
        }

        // Pobieramy stan powiadomień (domyślnie true -> Włączone)
        val notificationsEnabled = prefs.getBoolean("KEY_NOTIFICATIONS", true)
        switchNotifications.isChecked = notificationsEnabled
    }

    private fun setupListeners() {
        val prefs = requireActivity().getSharedPreferences("MathAppPrefs", Context.MODE_PRIVATE)

        // Słuchacz zmian dla wyboru poziomu trudności
        rgDifficulty.setOnCheckedChangeListener { _, checkedId ->
            val isHard = checkedId == R.id.rb_hard
            prefs.edit().putBoolean("KEY_DIFFICULTY_HARD", isHard).apply()

            val levelText = if (isHard) "Trudny" else "Łatwy"
            Toast.makeText(requireContext(), "Poziom trudności: $levelText", Toast.LENGTH_SHORT).show()
        }

        // Słuchacz zmian dla przełącznika powiadomień
        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("KEY_NOTIFICATIONS", isChecked).apply()

            val statusText = if (isChecked) "włączone" else "wyłączone"
            Toast.makeText(requireContext(), "Przypomnienia zostały $statusText", Toast.LENGTH_SHORT).show()
        }
    }
}