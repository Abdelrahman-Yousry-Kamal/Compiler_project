package ast;

import java.util.List;

public class MethodCallNode extends ExprNode {
    public String methodName;
    public List<ExprNode> args;

    public MethodCallNode(String methodName, List<ExprNode> args) {
        this.methodName = methodName;
        this.args = args;
    }
}