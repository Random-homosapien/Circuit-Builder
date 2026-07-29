
# Logic-Sim (Combinational Logic Simulator)

A Java Swing–based combinational logic simulator that allows users to build digital circuits using logic gates, switches, LEDs, and wires, simulate their behavior, generate truth tables, and save/load circuits.

This project supports **only combinational logic** (no sequential elements).

---

## Features

- Add logic components:
  - Switch
  - AND gate
  - LED
- Connect components using **pin-to-pin wiring**
- Interactive simulation:
  - Toggle switches
  - LED color updates automatically
- Drag components to reposition them
- Detect invalid circuits:
  - Short circuits (multiple outputs driving one input)
  - Invalid pin connections
- Floating inputs are automatically treated as **LOW (0)**
- Generate **truth tables** (printed to console)
- Save and load circuits using **JSON**
- Supports complex multi-level combinational circuits

---

## Requirements

- Java **17** or later
- Apache **Maven**
- Linux / macOS / Windows (tested on Linux)

---

## Project Structure

```bash 
├── circuit.json
├── pom.xml
├── readme.md
├── src
   ├── main
   │   └── java
   │       └── simulator
   │           ├── controller
   │           ├── Main.java
   │           ├── model
   │           ├── util
   │           └── view
   └── out
       └── simulator
           ├── Main.class
           ├── model
           │   ├── components
           │   ├── pins
           │   └── wires
           └── view
               └── canvas




```




---

## How to Build

From the project root:

```bash
mvn clean compile
```

If this succeeds, the project is set up correctly.

------

## How to Run

The project uses Maven to manage dependencies (Gson).

Run using:

```bash
mvn exec:java
```

⚠️ Do **NOT** run using `java -cp` directly, as dependencies will not be included.

------

## Basic Controls

### Adding Components

- Use the **Add Component dialog** (from UI)

### Wiring

1. Click on an **output pin**
2. Click on an **input pin**
3. A wire is created automatically

Only OUTPUT → INPUT connections are allowed.

------

### Simulation

- Toggle switches by clicking on them
- Circuit automatically re-simulates
- LEDs update color based on logic value

------

### Dragging

- Click and drag a component to reposition it
- Wires move automatically

------

### Saving Circuit

- **Right-click anywhere** on the canvas

- Circuit is saved to:

  ```
  circuit.json
  ```

------

### Loading Circuit

- **Middle-click anywhere** on the canvas

- Circuit is loaded from:

  ```
  circuit.json
  ```

------

### Truth Table Generation

- **Shift + Click** anywhere on the canvas
- Truth table is printed to the console

Example output:

```
S0 S1 | L3
----+--
0  0  | 0
0  1  | 0
1  0  | 0
1  1  | 1
```

------

## Circuit Rules & Assumptions

- Only **one output** may drive an input pin
- Multiple outputs driving one input is treated as a **short circuit**
- Floating inputs default to **LOW (0)**
- Cycles are not allowed (combinational only)
- Wire crossings are allowed visually

------

## Known Limitations

- No sequential elements (flip-flops, latches)
- No analog simulation
- No GUI truth table (console only)
- No undo/redo
- No delete functionality (yet)

------

## Tech Stack

- Java 17
- Swing (GUI)
- Maven (build & dependency management)
- Gson (JSON save/load)

------

## How to Contribute (Group Members)

1. Clone the repository
2. Ensure Java 17 and Maven are installed
3. Run ```mvn clean compile``` 
4. Run `mvn exec:java`
5. Make changes in small commits
6. Test save/load and simulation before pushing

------

