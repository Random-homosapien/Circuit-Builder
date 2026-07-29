
package simulator.model.circuit;

import simulator.model.components.*;
import simulator.model.wires.Wire;
import simulator.model.io.*;
import simulator.model.pins.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

public class Circuit {

  private List<Component> components;
  private List<Wire> wires;
  private int nextComponentId = 0;

  public Circuit() {
    components = new ArrayList<>();
    wires = new ArrayList<>();
  }

  // ---------------------------
  // COMPONENT MANAGEMENT
  // ---------------------------
  public int generateComponentId() {
    return nextComponentId++;
  }

  public void setNextComponentId(int nextId) {
    this.nextComponentId = nextId;
  }

  public void addComponent(Component c) {
    components.add(c);
  }

  public List<Component> getComponents() {
    return components;
  }

  public void removeComponent(Component c) {
    components.remove(c);
    wires.removeIf(w -> w.getFrom().getParent() == c || w.getTo().getParent() == c);
  }


  private List<Switch> getSwitches() {
    List<Switch> res = new ArrayList<>();
    for (Component c : components) {
      if (c instanceof Switch sw) {
        res.add(sw);
      }
    }
    res.sort(Comparator.comparingInt(Component::getId));
    return res;
  }

  private List<LED> getLEDs() {
    List<LED> res = new ArrayList<>();
    for (Component c : components) {
      if (c instanceof LED led) {
        res.add(led);
      }
    }
    res.sort(Comparator.comparingInt(Component::getId));
    return res;
  }

  // ---------------------------
  // FLOATING INPUT
  // ---------------------------
  private void handleFloatingInputs() {

    Set<Pin> drivenInputs = new HashSet<>();

    // 1. Mark all driven input pins
    for (Wire w : wires) {
      drivenInputs.add(w.getTo());
    }

    // 2. For every component, force floating inputs LOW
    for (Component c : components) {
      for (Pin in : c.getInputPins()) {
        if (!drivenInputs.contains(in)) {
          in.setValue(false); // floating → LOW
        }
      }
    }
  }

  // ---------------------------
  // SHORT CIRCUIT
  // ---------------------------
  // TODO : Intensive testing of it needed
  public boolean detectShortCircuits() {

    Map<Pin, List<Pin>> drivers = new HashMap<>();

    for (Wire w : wires) {

      Pin from = w.getFrom();
      Pin to = w.getTo();

      // direction check
      if (from.getType() != PinType.OUTPUT) {
        System.out.println(
            "Invalid connection: non-output pin used as source");
        return true;
      }

      if (to.getType() != PinType.INPUT) {
        System.out.println(
            "Invalid connection: output connected to output");
        return true;
      }

      // track drivers
      drivers.computeIfAbsent(to, k -> new ArrayList<>())
          .add(from);

      // multiple drivers => short circuit
      if (drivers.get(to).size() > 1) {
        System.out.println(
            "Short circuit: input pin " + to.getNumber() +
                " of component " + to.getParent().getId() +
                " driven by multiple outputs");
        return true;
      }
    }

    return false;
  }

  // ---------------------------
  // TRUTH TABLE
  // ---------------------------
  public void printTruthTable() {

    List<Switch> inputs = getSwitches();
    List<LED> outputs = getLEDs();

    int n = inputs.size();
    int rows = 1 << n; // 2^n

    // ---- header ----
    for (Switch s : inputs) {
      System.out.print("S" + s.getId() + " ");
    }
    System.out.print("| ");
    for (LED l : outputs) {
      System.out.print("L" + l.getId() + " ");
    }
    System.out.println();

    // ---- separator ----
    for (int i = 0; i < n; i++)
      System.out.print("--");
    System.out.print("+");
    for (int i = 0; i < outputs.size(); i++)
      System.out.print("--");
    System.out.println();

    // ---- rows ----
    for (int mask = 0; mask < rows; mask++) {

      // 1. set switch states
      for (int i = 0; i < n; i++) {
        boolean bit = ((mask >> i) & 1) == 1;
        inputs.get(i).setState(bit);
      }

      // 2. simulate
      simulate();

      // 3. print inputs
      for (Switch s : inputs) {
        System.out.print((s.getState() ? 1 : 0) + "  ");
      }

      System.out.print("| ");

      // 4. print outputs
      for (LED l : outputs) {
        System.out.print((l.isOn() ? 1 : 0) + "  ");
      }

      System.out.println();
    }
  }

  // ---------------------------
  // WIRE MANAGEMENT
  // ---------------------------
  public void addWire(Wire w) {
    wires.add(w);
  }

  public List<Wire> getWires() {
    return wires;
  }

