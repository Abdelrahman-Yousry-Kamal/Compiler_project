package visualizer;

import ast.*;
import java.io.FileWriter;
import java.io.IOException;

public class ASTVisualizer {
    private StringBuilder dot;
    private int nodeCounter = 0; // Gives every node a unique ID

    public ASTVisualizer() {
        dot = new StringBuilder();
    }

    private String getNewNodeId() {
        return "node" + (nodeCounter++);
    }

    public void generateDotFile(ProgramNode program, String filename) {
        // DOT file header
        dot.append("digraph AST {\n");
        dot.append("  node [shape=box, fontname=\"Arial\", style=\"filled\", fillcolor=\"#f9f9f9\"];\n");

        String rootId = getNewNodeId();
        dot.append("  ").append(rootId).append(" [label=\"Program\", fillcolor=\"#d3e3fc\"];\n");

        // Traverse the tree
        for (ClassDefNode classDef : program.classes) {
            String classId = visitClass(classDef);
            dot.append("  ").append(rootId).append(" -> ").append(classId).append(";\n");
        }

        dot.append("}\n"); // Close the graph

        // Write to file
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(dot.toString());
            System.out.println("--- AST Visualization generated: " + filename + " ---");
        } catch (IOException e) {
            System.err.println("Error writing DOT file: " + e.getMessage());
        }
    }

    private String visitClass(ClassDefNode classNode) {
        String id = getNewNodeId();
        dot.append("  ").append(id).append(" [label=\"Class: ").append(classNode.className).append("\", fillcolor=\"#c2ead8\"];\n");

        for (ASTNode feature : classNode.features) {
            String featureId = visitFeature(feature);
            dot.append("  ").append(id).append(" -> ").append(featureId).append(";\n");
        }
        return id;
    }

    private String visitFeature(ASTNode feature) {
        String id = getNewNodeId();
        if (feature instanceof AttributeNode) {
            AttributeNode attr = (AttributeNode) feature;
            dot.append("  ").append(id).append(" [label=\"Attribute\\n").append(attr.name).append(" : ").append(attr.type).append("\"];\n");
            if (attr.init != null) {
                String initId = visitExpr(attr.init);
                dot.append("  ").append(id).append(" -> ").append(initId).append(";\n");
            }
        } else if (feature instanceof MethodNode) {
            MethodNode method = (MethodNode) feature;
            dot.append("  ").append(id).append(" [label=\"Method\\n").append(method.name).append("() : ").append(method.returnType).append("\"];\n");
            String bodyId = visitExpr(method.body);
            dot.append("  ").append(id).append(" -> ").append(bodyId).append(";\n");
        }
        return id;
    }

    private String visitExpr(ExprNode expr) {
        String id = getNewNodeId();
        if (expr instanceof IntConstNode) {
            dot.append("  ").append(id).append(" [label=\"").append(((IntConstNode) expr).value).append("\", shape=ellipse];\n");
        } else if (expr instanceof IdNode) {
            dot.append("  ").append(id).append(" [label=\"").append(((IdNode) expr).name).append("\", shape=ellipse];\n");
        } else if (expr instanceof BinaryExprNode) {
            BinaryExprNode bin = (BinaryExprNode) expr;
            dot.append("  ").append(id).append(" [label=\"").append(bin.operator).append("\", shape=circle];\n");

            String leftId = visitExpr(bin.left);
            String rightId = visitExpr(bin.right);
            dot.append("  ").append(id).append(" -> ").append(leftId).append(";\n");
            dot.append("  ").append(id).append(" -> ").append(rightId).append(";\n");
        } else if (expr instanceof BlockNode) {
            BlockNode block = (BlockNode) expr;
            dot.append("  ").append(id).append(" [label=\"Block {}\"];\n");
            for (ExprNode e : block.expressions) {
                String eId = visitExpr(e);
                dot.append("  ").append(id).append(" -> ").append(eId).append(";\n");
            }
        }
        return id;
    }
}