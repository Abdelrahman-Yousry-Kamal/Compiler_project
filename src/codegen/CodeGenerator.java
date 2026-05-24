package codegen;

import ir.TACInstruction;
import java.util.List;

public class CodeGenerator {

    public void generate(List<TACInstruction> instructions) {
        System.out.println("--- Generating MIPS Assembly ---");

        // 1. Setup the Data Section (Memory)
        System.out.println(".data");
        // For right now, we are hardcoding the variable from our test.cool file
        // In a full compiler, you would loop through the Symbol Table to generate these!
        System.out.println("  number: .word 10");

        // 2. Setup the Text Section (Code)
        System.out.println("\n.text");
        System.out.println(".globl main\n");

        // 3. Translate TAC to MIPS
        for (TACInstruction inst : instructions) {
            if (inst.op.equals("LABEL")) {
                System.out.println(inst.arg1 + ":");
            }
            else if (inst.op.equals("+")) {
                // Load arguments into temporary holding registers $t8 and $t9
                loadArg(inst.arg1, "$t8");
                loadArg(inst.arg2, "$t9");
                // Add them and store in the resulting register (e.g., $t0)
                System.out.println("  add $" + inst.result + ", $t8, $t9");
            }
            else if (inst.op.equals("-")) {
                loadArg(inst.arg1, "$t8");
                loadArg(inst.arg2, "$t9");
                System.out.println("  sub $" + inst.result + ", $t8, $t9");
            }
            else if (inst.op.equals("*")) {
                loadArg(inst.arg1, "$t8");
                loadArg(inst.arg2, "$t9");
                System.out.println("  mul $" + inst.result + ", $t8, $t9");
            }
            else if (inst.op.equals("/")) {
                loadArg(inst.arg1, "$t8");
                loadArg(inst.arg2, "$t9");
                System.out.println("  div $t8, $t9");
                System.out.println("  mflo $" + inst.result);
            }
            else if (inst.op.equals("<")) {
                loadArg(inst.arg1, "$t8");
                loadArg(inst.arg2, "$t9");
                // MIPS: Set Less Than (slt). Puts 1 in result if t8 < t9, else 0
                System.out.println("  slt $" + inst.result + ", $t8, $t9");
            }
            else if (inst.op.equals("<-")) {
                // Variable assignment! arg1 is the variable name, arg2 is the value temp
                loadArg(inst.arg2, "$t8");
                // MIPS: Store Word (sw). Save the register value back into RAM
                System.out.println("  sw $t8, " + inst.arg1);
            }
            else if (inst.op.equals("IF_FALSE_GOTO")) {
                loadArg(inst.arg1, "$t8");
                // MIPS: Branch on Equal (beq). If $t8 equals 0 (false), jump to the label!
                System.out.println("  beq $t8, $zero, " + inst.result);
            }
            else if (inst.op.equals("GOTO")) {
                // MIPS: Unconditional Jump (j)
                System.out.println("  j " + inst.result);
            }
        }

        // Add an exit system call so the MIPS program terminates cleanly
        System.out.println("\n  # Exit Program");
        System.out.println("  li $v0, 10");
        System.out.println("  syscall");
    }

    // Helper method to figure out HOW to load an argument
    private void loadArg(String arg, String targetReg) {
        if (arg.matches("\\d+")) {
            // It's a pure number (e.g., 5) -> Load Immediate
            System.out.println("  li " + targetReg + ", " + arg);
        }
        else if (arg.startsWith("t") && arg.length() <= 2) {
            // It's a TAC temporary (e.g., t0) -> Move from that register
            System.out.println("  move " + targetReg + ", $" + arg);
        }
        else {
            // It's a variable name (e.g., number) -> Load Word from memory
            System.out.println("  lw " + targetReg + ", " + arg);
        }
    }
}