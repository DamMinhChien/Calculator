package com.damminhchien.calculator.core

enum class AngleUnit { DEG, RAD, GRAD }

enum class CalcError { SYNTAX, MATH, ARGUMENT }

class CalcException(val error: CalcError, message: String = error.name) : Exception(message)

data class EvalContext(
    val angle: AngleUnit = AngleUnit.DEG,
    /** Biến một chữ cái: A B C D E F M X Y. Biến chưa gán có giá trị 0. */
    val variables: Map<String, Double> = emptyMap(),
    val ans: Double = 0.0,
    /** true: 100+20% = 120; false: 100+20% = 100.2 */
    val percentOfAdd: Boolean = true,
    /** true: 1÷2π = 1÷(2π); false: (1÷2)×π */
    val implicitMulTighter: Boolean = true,
)

/**
 * Cú pháp biểu thức (chuỗi do bàn phím sinh ra):
 * số "12.5"; toán tử + - × ÷ ^ (chấp nhận cả * / − là tương đương); ngoặc ( ) (thiếu ngoặc đóng ở cuối thì tự bù);
 * hậu tố ! % ² ³ ⁻¹; hằng π e; "Ans"; biến A B C D E F M X Y; "×10^" viết thẳng bằng × 10 ^;
 * hàm: sin( cos( tan( sin⁻¹( cos⁻¹( tan⁻¹( sinh( cosh( tanh( sinh⁻¹( cosh⁻¹( tanh⁻¹(
 *      log( (cơ số 10, hoặc log(b,x)) ln( √( ³√( root(n,x) abs( floor( ceil( gcd(a,b) lcm(a,b) ranint(a,b) "Ran#"
 * tổ hợp/chỉnh hợp hai ngôi: nCr nPr (ví dụ "5nCr2"); số dư: " mod " viết là "mod";
 * giải tích số với biến X: ∫(f,a,b)  d/dx(f,x0)  Σ(f,a,b)  Π(f,a,b)
 * Phép nhân ngầm: 2π, 3(4+1), 2sin(30), AB.
 */
object Evaluator {
    /** Ném [CalcException] khi biểu thức sai hoặc kết quả không xác định; không bao giờ trả NaN hay vô cực. */
    fun evaluate(expression: String, context: EvalContext = EvalContext()): Double {
        if (expression.length > MAX_LENGTH) throw CalcException(CalcError.SYNTAX, "Expression too long")
        return try {
            val node = Parser(tokenize(expression), context).parse()
            val x = context.variables["X"] ?: 0.0
            finite(node.eval(Scope(x, Budget()))) + 0.0
        } catch (e: StackOverflowError) {
            throw CalcException(CalcError.SYNTAX, "Expression nested too deeply").apply { initCause(e) }
        }
    }

    private const val MAX_LENGTH = 2000
}
