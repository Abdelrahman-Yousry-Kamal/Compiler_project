import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;
import ast.*;
import ir.*;
import codegen.*;
import semantic.SemanticAnalyzer;
import visualizer.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String inputFile = "C:\\Users\\abdoy\\IdeaProjects\\Compiler_project\\src\\test.cool";
        CharStream input = CharStreams.fromFileName(inputFile);

        CoolLexer lexer = new CoolLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        CoolParser parser = new CoolParser(tokens);

        ParseTree tree = parser.program();

        // 1. VISUALIZE: Parse Tree (Built-in ANTLR tool)
        System.out.println("Launching Parse Tree UI...");
        org.antlr.v4.gui.Trees.inspect(tree, parser);

        ASTBuilder builder = new ASTBuilder();
        ProgramNode astRoot = (ProgramNode) builder.visit(tree);

        // 2. VISUALIZE: Abstract Syntax Tree
        System.out.println("Launching AST UI...");
        ASTGUI astGui = new ASTGUI();
        astGui.showAST(astRoot);

        SemanticAnalyzer analyzer = new SemanticAnalyzer();
        analyzer.analyze(astRoot);

        if (analyzer.getErrorCount() == 0) {
            IRGenerator irGen = new IRGenerator();
            irGen.generate(astRoot);

            // Prints the TAC to the console using your built-in method
            irGen.printIR();

            // Executes the TAC instructions live in your Java console!
            ir.TACInterpreter.execute(irGen.instructions, astRoot);

            // 3. VISUALIZE: Control Flow Graph (IR)
            System.out.println("Launching CFG UI...");
            CFGGUI cfgGui = new CFGGUI();
            cfgGui.showCFG(irGen.instructions);

            // 4. GENERATE CODE: MIPS Assembly Target
            CodeGenerator codeGen = new CodeGenerator();
            codeGen.generate(irGen.instructions);
        } else {
            System.out.println("Compilation halted due to semantic errors.");
        }
    }
}
