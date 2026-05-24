package ast;
import java.util.List;

public class ProgramNode extends ASTNode {
    public List<ClassDefNode> classes;

    public ProgramNode(List<ClassDefNode> classes) {
        this.classes = classes;
    }
}