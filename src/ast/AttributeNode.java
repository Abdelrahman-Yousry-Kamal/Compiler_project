package ast;

public class AttributeNode extends ASTNode {
    public String name;
    public String type;
    public ExprNode init; // Can be null if there is no assignment

    public AttributeNode(String name, String type, ExprNode init) {
        this.name = name;
        this.type = type;
        this.init = init;
    }
}