package simulator.view.render;

import simulator.model.circuit.Circuit;
import simulator.model.components.Component;
import simulator.model.components.*;
import simulator.model.pins.Pin;
import simulator.model.wires.Wire;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

public class CircuitRenderer {

  // ── Palette ──────────────────────────────────────────
  private static final Color WIRE_LOW      = new Color(110, 110, 120);
  private static final Color WIRE_HIGH     = new Color(34,  197,  94);
  private static final Color PIN_HIGH      = new Color(34,  197,  94);
  private static final Color PIN_SEL       = new Color(59,  130, 246);
  private static final Color PIN_LOW       = new Color(110, 110, 120);
  private static final Color COMP_BG       = Color.WHITE;
  private static final Color COMP_BORDER   = new Color(190, 190, 200);
  private static final Color GATE_STROKE   = new Color(40,  40,   55);
  private static final Color SW_ON_FG      = new Color(21,  128,  61);
  private static final Color SW_ON_BG      = new Color(220, 252, 231);
  private static final Color SW_OFF_FG     = new Color(100, 100, 110);
  private static final Color SW_OFF_BG     = new Color(245, 245, 247);
  private static final Color LED_ON_FILL   = new Color(253, 224,  71);
  private static final Color LED_OFF_FILL  = new Color(210, 210, 215);
  private static final Color LED_ON_STROKE = new Color(161, 111,   0);
  private static final Color LED_OFF_STROK = new Color(160, 160, 165);

  // ── Entry point ──────────────────────────────────────
  public void render(Graphics g, Circuit circuit, Pin selectedPin, Component selectedComponent, Wire selectedWire) {
    Graphics2D g2 = (Graphics2D) g;
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,   RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

    drawWires(g2, circuit, selectedWire);
    drawComponents(g2, circuit, selectedPin, selectedComponent);
  }

  // ── WIRES ────────────────────────────────────────────
  private void drawWires(Graphics2D g, Circuit circuit, Wire selectedWire) {

    for (Wire w : circuit.getWires()) {
      Pin from = w.getFrom(), to = w.getTo();
      Component c1 = from.getParent(), c2 = to.getParent();

      int x1 = c1.getTransformedPinX(from);
      int y1 = c1.getTransformedPinY(from);
      int x2 = c2.getTransformedPinX(to);
      int y2 = c2.getTransformedPinY(to);

      if (w == selectedWire) {
          g.setStroke(new BasicStroke(3.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
          g.setColor(new Color(250, 140, 0)); // Bright orange highlight
      } else {
          g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
          g.setColor(from.getValue() ? WIRE_HIGH : WIRE_LOW);
      }

      // Orthogonal routing: H → V → H
      int midX = (x1 + x2) / 2;
      g.drawLine(x1, y1, midX, y1);
      g.drawLine(midX, y1, midX, y2);
      g.drawLine(midX, y2, x2, y2);
    }
  }

  // ── COMPONENTS ───────────────────────────────────────
  private void drawComponents(Graphics2D g, Circuit circuit, Pin selectedPin, Component selectedComponent) {
    for (Component c : circuit.getComponents()) {
      
      // Save transform
      AffineTransform oldT = g.getTransform();
      
      // Apply transforms for rotation and flipping
      int cx = c.getX() + c.getWidth() / 2;
      int cy = c.getY() + c.getHeight() / 2;
      
      g.translate(cx, cy);
      g.rotate(Math.toRadians(c.getRotation()));
      if (c.isFlipX()) g.scale(-1, 1);
      if (c.isFlipY()) g.scale(1, -1);
      g.translate(-cx, -cy);

      // Draw the core component shapes
      if      (c instanceof Switch sw)    drawSwitch(g, sw);
      else if (c instanceof LogicGate lg) drawGate(g, lg);
      else if (c instanceof LED led)      drawLED(g, led);

      // Restore transform so pins don't scale or draw incorrectly in absolute coords
      // Actually we should draw pins AFTER restoring transform, using their transformed coordinates
      g.setTransform(oldT);
      
      drawPins(g, c, selectedPin);
      
      if (c == selectedComponent) {
          drawSelectionBox(g, c);
      }
      
      // Draw component label
      String name = "";
      if (c instanceof Switch) name = "S" + c.getId();
      else if (c instanceof LED) name = "L" + c.getId();
      else if (c instanceof LogicGate lg) name = lg.getType().name() + c.getId();
      
      g.setColor(new Color(100, 100, 110));
      g.setFont(new Font("Monospaced", Font.BOLD, 11));
      FontMetrics fm = g.getFontMetrics();
      int labelX = c.getX() + (c.getWidth() - fm.stringWidth(name)) / 2;
      int labelY = c.getY() - 5;
      g.drawString(name, labelX, labelY);
    }
  }
  
  private void drawSelectionBox(Graphics2D g, Component c) {
      g.setColor(new Color(59, 130, 246, 120));
      g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, new float[]{5.0f}, 0.0f));
      g.drawRect(c.getX() - 4, c.getY() - 4, c.getWidth() + 8, c.getHeight() + 8);
  }

