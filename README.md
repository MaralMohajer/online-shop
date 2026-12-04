# Online Shop

Repository: https://github.com/MaralMohajer/online-shop

A Java 17 command-line online shop for the Principles of Software Design course. It supports customer accounts, product browsing, carts, checkout, simulated payments, reviews, and admin product and stock management. Data is kept in memory and resets when the process exits.

## Run

Open the Maven project in IntelliJ IDEA and run `org.example.Main`. A JDK 17 or newer is required. The application starts with sample customer and admin accounts defined in `DemoData`.

### Demo admin account

| Role | Email | Password |
| --- | --- | --- |
| Admin | `admin@shop.com` | `admin1234` |

This account is created when the application starts. All data is kept in memory and resets when the process exits.

From PowerShell, the project can also run without Maven:

```powershell
$classes = Get-ChildItem src/main/java -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
New-Item -ItemType Directory -Force .build-check | Out-Null
javac --release 17 -encoding UTF-8 -d .build-check $classes
java -cp .build-check org.example.Main
```

Run the dependency-free regression checks with:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/verify.ps1
```

## Design documentation

The [phase-two design report](docs/design/phase2-design.pdf) contains the final UML diagrams and a summary of the SOLID refactor. Editable PlantUML sources and matching SVG files are in [docs/design/uml](docs/design/uml).

## Structure

| Path | Contents |
| --- | --- |
| `src/main/java/org/example/model` | Entities, value objects, and domain rules |
| `src/main/java/org/example/service` | Use cases and in-memory state |
| `src/main/java/org/example/cli` | Terminal interaction |
| `src/main/java/org/example/Main.java` | Application wiring and entry point |
| `src/test/java` | Service regression checks |
| `docs/design` | Current domain model and domain stories |
| `docs/archive` | Design diagrams from before the refactor |
| `docs/requirements` | Course project briefs |

## Team

| Member | Student number | GitHub / contact |
| --- | --- | --- |
| مارال مهاجر | `40213028` | `@MaralMohajer` · `maral.mohajer1991@gmail.com` |
| نوا جغتایی | `40223025` | `@navavava` · `navajay2018@gmail.com` |

`Maral` and `Nava` are the personal branches for Maral and Nava, respectively. Work is divided through feature pull requests as required by the phase-two brief.
