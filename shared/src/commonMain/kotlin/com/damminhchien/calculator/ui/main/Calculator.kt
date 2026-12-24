@file:Suppress("TooManyFunctions")

package com.damminhchien.calculator.ui.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.CalcError
import com.damminhchien.calculator.core.CalcException
import com.damminhchien.calculator.core.EvalContext
import com.damminhchien.calculator.core.Evaluator
import com.damminhchien.calculator.core.NumberFormatter
import com.damminhchien.calculator.core.NumberStyle

data class HistoryEntry(val expression: String, val result: String)

data class Memory(
    val expression: String = "",
    val variables: Map<String, Double> = emptyMap(),
    val ans: Double = 0.0,
    val history: List<HistoryEntry> = emptyList(),
)

interface CalcStorage {
    fun load(): Memory

    fun save(memory: Memory)
}

/** Kết quả đang hiện. [prefix] như "X = " hoặc "→A". */
sealed interface Outcome {
    data class Value(val value: Double, val prefix: String = "") : Outcome

    data class Message(val text: String) : Outcome
}

/** Việc cần giao diện làm (hộp thoại, clipboard, chuyển màn hình...). */
sealed interface Effect {
    data class Open(val screen: com.damminhchien.calculator.Screen) : Effect

    data class AskValues(val variables: List<String>) : Effect

    data object Menu : Effect

    data object History : Effect

    data object Copy : Effect

    data object Paste : Effect

    data object ToggleFraction : Effect
}

enum class KeyLayer { NONE, SHIFT, ALPHA }

enum class Pending { NONE, STO, RCL }

private const val HISTORY_LIMIT = 50
private val uiEffects = mapOf(
    Command.FRACTION to Effect.ToggleFraction,
    Command.COPY to Effect.Copy,
    Command.PASTE to Effect.Paste,
    Command.HISTORY to Effect.History,
    Command.MENU to Effect.Menu,
)
private fun message(error: CalcError) = when (error) {
    CalcError.SYNTAX -> "Lỗi cú pháp"
    CalcError.MATH -> "Lỗi toán học"
    CalcError.ARGUMENT -> "Lỗi đối số"
}
private val trigonometric = Regex("^(sin|cos|tan)")
private val continuations = setOf("+", "−", "×", "÷", "^", "²", "³", "⁻¹", "!", "%", "nCr", "nPr", "mod", "×10^")

