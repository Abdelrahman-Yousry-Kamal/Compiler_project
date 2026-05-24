package ast;

public class WhileNode extends ExprNode {
    public ExprNode condition;
    public ExprNode body;

    public WhileNode(ExprNode condition, ExprNode body) {
        this.condition = condition;
        this.body = body;
    }
}