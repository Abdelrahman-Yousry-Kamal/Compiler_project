package semantic;
import ast.*;

public class SemanticAnalyzer {
    private SymbolTable symbolTable;
    private int errorCount = 0;

    public SemanticAnalyzer() {
        this.symbolTable = new SymbolTable();
    }

    public void analyze(ProgramNode program) {
        System.out.println("Starting Semantic Analysis");
        for (ClassDefNode classDef : program.classes) {
            analyzeClass(classDef);
        }

        if (errorCount == 0) {
            System.out.println("Semantic Analysis Passed 0 errors.");
        } else {
            System.out.println("Semantic Analysis Failed with " + errorCount + " errors.");
        }
    }

    private void analyzeClass(ClassDefNode classNode) {
        System.out.println("Analyzing class: " + classNode.className);
        symbolTable.enterScope();

        // Pass 1: Add all attributes to the symbol table
        for (ASTNode feature : classNode.features) {
            if (feature instanceof AttributeNode) {
                AttributeNode attr = (AttributeNode) feature;
                symbolTable.put(attr.name, attr.type);
                System.out.println("Registered Attribute: " + attr.name + " of type " + attr.type);
            }
        }

        // Pass 2: Analyze method bodies to check for errors
        for (ASTNode feature : classNode.features) {
            if (feature instanceof MethodNode) {
                MethodNode method = (MethodNode) feature;
                symbolTable.enterScope(); // Enter method scope
                analyzeExpr(method.body);
                symbolTable.exitScope();  // Exit method scope
            }
        }

        symbolTable.exitScope();
    }

    // This method evaluates an expression and returns its Type
    private String analyzeExpr(ExprNode node) {
        if (node instanceof IntConstNode) {
            return "Int";
        }
        else if (node instanceof IdNode) {
            IdNode id = (IdNode) node;
            String type = symbolTable.lookup(id.name);
            if (type == null) {
                reportError("Undeclared variable '" + id.name + "' used.");
                return "Object"; // Fallback to prevent crashing
            }
            return type;
        }
        else if (node instanceof BinaryExprNode) {
            BinaryExprNode binOp = (BinaryExprNode) node;
            String leftType = analyzeExpr(binOp.left);
            String rightType = analyzeExpr(binOp.right);

            // Math operations only work on Ints!
            if (!leftType.equals("Int") || !rightType.equals("Int")) {
                reportError("Type mismatch in math operation. Cannot use '" + binOp.operator + "' on " + leftType + " and " + rightType);
            }
            return "Int";
        }
        else if (node instanceof BlockNode) {
            BlockNode block = (BlockNode) node;
            String lastType = "Object"; // Default

            // Analyze every expression in the block
            for (ExprNode expr : block.expressions) {
                lastType = analyzeExpr(expr);
            }
            return lastType; // Return the type of the last executed expression
        }

        return "Object";
    }

    private void reportError(String message) {
        System.err.println("Semantic Error: " + message);
        errorCount++;
    }
    public int getErrorCount() { return errorCount; }
}