class Calculator(
    private val storage: CalcStorage,
    private val evaluate: (String, EvalContext) -> Double = Evaluator::evaluate,
) {
    var memory by mutableStateOf(storage.load())
        private set
    var editor by mutableStateOf(ExpressionEditor.parse(memory.expression) ?: ExpressionEditor())
        private set
    var outcome by mutableStateOf<Outcome?>(null)
        private set
    var modifier by mutableStateOf(KeyLayer.NONE)
        private set
    var pending by mutableStateOf(Pending.NONE)
        private set
    var hyperbolic by mutableStateOf(false)
        private set
    var engineering by mutableStateOf(false)
        private set
    private var historyIndex: Int? = null

    fun press(key: Key, settings: AppSettings): Effect? {
        val variable = key.variable
        if (pending != Pending.NONE && variable != null) {
            useVariable(variable, settings)
            return null
        }
        val face = when (modifier) {
            KeyLayer.SHIFT -> key.shift
            KeyLayer.ALPHA -> key.alpha
            KeyLayer.NONE -> null
        } ?: key.main
        val command = (face.action as? KeyAction.Run)?.command
        if (command == Command.SHIFT || command == Command.ALPHA) {
            val wanted = if (command == Command.SHIFT) KeyLayer.SHIFT else KeyLayer.ALPHA
            modifier = if (modifier == wanted) KeyLayer.NONE else wanted
            return null
        }
        modifier = KeyLayer.NONE
        pending = Pending.NONE
        return when (val action = face.action) {
            is KeyAction.Insert -> {
                insert(action.tokens)
                null
            }
            is KeyAction.Open -> Effect.Open(action.screen)
            is KeyAction.Run -> run(action.command, settings)
        }
    }

    private fun run(command: Command, settings: AppSettings): Effect? = when (command) {
        Command.CALC -> calculate(settings)
        in uiEffects -> uiEffects[command]
        else -> {
            act(command, settings)
            null
        }
    }

    @Suppress("CyclomaticComplexMethod")
    private fun act(command: Command, settings: AppSettings) {
        when (command) {
            Command.HYP -> hyperbolic = !hyperbolic
            Command.DELETE -> edit(editor.delete())
            Command.CLEAR -> edit(ExpressionEditor())
            Command.CLEAR_ALL -> {
                update(Memory())
                edit(ExpressionEditor())
            }
            Command.EQUALS -> evaluateNow(settings)
            Command.SOLVE -> solve(settings)
            Command.UP -> browse(1)
            Command.DOWN -> browse(-1)
            Command.LEFT -> move(editor.left(), afterResult = editor.tokens.size)
            Command.RIGHT -> move(editor.right(), afterResult = 0)
            Command.STO -> pending = Pending.STO
            Command.RCL -> pending = Pending.RCL
            Command.CLEAR_VARIABLES -> {
                update(memory.copy(variables = emptyMap()))
                outcome = Outcome.Message("Đã xóa biến")
            }
            Command.MEMORY_ADD -> addToMemory(1.0, settings)
            Command.MEMORY_SUBTRACT -> addToMemory(-1.0, settings)
            Command.ENG -> engineering = !engineering
            // SHIFT, ALPHA và các lệnh trong uiEffects đã được xử lý trước đó.
            else -> Unit
        }
    }

    fun moveToOffset(offset: Int) = move(editor.moveToOffset(offset))

    fun paste(text: String) {
        val parsed = ExpressionEditor.parse(text)
        if (parsed == null || parsed.tokens.isEmpty()) outcome = Outcome.Message("Không dán được") else insert(parsed.tokens)
    }

    fun recall(entry: HistoryEntry) {
        ExpressionEditor.parse(entry.expression)?.let { edit(it) }
    }

    fun clearHistory() {
        historyIndex = null
        update(memory.copy(history = emptyList()))
    }

    /** Gán giá trị cho biến (hộp thoại CALC) rồi tính. */
    fun calculateWith(values: Map<String, Double>, settings: AppSettings) {
        update(memory.copy(variables = memory.variables + values))
        evaluateNow(settings)
    }

    /** Chuỗi kết quả: kết quả đã tính, hoặc xem trước khi đang gõ. */
    fun resultText(settings: AppSettings, preview: Double?): String = when (val o = outcome) {
        is Outcome.Message -> o.text
        is Outcome.Value -> o.prefix + format(o.value, settings)
        null -> preview?.let { format(it, settings) }.orEmpty()
    }

    fun preview(settings: AppSettings): Double? {
        val text = editor.text
        // Ran# đổi giá trị mỗi lần tính nên không xem trước.
        if (text.isEmpty() || "=" in text || text.contains("ran", ignoreCase = true)) return null
        return try {
            value(text, settings)
        } catch (expected: CalcException) {
            null
        }
    }

    /** Giá trị để sao chép (không nhóm chữ số). */
    fun copyText(settings: AppSettings): String? {
        val value = (outcome as? Outcome.Value)?.value ?: preview(settings) ?: return null
        return NumberFormatter.format(value, settings.formatOptions.copy(groupDigits = false))
    }

    private fun format(value: Double, settings: AppSettings): String {
        val options = settings.formatOptions
        if (engineering) return NumberFormatter.format(value, options.copy(style = NumberStyle.ENG))
        val fraction = if (settings.resultAsFraction) NumberFormatter.toFraction(value) else null
        return if (fraction != null && fraction.denominator != 1L) {
            "${fraction.numerator}/${fraction.denominator}"
        } else {
            NumberFormatter.format(value, options)
        }
    }

    private fun insert(tokens: List<String>) {
        var added = tokens
        if (hyperbolic) {
            added = tokens.map { it.replace(trigonometric, "$1h") }
            hyperbolic = false
        }
        // Sau khi đã tính: toán tử nối tiếp Ans, còn lại bắt đầu biểu thức mới. Sau thông báo lỗi thì giữ biểu thức để sửa.
        val base = when {
            outcome !is Outcome.Value || editor.cursor != editor.tokens.size -> editor
            added.first() in continuations -> ExpressionEditor(listOf("Ans"))
            else -> ExpressionEditor()
        }
        edit(base.insert(*added.toTypedArray()))
    }

    /** [afterResult]: vị trí con trỏ khi đang hiện kết quả (trái về cuối, phải về đầu, chạm thì đúng chỗ chạm). */
    private fun move(moved: ExpressionEditor, afterResult: Int = moved.cursor) {
        editor = if (outcome != null) editor.copy(cursor = afterResult) else moved
        outcome = null
    }

    private fun edit(next: ExpressionEditor) {
        editor = next
        outcome = null
        engineering = false
        historyIndex = null
        update(memory.copy(expression = next.text))
    }

    private fun update(next: Memory) {
        memory = next
        storage.save(next)
    }

    private fun value(text: String, settings: AppSettings) =
        evaluate(text, settings.evalContext(memory.variables, memory.ans))

    private inline fun guarded(block: () -> Unit) {
        try {
            block()
        } catch (e: CalcException) {
            outcome = Outcome.Message(message(e.error))
        }
    }

    private fun evaluateNow(settings: AppSettings) {
        val text = editor.text
        if (text.isEmpty()) return
        if ("=" in text) return solve(settings)
        engineering = false
        guarded {
            val result = value(text, settings)
            outcome = Outcome.Value(result)
            remember(text, format(result, settings), result)
        }
    }

    private fun remember(expression: String, result: String, ans: Double) {
        historyIndex = null
        val history = (listOf(HistoryEntry(expression, result)) + memory.history).take(HISTORY_LIMIT)
        update(memory.copy(expression = expression, ans = ans, history = history))
    }

    private fun calculate(settings: AppSettings): Effect? {
        val used = ExpressionEditor.variableNames.filter { it in editor.tokens }
        if (used.isNotEmpty()) return Effect.AskValues(used)
        evaluateNow(settings)
        return null
    }

    private fun solve(settings: AppSettings) {
        val sides = editor.text.split("=")
        if (sides.size > 2 || sides.any { it.isEmpty() }) {
            outcome = Outcome.Message("Lỗi cú pháp")
            return
        }
        var syntaxError = false
        val difference: (Double) -> Double? = { x ->
            val context = settings.evalContext(memory.variables + ("X" to x), memory.ans)
            try {
                evaluate(sides[0], context) - (sides.getOrNull(1)?.let { evaluate(it, context) } ?: 0.0)
            } catch (e: CalcException) {
                if (e.error == CalcError.SYNTAX) syntaxError = true
                null
            }
        }
        // Thử một điểm trước để lỗi cú pháp không bị lặp hàng nghìn lần.
        val guess = memory.variables["X"] ?: 0.0
        val probe = difference(guess)
        val root = if (probe == null && syntaxError) null else Solver.solve(difference, guess)
        if (root == null) {
            outcome = Outcome.Message(if (syntaxError) "Lỗi cú pháp" else "Không tìm được nghiệm")
        } else {
            update(memory.copy(variables = memory.variables + ("X" to root)))
            outcome = Outcome.Value(root, "X = ")
            remember(editor.text, "X = " + format(root, settings), root)
        }
    }

    /** Đang hiện kết quả hoặc chưa gõ gì thì lấy Ans (tính lại sẽ sai với "Ans+1", "Ran#", phương trình). */
    private fun current(settings: AppSettings) =
        if (outcome is Outcome.Value || editor.text.isEmpty()) memory.ans else value(editor.text, settings)

    private fun useVariable(name: String, settings: AppSettings) {
        val action = pending
        pending = Pending.NONE
        modifier = KeyLayer.NONE
        if (action == Pending.RCL) {
            insert(listOf(name))
            return
        }
        guarded {
            val result = current(settings)
            update(memory.copy(variables = memory.variables + (name to result), ans = result))
            outcome = Outcome.Value(result, "→$name: ")
        }
    }

    private fun addToMemory(sign: Double, settings: AppSettings) = guarded {
        val result = current(settings)
        val total = (memory.variables["M"] ?: 0.0) + sign * result
        if (!total.isFinite()) throw CalcException(CalcError.MATH)
        update(memory.copy(variables = memory.variables + ("M" to total), ans = result))
        outcome = Outcome.Value(total, "M = ")
    }

    private fun browse(step: Int) {
        val index = (historyIndex ?: -1) + step
        if (index < 0) {
            if (historyIndex != null) edit(ExpressionEditor())
            return
        }
        val entry = memory.history.getOrNull(index) ?: return
        recall(entry)
        historyIndex = index
    }
}
