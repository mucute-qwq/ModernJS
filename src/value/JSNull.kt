package value

data object JSNull : JSValue {

    override fun plus(that: JSValue) = toJSNumber() + that

    override fun minus(that: JSValue) = toJSNumber() - that

    override fun times(that: JSValue) = toJSNumber() * that

    override fun div(that: JSValue) = toJSNumber() / that

    override fun toJSNumber() = JSNumber(0f)

    override fun toJSString() = JSString("null")

    override fun toJSBoolean() = JSBoolean(false)

}