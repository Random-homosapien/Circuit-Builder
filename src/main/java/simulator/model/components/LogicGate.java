
package simulator.model.components;

import simulator.model.pins.Pin;
import simulator.model.pins.PinType;
import simulator.util.constants.ComponentSizes;

import java.util.ArrayList;

public class LogicGate extends Component {

  private final GateType type;
  private final int inputCount;

  public LogicGate(int id, GateType type, int inputCount) {
    this.id = id;
    this.type = type;
    this.inputCount = inputCount;

    this.width = ComponentSizes.GATE_WIDTH;
    this.height = ComponentSizes.GATE_BASE_HEIGHT
        + (inputCount - 2) * ComponentSizes.PIN_SPACING;

    inputPins = new ArrayList<>();
    outputPins = new ArrayList<>();

    createPins();
  }

  private void createPins() {

    // input pins (left side)
    for (int i = 0; i < inputCount; i++) {
      Pin in = new Pin(i + 1, PinType.INPUT);
      in.setParent(this);
      in.setOffset(0, 15 + i * ComponentSizes.PIN_SPACING);
      inputPins.add(in);
    }

    // output pin (right center)
    Pin out = new Pin(inputCount + 1, PinType.OUTPUT);
    out.setParent(this);
    out.setOffset(width, height / 2);
    outputPins.add(out);
  }

  @Override
  public void evaluate() {

    boolean result;

    switch (type) {
      case AND -> {
        result = true;
        for (Pin p : inputPins) {
          result &= p.getValue();
        }
      }
      case OR -> {
        result = false;
        for (Pin p : inputPins) {
          result |= p.getValue();
        }
      }
      case XOR -> {
        result = false;
        for (Pin p : inputPins) {
          result ^= p.getValue();
        }
      }
      case NOT -> {
        boolean in = inputPins.get(0).getValue();
        result = !in;
      }
      default -> throw new IllegalStateException("Unknown gate type");
    }

    outputPins.get(0).setValue(result);
  }

  public GateType getType() {
    return type;
  }
}
