package value

data object JSUndefined : JSValue {

    override fun plus(that: JSValue): JSValue {
        if (that is JSString) {
            return toJSString() + that
        }

        return JSNumber.JSNaN
    }

    override fun minus(that: JSValue) = JSNumber.JSNaN

    override fun times(that: JSValue) = JSNumber.JSNaN

    override fun div(that: JSValue) = JSNumber.JSNaN

    override fun toJSNumber() = JSNumber(0f)

    override fun toJSString() = JSString("undefined")

    override fun toJSBoolean() = JSBoolean(false)

}