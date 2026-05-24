package ir;

public class TACInstruction {
    public String op;
    public String arg1;
    public String arg2;
    public String result;

    public TACInstruction(String op, String arg1, String arg2, String result) {
        this.op = op;
        this.arg1 = arg1;
        this.arg2 = arg2;
        this.result = result;
    }

    @Override
    public String toString() {
        if (op.equals("LABEL")) {
            return "\n" + arg1 + ":";
        }
        if (op.equals("GOTO")) {
            return "GOTO " + result;
        }
        if (op.equals("IF_FALSE_GOTO")) {
            return "IF NOT " + arg1 + " GOTO " + result;
        }
        if (op.equals("<-")) {
            return arg1 + " = " + arg2; // Print assignment clearly
        }
        if (op.equals("=")) {
            return result + " = " + arg1;
        }
        if (op.equals("PRINT")) {
            return "PRINT " + arg1;
        }
        // Default for math: result = arg1 op arg2
        return result + " = " + arg1 + " " + op + " " + arg2;

    }
}