  // ── PINS ─────────────────────────────────────────────
  private void drawPins(Graphics2D g, Component c, Pin selectedPin) {
    for (Pin p : c.getInputPins())  drawPin(g, c, p, selectedPin);
    for (Pin p : c.getOutputPins()) drawPin(g, c, p, selectedPin);
  }

  private void drawPin(Graphics2D g, Component c, Pin p, Pin selectedPin) {
    int px = c.getTransformedPinX(p);
    int py = c.getTransformedPinY(p);

    Color fill;
    if      (p == selectedPin) fill = PIN_SEL;
    else if (p.getValue())     fill = PIN_HIGH;
    else                       fill = PIN_LOW;

    g.setColor(fill);
    g.setStroke(new BasicStroke(1.5f));
    g.fillOval(px - 4, py - 4, 8, 8);
    g.setColor(fill.darker());
    g.drawOval(px - 4, py - 4, 8, 8);
    
    g.setColor(new Color(130, 130, 140));
    g.setFont(new Font("Monospaced", Font.PLAIN, 10));
    g.drawString(String.valueOf(p.getNumber()), px - 3, py - 8);
  }

  // ── SWITCH ───────────────────────────────────────────
  private void drawSwitch(Graphics2D g, Switch sw) {
    int x = sw.getX(), y = sw.getY(), w = sw.getWidth(), h = sw.getHeight();

    Color bg     = sw.getState() ? SW_ON_BG  : SW_OFF_BG;
    Color border = sw.getState() ? new Color(34, 197, 94) : COMP_BORDER;
    Color fg     = sw.getState() ? SW_ON_FG  : SW_OFF_FG;

    g.setColor(bg);
    g.fillRoundRect(x, y, w, h, 10, 10);
    g.setColor(border);
    g.setStroke(new BasicStroke(2f));
    g.drawRoundRect(x, y, w, h, 10, 10);

    String label = sw.getState() ? "ON" : "OFF";
    g.setFont(new Font("SansSerif", Font.BOLD, 12));
    FontMetrics fm = g.getFontMetrics();
    g.setColor(fg);
    g.drawString(label, x + (w - fm.stringWidth(label)) / 2,
        y + (h + fm.getAscent() - fm.getDescent()) / 2);
  }

  // ── LOGIC GATE ───────────────────────────────────────
  private void drawGate(Graphics2D g, LogicGate gate) {
    int x = gate.getX(), y = gate.getY(), w = gate.getWidth(), h = gate.getHeight();

    // White box
    g.setColor(COMP_BG);
    g.fillRoundRect(x, y, w, h, 12, 12);
    g.setColor(COMP_BORDER);
    g.setStroke(new BasicStroke(1.5f));
    g.drawRoundRect(x, y, w, h, 12, 12);

    // Gate symbol inside (with 10px padding all around)
    int pad = 10;
    int sx = x + pad, sy = y + pad;
    int sw2 = w - pad * 2, sh = h - pad * 2;

    g.setColor(GATE_STROKE);
    g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

    switch (gate.getType()) {
      case AND -> drawAndSymbol(g, sx, sy, sw2, sh);
      case OR  -> drawOrSymbol(g, sx, sy, sw2, sh);
      case XOR -> drawXorSymbol(g, sx, sy, sw2, sh);
      case NOT -> drawNotSymbol(g, sx, sy, sw2, sh);
    }
  }

  private void drawAndSymbol(Graphics2D g, int x, int y, int w, int h) {
    int lx = x + 2, rx = x + w - h / 2 - 2;
    int ty = y, by = y + h;
    int gh = by - ty;
    g.drawLine(lx, ty, rx, ty);
    g.drawLine(lx, by, rx, by);
    g.drawLine(lx, ty, lx, by);
    g.drawArc(rx - gh / 2, ty, gh, gh, -90, 180);
  }

