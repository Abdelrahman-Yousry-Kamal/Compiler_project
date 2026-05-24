import ast.*;
import java.util.ArrayList;
import java.util.List;
public class ASTBuilder extends CoolParserBaseVisitor<ASTNode> {

    @Override
    public ASTNode visitProgram(CoolParser.ProgramContext ctx) {
        List<ClassDefNode> classes = new ArrayList<>();
        // Iterate through all class definitions in the program
        for (CoolParser.Class_defContext classCtx : ctx.class_list().class_def()) {
            classes.add((ClassDefNode) visit(classCtx));
        }
        return new ProgramNode(classes);
    }

    @Override
    public ASTNode visitClass_def(CoolParser.Class_defContext ctx) {
        String className = ctx.TYPEID(0).getText();
        String inherits = null;

        // Check if there is an INHERITS clause
        if (ctx.INHERITS() != null) {
            inherits = ctx.TYPEID(1).getText();
        }

        List<ASTNode> features = new ArrayList<>();
        // Check if the class has features (methods/attributes) inside the braces
        if (ctx.feature_list() != null) {
            for (CoolParser.FeatureContext featureCtx : ctx.feature_list().feature()) {
                features.add(visit(featureCtx));
            }
        }

        return new ClassDefNode(className, inherits, features);
    }

    @Override
    public ASTNode visitExpr(CoolParser.ExprContext ctx) {
        // 1. Is it an Integer Constant?
        if (ctx.INT_CONST() != null) {
            return new IntConstNode(Integer.parseInt(ctx.INT_CONST().getText()));
        }

        // 2. Is it a Binary Math Operation (+, -, *, /)?
        if (ctx.PLUS() != null || ctx.MINUS() != null || ctx.STAR() != null || ctx.SLASH() != null) {
            ExprNode left = (ExprNode) visit(ctx.expr(0));
            ExprNode right = (ExprNode) visit(ctx.expr(1));

            String operator = "";
            if (ctx.PLUS() != null) operator = "+";
            else if (ctx.MINUS() != null) operator = "-";
            else if (ctx.STAR() != null) operator = "*";
            else if (ctx.SLASH() != null) operator = "/";

            return new BinaryExprNode(operator, left, right);
        }

        // Is it a Variable (Object ID) being used?
        // It's an ID if it's an OBJECTID but NOT a method call (no LPAREN) and NOT an assignment (no ASSIGN)
        if (ctx.OBJECTID() != null && ctx.LPAREN() == null && ctx.ASSIGN() == null) {
            return new IdNode(ctx.OBJECTID().getText());
        }
        // Is it a Block { expr; expr; }?
        if (ctx.LBRACE() != null) {
            List<ExprNode> expressions = new java.util.ArrayList<>();
            // Loop through all expressions inside the braces
            for (CoolParser.ExprContext eCtx : ctx.expr()) {
                expressions.add((ExprNode) visit(eCtx));
            }
            return new BlockNode(expressions);
        }
        // Is it a parenthesized expression like: ( expr ) ?
        // We know it is if it has an LPAREN '(' but NO method name (OBJECTID) attached.
        if (ctx.LPAREN() != null && ctx.OBJECTID() == null) {
            return (ExprNode) visit(ctx.expr(0));
        }
        // 1. Is it a Less Than (<) comparison?
        if (ctx.LT() != null) {
            ExprNode left = (ExprNode) visit(ctx.expr(0));
            ExprNode right = (ExprNode) visit(ctx.expr(1));
            return new BinaryExprNode("<", left, right);
        }

        // 2. Is it a Variable Assignment (<-)?
        if (ctx.ASSIGN() != null && ctx.OBJECTID() != null) {
            IdNode varNode = new IdNode(ctx.OBJECTID().getText());
            ExprNode valueNode = (ExprNode) visit(ctx.expr(0));
            return new BinaryExprNode("<-", varNode, valueNode); // Reusing BinaryExpr for simplicity
        }

        // 3. Is it an IF statement?
        if (ctx.IF() != null) {
            ExprNode condition = (ExprNode) visit(ctx.expr(0));
            ExprNode thenBranch = (ExprNode) visit(ctx.expr(1));
            ExprNode elseBranch = (ExprNode) visit(ctx.expr(2));
            return new IfNode(condition, thenBranch, elseBranch);
        }
        if (ctx.OBJECTID() != null && ctx.LPAREN() != null) {
            String name = ctx.OBJECTID().getText();
            List<ExprNode> methodArgs = new ArrayList<>();

            // Loop through and visit all expressions passed inside the parentheses
            for (CoolParser.ExprContext eCtx : ctx.expr()) {
                methodArgs.add((ExprNode) visit(eCtx));
            }
            return new MethodCallNode(name, methodArgs);
        }


        return null;
    }

    @Override
    public ASTNode visitFeature(CoolParser.FeatureContext ctx) {
        // Look at your grammar: Methods have an LPAREN '('
        if (ctx.LPAREN() != null) {
            String name = ctx.OBJECTID().getText();
            String returnType = ctx.TYPEID().getText();

            // Fix: Just call ctx.expr() directly since there is only one expression!
            ExprNode body = (ExprNode) visit(ctx.expr());

            return new MethodNode(name, returnType, body);
        } else {
            // It's an Attribute
            String name = ctx.OBJECTID().getText();
            String type = ctx.TYPEID().getText();
            ExprNode init = null;

            if (ctx.ASSIGN() != null) {
                // Fix: Just call ctx.expr() directly here too!
                init = (ExprNode) visit(ctx.expr());
            }

            return new AttributeNode(name, type, init);
        }

    }

}