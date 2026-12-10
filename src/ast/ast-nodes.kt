package ast

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import token.Token
import token.TokenType
import token.TokenTypes.Keyword

data object ASTNodes {

    @Serializable
    sealed interface Expression : ASTNode {

        @Serializable
        data class FunctionExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var id: Identifier? = null,
            var expression: Boolean = false,
            var generator: Boolean = false,
            var async: Boolean = false,
            var params: MutableList<Expression> = mutableListOf(),
            var body: Statement.BlockStatement = Statement.BlockStatement()
        ) : Expression

        @Serializable
        data class AssignmentPattern(
            override var start: Int = 0,
            override var end: Int = 0,
            var left: Expression = Identifier(),
            var right: Expression = Identifier(),
        ) : Expression

        @Serializable
        data class ObjectPattern(
            override var start: Int = 0,
            override var end: Int = 0,
            var properties: MutableList<Property> = mutableListOf(),
        ) : Expression

        @Serializable
        data class ObjectExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var properties: MutableList<Property> = mutableListOf(),
        ) : Expression

        @Serializable
        data class Property(
            override var start: Int = 0,
            override var end: Int = 0,
            var method: Boolean = false,
            var shorthand: Boolean = false,
            var computed: Boolean = false,
            var key: Expression = Identifier(),
            var value: Expression = Identifier(),
            var kind: Kind = Kind.Init,
        ) : Expression {

            @Serializable
            enum class Kind {
                @SerialName("init")
                Init
            }

        }

        @Serializable
        data class SequenceExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var expressions: MutableList<Expression> = mutableListOf(),
        ) : Expression

        @Serializable
        data class AssignmentExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var operator: String = "",
            var left: Expression = Identifier(),
            var right: Expression = Identifier()
        ) : Expression

        @Serializable
        data class ConditionalExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var test: Expression = Identifier(),
            var consequent: Expression = Identifier(),
            var alternate: Expression = Identifier(),
        ) : Expression

        @Serializable
        data class LogicalExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var left: Expression = Identifier(),
            var operator: String = "",
            var right: Expression = Identifier(),
        ) : Expression

        @Serializable
        data class BinaryExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var left: Expression = Identifier(),
            var operator: String = "",
            var right: Expression = Identifier(),
        ) : Expression

        @Serializable
        data class ChainExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var expression: Expression = Identifier(),
        ) : Expression

        @Serializable
        data class CallExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var callee: Expression = Identifier(),
            var arguments: MutableList<Expression> = mutableListOf(),
            var optional: Boolean = false
        ) : Expression

        @Serializable
        data class MemberExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var `object`: Expression = Identifier(),
            var property: Expression = Identifier(),
            var computed: Boolean = false,
            var optional: Boolean = false
        ) : Expression

        @Serializable
        data class UnaryExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var operator: String = "",
            var prefix: Boolean = true,
            var argument: Expression = Identifier(),
        ) : Expression

        @Serializable
        data class UpdateExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var operator: String = "",
            var prefix: Boolean = true,
            var argument: Expression = Identifier(),
        ) : Expression

        @Serializable
        data class AwaitExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var argument: Expression = Identifier(),
        ) : Expression

        @Serializable
        data class NewExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var callee: Expression = Identifier(),
            var arguments: MutableList<Expression> = mutableListOf(),
        ) : Expression

        @Serializable
        data class YieldExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var delegate: Boolean = false,
            var argument: Expression = Identifier(),
        ) : Expression

        @Serializable
        data class ThisExpression(
            override var start: Int = 0,
            override var end: Int = 0
        ) : Expression

        @Serializable
        data class SuperExpression(
            override var start: Int = 0,
            override var end: Int = 0
        ) : Expression

        @Serializable
        data class ArrayExpression(
            override var start: Int = 0,
            override var end: Int = 0,
            var elements: MutableList<Expression?> = mutableListOf(),
        ) : Expression

        @Serializable
        data class ArrayPattern(
            override var start: Int = 0,
            override var end: Int = 0,
            var elements: MutableList<Expression?> = mutableListOf(),
        ) : Expression

        @Serializable
        data class Identifier(
            override var start: Int = 0,
            override var end: Int = 0,
            var name: String = ""
        ) : Expression

        @Serializable
        sealed interface Literal : Expression {

            @Serializable
            data class String(
                override var start: Int = 0,
                override var end: Int = 0,
                var value: kotlin.String = "",
                var raw: kotlin.String = ""
            ) : Literal

            @Serializable
            data class Number(
                override var start: Int = 0,
                override var end: Int = 0,
                var value: Float = 0f,
                var raw: kotlin.String = ""
            ) : Literal

            @Serializable
            data class Boolean(
                override var start: Int = 0,
                override var end: Int = 0,
                var value: kotlin.Boolean = false,
                var raw: kotlin.String = ""
            ) : Literal

            @Serializable
            data class Null(
                override var start: Int = 0,
                override var end: Int = 0
            ) : Literal {

                val value = null
                val raw = "null"

            }

        }

    }

    @Serializable
    sealed interface Statement : ASTNode {

        @Serializable
        data class Program(
            override var start: Int = 0,
            override var end: Int = 0,
            var body: MutableList<Statement> = mutableListOf(),
            var sourceType: SourceType = SourceType.Module
        ) : Statement, ASTScopeNode {

            @Serializable
            enum class SourceType {
                @SerialName("script")
                Script,

                @SerialName("module")
                Module,

                @SerialName("commonjs")
                Commonjs;
            }

        }

        @Serializable
        data class WithStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var `object`: Expression = Expression.Identifier(),
            var body: Statement = EmptyStatement(),
        ) : Statement

        @Serializable
        data class ThrowStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var argument: Expression = Expression.Identifier(),
        ) : Statement

        @Serializable
        data class ReturnStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var argument: Expression? = null,
        ) : Statement

        @Serializable
        data class ForOfStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var await: Boolean = false,
            var left: ASTNode = Expression.Identifier(),
            var right: Expression = Expression.Identifier(),
            var body: Statement = EmptyStatement()
        ) : Statement

        @Serializable
        data class ForInStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var left: ASTNode = Expression.Identifier(),
            var right: Expression = Expression.Identifier(),
            var body: Statement = EmptyStatement()
        ) : Statement

        @Serializable
        data class DebuggerStatement(
            override var start: Int = 0,
            override var end: Int = 0,
        ) : Statement

        @Serializable
        data class BreakStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var label: Expression.Identifier? = null,
        ) : Statement

        @Serializable
        data class ContinueStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var label: Expression.Identifier? = null,
        ) : Statement

        @Serializable
        data class SwitchStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var discriminant: Expression = Expression.Identifier(),
            var cases: MutableList<SwitchCase> = mutableListOf(),
        ) : Statement

        @Serializable
        data class SwitchCase(
            override var start: Int = 0,
            override var end: Int = 0,
            var consequent: MutableList<Statement> = mutableListOf(),
            var test: Expression? = null,
        ) : Statement

        @Serializable
        data class IfStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var test: Expression = Expression.Identifier(),
            var consequent: Statement = EmptyStatement(),
            var alternate: Statement? = null,
        ) : Statement

        @Serializable
        data class TryStatement(
            override var start: Int = 0,
            override var end: Int  = 0,
            var block: BlockStatement = BlockStatement(),
            var handler: CatchClause? = null,
            var finalizer: BlockStatement? = null
        ) : Statement

        @Serializable
        data class CatchClause(
            override var start: Int = 0,
            override var end: Int = 0,
            var param: Expression.Identifier = Expression.Identifier(),
            var body: BlockStatement = BlockStatement()
        ) : Statement

        @Serializable
        data class FunctionDeclaration(
            override var start: Int = 0,
            override var end: Int = 0,
            var id: Expression.Identifier = Expression.Identifier(),
            var expression: Boolean = false,
            var generator: Boolean = false,
            var async: Boolean = false,
            var params: MutableList<Expression> = mutableListOf(),
            var body: BlockStatement = BlockStatement(),
        ) : Statement

        @Serializable
        data class ForStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var init: ASTNode? = null,
            var test: Expression? = null,
            var update: Expression? = null,
            var body: BlockStatement = BlockStatement()
        ) : Statement

        @Serializable
        data class DoWhileStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var body: BlockStatement = BlockStatement(),
            var test: Expression = Expression.Identifier(),
        ) : Statement

        @Serializable
        data class WhileStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var test: Expression = Expression.Identifier(),
            var body: Statement = EmptyStatement()
        ) : Statement

        @Serializable
        data class LabeledStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var body: Statement = EmptyStatement(),
            var label: Expression = Expression.Identifier(),
        ) : Statement

        @Serializable
        data class BlockStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var body: MutableList<Statement> = mutableListOf()
        ) : Statement, ASTScopeNode

        @Serializable
        data class EmptyStatement(
            override var start: Int = 0,
            override var end: Int = 0
        ) : Statement

        @Serializable
        data class ExpressionStatement(
            override var start: Int = 0,
            override var end: Int = 0,
            var expression: Expression = Expression.Identifier(),
        ) : Statement

        @Serializable
        data class VariableDeclaration(
            override var start: Int = 0,
            override var end: Int = 0,
            var declarations: MutableList<VariableDeclarator> = mutableListOf(),
            var kind: Kind = Kind.Var
        ) : Statement {

            @Serializable
            enum class Kind {
                @SerialName("var")
                Var,
                @SerialName("let")
                Let,
                @SerialName("const")
                Const,
                @SerialName("using")
                Using,
                @SerialName("await using")
                AwaitUsing;

                companion {

                    fun fromTokenType(tokenType: TokenType, nextTokenType: TokenType) = when (tokenType) {
                        Keyword.Var -> Var
                        Keyword.Let -> Let
                        Keyword.Const -> Const
                        Keyword.Using -> Using
                        Keyword.Await if nextTokenType === Keyword.Using -> AwaitUsing
                        else -> null
                    }

                    fun fromToken(token: Token, nextToken: Token) = fromTokenType(token.type, nextToken.type)

                }
            }

        }

        @Serializable
        data class VariableDeclarator(
            override var start: Int = 0,
            override var end: Int = 0,
            var id: Expression = Expression.Identifier(),
            var init: Expression? = null,
        ) : Statement

    }

}

@Serializable
sealed interface ASTNode {

    var start: Int

    var end: Int

}

sealed interface ASTScopeNode : ASTNode