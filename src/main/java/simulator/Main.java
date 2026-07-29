package simulator;

import simulator.view.canvas.CircuitCanvas;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

public class Main {

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      JFrame frame = new JFrame("Logic Simulator");
      frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      frame.setSize(1100, 700);
      frame.setLocationRelativeTo(null);

      CircuitCanvas canvas = new CircuitCanvas();

      // ── Menu bar ──────────────────────────────────────
      JMenuBar menuBar = new JMenuBar();

      JMenu fileMenu = new JMenu("File");
      JMenuItem saveItem = new JMenuItem("Save");
      JMenuItem loadItem = new JMenuItem("Load");
      saveItem.setAccelerator(KeyStroke.getKeyStroke("ctrl S"));
      loadItem.setAccelerator(KeyStroke.getKeyStroke("ctrl O"));
      saveItem.addActionListener(e -> canvas.saveCircuit());
      loadItem.addActionListener(e -> canvas.loadCircuit());
      fileMenu.add(saveItem);
      fileMenu.add(loadItem);

      JMenu toolsMenu = new JMenu("Tools");
      JMenuItem clearItem = new JMenuItem("Clear Canvas");
      JMenuItem tableItem = new JMenuItem("Print Truth Table");
      clearItem.addActionListener(e -> canvas.clearCircuit());
      tableItem.addActionListener(e -> canvas.getCircuit().printTruthTable());
      toolsMenu.add(clearItem);
      toolsMenu.addSeparator();
      toolsMenu.add(tableItem);

      menuBar.add(fileMenu);
      menuBar.add(toolsMenu);
      frame.setJMenuBar(menuBar);

      // ── Toolbar ───────────────────────────────────────
      JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
      toolbar.setBackground(Color.WHITE);
      toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(210, 210, 215)));

      String[] labels = { "AND", "OR", "XOR", "NOT", "LED", "SWITCH" };
      String[] types = { "AND", "OR", "XOR", "NOT", "LED", "SWITCH" };

      for (int i = 0; i < labels.length; i++) {
        final String type = types[i];
        JButton btn = makeToolButton(labels[i], type);
        btn.addActionListener(e -> canvas.addComponent(type));
        toolbar.add(btn);
      }

      frame.add(toolbar, BorderLayout.NORTH);
      frame.add(canvas, BorderLayout.CENTER);

      frame.setVisible(true);
    });
  }

  private static JButton makeToolButton(String label, String type) {
    JButton btn = new JButton() {
      @Override
      protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int W = getWidth(), H = getHeight();

        // Background
        if (getModel().isPressed()) {
          g2.setColor(new Color(219, 234, 254));
          g2.fillRoundRect(2, 2, W - 4, H - 4, 10, 10);
          g2.setColor(new Color(59, 130, 246));
          g2.setStroke(new BasicStroke(2f));
          g2.drawRoundRect(2, 2, W - 4, H - 4, 10, 10);
        } else if (getModel().isRollover()) {
          g2.setColor(new Color(244, 244, 246));
          g2.fillRoundRect(2, 2, W - 4, H - 4, 10, 10);
        }

        // Icon centred in upper area
        int iconCX = W / 2;
        int iconCY = (H - 20) / 2 + 4;
        paintIcon(g2, type, iconCX, iconCY, 26);

        // Label
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(new Color(55, 65, 81));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label, (W - fm.stringWidth(label)) / 2, H - 7);

        g2.dispose();
      }
    };
    btn.setPreferredSize(new Dimension(76, 82));
    btn.setFocusPainted(false);
    btn.setBorderPainted(false);
    btn.setContentAreaFilled(false);
    return btn;
  }

  // ─────────────────────────────────────────────────────
  // ICON PAINTER  (cx, cy = icon centre; r = half-size)
  // ─────────────────────────────────────────────────────
  private static void paintIcon(Graphics2D g, String type, int cx, int cy, int r) {
    g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.setColor(new Color(55, 65, 81));

    switch (type) {
      case "AND" -> {
        int lx = cx - r + 4, ty = cy - r + 4, by = cy + r - 4;
        int gh = by - ty;
        g.drawLine(lx, ty, lx + gh / 2, ty);
        g.drawLine(lx, by, lx + gh / 2, by);
        g.drawLine(lx, ty, lx, by);
        g.drawArc(lx, ty, gh, gh, -90, 180);
      }
      case "OR" -> paintOrIcon(g, cx, cy, r);
      case "NOT" -> {
        int lx = cx - r + 4, rx = cx + r - 8, ty = cy - r + 4, by = cy + r - 4;
        g.drawPolygon(new int[]{lx, rx, lx}, new int[]{ty, cy, by}, 3);
        g.drawOval(rx, cy - 4, 8, 8);
      }
      case "XOR" -> {
        paintOrIcon(g, cx, cy, r);
        int lx = cx - r + 4, ty = cy - r + 4, by = cy + r - 4;
        Path2D a = new Path2D.Double();
        a.moveTo(lx - 6, ty);
        a.curveTo(lx - 6 + (by - ty) * 0.30, cy,
                  lx - 6 + (by - ty) * 0.30, cy,
                  lx - 6, by);
        g.draw(a);
      }
      case "LED" -> {
        g.setColor(new Color(250, 220, 0, 180));
        g.fillOval(cx - 10, cy - 12, 20, 20);
        g.setColor(new Color(55, 65, 81));
        g.setStroke(new BasicStroke(2f));
        g.drawOval(cx - 10, cy - 12, 20, 20);
        g.setStroke(new BasicStroke(1.8f));
        g.drawLine(cx - 5, cy + 8,  cx + 5, cy + 8);
        g.drawLine(cx - 5, cy + 11, cx + 5, cy + 11);
        g.drawLine(cx,     cy + 11, cx,     cy + 14);
      }
      case "SWITCH" -> {
        g.setColor(new Color(34, 197, 94));
        g.fillRoundRect(cx - 14, cy - 7, 28, 14, 14, 14);
        g.setColor(Color.WHITE);
        g.fillOval(cx + 1, cy - 7, 13, 14);
        g.setColor(new Color(55, 65, 81));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(cx - 14, cy - 7, 28, 14, 14, 14);
      }
    }
  }

  private static void paintOrIcon(Graphics2D g, int cx, int cy, int r) {
    int lx = cx - r + 4, rx = cx + r - 4;
    int ty = cy - r + 4, by = cy + r - 4;
    Path2D p = new Path2D.Double();
    p.moveTo(lx, ty);
    p.curveTo(cx, ty, rx - 4, cy - (by - ty) / 4.0, rx, cy);
    p.curveTo(rx - 4, cy + (by - ty) / 4.0, cx, by, lx, by);
    p.curveTo(lx + (rx - lx) * 0.28, cy, lx + (rx - lx) * 0.28, cy, lx, ty);
    g.draw(p);
  }
}
