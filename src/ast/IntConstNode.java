package ast;

public class IntConstNode extends ExprNode {
    public int value;

    public IntConstNode(int value) {
        this.value = value;
    }
}