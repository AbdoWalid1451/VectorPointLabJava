# 3D Vector & Point Calculator

A desktop application (Java 17 + JavaFX, styled with CSS) for calculating with **points** and **vectors**
in Cartesian, cylindrical and spherical coordinates. Mathematical correctness comes first,
clean MVC architecture second, GUI third.

This is the Java port of the original Python/Tkinter project, with the same structure, the same
mathematics, the same conventions and the original test cases (plus a few extra ones).

## Main features

- **Vector Lab** – A + B, A − B, A · B, A × B, |A|, A / |A| and **Transformation** (re-express A in
  the chosen output system). Vector A, Vector B and the evaluation point P each have their own
  coordinate-system selector. The result can be shown in any output system.
  **Every vector is located at its own point** (entered in any coordinate system); cylindrical/spherical
  components are taken along the unit vectors at that point. The **evaluation point E** (where the result is
  expressed) is chosen from *A's point*, *B's point* or *another point*.
  Vector B is disabled for single-vector operations; the output system is disabled when the result is a
  scalar (dot product, magnitude).
- **Point Lab** – A + B, A − B and **Transformation** (re-express A in the output system) for points
  entered in any (independent) coordinate systems; B is disabled for Transformation.
- **3D view** (JavaFX 3D) in both labs: A, B and every vector result are drawn as arrows (from P or
  from the origin); in Point Lab the points and the result are drawn as spheres with their position
  vectors. Scalar results are not drawn. Rotate with the left mouse button, pan with the right one,
  zoom with the wheel, double-click to reset. Three guides can be switched on together:
  **Cartesian** (grid, ticks, projections), **Cylindrical** (ρ circles, ρ / φ / z of the selected point,
  cylinder) and **Spherical** (sphere, r / θ / φ of the selected point).
- Dashboard, calculation history, About page, configurable decimal places (0–12).
- Dynamic input labels (`Vρ, Vφ, Vz` / `r, θ, φ (°)` …), validation messages, degree symbols.
- Detailed result view: the result, the same value in Cartesian, the evaluation point
  and the inputs converted to Cartesian.
- Custom window title bar with Minimize / Maximize-Restore / Close (drag to move, double-click to maximize,
  drag the edges to resize).
- Modern dark theme written in CSS (`src/main/resources/css/app.css`).

## Supported coordinate systems and conventions

| System | Point | Vector components |
|---|---|---|
| Cartesian | (x, y, z) | (Vx, Vy, Vz) |
| Cylindrical | (ρ, φ, z) | (Vρ, Vφ, Vz) |
| Spherical | (r, θ, φ) | (Vr, Vθ, Vφ) |

- Angles are entered and displayed in **degrees**; radians are used internally.
- Cylindrical φ: from the +X axis in the XY plane, `φ = atan2(y, x)` → (−180°, 180°].
- Spherical θ: from the +Z axis, `θ = acos(z/r)` → [0°, 180°]. Spherical φ: from the +X axis.
- Domain checks: ρ ≥ 0, r ≥ 0, 0° ≤ θ ≤ 180°.
- Special cases (documented conventions):
  - On the Z axis, cylindrical φ is undefined → **φ = 0°**.
  - At the spherical poles φ is not unique → **φ = 0°**.
  - At the origin the spherical angles of a *point* are undefined → output (0, 0°, 0°) with a note.
  - At the origin the spherical *basis* is undefined → a clear **error** is shown.
- Values with magnitude below 1e-12 are treated as exactly 0 (removes noise such as cos 90° ≈ 6e-17 and `-0.0`).
  `acos` arguments are clamped to [−1, 1].
- `,` is accepted as a decimal separator in input fields.

## Point coordinates vs. vector components (important)

Converting the **coordinates of a point** uses the formulas
`ρ = √(x²+y²)`, `φ = atan2(y,x)`, `x = ρ cos φ`, … These must **not** be used for vectors.

The cylindrical/spherical **components of a vector** are the coefficients along the *local*
orthonormal unit vectors at the evaluation point P:

```
Cylindrical:  eρ = (cos φ, sin φ, 0)   eφ = (−sin φ, cos φ, 0)   ez = (0, 0, 1)
              V = Vρ eρ + Vφ eφ + Vz ez

Spherical:    er = (sin θ cos φ, sin θ sin φ, cos θ)
              eθ = (cos θ cos φ, cos θ sin φ, −sin θ)
              eφ = (−sin φ, cos φ, 0)
              V = Vr er + Vθ eθ + Vφ eφ
```

These unit vectors change from point to point, so the same numbers describe different
vectors at different points (e.g. `Vρ = 1` at φ = 0° is (1,0,0), at φ = 90° it is (0,1,0)).
Components → Cartesian is a linear combination of the basis vectors; Cartesian → components
is a dot product with each (orthonormal, right-handed) basis vector.

### Vector calculation pipeline

1. Convert P to Cartesian.
2. Compute the local basis at P.
3. Convert A and B to Cartesian components using the basis at P.
4. Perform the operation in Cartesian space.
5. Convert the result to the output system with the basis at P.
6. Display it.

