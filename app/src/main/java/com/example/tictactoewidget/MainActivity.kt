package com.example.tictactoewidget

import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            setBackgroundColor(ContextCompat.getColor(context, R.color.widget_bg))
        }

        val title = TextView(this).apply {
            text = "Tic-Tac-Toe Widget"
            textSize = 22f
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            gravity = Gravity.CENTER
        }

        val instructions = TextView(this).apply {
            text = "\nTo add the playable widget:\n\n" +
                "1. Go to your Android home screen.\n" +
                "2. Long-press an empty space and tap Widgets.\n" +
                "3. Find \"Tic-Tac-Toe\" and drag it onto your screen."
            textSize = 15f
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            gravity = Gravity.CENTER
        }

        root.addView(title)
        root.addView(instructions)
        setContentView(root)
    }
}
