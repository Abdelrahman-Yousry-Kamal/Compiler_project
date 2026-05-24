package ast;
import java.util.List;

public class ClassDefNode extends ASTNode {
    public String className;
    public String inherits;
    public List<ASTNode> features;

    public ClassDefNode(String className, String inherits, List<ASTNode> features) {
        this.className = className;
        this.inherits = inherits;
        this.features = features;
    }
}