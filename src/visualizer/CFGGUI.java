package visualizer;

import ir.TACInstruction;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;

public class CFGGUI extends JFrame {

    public void showCFG(List<TACInstruction> instructions) {
        // Group instructions into basic blocks based on LABELS
        List<BasicBlock> blocks = buildBlocks(instructions);

        CFGPanel panel = new CFGPanel(blocks);

        setTitle("Compiler Control Flow Graph (CFG)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        add(panel);
        setSize(800, 700);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private List<BasicBlock> buildBlocks(List<TACInstruction> instructions) {
        List<BasicBlock> blocks = new ArrayList<>();
        BasicBlock currentBlock = null;

        for (TACInstruction inst : instructions) {
            if (inst.op.equals("LABEL")) {
                if (currentBlock != null) blocks.add(currentBlock);
                currentBlock = new BasicBlock(inst.arg1);
            } else if (currentBlock != null) {
                currentBlock.instructions.add(inst);
            }
        }
        if (currentBlock != null) blocks.add(currentBlock);
        return blocks;
    }

    // ==========================================
    // HELPER CLASSES
    // ==========================================

    class BasicBlock {
        String label;
        List<TACInstruction> instructions = new ArrayList<>();
        int x, y, width, height;

        public BasicBlock(String label) { this.label = label; }
    }

    class CFGPanel extends JPanel {
        List<BasicBlock> blocks;
        double zoomFactor = 1.0;
        int translateX = 400;
        int translateY = 50;
        Point dragStart = null;

        public CFGPanel(List<BasicBlock> blocks) {
            this.blocks = blocks;
            setBackground(new Color(40, 44, 52)); // Dark mode background!

            // Zooming
            addMouseWheelListener(e -> {
                double scaleFactor = (e.getWheelRotation() < 0) ? 1.1 : (1 / 1.1);
                int mouseX = e.getX(), mouseY = e.getY();
                translateX = (int) ((translateX - mouseX) * scaleFactor + mouseX);
                translateY = (int) ((translateY - mouseY) * scaleFactor + mouseY);
                zoomFactor *= scaleFactor;
                repaint();
            });

            // Panning
            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) { dragStart = e.getPoint(); }
            });
            addMouseMotionListener(new MouseMotionAdapter() {
                public void mouseDragged(MouseEvent e) {
                    if (dragStart != null) {
                        translateX += e.getX() - dragStart.x;
                        translateY += e.getY() - dragStart.y;
                        dragStart = e.getPoint();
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

            AffineTransform at = new AffineTransform();
            at.translate(translateX, translateY);
            at.scale(zoomFactor, zoomFactor);
            g2.transform(at);

            drawGraph(g2);
        }

        private void drawGraph(Graphics2D g) {
            int currentY = 0;
            g.setFont(new Font("Consolas", Font.PLAIN, 16));
            FontMetrics fm = g.getFontMetrics();

            // Calculate dimensions and draw blocks
            for (int i = 0; i < blocks.size(); i++) {
                BasicBlock block = blocks.get(i);

                int padding = 15;
                int maxTextWidth = fm.stringWidth("Block: " + block.label);
                for (TACInstruction inst : block.instructions) {
                    maxTextWidth = Math.max(maxTextWidth, fm.stringWidth(inst.toString()));
                }

                block.width = maxTextWidth + (padding * 2);
                block.height = (block.instructions.size() * fm.getHeight()) + (padding * 3) + fm.getHeight();
                block.x = -(block.width / 2); // Center horizontally
                block.y = currentY;

                // Draw Block Background
                g.setColor(new Color(33, 150, 243, 40)); // Semi-transparent blue
                g.fillRoundRect(block.x, block.y, block.width, block.height, 10, 10);
                g.setColor(new Color(33, 150, 243)); // Solid blue border
                g.setStroke(new BasicStroke(2));
                g.drawRoundRect(block.x, block.y, block.width, block.height, 10, 10);

                // Draw Label Header
                g.setColor(new Color(255, 193, 7)); // Yellow
                g.drawString("Label: " + block.label, block.x + padding, block.y + padding + fm.getAscent());
                g.setColor(Color.GRAY);
                g.drawLine(block.x, block.y + padding + fm.getHeight(), block.x + block.width, block.y + padding + fm.getHeight());

                // Draw Instructions
                g.setColor(Color.WHITE);
                int textY = block.y + padding * 2 + fm.getHeight() + fm.getAscent();
                for (TACInstruction inst : block.instructions) {
                    g.drawString(inst.toString(), block.x + padding, textY);
                    textY += fm.getHeight();
                }

                currentY += block.height + 60; // Space for the arrow to the next block
            }

            // Draw Arrows connecting blocks sequentially
            g.setColor(Color.WHITE);
            for (int i = 0; i < blocks.size() - 1; i++) {
                BasicBlock current = blocks.get(i);
                BasicBlock next = blocks.get(i + 1);

                int startX = current.x + (current.width / 2);
                int startY = current.y + current.height;
                int endX = next.x + (next.width / 2);
                int endY = next.y;

                drawArrow(g, startX, startY, endX, endY);
            }
        }

        private void drawArrow(Graphics2D g, int x1, int y1, int x2, int y2) {
            g.drawLine(x1, y1, x2, y2);
            // Draw arrowhead
            int d = 10;
            g.drawLine(x2, y2, x2 - d, y2 - d);
            g.drawLine(x2, y2, x2 + d, y2 - d);
        }
    }
}