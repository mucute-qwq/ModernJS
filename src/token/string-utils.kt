package token

fun isNewLine(char: Char) = when (char.code) {
    0x0A, 0x0D, 0x2028, 0x2029 -> true
    else -> false
}

fun isWhitespace(char: Char) = Character.isWhitespace(char.code)

fun isIdentifierStart(char: Char) = Character.isUnicodeIdentifierStart(char.code)

fun isIdentifierPart(char: Char) = Character.isUnicodeIdentifierPart(char.code)

fun isKeyword(content: String) = TokenTypes.Keyword.map[content] != null

fun isBoolean(content: String) = content == "true" || content == "false"

fun isNull(content: String) = content == "null"

fun isOperator(content: String) = TokenTypes.Operator.map[content] != null

fun isDigit(char: Char) = char in '0'..'9'

fun isOctalDigit(char: Char) = char in '0'..'7'

fun isHexDigit(char: Char) = isDigit(char) || char in 'a'..'f' || char in 'A'..'F'