package ast;

public class IdNode extends ExprNode {
    public String name;

    public IdNode(String name) {
        this.name = name;
    }
}