  private void drawOrSymbol(Graphics2D g, int x, int y, int w, int h) {
    int lx = x + 2, rx = x + w - 2;
    int ty = y, by = y + h, cy = y + h / 2;
    Path2D p = new Path2D.Double();
    p.moveTo(lx, ty);
    p.curveTo(x + w * 0.55, ty, rx - 4, cy - (by - ty) * 0.28, rx, cy);
    p.curveTo(rx - 4, cy + (by - ty) * 0.28, x + w * 0.55, by, lx, by);
    p.curveTo(lx + w * 0.25, cy, lx + w * 0.25, cy, lx, ty);
    g.draw(p);
  }

  private void drawXorSymbol(Graphics2D g, int x, int y, int w, int h) {
    drawOrSymbol(g, x, y, w, h);
    int lx = x + 2;
    int ty = y, by = y + h, cy = y + h / 2;
    Path2D arc = new Path2D.Double();
    arc.moveTo(lx - 7, ty);
    arc.curveTo(lx - 7 + (by - ty) * 0.25, cy,
                lx - 7 + (by - ty) * 0.25, cy,
                lx - 7, by);
    g.draw(arc);
  }

  private void drawNotSymbol(Graphics2D g, int x, int y, int w, int h) {
    int lx = x + 2, rx = x + w - 10;
    int ty = y, by = y + h, cy = y + h / 2;
    g.drawPolygon(new int[]{lx, rx, lx}, new int[]{ty, cy, by}, 3);
    g.drawOval(rx, cy - 4, 9, 9);
  }

  // ── LED / BULB ───────────────────────────────────────
  private void drawLED(Graphics2D g, LED led) {
    int x = led.getX(), y = led.getY();
    int w = led.getWidth(), h = led.getHeight();

    int bulbD  = (int)(Math.min(w, h) * 0.70);          // bulb circle diameter
    int bulbX  = x + (w - bulbD) / 2;      // centred horizontally
    int bulbY  = y + 6;                     // near top of component
    int baseW  = (int)(w * 0.38);
    int baseX  = x + (w - baseW) / 2;
    int baseY  = bulbY + bulbD + 1;

    // Glow when on
    if (led.isOn()) {
      float[] dist  = {0f, 1f};
      Color[] cols  = {new Color(255, 240, 50, 100), new Color(255, 240, 50, 0)};
      RadialGradientPaint glow = new RadialGradientPaint(
          new Point2D.Float(bulbX + bulbD / 2f, bulbY + bulbD / 2f),
          bulbD * 1.3f, dist, cols);
      g.setPaint(glow);
      g.fillOval(bulbX - bulbD / 3, bulbY - bulbD / 3, bulbD * 5 / 3, bulbD * 5 / 3);
    }

    // Outer box
    g.setColor(COMP_BG);
    g.fillRoundRect(x, y, w, h, 12, 12);
    g.setColor(COMP_BORDER);
    g.setStroke(new BasicStroke(1.5f));
    g.drawRoundRect(x, y, w, h, 12, 12);

    // Bulb circle
    g.setColor(led.isOn() ? LED_ON_FILL : LED_OFF_FILL);
    g.fillOval(bulbX, bulbY, bulbD, bulbD);
    g.setColor(led.isOn() ? LED_ON_STROKE : LED_OFF_STROK);
    g.setStroke(new BasicStroke(1.8f));
    g.drawOval(bulbX, bulbY, bulbD, bulbD);

    // Simple filament cross inside bulb (decorative)
    if (led.isOn()) {
      g.setColor(new Color(200, 140, 0, 180));
      g.setStroke(new BasicStroke(1.2f));
      int bCX = bulbX + bulbD / 2, bCY = bulbY + bulbD / 2, r = bulbD / 5;
      g.drawLine(bCX - r, bCY - r, bCX + r, bCY + r);
      g.drawLine(bCX + r, bCY - r, bCX - r, bCY + r);
    }

    // Base lines
    g.setColor(led.isOn() ? LED_ON_STROKE : LED_OFF_STROK);
    g.setStroke(new BasicStroke(2f));
    g.drawLine(baseX, baseY,      baseX + baseW, baseY);
    g.drawLine(baseX, baseY + 4,  baseX + baseW, baseY + 4);
    int midBX = x + w / 2;
    g.drawLine(midBX, baseY + 4, midBX, baseY + 8);
  }
}
