package pl.wsei.pam.lab01

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment

class SettingsFragment : Fragment() {

    private lateinit var rgTopic: RadioGroup
    private lateinit var rbAdd: RadioButton
    private lateinit var rbSub: RadioButton
    private lateinit var rbMul: RadioButton
    private lateinit var rbDiv: RadioButton
    private lateinit var switchNotifications: SwitchCompat
    private lateinit var switchDarkMode: SwitchCompat

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        rgTopic = view.findViewById(R.id.rg_topic)
        rbAdd = view.findViewById(R.id.rb_add)
        rbSub = view.findViewById(R.id.rb_sub)
        rbMul = view.findViewById(R.id.rb_mul)
        rbDiv = view.findViewById(R.id.rb_div)
        switchNotifications = view.findViewById(R.id.switch_notifications)
        switchDarkMode = view.findViewById(R.id.switch_dark_mode)

        loadSettings()
        setupListeners()

        return view
    }

    private fun loadSettings() {
        val prefs = requireActivity().getSharedPreferences("MathAppPrefs", Context.MODE_PRIVATE)

        // Zamiast booleana, wczytujemy zapisaną nazwę tematu (domyślnie ADDITION)
        val savedTopic = prefs.getString("KEY_LESSON_TOPIC", "ADDITION")
        when (savedTopic) {
            "ADDITION" -> rbAdd.isChecked = true
            "SUBTRACTION" -> rbSub.isChecked = true
            "MULTIPLICATION" -> rbMul.isChecked = true
            "DIVISION" -> rbDiv.isChecked = true
        }

        switchNotifications.isChecked = prefs.getBoolean("KEY_NOTIFICATIONS", true)
        switchDarkMode.isChecked = prefs.getBoolean("KEY_DARK_MODE", false)
    }

    private fun setupListeners() {
        val prefs = requireActivity().getSharedPreferences("MathAppPrefs", Context.MODE_PRIVATE)

        rgTopic.setOnCheckedChangeListener { _, checkedId ->
            val newTopic = when (checkedId) {
                R.id.rb_add -> "ADDITION"
                R.id.rb_sub -> "SUBTRACTION"
                R.id.rb_mul -> "MULTIPLICATION"
                R.id.rb_div -> "DIVISION"
                else -> "ADDITION"
            }

            // Zapisujemy nowy temat i resetujemy postęp
            prefs.edit().putString("KEY_LESSON_TOPIC", newTopic).apply()
            prefs.edit().putInt("SAVED_LESSON_STEP", 0).apply()

            Toast.makeText(requireContext(), "Zmieniono temat! Lekcja zresetowana.", Toast.LENGTH_SHORT).show()
        }

        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("KEY_NOTIFICATIONS", isChecked).apply()
        }

        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("KEY_DARK_MODE", isChecked).apply()
            if (isChecked) AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            else AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
}