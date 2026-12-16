package me.felek.phoenix

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.Context
import com.github.ajalt.clikt.core.main
import com.github.ajalt.clikt.core.subcommands
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.arguments.optional
import me.felek.bright.parser.PhoenixLexer
import me.felek.bright.parser.PhoenixParser
import me.felek.fenix.analyzer.Error
import me.felek.fenix.analyzer.SemanticAnalyzer
import me.felek.fenix.ast.ASTVisitor
import me.felek.fenix.compiler.Compiler
import me.felek.fenix.compiler.PhoenixCompiler
import me.felek.fenix.listener.ErrorStrategy
import me.felek.fenix.utils.OtherUtils
import me.felek.fenix.utils.OtherUtils.formatError
import org.antlr.v4.runtime.*
import java.nio.file.Files
import java.nio.file.Paths
import java.util.function.Consumer

/**
 * @className: Runner
 * @author: Felek
 * @date: 29/10/2026 13:46
 */

class Phx : CliktCommand(
    name = "Phoenix root command"
) {
    override fun run() = Unit
}

class Compile : CliktCommand(
    name =  "compile"
) {
    val inputFile: String by argument(name = "inputFile", help = "File to compile")
    val outputFile: String? by argument(name = "outputFile", help = ".class output file name").optional()

    override fun help(context: Context): String {
        return "Compile a .phx file to .class"
    }

    override fun run() {
        val code: String = Files.readString(Paths.get(inputFile))
        val fileName: String = Paths.get(inputFile).fileName.toString().substringBeforeLast('.')
        val result = PhoenixCompiler.compile(code, fileName, inputFile)

        if (result.errors.isNotEmpty()) {
            for (err in result.errors) {
                System.err.println(err)
            }
            return
        }

        for ([name, bytes] in result.classes) {
            val out = if (outputFile != null && name.substringAfterLast('/') == fileName) {
                outputFile!!
            } else {
                "$name.class"
            }

            Paths.get(out).parent?.let {
                Files.createDirectories(it)
            }
            Files.write(Paths.get(out), bytes)
            println("Compiled: $name")
        }
    }
}

fun main(args: Array<String>) = Phx().subcommands(Compile()).main(args)