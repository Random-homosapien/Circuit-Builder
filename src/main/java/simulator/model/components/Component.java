package simulator.model.components;

import simulator.model.pins.Pin;
import java.util.ArrayList;
import java.util.List;

public abstract class Component {

  protected int id;
  protected int x, y;
  protected int width, height;

  protected List<Pin> inputPins = new ArrayList<>();
  protected List<Pin> outputPins = new ArrayList<>();

  protected int rotation = 0; // 0, 90, 180, 270
  protected boolean flipX = false;
  protected boolean flipY = false;


  public void setPosition(int x, int y) {
    this.x = x;
    this.y = y;
  }

  public void setSize(int width, int height) {
    this.width = width;
    this.height = height;
  }

  public boolean contains(int px, int py) {
    return px >= x && px <= x + width &&
        py >= y && py <= y + height;
  }

  public int getX() {
    return x;
  }

  public int getY() {
    return y;
  }

  public int getId() {
    return id;
  }

  public int getWidth() {
    return width;
  }

  public int getHeight() {
    return height;
  }

  public List<Pin> getInputPins() {
    return inputPins;
  }

  public List<Pin> getOutputPins() {
    return outputPins;
  }

  public Pin getInputPinByNumber(int number) {
    for (Pin p : inputPins) {
      if (p.getNumber() == number) {
        return p;
      }
    }
    throw new RuntimeException("Input pin not found: " + number);
  }

  public Pin getOutputPinByNumber(int number) {
    for (Pin p : outputPins) {
      if (p.getNumber() == number) {
        return p;
      }
    }
    throw new RuntimeException("Output pin not found: " + number);
  }

  public void setRotation(int rot) { this.rotation = (rot % 360 + 360) % 360; }
  public int getRotation() { return rotation; }
  public void setFlipX(boolean flip) { this.flipX = flip; }
  public boolean isFlipX() { return flipX; }
  public void setFlipY(boolean flip) { this.flipY = flip; }
  public boolean isFlipY() { return flipY; }

  public int getTransformedPinX(Pin p) {
    int cx = width / 2;
    int cy = height / 2;
    int dx = p.getOffsetX() - cx;
    int dy = p.getOffsetY() - cy;

    if (flipX) dx = -dx;
    if (flipY) dy = -dy;

    if (rotation == 90) { int t = dx; dx = -dy; dy = t; }
    else if (rotation == 180) { dx = -dx; dy = -dy; }
    else if (rotation == 270) { int t = dx; dx = dy; dy = -t; }

    return getX() + cx + dx;
  }

  public int getTransformedPinY(Pin p) {
    int cx = width / 2;
    int cy = height / 2;
    int dx = p.getOffsetX() - cx;
    int dy = p.getOffsetY() - cy;

    if (flipX) dx = -dx;
    if (flipY) dy = -dy;

    if (rotation == 90) { int t = dx; dx = -dy; dy = t; }
    else if (rotation == 180) { dx = -dx; dy = -dy; }
    else if (rotation == 270) { int t = dx; dx = dy; dy = -t; }

    return getY() + cy + dy;
  }

  public abstract void evaluate();
}
