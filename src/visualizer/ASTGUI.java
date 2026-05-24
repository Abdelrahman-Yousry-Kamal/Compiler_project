package visualizer;

import ast.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;

public class ASTGUI extends JFrame {

    public void showAST(ProgramNode program) {
        DrawNode root = buildTree(program);

        // We no longer use a JScrollPane! The TreePanel handles its own panning and zooming.
        TreePanel panel = new TreePanel(root);

        setTitle("Compiler AST Visualizer (Interactive Graph)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        add(panel);
        setSize(1000, 700); // Made the window slightly bigger by default
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Converts your AST nodes into a generic tree just for drawing
    private DrawNode buildTree(ASTNode node) {
        DrawNode d = new DrawNode();

        if (node instanceof ProgramNode) {
            d.label = "Program";
            for (ClassDefNode c : ((ProgramNode) node).classes) d.children.add(buildTree(c));
        } else if (node instanceof ClassDefNode) {
            d.label = "Class: " + ((ClassDefNode) node).className;
            for (ASTNode f : ((ClassDefNode) node).features) d.children.add(buildTree(f));
        } else if (node instanceof AttributeNode) {
            AttributeNode attr = (AttributeNode) node;
            d.label = attr.name + " : " + attr.type;
            if (attr.init != null) d.children.add(buildTree(attr.init));
        } else if (node instanceof MethodNode) {
            MethodNode method = (MethodNode) node;
            d.label = method.name + "()";
            d.children.add(buildTree(method.body));
        } else if (node instanceof BlockNode) {
            d.label = "Block {}";
            for (ExprNode expr : ((BlockNode) node).expressions) d.children.add(buildTree(expr));
        } else if (node instanceof BinaryExprNode) {
            BinaryExprNode bin = (BinaryExprNode) node;
            d.label = bin.operator;
            d.children.add(buildTree(bin.left));
            d.children.add(buildTree(bin.right));
        } else if (node instanceof IntConstNode) {
            d.label = String.valueOf(((IntConstNode) node).value);
        } else if (node instanceof IdNode) {
            d.label = ((IdNode) node).name;
        } else if (node instanceof IfNode) {
            IfNode ifNode = (IfNode) node;
            d.label = "If Statement";
            // Add the three parts of an IF statement as children
            d.children.add(buildTree(ifNode.condition));
            d.children.add(buildTree(ifNode.thenExpr));
            d.children.add(buildTree(ifNode.elseExpr));
        } else if (node instanceof WhileNode) { // Handled WhileNode as well just in case!
            WhileNode whileNode = (WhileNode) node;
            d.label = "While Loop";
            d.children.add(buildTree(whileNode.condition));
            d.children.add(buildTree(whileNode.body));
        } else if (node instanceof MethodCallNode) {
            // ============================================================
            // ADDED: Handles function/method invocations like print(number)
            // ============================================================
            MethodCallNode call = (MethodCallNode) node;
            d.label = "Call: " + call.methodName + "()";
            for (ExprNode arg : call.args) {
                d.children.add(buildTree(arg));
            }
        } else {
            d.label = "?";
        }

        return d;
    }

    // ==========================================
    // HELPER CLASSES FOR INTERACTIVE GRAPHICS
    // ==========================================

    class DrawNode {
        String label;
        List<DrawNode> children = new ArrayList<>();
        int x, y;
    }

    class TreePanel extends JPanel {
        DrawNode root;
        int verticalGap = 80;

        // --- INTERACTIVITY VARIABLES ---
        double zoomFactor = 1.0;
        int translateX = 500; // Starts the root node centered (assuming 1000px width)
        int translateY = 50;  // Starts a little bit below the top bar
        Point dragStart = null;

        public TreePanel(DrawNode root) {
            this.root = root;
            setBackground(new Color(250, 250, 250)); // Slightly off-white background

            // 1. MOUSE WHEEL TO ZOOM
            addMouseWheelListener(new MouseWheelListener() {
                @Override
                public void mouseWheelMoved(MouseWheelEvent e) {
                    double scaleFactor = (e.getWheelRotation() < 0) ? 1.1 : (1 / 1.1);

                    int mouseX = e.getX();
                    int mouseY = e.getY();
                    translateX = (int) ((translateX - mouseX) * scaleFactor + mouseX);
                    translateY = (int) ((translateY - mouseY) * scaleFactor + mouseY);

                    zoomFactor *= scaleFactor;
                    repaint(); // Redraw the screen
                }
            });

            // 2. CLICK AND DRAG TO PAN
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    dragStart = e.getPoint(); // Remember where the mouse clicked
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    if (dragStart != null) {
                        translateX += e.getX() - dragStart.x;
                        translateY += e.getY() - dragStart.y;
                        dragStart = e.getPoint(); // Update for the next frame
                        repaint();
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Apply our panning and zooming transformations to the graphics camera
            AffineTransform at = new AffineTransform();
            at.translate(translateX, translateY);
            at.scale(zoomFactor, zoomFactor);
            g2.transform(at);

            if (root != null) {
                // Layout the tree in a wide logical space (-2000 to +2000)
                layoutTree(root, -800, 800, 0);
                drawTree(g2, root);
            }
        }

        // Calculates the center point of every node
        private void layoutTree(DrawNode n, int minX, int maxX, int y) {
            n.y = y;
            n.x = (minX + maxX) / 2;

            if (n.children.size() == 1) {
                layoutTree(n.children.get(0), minX, maxX, y + verticalGap);
            } else if (n.children.size() > 1) {
                int sectionWidth = (maxX - minX) / n.children.size();
                for (int i = 0; i < n.children.size(); i++) {
                    layoutTree(n.children.get(i), minX + (i * sectionWidth), minX + ((i + 1) * sectionWidth), y + verticalGap);
                }
            }
        }

        // Draws the actual shapes onto the screen
        private void drawTree(Graphics2D g, DrawNode n) {
            g.setColor(new Color(150, 150, 150));
            g.setStroke(new BasicStroke(2));
            for (DrawNode child : n.children) {
                g.drawLine(n.x, n.y, child.x, child.y);
                drawTree(g, child);
            }

            g.setFont(new Font("Monospaced", Font.BOLD, 16));
            FontMetrics fm = g.getFontMetrics();
            int textWidth = fm.stringWidth(n.label);
            int textHeight = fm.getHeight();
            int padding = 12;
            int boxWidth = textWidth + (padding * 2);
            int boxHeight = textHeight + padding;

            int startX = n.x - (boxWidth / 2);
            int startY = n.y - (boxHeight / 2);

            g.setColor(new Color(230, 245, 255));
            g.fillRoundRect(startX, startY, boxWidth, boxHeight, 15, 15);
            g.setColor(new Color(50, 150, 255));
            g.drawRoundRect(startX, startY, boxWidth, boxHeight, 15, 15);

            g.setColor(Color.BLACK);
            g.drawString(n.label, startX + padding, startY + textHeight - 2);
        }
    }
}