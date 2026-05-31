package pl.wsei.pam.lab01

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import kotlin.math.sqrt

class LessonsFragment : Fragment(), SensorEventListener {

    private lateinit var viewModel: QuizViewModel

    private lateinit var tvStepTitle: TextView
    private lateinit var tvContent: TextView
    private lateinit var btnAnswer1: Button
    private lateinit var btnAnswer2: Button
    private lateinit var btnNext: Button
    private lateinit var btnReset: Button
    private lateinit var progressBar: ProgressBar

    // Czujniki
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var acceleration = 0f
    private var currentAcceleration = SensorManager.GRAVITY_EARTH
    private var lastAcceleration = SensorManager.GRAVITY_EARTH
    private var lastShakeTime: Long = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_lessons, container, false)

        viewModel = ViewModelProvider(this)[QuizViewModel::class.java]

        tvStepTitle = view.findViewById(R.id.tv_step_title)
        tvContent = view.findViewById(R.id.tv_content)
        btnAnswer1 = view.findViewById(R.id.btn_answer_1)
        btnAnswer2 = view.findViewById(R.id.btn_answer_2)
        btnNext = view.findViewById(R.id.btn_next)
        btnReset = view.findViewById(R.id.btn_reset)
        progressBar = view.findViewById(R.id.progress_bar)

        sensorManager = requireActivity().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        setupListeners()

        return view
    }

    override fun onResume() {
        super.onResume()

        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        val prefs = requireActivity().getSharedPreferences("MathAppPrefs", Context.MODE_PRIVATE)

        // Wczytanie wybranego tematu i przekazanie do ViewModelu
        val topic = prefs.getString("KEY_LESSON_TOPIC", "ADDITION") ?: "ADDITION"
        viewModel.setTopic(topic)

        // Bezpieczne wczytanie etapu
        val savedStep = prefs.getInt("SAVED_LESSON_STEP", 0)
        viewModel.loadSavedStep(savedStep)

        updateUI()
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        lastAcceleration = currentAcceleration
        currentAcceleration = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
        acceleration = acceleration * 0.9f + (currentAcceleration - lastAcceleration)

        if (acceleration > 12) {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastShakeTime > 1500) {
                lastShakeTime = currentTime

                val step = viewModel.getCurrentStep()
                if (step.type == StepType.QUIZ) {
                    Toast.makeText(requireContext(), "Trudne? Pytanie pominięte!", Toast.LENGTH_SHORT).show()
                    moveToNextAndSave()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun setupListeners() {
        btnNext.setOnClickListener {
            moveToNextAndSave()
        }

        btnAnswer1.setOnClickListener { handleAnswer(btnAnswer1.text.toString(), btnAnswer1) }
        btnAnswer2.setOnClickListener { handleAnswer(btnAnswer2.text.toString(), btnAnswer2) }

        btnReset.setOnClickListener {
            viewModel.resetLesson()
            saveProgress(0)
            updateUI()
        }
    }

    private fun handleAnswer(selectedAnswer: String, clickedButton: Button) {
        if (viewModel.checkAnswer(selectedAnswer)) {
            Toast.makeText(requireContext(), "Świetnie!", Toast.LENGTH_SHORT).show()
            saveProgress(viewModel.currentStepIndex)
            updateUI()
        } else {
            Toast.makeText(requireContext(), "Pomyśl jeszcze raz...", Toast.LENGTH_SHORT).show()
            val shakeAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.shake)
            clickedButton.startAnimation(shakeAnimation)
        }
    }

    private fun moveToNextAndSave() {
        viewModel.nextStep()
        saveProgress(viewModel.currentStepIndex)
        updateUI()
    }

    private fun saveProgress(stepIndex: Int) {
        val prefs = requireActivity().getSharedPreferences("MathAppPrefs", Context.MODE_PRIVATE)
        prefs.edit().putInt("SAVED_LESSON_STEP", stepIndex).apply()
    }

    private fun updateUI() {
        val step = viewModel.getCurrentStep()

        progressBar.progress = viewModel.getProgressPercent()
        tvStepTitle.text = step.title
        tvContent.text = step.content

        when (step.type) {
            StepType.THEORY, StepType.EXAMPLE -> {
                btnNext.visibility = View.VISIBLE
                btnNext.text = "Zrozumiałem, idziemy dalej"
                btnAnswer1.visibility = View.GONE
                btnAnswer2.visibility = View.GONE
                btnReset.visibility = View.GONE
            }
            StepType.QUIZ -> {
                btnNext.visibility = View.GONE
                btnAnswer1.visibility = View.VISIBLE
                btnAnswer2.visibility = View.VISIBLE
                btnAnswer1.text = step.answer1
                btnAnswer2.text = step.answer2
                btnReset.visibility = View.GONE
            }
            StepType.SUMMARY -> {
                btnNext.visibility = View.GONE
                btnAnswer1.visibility = View.GONE
                btnAnswer2.visibility = View.GONE
                btnReset.visibility = View.VISIBLE
            }
        }
    }
}