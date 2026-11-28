package com.example.memorygame

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var buttons: List<Button>
    private lateinit var tvStatus: TextView
    private lateinit var tvScore: TextView
    private lateinit var btnStart: Button

    private val sequence = mutableListOf<Int>()
    private var playerStep = 0
    private var isPlayerTurn = false
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        tvScore = findViewById(R.id.tvScore)
        btnStart = findViewById(R.id.btnStart)

        buttons = listOf(
            findViewById(R.id.btnRed),
            findViewById(R.id.btnGreen),
            findViewById(R.id.btnBlue),
            findViewById(R.id.btnYellow)
        )

        btnStart.setOnClickListener { startGame() }

        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                if (isPlayerTurn) {
                    flashButton(button)
                    checkInput(index)
                }
            }
        }
    }

    private fun startGame() {
        sequence.clear()
        btnStart.isEnabled = false
        nextRound()
    }

    private fun nextRound() {
        isPlayerTurn = false
        playerStep = 0
        sequence.add(Random.nextInt(4))
        tvScore.text = "المستوى: ${sequence.size}"
        tvStatus.text = "راقب التسلسل..."

        playSequence()
    }

    private fun playSequence() {
        var delay = 600L
        for (index in sequence) {
            handler.postDelayed({
                flashButton(buttons[index])
            }, delay)
            delay += 750L
        }

        handler.postDelayed({
            isPlayerTurn = true
            tvStatus.text = "دورك الآن!"
        }, delay)
    }

    private fun flashButton(button: Button) {
        button.alpha = 0.25f
        handler.postDelayed({
            button.alpha = 1.0f
        }, 300L)
    }

    private fun checkInput(selectedIndex: Int) {
        if (selectedIndex == sequence[playerStep]) {
            playerStep++
            if (playerStep == sequence.size) {
                isPlayerTurn = false
                tvStatus.text = "أحسنت!"
                handler.postDelayed({ nextRound() }, 1000L)
            }
        } else {
            isPlayerTurn = false
            tvStatus.text = "خطأ! انتهت اللعبة"
            btnStart.text = "العب مجدداً"
            btnStart.isEnabled = true
        }
    }
}