  // ---------------------------
  // SIMULATION
  // ---------------------------
  public void simulate() {

    if (detectShortCircuits()) {
      throw new RuntimeException("Simulation aborted due to short circuit.");
    }

    handleFloatingInputs();

    Map<Component, Integer> inDegree = new HashMap<>();
    Map<Component, List<Component>> adj = new HashMap<>();
    Queue<Component> q = new ArrayDeque<>();

    // initialize graph
    for (Component c : components) {
      inDegree.put(c, 0);
      adj.put(c, new ArrayList<>());
    }

    // build edges from wires
    for (Wire w : wires) {
      Component from = w.getFrom().getParent();
      Component to = w.getTo().getParent();

      // avoid self-loop safety
      if (from == to)
        continue;

      adj.get(from).add(to);
      inDegree.put(to, inDegree.get(to) + 1);
    }
    for (Component c : components) {
      if (inDegree.get(c) == 0) {
        q.add(c);
      }
    }
    int evaluatedCount = 0;

    while (!q.isEmpty()) {
      Component c = q.poll();

      // 1. evaluate component
      c.evaluate();

      // 2. propagate its outputs
      for (Wire w : wires) {
        if (w.getFrom().getParent() == c) {
          w.propagate();
        }
      }

      evaluatedCount++;

      // 3. reduce indegree of dependents
      for (Component next : adj.get(c)) {
        int deg = inDegree.get(next) - 1;
        inDegree.put(next, deg);

        if (deg == 0) {
          q.add(next);
        }
      }
    }
    if (evaluatedCount != components.size()) {
      throw new RuntimeException("Warning: possible cycle detected – " +
          (components.size() - evaluatedCount) + " component(s) not evaluated.");
    }

  }

  // ---------------------------
  // TODATA
  // ---------------------------
  public CircuitData toData() {
    CircuitData data = new CircuitData();
    data.components = new ArrayList<>();
    data.wires = new ArrayList<>();

    for (Component c : components) {
      ComponentData cd = new ComponentData();
      cd.id = c.getId();
      cd.type = c.getClass().getSimpleName();
      cd.x = c.getX();
      cd.y = c.getY();
      cd.width = c.getWidth();
      cd.height = c.getHeight();
      cd.rotation = c.getRotation();
      cd.flipX = c.isFlipX();
      cd.flipY = c.isFlipY();

      if (c instanceof LogicGate gate) {
        cd.gateType = gate.getType().name();
        cd.inputCount = gate.getInputPins().size();
      }
      if (c instanceof Switch sw) {
        cd.state = sw.getState();
      }

      data.components.add(cd);
    }

    for (Wire w : wires) {
      WireData wd = new WireData();
      wd.fromComponentId = w.getFrom().getParent().getId();
      wd.fromPin = w.getFrom().getNumber();
      wd.toComponentId = w.getTo().getParent().getId();
      wd.toPin = w.getTo().getNumber();

      data.wires.add(wd);
    }

    return data;
  }

  // ---------------------------
  // FROMDATA
  // ---------------------------
  public static Circuit fromData(CircuitData data) {

    Circuit circuit = new Circuit();
    Map<Integer, Component> componentMap = new HashMap<>();

    // ---- 1. Create components ----
    for (ComponentData cd : data.components) {

      Component c = switch (cd.type) {

        case "Switch" -> new Switch(cd.id);

        case "LogicGate" -> {
          GateType type = GateType.valueOf(cd.gateType);
          int inputs = cd.inputCount != null ? cd.inputCount : 2;
          yield new LogicGate(cd.id, type, inputs);
        }

        case "LED" -> new LED(cd.id);

        default -> throw new RuntimeException("Unknown component type: " + cd.type);
      };

      c.setPosition(cd.x, cd.y);
      if (cd.width != null && cd.height != null) c.setSize(cd.width, cd.height);
      if (cd.rotation != null) c.setRotation(cd.rotation);
      if (cd.flipX != null) c.setFlipX(cd.flipX);
      if (cd.flipY != null) c.setFlipY(cd.flipY);

      if (c instanceof Switch sw && cd.state != null) {
        if (cd.state)
          sw.toggle();
      }

      circuit.addComponent(c);
      componentMap.put(cd.id, c);
    }

    // ---- 2. Recreate wires ----
    for (WireData wd : data.wires) {

      Component fromC = componentMap.get(wd.fromComponentId);
      Component toC = componentMap.get(wd.toComponentId);

      Pin fromPin = fromC.getOutputPinByNumber(wd.fromPin);
      Pin toPin = toC.getInputPinByNumber(wd.toPin);

      circuit.addWire(new Wire(fromPin, toPin));
    }

    // ---- 3. Fix next ID ----
    int maxId = -1;
    for (ComponentData cd : data.components) {
      maxId = Math.max(maxId, cd.id);
    }
    circuit.setNextComponentId(maxId + 1);

    circuit.simulate();
    return circuit;
  }
}
