package ast;

public class IfNode extends ExprNode {
    public ExprNode condition;
    public ExprNode thenExpr;
    public ExprNode elseExpr;

    public IfNode(ExprNode condition, ExprNode thenExpr, ExprNode elseExpr) {
        this.condition = condition;
        this.thenExpr = thenExpr;
        this.elseExpr = elseExpr;
    }
}