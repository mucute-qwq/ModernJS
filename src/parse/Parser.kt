package parse

import ast.ASTNode
import ast.ASTNodes.Expression
import ast.ASTNodes.Statement
import token.Token
import token.TokenType
import token.TokenTypes
import token.TokenTypes.Identifier
import token.TokenTypes.Keyword
import token.TokenTypes.Literal
import token.TokenTypes.Operator
import java.util.*

class Parser(
    val tokens: List<Token>
) {

    var tokenIndex = 0
        private set

    val token: Token get() = tokenAt(0)

    val eofToken = Token(TokenTypes.Eof, tokens.lastOrNull()?.end ?: 0, tokens.lastOrNull()?.end ?: 0) { "" }


    fun parse() = parseProgram()

    fun parseProgram(): Statement.Program {
        val program = startNode(Statement.Program())

        while (!isEof()) {
            program.body.add(parseStatement())
        }

        return endNode(program)
    }

    fun parseStatement(): Statement {
        val statement = when (token.type) {
            Keyword.Var, Keyword.Let, Keyword.Const -> parseVariableDeclaration()
            Keyword.Do -> parseDoWhileStatement()
            Keyword.While -> parseWhileStatement()
            Keyword.For -> parseForStatement()
            Keyword.Function, Keyword.Async -> parseFunctionDeclaration()

            Operator.SemiColon -> parseEmptyStatement()
            Operator.LeftBrace -> parseBlockStatement()

            is Identifier if tokenAt(1).type === Operator.Colon -> parseLabeledStatement()

            else -> parseExpressionStatement()

        }
        return statement
    }

    fun parseFunctionDeclaration(): Statement.FunctionDeclaration {
        val functionDeclaration = startNode(Statement.FunctionDeclaration())
        functionDeclaration.expression = false
        functionDeclaration.async = match(Keyword.Async)

        eat(Keyword.Async)
        expect(Keyword.Function)
        functionDeclaration.generator = eat(Operator.Mul)
        functionDeclaration.id = parseIdentifier()
        expect(Operator.LeftParen)
        while (!match(Operator.RightParen)) {
            functionDeclaration.params.add(parseMaybeAssignmentExpression())
            if (!eat(Operator.Comma)) break
        }
        expect(Operator.RightParen)
        functionDeclaration.body = parseBlockStatement()

        return endNode(functionDeclaration)
    }

    fun parseForStatement(): Statement.ForStatement {
        val forStatement = startNode(Statement.ForStatement())
        expect(Keyword.For)
        expect(Operator.LeftParen)
        forStatement.init = if (eat(Operator.SemiColon)) null else parseExpression().also { expect(Operator.SemiColon) }
        forStatement.test = if (eat(Operator.SemiColon)) null else parseExpression().also { expect(Operator.SemiColon) }
        forStatement.update = if (match(Operator.RightParen)) null else parseExpression()
        expect(Operator.RightParen)
        forStatement.body = parseBlockStatement()

        return forStatement
    }

    fun parseDoWhileStatement(): Statement.DoWhileStatement {
        val doWhileStatement = startNode(Statement.DoWhileStatement())
        expect(Keyword.Do)
        doWhileStatement.body = parseBlockStatement()
        expect(Keyword.While)
        expect(Operator.LeftParen)
        doWhileStatement.test = parseExpression()
        expect(Operator.RightParen)

        endNode(doWhileStatement)

        semicolon()
        return doWhileStatement
    }

    fun parseWhileStatement(): Statement.WhileStatement {
        val whileStatement = startNode(Statement.WhileStatement())
        expect(Keyword.While)
        expect(Operator.LeftParen)
        whileStatement.test = parseExpression()
        expect(Operator.RightParen)
        whileStatement.body = parseStatement()

        return endNode(whileStatement)
    }

    fun parseLabeledStatement(): Statement.LabeledStatement {
        val labeledStatement = startNode(Statement.LabeledStatement())
        labeledStatement.label = parseIdentifier()

        expect(Operator.Colon)
        labeledStatement.body = parseStatement()

        return endNode(labeledStatement)
    }

    fun parseBlockStatement(): Statement.BlockStatement {
        val blockStatement = startNode(Statement.BlockStatement())
        expect(Operator.LeftBrace)

        while (!match(Operator.RightBrace)) blockStatement.body.add(parseStatement())
        expect(Operator.RightBrace)

        return endNode(blockStatement)
    }

    fun parseEmptyStatement(): Statement.EmptyStatement {
        val emptyStatement = startNode(Statement.EmptyStatement())
        expect(Operator.SemiColon)

        return endNode(emptyStatement)
    }

    fun parseVariableDeclaration(): Statement.VariableDeclaration {
        val variableDeclaration = startNode(Statement.VariableDeclaration())
        variableDeclaration.kind = Statement.VariableDeclaration.Kind.fromToken(token)!!
        expect(Keyword.Var, Keyword.Let, Keyword.Const)

        do {
            variableDeclaration.declarations.add(parseVariableDeclarator())
        } while(!isEof() && eat(Operator.Comma))

        endNode(variableDeclaration)

        semicolon()
        return variableDeclaration
    }

    fun parseVariableDeclarator(): Statement.VariableDeclarator {
        val variableDeclarator = startNode(Statement.VariableDeclarator())
        variableDeclarator.id = parseIdentifier()

        if (eat(Operator.Assign)) variableDeclarator.init = parseMaybeAssignmentExpression()

        return endNode(variableDeclarator)
    }

    fun parseExpressionStatement(): Statement.ExpressionStatement {
        val expressionStatement = startNode(Statement.ExpressionStatement())
        expressionStatement.expression = parseExpression()
        endNode(expressionStatement)

        semicolon()
        return expressionStatement
    }

    fun parseExpression(): Expression {
        val expression = parseMaybeAssignmentExpression()

        if (match(Operator.Comma)) {
            val sequenceExpression = startNodeAtNode(Expression.SequenceExpression(), expression)
            sequenceExpression.expressions.add(expression)
            while (eat(Operator.Comma)) {
                sequenceExpression.expressions.add(parseMaybeAssignmentExpression())
            }
            return endNode(sequenceExpression)
        }

        return expression
    }

    private fun parseMaybeAssignmentExpression(): Expression {
        val lhs = parseMaybeConditionalExpression()

        if (token.isAssign) {
            val assignmentExpression = startNodeAtNode(Expression.AssignmentExpression(), lhs)
            assignmentExpression.operator = token.raw()
            assignmentExpression.left = lhs

            nextToken()
            assignmentExpression.right = parseMaybeAssignmentExpression()
            return endNode(assignmentExpression)
        }

        return lhs
    }

    private fun parseMaybeConditionalExpression(): Expression {
        val test = parseExprOps()

        if (eat(Operator.Conditional)) {
            val conditionalExpression = startNodeAtNode(Expression.ConditionalExpression(), test)
            conditionalExpression.test = test
            conditionalExpression.consequent = parseMaybeAssignmentExpression()

            expect(Operator.Colon)
            conditionalExpression.alternate = parseMaybeAssignmentExpression()
            return endNode(conditionalExpression)
        }

        return test
    }

    private fun parseExprOps(): Expression {
        val operators = Stack<Token>()
        val combined = LinkedList<Any>().apply { add(parseMaybeUnaryOrUpdateExpression()) }
        val calculator = Stack<Expression>()

        while (token.isBinary) {
            while (operators.isNotEmpty() && operators.peek().priority >= token.priority && !token.isRightAssociative) {
                combined.add(operators.pop())
            }
            operators.push(token)

            nextToken()
            combined.add(parseMaybeUnaryOrUpdateExpression())
        }

        while (operators.isNotEmpty()) combined.add(operators.pop())
        while (combined.isNotEmpty()) {
            val top = combined.removeFirst()
            if (top is Expression) {
                calculator.push(top)
                continue
            }

            val rhs = calculator.pop()
            val lhs = calculator.pop()
            val binaryExpression = startNodeAtNode(Expression.BinaryExpression(), lhs)
            binaryExpression.left = lhs
            binaryExpression.operator = (top as Token).raw()
            binaryExpression.right = rhs
            calculator.push(endNode(binaryExpression))
        }

        return calculator.pop()
    }

    private fun parseMaybeUnaryOrUpdateExpression(): Expression {
        if (token.isUnary) {
            val unaryExpression = startNode(Expression.UnaryExpression())
            unaryExpression.operator = token.raw()

            nextToken()
            unaryExpression.argument = parseMaybeUnaryOrUpdateExpression()
            return endNode(unaryExpression)
        }

        if (token.isUpdate) {
            val updateExpression = startNode(Expression.UpdateExpression())
            updateExpression.operator = token.raw()

            nextToken()
            updateExpression.argument = parseMaybeUnaryOrUpdateExpression()
            return endNode(updateExpression)
        }

        val exprSubscript = parseExprSubscripts()

        if (token.isUpdate) {
            val updateExpression = startNodeAtNode(Expression.UpdateExpression(), exprSubscript)
            updateExpression.argument = exprSubscript
            updateExpression.prefix = false
            updateExpression.operator = token.raw()

            nextToken()
            return endNode(updateExpression)
        }

        return exprSubscript
    }

    private fun parseExprSubscripts(): Expression {
        var exprAtom = parseExprAtom()
        var chain = false

        while (
            eat(Operator.Period) || match(Operator.QuestionPeriod, Operator.LeftBracket, Operator.LeftParen)
        ) {
            var computed = false
            var optional = false
            var call = false

            if (eat(Operator.QuestionPeriod)) optional = true
            if (eat(Operator.LeftBracket)) computed = true
            if (eat(Operator.LeftParen)) call = true


            if (optional) chain = true

            if (!call) {
                val memberExpression = startNodeAtNode(Expression.MemberExpression(), exprAtom)
                memberExpression.`object` = exprAtom
                memberExpression.property =
                    if (computed) parseExpression().also { expect(Operator.RightBracket) } else parseIdentifier()
                memberExpression.computed = computed
                memberExpression.optional = optional
                exprAtom = endNode(memberExpression)
            } else {
                val callExpression = startNodeAtNode(Expression.CallExpression(), exprAtom)
                callExpression.callee = exprAtom
                callExpression.optional = optional
                while (!match(Operator.RightParen)) {
                    callExpression.arguments.add(parseMaybeAssignmentExpression())
                    if (!eat(Operator.Comma)) break
                }

                expect(Operator.RightParen)
                exprAtom = endNode(callExpression)
            }
        }

        if (chain) {
            val chainExpression = startNodeAtNode(Expression.ChainExpression(), exprAtom)
            chainExpression.expression = exprAtom
            exprAtom = endNode(chainExpression)
        }

        return exprAtom
    }

    private fun parseExprAtom() = when {
        eat(Operator.LeftParen) -> parseExpression().also { expect(Operator.RightParen) }
        match(Keyword.Await) -> parseAwaitExpression()
        match(Keyword.Yield) -> parseYieldExpression()
        match(Keyword.This) -> parseThisExpression()
        match(Keyword.Super) -> parseSuperExpression()
        match(Operator.LeftBracket) -> parseArrayExpression()
        match(Identifier) -> parseIdentifier()
        token.type is Literal -> parseLiteral()

        else -> unexpect()
    }

    fun parseAwaitExpression(): Expression.AwaitExpression {
        val awaitExpression = startNode(Expression.AwaitExpression())
        expect(Keyword.Await)

        awaitExpression.argument = parseExpression()
        return endNode(awaitExpression)
    }

    fun parseYieldExpression(): Expression.YieldExpression {
        val yieldExpression = startNode(Expression.YieldExpression())
        expect(Keyword.Yield)

        yieldExpression.argument = parseExpression()
        return endNode(yieldExpression)
    }

    fun parseThisExpression(): Expression.ThisExpression {
        val thisExpression = startNode(Expression.ThisExpression())
        expect(Keyword.This)

        return endNode(thisExpression)
    }

    fun parseSuperExpression(): Expression.SuperExpression {
        val superExpression = startNode(Expression.SuperExpression())
        expect(Keyword.Super)

        return endNode(superExpression)
    }

    fun parseArrayExpression(): Expression.ArrayExpression {
        val arrayExpression = startNode(Expression.ArrayExpression())
        expect(Operator.LeftBracket)

        while (!match(Operator.RightBracket)) {
            if (!match(Operator.Comma)) {
                arrayExpression.elements.add(parseMaybeAssignmentExpression())
            } else {
                arrayExpression.elements.add(null)
            }
            eat(Operator.Comma)
        }
        expect(Operator.RightBracket)

        return endNode(arrayExpression)
    }

    fun parseIdentifier(): Expression.Identifier {
        val identifier = startNode(Expression.Identifier())
        identifier.name = token.raw()

        expect(Identifier)
        return endNode(identifier)
    }

    fun parseLiteral() = when (token.type) {
        Literal.String -> parseStringLiteral()
        Literal.Number -> parseNumberLiteral()
        Literal.Boolean -> parseBooleanLiteral()
        Literal.Null -> parseNullLiteral()
        else -> unexpect()
    }

    fun parseStringLiteral(): Expression.Literal.String {
        val raw = this.token.raw()
        val value = raw.substring(1, raw.length - 1)
        val stringLiteral = startNode(Expression.Literal.String())
        stringLiteral.value = value
        stringLiteral.raw = raw

        expect(Literal.String)
        return endNode(stringLiteral)
    }

    fun parseNumberLiteral(): Expression.Literal.Number {
        val raw = this.token.raw()
        val value = raw.toFloat()
        val numberLiteral = startNode(Expression.Literal.Number())
        numberLiteral.value = value
        numberLiteral.raw = raw

        expect(Literal.Number)
        return endNode(numberLiteral)
    }

    fun parseBooleanLiteral(): Expression.Literal.Boolean {
        val raw = this.token.raw()
        val value = raw.toBooleanStrict()
        val booleanLiteral = startNode(Expression.Literal.Boolean())
        booleanLiteral.value = value
        booleanLiteral.raw = raw

        expect(Literal.Boolean)
        return endNode(booleanLiteral)
    }

    fun parseNullLiteral(): Expression.Literal.Null {
        val nullLiteral = startNode(Expression.Literal.Null())

        expect(Literal.Null)
        return endNode(nullLiteral)
    }

    private fun semicolon() {

        if (eat(Operator.SemiColon) || match(TokenTypes.Eof, Operator.RightBrace)) {
            return
        }

        if (tokenAt( -1).line < token.line) {
            return
        }


        unexpect()
    }

    private fun <T : ASTNode> startNodeAtNode(astNode: T, atNode: ASTNode): T {
        astNode.start = atNode.start
        return astNode
    }

    private fun <T : ASTNode> startNode(astNode: T): T {
        astNode.start = this.token.start
        return astNode
    }

    private fun <T : ASTNode> endNode(astNode: T): T {
        astNode.end = this.token.start
        return astNode
    }

    fun match(vararg types: TokenType): Boolean {
        return token.type in types
    }

    fun eat(vararg types: TokenType): Boolean {
        if (match(*types)) {
            nextToken()
            return true
        }
        return false
    }

    fun expect(vararg types: TokenType) {
        if (eat(*types)) {
            return
        }

        unexpect()
    }

    fun unexpect(
        index: Int = token.start,
    ): Nothing = unexpect("unexpected token ${token.type}(raw=\"${token.raw()}\") at index $index")

    fun unexpect(
        message: String
    ): Nothing {
        throw SyntaxException(message)
    }

    fun tokenAt(offset: Int) = tokens.getOrNull(tokenIndex + offset) ?: eofToken

    fun nextToken(): Token {
        tokenIndex++
        return token
    }

    fun isEof() = tokenIndex >= tokens.size

    class SyntaxException(message: String) : RuntimeException(message)

}