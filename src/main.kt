import ast.ASTNodes
import interpreter.Interpreter
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.ClassDiscriminatorMode
import kotlinx.serialization.json.Json
import parse.Parser
import token.Token
import token.TokenTypes
import tokenize.Tokenizer
import traverse.traverse
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardOpenOption

@OptIn(ExperimentalSerializationApi::class)
private val json = Json {
    prettyPrint = true
    encodeDefaults = true
    ignoreUnknownKeys = true
    classDiscriminatorMode = ClassDiscriminatorMode.ALL_JSON_OBJECTS
}

fun main() {
    val source = Files.readString(Paths.get("source.js"))

    val tokenizer = Tokenizer(source)
    val tokens = buildList {
        var token: Token
        while (tokenizer.nextToken().also { token = it }.type !is TokenTypes.Eof) {
            add(token)
        }
    }

    Files.writeString(
        Paths.get("tokens.json"), tokens.joinToString(separator = "\n"),
        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
    )

    val parser = Parser(tokens)
    val node = parser.parse()

    Files.writeString(
        Paths.get("ast.json"), json.encodeToString(node),
        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
    )

    val interpreter = Interpreter(node)
    println(interpreter.interpret())
}