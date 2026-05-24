package ast;

public class BinaryExprNode extends ExprNode {
    public String operator;
    public ExprNode left;
    public ExprNode right;

    public BinaryExprNode(String operator, ExprNode left, ExprNode right) {
        this.operator = operator;
        this.left = left;
        this.right = right;
    }
}