A and B are always evaluated at the **same** P, even if they use different systems.
Dot product and magnitude are scalars and independent of the display system, so the
"Output coordinate system" selector is disabled for them. For the unary operations
(|A|, A/|A|, Transformation) vector B is not used and its inputs are disabled.
**Transformation** re-expresses vector A (given in its own system at P) in the chosen output system.
Point Lab has the same **Transformation** option: it converts point A to the output system and disables B.

## How point operations are implemented

The assignment requires point addition/subtraction. They are implemented **component-wise in
Cartesian space** (points are treated as position vectors from the origin):

1. convert A and B to Cartesian (each from its own system),
2. add/subtract x, y, z,
3. convert the result to the chosen output system.

Adding cylindrical/spherical *coordinates* directly (ρ₁+ρ₂, φ₁+φ₂ …) would be meaningless.

## Architecture (MVC)

```
VectorPointLab/
├── pom.xml                       Maven build (JavaFX 21)
├── src/main/java/
│   ├── Main.java, App.java           launcher + JavaFX application (composition root)
│   ├── models/                       data: Point, Vector, CoordinateSystem, operations, HistoryEntry
│   ├── services/                     ALL mathematics
│   │   ├── CoordinateService.java        point conversions
│   │   ├── VectorCoordinateService.java  local bases + vector-component conversions
│   │   ├── VectorOperationsService.java  add, subtract, dot, cross, |A|, normalize
│   │   ├── PointOperationsService.java   point add / subtract
│   │   ├── HistoryService.java
│   │   └── *Exception.java               MathDomain / UndefinedBasis / ZeroVector
│   ├── controllers/                  parse + validate input, call services, build display results
│   │   └── PlotData.java                 numbers the 3D view draws
│   └── ui/                           JavaFX views (display only, no math)
│       ├── PlotView.java, MeshBuilder.java   the 3D view
│       └── MainWindow, VectorLab, PointLab, Dashboard, HistoryView, AboutView, ResultView, ...
├── src/main/resources/css/app.css    the theme
├── run.sh / run.bat              start with Maven
└── run-with-sdk.sh / .bat        start without Maven (needs JAVAFX_HOME)
```

The UI never performs calculations: it passes the raw text to a controller and renders the
returned `CalculationResult` (text) and its `PlotData` (3D view).

## Requirements

- **JDK 17 or newer** and **Maven** (IntelliJ IDEA / VS Code already include one). JavaFX is downloaded
  by Maven automatically; no other library is needed.
- Windows, macOS or Linux with a display for the GUI (a GPU / OpenGL or Direct3D driver for the 3D view).

## Build and run

```
./run.sh          # Linux / macOS         (Windows: run.bat)
```

which is the same as `mvn javafx:run`. In IntelliJ IDEA: *File → Open* the `pom.xml`, then run `Main`
(or use the Maven panel: *Plugins → javafx → javafx:run*).

If Maven cannot download JavaFX (no access to repo.maven.apache.org) use the local JavaFX SDK instead:
download the JavaFX SDK from https://gluonhq.com/products/javafx/ , set `JAVAFX_HOME`
to its folder and run `./run-with-sdk.sh` (Windows: `run-with-sdk.bat`).

## Example calculations

**Point Lab** – A = (2, 3, 4) Cartesian, B = (5, 30°, 6) cylindrical, A + B, output Cartesian:
B = (4.3301, 2.5, 6) → **(6.3301, 5.5, 10.0)**; in cylindrical: (8.3857, 40.9861°, 10.0).

**Vector Lab** – P = (0, 2, 0) (φ = 90°), A = (1, 2, 3) Cartesian, B = (1, 2, 0) cylindrical:
eρ = (0,1,0), eφ = (−1,0,0) so B = 1·eρ + 2·eφ = (−2, 1, 0); A + B = **(−1, 3, 3)**;
in cylindrical components at P: (Vρ, Vφ, Vz) = **(3, 1, 3)**.

**Spherical basis** – P = (1, 90°, 0°) = (1,0,0): er = (1,0,0), eθ = (0,0,−1), eφ = (0,1,0);
components (1, 2, 3) → Cartesian **(1, 3, −2)**.

Use the **Load example** button in each lab to fill in sample values.

## Team members

| Name | Student ID | Role |
|---|---|---|
| [Full name] | [ID] | [Role] |
| [Full name] | [ID] | [Role] |
| [Full name] | [ID] | [Role] |
| [Full name] | [ID] | [Role] |

## Assumptions

- The GUI uses JavaFX (controls + 3D) with a CSS theme; JavaFX is the only external dependency.
- In the 3D view maths X and Y are horizontal and Z points up (right-handed). Vectors are anchored at the
  evaluation point P (switchable to the origin).
- Each vector's location point is required (and the evaluation point when "Another point" is chosen), also for dot product and magnitude. Vectors at different points are combined as free vectors after each is converted with the unit vectors at its own point.
- If P is entered in cylindrical/spherical form on an axis, its φ is not preserved (it is converted to
  Cartesian first); the φ = 0° convention applies to the basis.

## 3D coordinate guides
When Cylindrical and/or Spherical guides are on, the x/y/z axes become faint and each system draws its own axes through the focus point: ρ, φ, z (cylindrical) and r, θ, φ (spherical), with the φ and θ angle arcs and the local unit vectors e_ρ, e_φ, e_z / e_r, e_θ, e_φ.
