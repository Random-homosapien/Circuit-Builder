package simulator.model.components;

import simulator.model.pins.Pin;
import simulator.model.pins.PinType;
import simulator.util.constants.ComponentSizes;

import java.util.ArrayList;

public class LED extends Component {

  private boolean on;

  public LED(int id) {
    this.id = id;
    this.width  = ComponentSizes.LED_WIDTH;
    this.height = ComponentSizes.LED_HEIGHT;

    inputPins = new ArrayList<>();
    Pin in = new Pin(1, PinType.INPUT);
    in.setParent(this);
    in.setOffset(0, height / 2);
    inputPins.add(in);
  }

  @Override
  public void evaluate() {
    on = inputPins.get(0).getValue();
  }

  public boolean isOn() {
    return on;
  }
}
