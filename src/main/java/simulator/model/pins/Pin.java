
package simulator.model.pins;

import simulator.model.wires.Wire;
import simulator.model.components.Component;

public class Pin {

  private int number;
  private PinType type; // ON or OFF
  private boolean value; // logic value (false = 0, true = 1)
  private Wire connectedWire; // null if open
  private int xOffset;
  private int yOffset;
  private Component parent;

  public Pin(int number, PinType type) {
    this.number = number;
    this.type = type;
    this.value = false; // default LOW
  }

  public void setOffset(int x, int y) {
    this.yOffset = y;
    this.xOffset = x;
  }

  public void setParent(Component parent) {
    this.parent = parent;
  }

  public Component getParent() {
    return parent;
  }

  public int getOffsetX() {
    return xOffset;
  }

  public int getOffsetY() {
    return yOffset;
  }

  public int getNumber() {
    return number;
  }

  public PinType getType() {
    return type;
  }

  public boolean getValue() {
    return value;
  }

  public void setValue(boolean value) {
    this.value = value;
  }

  public Wire getConnectedWire() {
    return connectedWire;
  }

  public void setConnectedWire(Wire wire) {
    this.connectedWire = wire;
  }
}
