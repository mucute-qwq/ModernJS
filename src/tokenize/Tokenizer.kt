package tokenize

import token.Token
import token.TokenType
import token.TokenTypes
import token.isBoolean
import token.isDigit
import token.isHexDigit
import token.isIdentifierPart
import token.isIdentifierStart
import token.isKeyword
import token.isNewLine
import token.isNull
import token.isOctalDigit
import token.isOperator
import token.isWhitespace

open class Tokenizer(
    val source: String
) {

    var line: Int = 1
        private set

    var column: Int = 0
        private set

    var prevIndex = 0
        private set

    var index = 0
        private set(value) {
            var current = field
            field = value
            while (current < value) {
                if (isNewLine(char)) {
                    line++
                    column = 0
                } else {
                    column++
                }
                current++
            }
        }

    val length get() = source.length

    val char get() = charAt(0)

    val eofToken = newToken(TokenTypes.Eof, length, length, false)

    private val scanFunctions = arrayOf(
        ::scanKeywordOrIdentifierOrLiteral,
        ::scanOperator
    )

    fun nextToken(): Token {

        skipCommentAndWhitespace()

        if (isEof()) return eofToken

        for (scanFunction in scanFunctions) {
            return scanFunction() ?: continue
        }

        error("Cannot generate token by this char: '$char'")
    }

    private fun skipCommentAndWhitespace() {
        do {
            skipComment()
            skipWhitespace()
        } while (prevIndex < index)
    }

    private fun skipComment() {
        if (char != '/') return

        if (charAt(1) == '/') {
            index += 2
            while (!isEof() && !isNewLine(char)) {
                nextChar()
            }
            prevIndex = index
            return
        }

        if (charAt(1) == '*') {
            index += 2
            while (!isEof()) {
                if (char != '*' && charAt(1) != '/') {
                    nextChar()
                } else {
                    index += 2
                    break
                }
            }
            prevIndex = index
            return
        }
    }

    private fun skipWhitespace() {
        while (!isEof() && isWhitespace(char)) {
            nextChar()
        }
        prevIndex = index
    }

    private fun scanKeywordOrIdentifierOrLiteral(): Token? {
        scanNumber()?.let { return it }
        scanString()?.let { return it }
        if (!isIdentifierStart(char)) return null

        do {
            nextChar()
        } while(!this.isEof() && isIdentifierPart(char))

        val raw = source.substring(prevIndex, index)
        TokenTypes.Keyword.entries
        return when {
            isKeyword(raw) -> newTokenIfNeeded(TokenTypes.Keyword.map[raw]!!)
            isBoolean(raw) -> newTokenIfNeeded(TokenTypes.Literal.Boolean)
            isNull(raw) -> newTokenIfNeeded(TokenTypes.Literal.Null)
            else -> newTokenIfNeeded(TokenTypes.Identifier)
        }
    }

    private fun scanOperator(): Token? {
        if (!isOperator(char.toString())) return null

        var raw = ""
        while (!isEof() && isOperator(raw + char)) {
            raw += char
            nextChar()
        }

        return newTokenIfNeeded(TokenTypes.Operator.map[raw]!!)
    }

    private fun scanNumber(): Token? {
        if (!isDigit(char)) return null

        if (char == '0' && charAt(1) == 'x' && isHexDigit(charAt(2))) {
            index += 3
            while (!isEof() && isHexDigit(char)) {
                nextChar()
            }
            return newTokenIfNeeded(TokenTypes.Literal.Number)
        }

        if (char == '0' && charAt(1) == 'o' && isOctalDigit(charAt(2))) {
            index += 3
            while (!isEof() && isOctalDigit(char)) {
                nextChar()
            }
            return newTokenIfNeeded(TokenTypes.Literal.Number)
        }

        while (!isEof() && isDigit(char)) {
            nextChar()
        }
        return newTokenIfNeeded(TokenTypes.Literal.Number)
    }

    private fun scanString(): Token? {
        if (char !in arrayOf('"', '\'', '`')) return null
        val prefixChar = char

        do {
            nextChar()
            if (char == prefixChar) {
                nextChar()
                break
            }
        } while(!this.isEof() && !isNewLine(char))

        return newTokenIfNeeded(TokenTypes.Literal.String)
    }

    fun charAt(offset: Int): Char {
        if (index + offset >= source.length) {
            return '\u0000'
        }

        return source[index + offset]
    }

    fun nextChar(): Char {
        if (isEof()) return '\u0000'

        index++
        return char
    }

    fun isEof() = index >= length

    fun newTokenIfNeeded(
        type: TokenType
    ): Token? {
        if (prevIndex == index) return null
        return newToken(type)
    }

    fun newToken(
        type: TokenType,
        start: Int = prevIndex,
        end: Int = index,
        updatePrevIndex: Boolean = true
    ): Token {
        val rawContent by lazy { source.substring(start, end) }
        return Token(
            type = type,
            length = end - start,
            start = start,
            line = line,
            column = column,
            raw = { rawContent }
        ).also { if (updatePrevIndex) prevIndex = end }
    }

}