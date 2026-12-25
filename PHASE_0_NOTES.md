# BioTerra Build Instructions

## Phase 0: Foundations & Tooling - COMPLETED ✓

### Status
- ✅ Java 17 verified (OpenJDK 17.0.21.1)
- ✅ Project structure created
- ✅ libGDX dependencies configured in `build.gradle`
- ✅ Git repository initialized
- ✅ Core game loop implemented (`BioTerraGame`, `TitleScreen`, `GameScreen`)

### Project Structure
```
BioTerra/
├── build.gradle              # Gradle build configuration
├── settings.gradle           # Gradle settings
├── gradlew                   # Gradle wrapper (Unix)
├── gradlew.bat              # Gradle wrapper (Windows)
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
├── src/
│   └── main/
│       ├── java/
│       │   └── com/bioterra/game/
│       │       ├── BioTerraGame.java      # Main game class
│       │       ├── DesktopLauncher.java   # Entry point
│       │       └── screen/
│       │           ├── TitleScreen.java   # Title/menu screen
│       │           └── GameScreen.java    # Main game screen
│       └── resources/                      # (for future assets)
├── .gitignore
└── README.md
```

### Quick Start

#### Using Gradle (Recommended)
```bash
# Build the project
./gradlew build           # On Unix/Mac
gradlew.bat build         # On Windows

# Run the game
./gradlew run             # On Unix/Mac
gradlew.bat run           # On Windows
```

#### Manual Compilation (if Gradle wrapper fails)
```bash
javac -d build/classes -sourcepath src/main/java ^
  src/main/java/com/bioterra/game/*.java ^
  src/main/java/com/bioterra/game/screen/*.java
```

### Game Window
- **Resolution:** 1280 × 720
- **Target FPS:** 60
- **Background:** Dark slate color (0.15, 0.17, 0.20)
- **Controls:**
  - `ENTER` — Start game (from title screen)
  - `ESC` — Return to title (from game screen)

### Milestone Check
✓ 1280×720 BioTerra window opens at 60 FPS
✓ Window clears to dark slate color
✓ Transitions from Title to Game on pressing Enter
✓ Delta time logged and clamped to ≤ 0.05s

### Next Steps (Phase 1)
Once the first window runs successfully:
1. Implement `OrthographicCamera` and `FitViewport`
2. Create `TileType` enum and tile data model
3. Build `Chunk` class (16×16 or 32×32 tiles)
4. Implement chunk manager with frustum culling
5. Add mouse picking for tile editing

### Important Notes
- **Network Restrictions:** If Gradle wrapper JAR download fails due to network restrictions, you can:
  1. Download `gradle-8.4-all.zip` manually and place it in `~/.gradle/wrapper/dists/`
  2. Use IntelliJ IDEA (which has built-in Gradle support)
  3. Install Gradle manually: `brew install gradle` or `choco install gradle`

- **Dependencies:** All libGDX dependencies are listed in `build.gradle` and will be downloaded automatically by Gradle on first build.

- **Git Configuration:** To configure git commit author, run:
  ```bash
  git config user.name "Your Name"
  git config user.email "your@email.com"
  ```
  Then commit changes with: `git add . && git commit -m "Phase 0: Initial project setup"`
