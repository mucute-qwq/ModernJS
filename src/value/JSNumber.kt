package value

data class JSNumber(val value: Float) : JSValue {

    companion {

        @Suppress("PropertyName")
        val JSNaN = JSNumber(Float.NaN)

    }

    override fun plus(that: JSValue): JSValue {
        if (this === JSNaN || that === JSNaN) return JSNaN
        return JSNumber(value + that.toJSNumber().value)
    }

    override fun minus(that: JSValue): JSValue {
        if (this === JSNaN || that === JSNaN) return JSNaN
        return JSNumber(value - that.toJSNumber().value)
    }

    override fun times(that: JSValue): JSValue {
        if (this === JSNaN || that === JSNaN) return JSNaN
        return JSNumber(value * that.toJSNumber().value)
    }

    override fun div(that: JSValue): JSValue {
        if (this === JSNaN || that === JSNaN) return JSNaN
        return JSNumber(value / that.toJSNumber().value)
    }

    override fun toJSNumber() = this

    override fun toJSString() = JSString(if (this === JSNaN) "NaN" else value.toString())

    override fun toJSBoolean() = JSBoolean(if (this === JSNaN) false else if (value > 0) true else false)

}