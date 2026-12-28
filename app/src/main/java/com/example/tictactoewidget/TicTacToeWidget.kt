package com.example.tictactoewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.core.content.ContextCompat

class TicTacToeWidget : AppWidgetProvider() {

    companion object {
        const val ACTION_CELL_CLICK = "com.example.tictactoewidget.CELL_CLICK"
        const val ACTION_NEW_ROUND = "com.example.tictactoewidget.NEW_ROUND"
        const val ACTION_TOGGLE_MODE = "com.example.tictactoewidget.TOGGLE_MODE"
        const val ACTION_RESET_SCORES = "com.example.tictactoewidget.RESET_SCORES"
        const val EXTRA_CELL_INDEX = "cell_index"

        private const val PREFS_NAME = "tic_tac_toe_widget_prefs"
        private const val KEY_BOARD = "board"
        private const val KEY_TURN = "turn"
        private const val KEY_MODE = "mode" // "ai" or "pvp"
        private const val KEY_WINNER = "winner" // "", "X", "O", "D"
        private const val KEY_SCORE_X = "score_x"
        private const val KEY_SCORE_O = "score_o"
        private const val KEY_SCORE_D = "score_d"

        private val CELL_IDS = intArrayOf(
            R.id.cell_0, R.id.cell_1, R.id.cell_2,
            R.id.cell_3, R.id.cell_4, R.id.cell_5,
            R.id.cell_6, R.id.cell_7, R.id.cell_8
        )

        private val WIN_COMBOS = arrayOf(
            intArrayOf(0, 1, 2), intArrayOf(3, 4, 5), intArrayOf(6, 7, 8),
            intArrayOf(0, 3, 6), intArrayOf(1, 4, 7), intArrayOf(2, 5, 8),
            intArrayOf(0, 4, 8), intArrayOf(2, 4, 6)
        )
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        when (intent.action) {
            ACTION_CELL_CLICK -> {
                val index = intent.getIntExtra(EXTRA_CELL_INDEX, -1)
                if (index in 0..8) {
                    handleCellClick(context, index)
                    refreshAllWidgets(context)
                }
            }
            ACTION_NEW_ROUND -> {
                startNewRound(context)
                refreshAllWidgets(context)
            }
            ACTION_TOGGLE_MODE -> {
                toggleMode(context)
                refreshAllWidgets(context)
            }
            ACTION_RESET_SCORES -> {
                resetAll(context)
                refreshAllWidgets(context)
            }
        }
    }

    private fun handleCellClick(context: Context, index: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val winner = prefs.getString(KEY_WINNER, "") ?: ""
        if (winner.isNotEmpty()) return

        val board = loadBoard(prefs)
        if (board[index] != ' ') return

        val turn = prefs.getString(KEY_TURN, "X")?.firstOrNull() ?: 'X'
        val mode = prefs.getString(KEY_MODE, "ai") ?: "ai"

        board[index] = turn
        var result = checkWinner(board)

        if (result == null && mode == "ai" && turn == 'X') {
            val aiMove = findBestMove(board)
            if (aiMove != -1) {
                board[aiMove] = 'O'
                result = checkWinner(board)
            }
        }

        val editor = prefs.edit()
        editor.putString(KEY_BOARD, String(board))

        if (result != null) {
            editor.putString(KEY_WINNER, result.first)
            when (result.first) {
                "X" -> editor.putInt(KEY_SCORE_X, prefs.getInt(KEY_SCORE_X, 0) + 1)
                "O" -> editor.putInt(KEY_SCORE_O, prefs.getInt(KEY_SCORE_O, 0) + 1)
                "D" -> editor.putInt(KEY_SCORE_D, prefs.getInt(KEY_SCORE_D, 0) + 1)
            }
        } else {
            val nextTurn = if (mode == "ai") "X" else if (turn == 'X') "O" else "X"
            editor.putString(KEY_TURN, nextTurn)
        }
        editor.apply()
    }

