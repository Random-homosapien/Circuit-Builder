package simulator.view.canvas;

import simulator.model.circuit.Circuit;
import simulator.model.components.Component;
import simulator.model.components.*;
import simulator.model.io.CircuitData;
import simulator.model.io.CircuitIO;
import simulator.model.pins.Pin;
import simulator.model.pins.PinType;
import simulator.model.wires.Wire;
import simulator.view.render.CircuitRenderer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class CircuitCanvas extends JPanel implements MouseListener, MouseMotionListener {

    private Circuit circuit;
    private Pin selectedPin = null;
    private Wire selectedWire = null;
    
    private Component selectedComponent = null;
    private Component draggedComponent = null;
    private int dragOffsetX, dragOffsetY;
    private boolean didDrag = false;

    private final CircuitRenderer renderer = new CircuitRenderer();

    public CircuitCanvas() {
        setBackground(new Color(245, 245, 246));
        addMouseListener(this);
        addMouseMotionListener(this);
        circuit = new Circuit();
    }

    public Circuit getCircuit() { return circuit; }

    public void saveCircuit() {
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Save Circuit");
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = chooser.getSelectedFile().getAbsolutePath();
                if (!path.endsWith(".json")) path += ".json";
                CircuitData data = circuit.toData();
                CircuitIO.save(data, path);
                System.out.println("Circuit saved to " + path);
            }
        } catch (Exception ex) {
            System.err.println("Save failed: " + ex.getMessage());
        }
    }

    public void loadCircuit() {
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Load Circuit");
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = chooser.getSelectedFile().getAbsolutePath();
                CircuitData data = CircuitIO.load(path);
                circuit = Circuit.fromData(data);
                selectedPin = null;
                selectedComponent = null;
                selectedWire = null;
                repaint();
                System.out.println("Circuit loaded from " + path);
            }
        } catch (Exception ex) {
            System.err.println("Load failed: " + ex.getMessage());
        }
    }

    public void addComponent(String choice) {
        if (choice != null) {
            int id = circuit.generateComponentId();
            Component c = switch (choice) {
                case "AND"    -> new LogicGate(id, GateType.AND, 2);
                case "OR"     -> new LogicGate(id, GateType.OR,  2);
                case "XOR"    -> new LogicGate(id, GateType.XOR, 2);
                case "NOT"    -> new LogicGate(id, GateType.NOT, 1);
                case "LED"    -> new LED(id);
                case "SWITCH" -> new Switch(id);
                default       -> null;
            };

            if (c != null) {
                c.setPosition(Math.max(0, getWidth() / 2 - c.getWidth() / 2), Math.max(0, getHeight() / 2 - c.getHeight() / 2));
                circuit.addComponent(c);
                resolveOverlap(c);
                runSimulation();
                selectedComponent = c;
                repaint();
            }
        }
    }

    private void resolveOverlap(Component c) {
        if (c == null) return;
        boolean overlapping = true;
        int maxAttempts = 100;
        int attempts = 0;
        
        while (overlapping && attempts < maxAttempts) {
            overlapping = false;
            Rectangle r1 = getComponentBounds(c);
            
            for (Component other : circuit.getComponents()) {
                if (c == other) continue;
                Rectangle r2 = getComponentBounds(other);
                if (r1.intersects(r2)) {
                    c.setPosition(c.getX() + 20, c.getY() + 20);
                    overlapping = true;
                    break;
                }
            }
            attempts++;
        }
    }
    
    private Rectangle getComponentBounds(Component c) {
        int w = c.getWidth();
        int h = c.getHeight();
        if (c.getRotation() == 90 || c.getRotation() == 270) {
            int temp = w; w = h; h = temp;
        }
        int cx = c.getX() + c.getWidth() / 2;
        int cy = c.getY() + c.getHeight() / 2;
        return new Rectangle(cx - w / 2, cy - h / 2, w, h);
    }

    public void clearCircuit() {
        int ok = JOptionPane.showConfirmDialog(
            this, "Clear all components?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            circuit = new Circuit();
            selectedPin = null;
            selectedComponent = null;
            selectedWire = null;
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        renderer.render(g, circuit, selectedPin, selectedComponent, selectedWire);
    }

    private Pin findPin(int mx, int my) {
        for (Component c : circuit.getComponents()) {
            for (Pin p : c.getInputPins())  if (hitPin(p, c, mx, my)) return p;
            for (Pin p : c.getOutputPins()) if (hitPin(p, c, mx, my)) return p;
        }
        return null;
    }

    private boolean hitPin(Pin p, Component c, int mx, int my) {
        int px = c.getTransformedPinX(p);
        int py = c.getTransformedPinY(p);
        return Math.abs(mx - px) <= 8 && Math.abs(my - py) <= 8;
    }

    private void handlePinClick(Pin pin) {
        if (selectedPin == null) {
            selectedPin = pin;
            return;
        }
        if (selectedPin == pin) {
            selectedPin = null;
            return;
        }

        // Only allow OUTPUT -> INPUT connections
        Pin from = null, to = null;
        if (selectedPin.getType() == PinType.OUTPUT && pin.getType() == PinType.INPUT) {
            from = selectedPin;
            to = pin;
        } else if (selectedPin.getType() == PinType.INPUT && pin.getType() == PinType.OUTPUT) {
            from = pin;
            to = selectedPin;
        }

        if (from != null && to != null) {
            Wire oldWire = null;
            for (Wire w : circuit.getWires()) {
                if (w.getTo() == to) {
                    oldWire = w;
                    break;
                }
            }
            if (oldWire != null) {
                circuit.getWires().remove(oldWire);
            }

            Wire newWire = new Wire(from, to);
            circuit.addWire(newWire);
            
            try {
                circuit.simulate();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Simulation Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                circuit.getWires().remove(newWire);
                if (oldWire != null) {
                    circuit.addWire(oldWire);
                }
                try { circuit.simulate(); } catch (Exception e2) {}
            }
            repaint();
        }
        selectedPin = null;
    }

    private boolean isPointOnWire(int mx, int my, Wire w) {
        Pin from = w.getFrom();
        Pin to = w.getTo();
        Component c1 = from.getParent();
        Component c2 = to.getParent();
        
        int x1 = c1.getTransformedPinX(from);
        int y1 = c1.getTransformedPinY(from);
        int x2 = c2.getTransformedPinX(to);
        int y2 = c2.getTransformedPinY(to);
        
        int midX = (x1 + x2) / 2;
        
        if (isPointOnLineSegment(mx, my, x1, y1, midX, y1)) return true;
        if (isPointOnLineSegment(mx, my, midX, y1, midX, y2)) return true;
        if (isPointOnLineSegment(mx, my, midX, y2, x2, y2)) return true;
        
        return false;
    }
    
    private boolean isPointOnLineSegment(int px, int py, int x1, int y1, int x2, int y2) {
        int tolerance = 5;
        int minX = Math.min(x1, x2) - tolerance;
        int maxX = Math.max(x1, x2) + tolerance;
        int minY = Math.min(y1, y2) - tolerance;
        int maxY = Math.max(y1, y2) + tolerance;
        
        if (px >= minX && px <= maxX && py >= minY && py <= maxY) {
            if (x1 == x2) return true;
            if (y1 == y2) return true;
        }
        return false;
    }

    private void runSimulation() {
        try { circuit.simulate(); }
        catch (Exception ex) { System.err.println("Simulation: " + ex.getMessage()); }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        didDrag = false;
        int mx = e.getX(), my = e.getY();

        // Check if clicking on a component
        var comps = circuit.getComponents();
        for (int i = comps.size() - 1; i >= 0; i--) {
            Component c = comps.get(i);
            
            // Check transformed bounds (approximate by unrotated for simplicity of clicking, or check precisely)
            if (c.contains(mx, my)) {
                selectedComponent = c;
                
                if (SwingUtilities.isRightMouseButton(e)) {
                    showContextMenu(e.getX(), e.getY(), c);
                    return;
                }
                
                if (SwingUtilities.isLeftMouseButton(e)) {
                    draggedComponent = c;
                    dragOffsetX = mx - c.getX();
                    dragOffsetY = my - c.getY();
                }
                repaint();
                return;
            }
        }
        
        // 3. Clicked empty space
        if (SwingUtilities.isLeftMouseButton(e) && findPin(mx, my) == null) {
            selectedComponent = null;
            repaint();
        }
    }
    
    private void showContextMenu(int x, int y, Component c) {
        JPopupMenu menu = new JPopupMenu();
        
        JMenuItem del = new JMenuItem("Delete");
        del.addActionListener(ev -> {
            circuit.removeComponent(c);
            if (selectedComponent == c) selectedComponent = null;
            runSimulation();
            repaint();
        });
        
        JMenuItem rot = new JMenuItem("Rotate 90°");
        rot.addActionListener(ev -> {
            c.setRotation(c.getRotation() + 90);
            repaint();
        });
        
        JMenuItem flipX = new JMenuItem("Flip Left-Right");
        flipX.addActionListener(ev -> {
            c.setFlipX(!c.isFlipX());
            repaint();
        });
        
        JMenuItem flipY = new JMenuItem("Flip Up-Down");
        flipY.addActionListener(ev -> {
            c.setFlipY(!c.isFlipY());
            repaint();
        });
        
        menu.add(del);
        menu.addSeparator();
        menu.add(rot);
        menu.add(flipX);
        menu.add(flipY);
        
        menu.show(this, x, y);
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (draggedComponent == null) return;
        didDrag = true;
        
        draggedComponent.setPosition(e.getX() - dragOffsetX, e.getY() - dragOffsetY);
        repaint();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (draggedComponent != null) {
            resolveOverlap(draggedComponent);
        }
        draggedComponent = null;
        repaint();
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (didDrag) return;

        int mx = e.getX(), my = e.getY();

        // Shift + Click -> Truth Table
        if (e.isShiftDown() && SwingUtilities.isLeftMouseButton(e)) {
            circuit.printTruthTable();
            return;
        }

        // Right Click on empty space or wire -> Save Circuit or Delete Wire
        if (SwingUtilities.isRightMouseButton(e)) {
            // Check if Right Click is on a wire
            for (Wire w : circuit.getWires()) {
                if (isPointOnWire(mx, my, w)) {
                    circuit.getWires().remove(w);
                    runSimulation();
                    repaint();
                    return;
                }
            }
            
            boolean overComp = false;
            for (Component c : circuit.getComponents()) if (c.contains(mx, my)) overComp = true;
            if (!overComp) {
                saveCircuit();
            }
            return;
        }

        // Middle Click -> Load Circuit
        if (SwingUtilities.isMiddleMouseButton(e)) {
            loadCircuit();
            return;
        }

        // Left Click -> Connect Pin, Select Wire, or Toggle Switch
        if (SwingUtilities.isLeftMouseButton(e)) {
            Pin clicked = findPin(mx, my);
            if (clicked != null) {
                selectedWire = null;
                handlePinClick(clicked);
                repaint();
                return;
            }

            for (Component c : circuit.getComponents()) {
                if (c.contains(mx, my) && c instanceof Switch sw) {
                    selectedWire = null;
                    sw.toggle();
                    runSimulation();
                    repaint();
                    return;
                }
            }

            // Check if clicking a wire to select it
            for (Wire w : circuit.getWires()) {
                if (isPointOnWire(mx, my, w)) {
                    selectedWire = w;
                    selectedComponent = null;
                    selectedPin = null;
                    repaint();
                    return;
                }
            }
            selectedWire = null;
            repaint();
        }
    }

    @Override public void mouseMoved(MouseEvent e)  {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e)  {}
}
