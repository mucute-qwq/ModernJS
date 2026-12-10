package value

sealed interface JSValue {

    operator fun plus(that: JSValue): JSValue

    operator fun minus(that: JSValue): JSValue

    operator fun times(that: JSValue): JSValue

    operator fun div(that: JSValue): JSValue

    fun toJSNumber(): JSNumber

    fun toJSString(): JSString

    fun toJSBoolean(): JSBoolean

}