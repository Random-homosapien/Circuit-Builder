package simulator.model.components;

import simulator.model.pins.Pin;
import simulator.model.pins.PinType;
import java.util.ArrayList;
import simulator.util.constants.ComponentSizes;

public class Switch extends Component {

  private boolean state; // ON or OFF

  public Switch(int id) {

    this.id = id;
    this.state = false;
    this.width = ComponentSizes.SWITCH_WIDTH;
    this.height = ComponentSizes.SWITCH_HEIGHT;

    outputPins = new ArrayList<>();
    Pin out = new Pin(1, PinType.OUTPUT);
    out.setParent(this);
    out.setOffset(width, height / 2);

    outputPins.add(out);
  }

  public void toggle() {
    state = !state;
    evaluate();
  }

  public void setState(boolean state) {
    this.state = state;
  }

  public boolean getState() {
    return state;
  }

  @Override
  public void evaluate() {
    outputPins.get(0).setValue(state);
  }
}
