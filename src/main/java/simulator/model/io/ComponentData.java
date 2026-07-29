package simulator.model.io;

public class ComponentData {

  public int id;
  public String type;
  public int x;
  public int y;
  
  public Integer width;
  public Integer height;
  public Integer rotation;
  public Boolean flipX;
  public Boolean flipY;

  public Boolean state; // for Switch
  public String gateType; // for LogicGate
  public Integer inputCount; // for LogicGate
}
