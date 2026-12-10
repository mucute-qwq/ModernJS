@file:Suppress("ObjectPropertyName")

package token

data object TokenTypes {

    data object Eof : TokenType {
        override val content = "eof"
    }

    enum class Keyword(
        override val content: String,
        override val operatorDescriptor: OperatorDescriptor? = null
    ) : TokenType {
        Var("var"),
        Let("let"),
        Const("const"),
        Instanceof("instanceof", OperatorDescriptor(priority = 10, isBinary = true)),
        Delete("delete", OperatorDescriptor(isUnary = true)),
        Typeof("typeof", OperatorDescriptor(isUnary = true)),
        Void("void", OperatorDescriptor(isUnary = true)),
        Break("break"),
        Case("case"),
        Catch("catch"),
        Continue("continue"),
        Debugger("debugger"),
        Default("default"),
        Do("do"),
        Else("else"),
        Finally("finally"),
        For("for"),
        Function("function"),
        If("if"),
        New("new"),
        Return("return"),
        Switch("switch"),
        Throw("throw"),
        Try("try"),
        While("while"),
        With("with"),
        This("this"),
        Super("super"),
        Get("get"),
        Set("set"),
        Using("using"),
        Of("of"),
        Accessor("accessor"),
        In("in", OperatorDescriptor(priority = 10, isBinary = true)),
        Async("async"),
        Await("await"),
        Yield("yield"),
        Static("static"),
        Enum("enum"),
        Class("class"),
        Export("export"),
        Extends("extends"),
        Import("import");

        companion {
            val map = entries.associateBy { it.content }
        }

    }


    enum class Operator(
        override val content: String,
        override val operatorDescriptor: OperatorDescriptor? = null
    ) : TokenType {
        Nullish("??", OperatorDescriptor(priority = 3, isLogical = true)),
        Or("||", OperatorDescriptor(priority = 4, isLogical = true)),
        And("&&", OperatorDescriptor(priority = 5, isLogical = true)),
        BitOr("|", OperatorDescriptor(priority = 6, isBinary = true)),
        BitXOr("^", OperatorDescriptor(priority = 7, isBinary = true)),
        BitAnd("&", OperatorDescriptor(priority = 8, isBinary = true)),
        Shl("<<", OperatorDescriptor(priority = 11, isBinary = true)),
        Sar(">>", OperatorDescriptor(priority = 11, isBinary = true)),
        Shr(">>>", OperatorDescriptor(priority = 11, isBinary = true)),
        Mul("*", OperatorDescriptor(priority = 13, isBinary = true)),
        Div("/", OperatorDescriptor(priority = 13, isBinary = true)),
        Mod("%", OperatorDescriptor(priority = 13, isBinary = true)),
        Exp("**", OperatorDescriptor(priority = 14, isBinary = true, isRightAssociative = true)),
        Add("+", OperatorDescriptor(priority = 12, isBinary = true, isUnary = true)),
        Sub("-", OperatorDescriptor(priority = 12, isBinary = true, isUnary = true)),

        Assign("=", OperatorDescriptor(priority = 2, isAssign = true)),
        NullishAssign("??=", OperatorDescriptor(priority = 2, isAssign = true)),
        OrAssign("||=", OperatorDescriptor(priority = 2, isAssign = true)),
        AndAssign("&&=", OperatorDescriptor(priority = 2, isAssign = true)),
        BitOrAssign("|=", OperatorDescriptor(priority = 2, isAssign = true)),
        BitXOrAssign("^=", OperatorDescriptor(priority = 2, isAssign = true)),
        BitAndAssign("&=", OperatorDescriptor(priority = 2, isAssign = true)),
        ShlAssign("<<=", OperatorDescriptor(priority = 2, isAssign = true)),
        SarAssign(">>=", OperatorDescriptor(priority = 2, isAssign = true)),
        ShrAssign(">>>=", OperatorDescriptor(priority = 2, isAssign = true)),
        MulAssign("*=", OperatorDescriptor(priority = 2, isAssign = true)),
        DivAssign("/=", OperatorDescriptor(priority = 2, isAssign = true)),
        ModAssign("%=", OperatorDescriptor(priority = 2, isAssign = true)),
        ExpAssign("**=", OperatorDescriptor(priority = 2, isAssign = true)),
        AddAssign("+=", OperatorDescriptor(priority = 2, isAssign = true)),
        SubAssign("-=", OperatorDescriptor(priority = 2, isAssign = true)),


        Eq("==", OperatorDescriptor(priority = 9, isBinary = true)),
        EqStrict("===", OperatorDescriptor(priority = 9, isBinary = true)),
        NotEq("!=", OperatorDescriptor(priority = 9, isBinary = true)),
        NotEqStrict("!==", OperatorDescriptor(priority = 9, isBinary = true)),
        LessThan("<", OperatorDescriptor(priority = 10, isBinary = true)),
        GreaterThan(">", OperatorDescriptor(priority = 10, isBinary = true)),
        LessThanEq("<=", OperatorDescriptor(priority = 10, isBinary = true)),
        GreaterThanEq(">=", OperatorDescriptor(priority = 10, isBinary = true)),

        Comma(","),
        Period("."),
        LeftBracket("["),
        QuestionPeriod("?."),
        LeftParen("("),
        RightParen(")"),
        RightBracket("]"),
        LeftBrace("{"),
        Colon(":"),
        Ellipsis("..."),
        Conditional("?"),
        SemiColon(";"),
        RightBrace("}"),
        Arrow("=>"),

        Not("!", OperatorDescriptor(isUnary = true)),
        BitNot("~", OperatorDescriptor(isUnary = true)),
        Inc("++", OperatorDescriptor(isUpdate = true)),
        Dec("--", OperatorDescriptor(isUpdate = true));

        companion {
            val map = entries.associateBy { it.content }
        }

    }

    enum class Literal(
        override val content: String
    ) : TokenType {

        String("string"),
        Number("number"),
        Boolean("boolean"),
        Null("null");

        companion {
            val map = entries.associateBy { it.content }
        }

    }

    data object Identifier : TokenType {
        override val content = "identifier"
    }

}

data class OperatorDescriptor(
    val priority: Int = 0,
    val isBinary: Boolean = false,
    val isLogical: Boolean = false,
    val isUnary: Boolean = false,
    val isUpdate: Boolean = false,
    val isAssign: Boolean = false,
    val isRightAssociative: Boolean = false
)

sealed interface TokenType {

    val content: String

    val operatorDescriptor: OperatorDescriptor? get() = null

}

data class Token(
    val type: TokenType,
    val length: Int = 0,
    val start: Int = 0,
    val line: Int = 0,
    val column: Int = 0,
    val raw: () -> String
) {

    inline val end: Int get() = start + length

    inline val priority get() = type.operatorDescriptor?.priority ?: 0
    inline val isBinary get() = type.operatorDescriptor?.isBinary ?: false

    inline val isLogical get() = type.operatorDescriptor?.isLogical ?: false
    inline val isUnary get() = type.operatorDescriptor?.isUnary ?: false
    inline val isUpdate get() = type.operatorDescriptor?.isUpdate ?: false
    inline val isAssign get() = type.operatorDescriptor?.isAssign ?: false
    inline val isRightAssociative get() = type.operatorDescriptor?.isRightAssociative ?: false

    override fun toString() = "${raw()} -> $type[$start, $end)"

}