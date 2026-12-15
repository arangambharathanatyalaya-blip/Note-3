package com.note3.android

/** Small arithmetic parser for the built-in classroom calculator. */
object SimpleMath {
    fun evaluate(source: String): String {
        val p = Parser(source)
        val value = p.expression()
        require(p.atEnd()) { "Unexpected input" }
        return if (value % 1.0 == 0.0) value.toLong().toString() else "%.6f".format(value)
    }

    private class Parser(private val s: String) {
        private var i = 0
        fun atEnd() = i >= s.length
        private fun eat(c: Char): Boolean {
            if (i < s.length && s[i] == c) { i++; return true }
            return false
        }
        fun expression(): Double {
            var x = term()
            while (true) x = when {
                eat('+') -> x + term()
                eat('-') -> x - term()
                else -> return x
            }
        }
        private fun term(): Double {
            var x = factor()
            while (true) x = when {
                eat('*') -> x * factor()
                eat('/') -> x / factor()
                else -> return x
            }
        }
        private fun factor(): Double {
            if (eat('+')) return factor()
            if (eat('-')) return -factor()
            if (eat('(')) {
                val x = expression()
                require(eat(')')) { "Missing )" }
                return x
            }
            val start = i
            while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
            require(i > start) { "Number expected" }
            return s.substring(start, i).toDouble()
        }
    }
}
