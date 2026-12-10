package value

data class JSString(val value: String) : JSValue {

    override fun plus(that: JSValue) = JSString(value + that.toJSString().value)

    override fun minus(that: JSValue) = toJSNumber() - that

    override fun times(that: JSValue) = toJSNumber() * that

    override fun div(that: JSValue) = toJSNumber() / that

    override fun toJSNumber() = JSNumber(if (value.isNotEmpty()) 1f else 0f)

    override fun toJSString() = this

    override fun toJSBoolean() = JSBoolean(value.isNotEmpty())

}