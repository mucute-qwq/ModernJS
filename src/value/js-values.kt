package value

data object JSValues {

    data class Number(var value: Float) : JSValue

    data class String(var value: kotlin.String) : JSValue

    data class Boolean(var value: kotlin.Boolean) : JSValue

    data object Undefined : JSValue

    data object Null : JSValue

}

sealed interface JSValue

operator fun JSValue.plus(that: JSValue): JSValue {
    return JSValues.Number(this.toJSNumber().value + that.toJSNumber().value)
}

operator fun JSValue.minus(that: JSValue): JSValue {
    return JSValues.Number(this.toJSNumber().value - that.toJSNumber().value)
}

operator fun JSValue.times(that: JSValue): JSValue {
    return JSValues.Number(this.toJSNumber().value * that.toJSNumber().value)
}

operator fun JSValue.div(that: JSValue): JSValue {
    return JSValues.Number(this.toJSNumber().value / that.toJSNumber().value)
}

fun JSValue.toJSNumber() = when (this) {
    JSValues.Null, JSValues.Undefined -> JSValues.Number(0f)
    is JSValues.Number -> this
    is JSValues.Boolean -> if (this.value) JSValues.Number(1f) else JSValues.Number(0f)
    is JSValues.String -> if (value.isNotEmpty()) JSValues.Number(1f) else JSValues.Number(0f)
}