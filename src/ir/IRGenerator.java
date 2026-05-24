package ir;

import ast.*;
import java.util.ArrayList;
import java.util.List;

public class IRGenerator {
    private int tempCount = 0;
    public List<TACInstruction> instructions;

    public IRGenerator() {
        this.instructions = new ArrayList<>();
    }

    // Generates a new temporary variable (e.g., t0, t1, t2)
    private String newTemp() {
        return "t" + (tempCount++);
    }

    public void generate(ProgramNode program) {
        System.out.println("--- Generating IR (Three-Address Code) ---");
        for (ClassDefNode classDef : program.classes) {
            for (ASTNode feature : classDef.features) {
                if (feature instanceof MethodNode) {
                    MethodNode method = (MethodNode) feature;
                    // Add a label for the start of the method
                    instructions.add(new TACInstruction("LABEL", method.name, "", ""));
                    generateExpr(method.body);
                }
            }
        }
    }

    private String generateExpr(ExprNode node) {
        if (node instanceof IntConstNode) {
            return String.valueOf(((IntConstNode) node).value);
        }
        else if (node instanceof IdNode) {
            return ((IdNode) node).name;
        }
        else if (node instanceof BinaryExprNode) {
            BinaryExprNode binOp = (BinaryExprNode) node;

            // Recursively generate the left and right sides first
            String leftArg = generateExpr(binOp.left);
            String rightArg = generateExpr(binOp.right);

            // Create a new temp variable to hold the result of this specific operation
            String resultTemp = newTemp();

            // Create the TAC instruction: t0 = leftArg + rightArg
            instructions.add(new TACInstruction(binOp.operator, leftArg, rightArg, resultTemp));

            return resultTemp;
        }
        else if (node instanceof BlockNode) {
            BlockNode block = (BlockNode) node;
            String lastResult = "";
            for (ExprNode expr : block.expressions) {
                lastResult = generateExpr(expr);
            }
            return lastResult;
        }
        else if (node instanceof IfNode) {
            IfNode ifNode = (IfNode) node;

            // 1. Evaluate the condition
            String condTemp = generateExpr(ifNode.condition);

            // 2. Create unique labels for the jumps
            int currentId = tempCount++;
            String elseLabel = "ELSE_BLOCK_" + currentId;
            String endLabel = "END_IF_" + currentId;

            // 3. Generate the TAC for the branches
            instructions.add(new TACInstruction("IF_FALSE_GOTO", condTemp, "", elseLabel));

            // TRUE Branch
            generateExpr(ifNode.thenExpr);
            instructions.add(new TACInstruction("GOTO", "", "", endLabel));

            // FALSE Branch
            instructions.add(new TACInstruction("LABEL", elseLabel, "", ""));
            generateExpr(ifNode.elseExpr);

            // END of IF
            instructions.add(new TACInstruction("LABEL", endLabel, "", ""));
            return "";
        } else if (node instanceof MethodCallNode) {
            MethodCallNode call = (MethodCallNode) node;

            if (call.methodName.equals("print")) {
                // Get the argument passed to print (e.g., the variable 'number')
                IdNode varNode = (IdNode) call.args.get(0);

                // Generate a custom TAC instruction: op="PRINT", arg1=variable name
                instructions.add(new TACInstruction("PRINT", varNode.name, null, null));
            }

        }
        return "";
    }

    public void printIR() {
        for (TACInstruction inst : instructions) {
            if (inst.op.equals("LABEL")) {
                System.out.println("\n" + inst.toString());
            } else {
                System.out.println("  " + inst.toString());
            }
        }
    }
}