package ast;
import java.util.List;

public class BlockNode extends ExprNode {
    public List<ExprNode> expressions;

    public BlockNode(List<ExprNode> expressions) {
        this.expressions = expressions;
    }
}