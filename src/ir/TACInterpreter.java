package ir;

import ast.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TACInterpreter {
    public static void execute(List<TACInstruction> instructions, ProgramNode astRoot) {
        System.out.println("\n--- Executing IR (Runtime Output) ---");

        // This acts as our runtime RAM
        Map<String, Integer> memory = new HashMap<>();

        // 1. Pre-populate global class attributes from the AST roots
        if (astRoot != null) {
            for (ClassDefNode clazz : astRoot.classes) {
                for (ASTNode feature : clazz.features) {
                    if (feature instanceof AttributeNode) {
                        AttributeNode attr = (AttributeNode) feature;
                        int initVal = 0;
                        if (attr.init instanceof IntConstNode) {
                            initVal = ((IntConstNode) attr.init).value;
                        }
                        memory.put(attr.name, initVal);
                    }
                }
            }
        }

        // Scan for all labels first to map jump destinations
        Map<String, Integer> labelPositions = new HashMap<>();
        for (int i = 0; i < instructions.size(); i++) {
            TACInstruction inst = instructions.get(i);
            if (inst.op.equals("LABEL")) {
                labelPositions.put(inst.arg1, i);
            }
        }

        int ip = 0; // Instruction Pointer
        while (ip < instructions.size()) {
            TACInstruction inst = instructions.get(ip);

            switch (inst.op) {
                case "LABEL":
                    break;

                case "<":
                    int leftLt = getValue(inst.arg1, memory);
                    int rightLt = getValue(inst.arg2, memory);
                    memory.put(inst.result, (leftLt < rightLt) ? 1 : 0);
                    break;

                case "+":
                    memory.put(inst.result, getValue(inst.arg1, memory) + getValue(inst.arg2, memory));
                    break;

                case "-":
                    memory.put(inst.result, getValue(inst.arg1, memory) - getValue(inst.arg2, memory));
                    break;

                case "=":
                    // Temp register assignments (t0 = ...)
                    memory.put(inst.result, getValue(inst.arg1, memory));
                    break;

                case "<-":
                    // Object variable assignments (number = t2)
                    // arg1 is the destination variable, arg2 contains the value register
                    memory.put(inst.arg1.trim(), getValue(inst.arg2, memory));
                    break;

                case "IF_FALSE_GOTO":
                    int condition = getValue(inst.arg1, memory);
                    if (condition == 0) {
                        ip = labelPositions.get(inst.result);
                    }
                    break;

                case "GOTO":
                    ip = labelPositions.get(inst.result);
                    break;

                case "PRINT":
                    System.out.println(getValue(inst.arg1, memory));
                    break;
            }
            ip++;
        }
        System.out.println("-------------------------------------\n");
    }

    private static int getValue(String arg, Map<String, Integer> memory) {
        if (arg == null) return 0;
        try {
            return Integer.parseInt(arg.trim());
        } catch (NumberFormatException e) {
            return memory.getOrDefault(arg.trim(), 0);
        }
    }
}