    private fun startNewRound(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_BOARD, "         ")
            .putString(KEY_TURN, "X")
            .putString(KEY_WINNER, "")
            .apply()
    }

    private fun toggleMode(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = prefs.getString(KEY_MODE, "ai") ?: "ai"
        val next = if (current == "ai") "pvp" else "ai"
        prefs.edit()
            .putString(KEY_MODE, next)
            .putString(KEY_BOARD, "         ")
            .putString(KEY_TURN, "X")
            .putString(KEY_WINNER, "")
            .apply()
    }

    private fun resetAll(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_BOARD, "         ")
            .putString(KEY_TURN, "X")
            .putString(KEY_WINNER, "")
            .putInt(KEY_SCORE_X, 0)
            .putInt(KEY_SCORE_O, 0)
            .putInt(KEY_SCORE_D, 0)
            .apply()
    }

    private fun loadBoard(prefs: android.content.SharedPreferences): CharArray {
        val raw = prefs.getString(KEY_BOARD, "         ") ?: "         "
        return raw.padEnd(9, ' ').substring(0, 9).toCharArray()
    }

    private fun refreshAllWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val component = ComponentName(context, TicTacToeWidget::class.java)
        val ids = manager.getAppWidgetIds(component)
        for (id in ids) {
            updateWidget(context, manager, id)
        }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val board = loadBoard(prefs)
        val turn = prefs.getString(KEY_TURN, "X") ?: "X"
        val mode = prefs.getString(KEY_MODE, "ai") ?: "ai"
        val scoreX = prefs.getInt(KEY_SCORE_X, 0)
        val scoreO = prefs.getInt(KEY_SCORE_O, 0)
        val scoreD = prefs.getInt(KEY_SCORE_D, 0)

        val result = checkWinner(board)
        val winIndices = result?.second?.toSet() ?: emptySet()

        val views = RemoteViews(context.packageName, R.layout.widget_tic_tac_toe)

        val status = when (result?.first) {
            "X" -> "X wins!"
            "O" -> if (mode == "ai") "AI (O) wins!" else "O wins!"
            "D" -> "It's a draw!"
            else -> "$turn's turn"
        }
        views.setTextViewText(R.id.txt_status, status)
        views.setTextViewText(R.id.txt_score, "X:$scoreX  D:$scoreD  O:$scoreO")
        views.setTextViewText(R.id.btn_mode, if (mode == "ai") "vs AI" else "2 Players")

        val colorX = ContextCompat.getColor(context, R.color.color_x)
        val colorO = ContextCompat.getColor(context, R.color.color_o)

        for (i in 0..8) {
            val ch = board[i]
            views.setTextViewText(CELL_IDS[i], if (ch == ' ') "" else ch.toString())
            if (ch == 'X') {
                views.setTextColor(CELL_IDS[i], colorX)
            } else if (ch == 'O') {
                views.setTextColor(CELL_IDS[i], colorO)
            }
            val bgRes = if (i in winIndices) R.drawable.cell_win_background else R.drawable.cell_background
            views.setInt(CELL_IDS[i], "setBackgroundResource", bgRes)

            val clickIntent = Intent(context, TicTacToeWidget::class.java).apply {
                action = ACTION_CELL_CLICK
                putExtra(EXTRA_CELL_INDEX, i)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                i,
                clickIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(CELL_IDS[i], pendingIntent)
        }

        views.setOnClickPendingIntent(
            R.id.btn_new_round,
            actionPendingIntent(context, ACTION_NEW_ROUND, 100)
        )
        views.setOnClickPendingIntent(
            R.id.btn_mode,
            actionPendingIntent(context, ACTION_TOGGLE_MODE, 101)
        )
        views.setOnClickPendingIntent(
            R.id.btn_reset,
            actionPendingIntent(context, ACTION_RESET_SCORES, 102)
        )

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun actionPendingIntent(context: Context, action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, TicTacToeWidget::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun checkWinner(board: CharArray): Pair<String, IntArray?>? {
        for (combo in WIN_COMBOS) {
            val a = board[combo[0]]
            if (a != ' ' && a == board[combo[1]] && a == board[combo[2]]) {
                return Pair(a.toString(), combo)
            }
        }
        if (board.none { it == ' ' }) {
            return Pair("D", null)
        }
        return null
    }

    private fun findBestMove(board: CharArray): Int {
        var bestScore = Int.MIN_VALUE
        var bestMoves = mutableListOf<Int>()
        for (i in 0..8) {
            if (board[i] == ' ') {
                board[i] = 'O'
                val score = minimax(board, 0, false)
                board[i] = ' '
                if (score > bestScore) {
                    bestScore = score
                    bestMoves = mutableListOf(i)
                } else if (score == bestScore) {
                    bestMoves.add(i)
                }
            }
        }
        return if (bestMoves.isEmpty()) -1 else bestMoves.random()
    }

    private fun minimax(board: CharArray, depth: Int, isMaximizing: Boolean): Int {
        val result = checkWinner(board)
        if (result != null) {
            return when (result.first) {
                "O" -> 10 - depth
                "X" -> depth - 10
                else -> 0
            }
        }
        if (isMaximizing) {
            var best = Int.MIN_VALUE
            for (i in 0..8) {
                if (board[i] == ' ') {
                    board[i] = 'O'
                    best = maxOf(best, minimax(board, depth + 1, false))
                    board[i] = ' '
                }
            }
            return best
        } else {
            var best = Int.MAX_VALUE
            for (i in 0..8) {
                if (board[i] == ' ') {
                    board[i] = 'X'
                    best = minOf(best, minimax(board, depth + 1, true))
                    board[i] = ' '
                }
            }
            return best
        }
    }
}
