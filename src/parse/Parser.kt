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
            Keyword.Var, Keyword.Let, Keyword.Const, Keyword.Await, Keyword.Using -> parseVariableDeclaration()
            Keyword.Do -> parseDoWhileStatement()
            Keyword.While -> parseWhileStatement()
            Keyword.For -> parseForStatement()
            Keyword.Function, Keyword.Async -> parseFunctionDeclaration()
            Keyword.Try -> parseTryStatement()
            Keyword.If -> parseIfStatement()
            Keyword.Switch -> parseSwitchStatement()
            Keyword.Break -> parseBreakStatement()
            Keyword.Continue -> parseContinueStatement()
            Keyword.Debugger -> parseDebuggerStatement()
            Keyword.Return -> parseReturnStatement()
            Keyword.Throw -> parseThrowStatement()
            Keyword.With -> parseWithStatement()

            Operator.SemiColon -> parseEmptyStatement()
            Operator.LeftBrace -> parseBlockStatement()

            is Identifier if tokenAt(1).type === Operator.Colon -> parseLabeledStatement()

            else -> parseExpressionStatement()

        }
        return statement
    }

    fun parseDebuggerStatement(): Statement.DebuggerStatement {
        val debuggerStatement = startNode(Statement.DebuggerStatement())
        expect(Keyword.Debugger)
        endNode(debuggerStatement)

        semicolon()
        return debuggerStatement
    }

    fun parseReturnStatement(): Statement.ReturnStatement {
        val returnStatement = startNode(Statement.ReturnStatement())
        expect(Keyword.Return)
        if (!canInsertSemicolon()) {
            returnStatement.argument = parseExpression()
        }

        endNode(returnStatement)
        semicolon()
        return returnStatement
    }

    fun parseThrowStatement(): Statement.ThrowStatement {
        val throwStatement = startNode(Statement.ThrowStatement())
        expect(Keyword.Throw)
        throwStatement.argument = parseExpression()

        endNode(throwStatement)
        semicolon()
        return throwStatement
    }

    fun parseWithStatement(): Statement.WithStatement {
        val withStatement = startNode(Statement.WithStatement())
        expect(Keyword.With)
        expect(Operator.LeftParen)
        withStatement.`object` = parseExpression()
        expect(Operator.RightParen)
        withStatement.body = parseStatement()

        return endNode(withStatement)
    }

    fun parseContinueStatement(): Statement.ContinueStatement {
        val continueStatement = startNode(Statement.ContinueStatement())
        expect(Keyword.Continue)

        if (match(Identifier)) continueStatement.label = parseIdentifier()
        endNode(continueStatement)
        semicolon()

        return continueStatement
    }

    fun parseBreakStatement(): Statement.BreakStatement {
        val breakStatement = startNode(Statement.BreakStatement())
        expect(Keyword.Break)

        if (match(Identifier)) breakStatement.label = parseIdentifier()
        endNode(breakStatement)

        semicolon()
        return breakStatement
    }

    fun parseSwitchStatement(): Statement.SwitchStatement {
        val switchStatement = startNode(Statement.SwitchStatement())
        expect(Keyword.Switch)
        expect(Operator.LeftParen)
        switchStatement.discriminant = parseExpression()
        expect(Operator.RightParen)
        expect(Operator.LeftBrace)
        while (!match(Operator.RightBrace)) {
            switchStatement.cases.add(parseSwitchCase())
        }
        expect(Operator.RightBrace)

        return endNode(switchStatement)
    }

    fun parseSwitchCase(): Statement.SwitchCase {
        val switchCase = startNode(Statement.SwitchCase())
        val isDefault = match(Keyword.Default)
        expect(Keyword.Case, Keyword.Default)
        if (!isDefault) switchCase.test = parseExpression()
        expect(Operator.Colon)

        while (!match(Operator.RightBrace, Keyword.Case, Keyword.Default)) {
            switchCase.consequent.add(parseStatement())
        }

        return endNode(switchCase)
    }

    fun parseIfStatement(): Statement.IfStatement {
        val ifStatement = startNode(Statement.IfStatement())
        expect(Keyword.If)
        expect(Operator.LeftParen)
        ifStatement.test = parseExpression()
        expect(Operator.RightParen)
        ifStatement.consequent = parseStatement()

        if (eat(Keyword.Else)) ifStatement.alternate = parseStatement()

        return endNode(ifStatement)
    }

    fun parseTryStatement(): Statement.TryStatement {
        val tryStatement = startNode(Statement.TryStatement())
        expect(Keyword.Try)

        tryStatement.block = parseBlockStatement()
        tryStatement.handler = if (match(Keyword.Catch)) parseCatchClause() else null

        if (tryStatement.handler == null || match(Keyword.Finally)) {
            expect(Keyword.Finally)
            tryStatement.finalizer = parseBlockStatement()
        }

        return endNode(tryStatement)
    }

    fun parseCatchClause(): Statement.CatchClause {
        val catchClause = startNode(Statement.CatchClause())
        expect(Keyword.Catch)
        expect(Operator.LeftParen)
        catchClause.param = parseIdentifier()
        expect(Operator.RightParen)
        catchClause.body = parseBlockStatement()

        return endNode(catchClause)
    }

    fun parseFunctionDeclaration(): Statement.FunctionDeclaration {
        val functionDeclaration = startNode(Statement.FunctionDeclaration())
        functionDeclaration.expression = false
        functionDeclaration.async = eat(Keyword.Async)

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

    fun parseForStatement(): Statement {
        val forStatement = startNode(Statement.ForStatement())
        expect(Keyword.For)
        expect(Operator.LeftParen)

        val init = if (match(Keyword.Var, Keyword.Let, Keyword.Const)) {
            parseVar()
        } else if (match(Operator.SemiColon)) {
            null
        } else {
            parseExpression()
        }

        return when {
            (init is Expression.BinaryExpression && init.operator == "in") || eat(Keyword.In) -> {
                val binaryExpression = init as? Expression.BinaryExpression
                val forInStatement = startNodeAtNode(Statement.ForInStatement(), forStatement)
                forInStatement.left = binaryExpression?.left ?: init!!
                forInStatement.right = binaryExpression?.right ?: parseExpression()
                expect(Operator.RightParen)

                forInStatement.body = parseBlockStatement()
                endNode(forInStatement)
            }

            eat(Keyword.Of) -> {
                val forOfStatement = startNodeAtNode(Statement.ForOfStatement(), forStatement)
                forOfStatement.left = init!!
                forOfStatement.right = parseExpression()
                expect(Operator.RightParen)

                forOfStatement.body = parseBlockStatement()
                endNode(forOfStatement)
            }

            else -> {
                forStatement.init = init
                expect(Operator.SemiColon)
                forStatement.test =
                    if (eat(Operator.SemiColon)) null else parseExpression().also { expect(Operator.SemiColon) }
                forStatement.update = if (match(Operator.RightParen)) null else parseExpression()
                expect(Operator.RightParen)
                forStatement.body = parseBlockStatement()
                endNode(forStatement)
            }
        }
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
        val variableDeclaration = parseVar()
        semicolon()
        return variableDeclaration
    }

    fun parseVar(): Statement.VariableDeclaration {
        val variableDeclaration = startNode(Statement.VariableDeclaration())
        variableDeclaration.kind = Statement.VariableDeclaration.Kind.fromToken(token, tokenAt(1))!!
        if (eat(Keyword.Await)) {
            expect(Keyword.Using)
        } else {
            expect(Keyword.Var, Keyword.Let, Keyword.Const, Keyword.Using)
        }

        do {
            variableDeclaration.declarations.add(parseVariableDeclarator())
        } while (!isEof() && eat(Operator.Comma))

        endNode(variableDeclaration)

        return variableDeclaration
    }

    fun parseVariableDeclarator(): Statement.VariableDeclarator {
        val variableDeclarator = startNode(Statement.VariableDeclarator())
        variableDeclarator.id = parseBindingAtom()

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
        val operators = ArrayDeque<Token>()
        val combined = ArrayDeque<Any>().apply { add(parseMaybeUnaryOrUpdateExpression()) }
        val calculator = ArrayDeque<Expression>()

        while (token.isBinary || token.isLogical) {
            while (operators.isNotEmpty() && operators.last().priority >= token.priority && !token.isRightAssociative) {
                combined.add(operators.removeLast())
            }
            operators.add(token)

            nextToken()
            combined.add(parseMaybeUnaryOrUpdateExpression())
        }

        while (operators.isNotEmpty()) combined.add(operators.removeLast())
        while (combined.isNotEmpty()) {
            val top = combined.removeFirst()
            if (top is Expression) {
                calculator.add(top)
                continue
            }


            val rhs = calculator.removeLast()
            val lhs = calculator.removeLast()
            val operatorToken = (top as Token)

            val expression = when {

                operatorToken.isBinary -> {
                    val binaryExpression = startNodeAtNode(Expression.BinaryExpression(), lhs)
                    binaryExpression.left = lhs
                    binaryExpression.operator = top.raw()
                    binaryExpression.right = rhs
                    endNode(binaryExpression)
                }

                operatorToken.isLogical -> {
                    val logicalExpression = startNodeAtNode(Expression.LogicalExpression(), lhs)
                    logicalExpression.left = lhs
                    logicalExpression.operator = top.raw()
                    logicalExpression.right = rhs
                    endNode(logicalExpression)
                }

                else -> unexpect()
            }
            calculator.add(expression)
        }

        return calculator.removeLast()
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
        match(Keyword.New) -> parseNewExpression()
        match(Keyword.Yield) -> parseYieldExpression()
        match(Keyword.This) -> parseThisExpression()
        match(Keyword.Super) -> parseSuperExpression()
        match(Keyword.Async, Keyword.Function) -> parseFunctionExpression()
        match(Operator.LeftBracket) -> parseArrayExpression()
        match(Operator.LeftBrace) -> parseObjectExpression()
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

    fun parseNewExpression(): Expression.NewExpression {
        val newExpression = startNode(Expression.NewExpression())
        expect(Keyword.New)

        var callee = parseExpression()
        var arguments = mutableListOf<Expression>()
        if (callee is Expression.CallExpression) {
            arguments = callee.arguments
            callee = callee.callee
        }

        if (eat(Operator.LeftParen)) {
            while (!match(Operator.RightParen)) {
                if (!match(Operator.Comma)) {
                    arguments.add(parseMaybeAssignmentExpression())
                }
                eat(Operator.Comma)
            }
            expect(Operator.RightBracket)
        }
        newExpression.callee = callee
        newExpression.arguments = arguments

        return endNode(newExpression)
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

    fun parseFunctionExpression(): Expression.FunctionExpression {
        val functionExpression = startNode(Expression.FunctionExpression())
        functionExpression.expression = false
        functionExpression.async = eat(Keyword.Async)

        expect(Keyword.Function)
        functionExpression.generator = eat(Operator.Mul)
        functionExpression.id = if (match(Identifier)) parseIdentifier() else null
        expect(Operator.LeftParen)
        while (!match(Operator.RightParen)) {
            functionExpression.params.add(parseMaybeAssignmentExpression())
            if (!eat(Operator.Comma)) break
        }
        expect(Operator.RightParen)
        functionExpression.body = parseBlockStatement()

        return endNode(functionExpression)
    }

    fun parseBindingAtom() = when {
        match(Identifier) -> parseIdentifier()
        match(Operator.LeftBracket) -> parseArrayPattern()
        match(Operator.LeftBrace) -> parseObjectPattern()
        else -> unexpect()
    }

    fun parseArrayPattern(): Expression.ArrayPattern {
        val arrayPattern = startNode(Expression.ArrayPattern())
        expect(Operator.LeftBracket)

        while (!match(Operator.RightBracket)) {
            if (!match(Operator.Comma)) {
                arrayPattern.elements.add(parseBindingAtom())
            } else {
                arrayPattern.elements.add(null)
            }
            eat(Operator.Comma)
        }
        expect(Operator.RightBracket)

        return endNode(arrayPattern)
    }

    fun parseObjectPattern(): Expression.ObjectPattern {
        val objectPattern = startNode(Expression.ObjectPattern())
        expect(Operator.LeftBrace)

        while (!match(Operator.RightBrace)) {
            if (!match(Operator.Comma)) {
                objectPattern.properties.add(parseBindingProperty())
            }
            eat(Operator.Comma)
        }
        expect(Operator.RightBrace)
        return endNode(objectPattern)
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

    fun parseObjectExpression(): Expression.ObjectExpression {
        val objectExpression = startNode(Expression.ObjectExpression())
        expect(Operator.LeftBrace)

        while (!match(Operator.RightBrace)) {
            if (!match(Operator.Comma)) {
                objectExpression.properties.add(parseProperty())
            }
            eat(Operator.Comma)
        }
        expect(Operator.RightBrace)
        return endNode(objectExpression)
    }

    fun parseProperty(): Expression.Property {
        val property = startNode(Expression.Property())
        property.key = parseIdentifier()
        property.value = when {
            eat(Operator.Colon) -> parseExpression()
            else -> property.key
        }

        return endNode(property)
    }

    fun parseBindingProperty(): Expression.Property {
        val property = startNode(Expression.Property())
        property.key = parseIdentifier()
        property.value = when {
            eat(Operator.Assign) -> {
                val assignmentPattern = startNodeAtNode(Expression.AssignmentPattern(), property.key)
                assignmentPattern.left = property.key
                assignmentPattern.right = parseMaybeAssignmentExpression()
                endNode(assignmentPattern)
            }

            else -> property.key
        }

        return endNode(property)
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

    private fun canInsertSemicolon(): Boolean {
        if (match(Operator.SemiColon, TokenTypes.Eof, Operator.RightBrace)) {
            return true
        }

        if (tokenAt(-1).line < token.line) {
            return true
        }

        return false
    }

    private fun semicolon() {
        if (canInsertSemicolon()) {
            eat(Operator.SemiColon)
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