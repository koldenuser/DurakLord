package com.abusegpt.duraklord

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.*

class OverlayView(context: Context) : LinearLayout(context) {

    private var status: TextView = TextView(context)
    private var trump: Deck.Suit? = null
    private var autoPlay = false
    private var advice: DurakEngine.Advice? = null
    private var lastState: DurakEngine.State? = null

    init {
        orientation = VERTICAL
        setPadding(24, 20, 24, 20)
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#CC111111"))
            cornerRadius = 24f
        }

        val title = TextView(context).apply {
            text = "DURAK LORD"
            setTextColor(Color.parseColor("#FF4CAF50"))
            textSize = 14f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 8)
        }

        status = TextView(context).apply {
            setTextColor(Color.WHITE)
            textSize = 12f
            text = refresh()
        }

        val trumpBtn = Button(context).apply {
            text = "Козырь"
            setOnClickListener { cycleTrump() }
        }

        val resetBtn = Button(context).apply {
            text = "Сброс"
            setOnClickListener {
                Deck.reset()
                status.text = refresh()
            }
        }

        val scanBtn = Button(context).apply {
            text = "Найти игру"
            setOnClickListener {
                val pid = MemoryReader.findPid("ru.durak.online")
                status.text = if (pid != null) {
                    val regions = MemoryReader.maps(pid).size
                    "pid=$pid  регионов=$regions\n${refresh()}"
                } else {
                    "процесс ru.durak.online не найден\n(нужен root/ps-права)"
                }
            }
        }

        val autoBtn = Button(context).apply {
            text = "АВТО"
            setOnClickListener {
                autoPlay = !autoPlay
                text = if (autoPlay) "АВТО ON" else "АВТО"
                if (autoPlay) executeAdvice()
            }
        }

        val row = LinearLayout(context).apply {
            orientation = HORIZONTAL
            addView(trumpBtn)
            addView(resetBtn)
            addView(scanBtn)
            addView(autoBtn)
        }

        addView(title)
        addView(status)
        addView(row)
    }

    private fun cycleTrump() {
        val list = Deck.Suit.values()
        val i = list.indexOf(trump)
        trump = list[(i + 1) % list.size]
        status.text = refresh()
    }

    private fun refresh(): String {
        val rem = Deck.remainingCount()
        val tr = trump?.let { " ${Deck.remainingTrumps(it)}" } ?: "?"
        return "вышло: ${Deck.playedCount()}   осталось: $rem\n" +
               "козырь: ${trump?.sym ?: "—"}   козырей в колоде:$tr"
    }

    fun setState(s: DurakEngine.State) {
        lastState = s
        advice = DurakEngine.advise(s)
        status.text = refresh() + "\n" + (advice?.text ?: "")
        if (autoPlay) executeAdvice()
    }

    private fun executeAdvice() {
        val card = advice?.card ?: return
        val svc = AutoTapService.instance ?: return
        if (svc.tapCard(card)) {
            advice = null
        }
    }
}
