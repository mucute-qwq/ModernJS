package value

data class JSBoolean(val value: Boolean): JSValue {

    override fun plus(that: JSValue) = toJSNumber() + that

    override fun minus(that: JSValue) = toJSNumber() - that

    override fun times(that: JSValue) = toJSNumber() * that

    override fun div(that: JSValue) = toJSNumber() / that

    override fun toJSNumber() = if (value) JSNumber(1f) else JSNumber(0f)

    override fun toJSString() = JSString(value.toString())

    override fun toJSBoolean() = this


}