package ast;

public class MethodNode extends ASTNode {
    public String name;
    public String returnType;
    public ExprNode body;

    public MethodNode(String name, String returnType, ExprNode body) {
        this.name = name;
        this.returnType = returnType;
        this.body = body;
    }
}