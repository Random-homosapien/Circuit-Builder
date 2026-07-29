
package simulator.model.wires;

import simulator.model.pins.Pin;

public class Wire {

  private Pin from;
  private Pin to;

  public Wire(Pin from, Pin to) {
    this.from = from;
    this.to = to;

    from.setConnectedWire(this);
    to.setConnectedWire(this);
  }

  public void propagate() {
    to.setValue(from.getValue());
  }

  public Pin getFrom() {
    return from;
  }

  public Pin getTo() {
    return to;
  }
}
