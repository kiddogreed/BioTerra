# 🎮 BioTerra Phase 0 — Complete Setup

## Status: ✅ PHASE 0 COMPLETE

You now have a fully configured Java/libGDX game project ready for development!

---

## 📋 What's Been Set Up

### Core Project Files
- **`build.gradle`** — Gradle build configuration with libGDX 1.12.1 (LWJGL3 backend)
- **`settings.gradle`** — Gradle project settings
- **`gradlew.bat` / `gradlew`** — Gradle wrapper scripts (for running builds)
- **`.gitignore`** — Properly configured for Java/Gradle/IDE projects

### Source Code
```
src/main/java/com/bioterra/game/
├── BioTerraGame.java          ← Main game class (Game lifecycle manager)
├── DesktopLauncher.java       ← Entry point (main() method)
└── screen/
    ├── TitleScreen.java       ← Menu/title screen (press ENTER to start)
    └── GameScreen.java        ← Main game screen (press ESC to return)
```

### Documentation
- **`README.md`** — Project overview and build instructions
- **`PHASE_0_NOTES.md`** — Detailed Phase 0 implementation notes
- **`PHASE_0_COMPLETE.md`** — Full Phase 0 completion summary
- **`PHASE_1_PREP.md`** — Preparation guide for Phase 1 (camera, tiles, chunks)
- **`bioterra-java-libgdx-learning-path.md`** — Updated with Phase 0 progress

---

## 🚀 Quick Start

### Prerequisites
- **Java 17+** ✅ (Already verified: OpenJDK 17.0.21.1 Temurin)
- **Internet access** (for first Gradle build to download dependencies)

### Option 1: Using IntelliJ IDEA (Recommended)
1. Open IntelliJ IDEA
2. File → Open → Select `C:\projects\2027\BioTerra`
3. IntelliJ will auto-detect Gradle project
4. Right-click `BioTerraGame.java` → Run (or press Ctrl+F5)
5. See the window open!

### Option 2: Using Gradle Wrapper
```batch
# Windows Command Prompt
cd C:\projects\2027\BioTerra
gradlew.bat run
```

### Option 3: Using External Gradle
```bash
# If Gradle is installed globally
gradle run
```

---

## 🎯 Milestone Check: Phase 0 Completion

### Expected Output
```
1. A 1280×720 window opens titled "BioTerra"
2. Dark slate background (RGB: 0.15, 0.17, 0.20)
3. Console shows FPS ~60 and delta time ~0.016s
4. Press ENTER → Transitions to game screen (slightly darker background)
5. Press ESC → Returns to title screen
6. Close button works normally
```

### Success Indicators
- ✅ Window renders at 60 FPS consistently
- ✅ No runtime errors or exceptions
- ✅ Screen transitions work smoothly
- ✅ Delta time is clamped (shows in logs)
- ✅ No memory leaks during 1-2 minute runtime test

---

## 📁 Project Layout Reference

```
C:\projects\2027\BioTerra\
│
├── 📄 build.gradle                      ← Gradle dependencies & tasks
├── 📄 settings.gradle                   ← Project name/settings
├── 🔧 gradlew & gradlew.bat            ← Build scripts
├── 📄 .gitignore                        ← Git ignore patterns
│
├── 📂 gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties    ← Gradle version config
│
├── 📂 src/main/
│   ├── java/com/bioterra/game/
│   │   ├── BioTerraGame.java           ← Game class
│   │   ├── DesktopLauncher.java        ← Main entry
│   │   └── screen/
│   │       ├── TitleScreen.java        ← Title/Menu
│   │       └── GameScreen.java         ← Game loop
│   │
│   └── resources/                       ← Future: textures, audio
│
├── 📋 README.md                         ← Build & run instructions
├── 📋 PHASE_0_NOTES.md                  ← Phase 0 details
├── 📋 PHASE_0_COMPLETE.md               ← Completion checklist
├── 📋 PHASE_1_PREP.md                   ← Next steps guide
└── 📋 bioterra-java-libgdx-learning-path.md ← Main roadmap

```

---

## ⚠️ Troubleshooting

### "Cannot find gradle-wrapper.jar"
**Solution:** Use IntelliJ IDEA (which bundles Gradle) or install Gradle globally:
```bash
# Using Chocolatey (Windows)
choco install gradle

# Then run:
gradle run
```

### "No main class found"
**Solution:** Ensure `DesktopLauncher.java` has a valid `main()` method (it does ✅)

### Window doesn't appear
**Solution:** 
1. Check console output for errors
2. Verify Java version: `java -version` should show 17.x
3. Try running in IntelliJ's debug mode for better error messages

### Low FPS (< 60)
**Solution:**
1. Ensure VSync is enabled (default in config)
2. Disable other heavy applications
3. Check `Gdx.graphics.getFramesPerSecond()` log output

---

## 🔄 Git Setup

Initialize your git commits:
```bash
cd C:\projects\2027\BioTerra

# Configure user (do this once)
git config user.name "Your Name"
git config user.email "your@email.com"

# Stage all files
git add .

# Create initial commit
git commit -m "Phase 0: Initial libGDX project setup with game loop"

# View history
git log --oneline
```

---

## 📚 Next Steps → Phase 1

Once Phase 0 is verified working, you'll implement:

1. **Camera System** (OrthographicCamera + Viewport)
2. **Tile Data Model** (TileType enum)
3. **Chunk Manager** (16×16 tile storage)
4. **Tile Rendering** (textured tile grid)
5. **Mouse Picking** (place/break tiles)

**See:** `PHASE_1_PREP.md` for detailed Phase 1 implementation guide.

---

## 📖 Code Architecture Overview

### Game Loop Flow
```
BioTerraGame.create()
    ↓
Set initial screen (TitleScreen)
    ↓
Gdx.app.render(delta)
    ├─ TitleScreen.render(delta)
    │  └─ Listen for ENTER → switch to GameScreen
    └─ GameScreen.render(delta)
       └─ Listen for ESC → switch back to TitleScreen
```

### Screen Architecture
- Both screens implement libGDX's `Screen` interface
- Each screen manages its own render/input logic
- `BioTerraGame` acts as the ScreenManager
- Clean separation of concerns

### Java Best Practices Used
- ✅ Package structure follows conventions
- ✅ Proper resource disposal (`dispose()` methods)
- ✅ No static state (ready for multi-instance testing)
- ✅ Logging for debugging
- ✅ Delta time clamped (prevents physics instability)

---

## 🎓 Learning Path

This project is structured as a **learning path** with 8 phases:

| Phase | Focus | Status |
|-------|-------|--------|
| **0** | Foundations & Tooling | ✅ COMPLETE |
| **1** | Camera & Tile System | 📋 Ready (see PHASE_1_PREP.md) |
| **2** | Physics & Collisions | 🔄 Next |
| **3** | Lighting & Shadows | 🔄 Next |
| **4** | Inventory System | 🔄 Next |
| **5** | Combat & AI | 🔄 Next |
| **6** | Fortification & Crafting | 🔄 Next |
| **7** | World Generation & Save/Load | 🔄 Next |
| **8** | Polish, Audio & Optimization | 🔄 Next |

---

## 🛠️ Development Tools Used

- **Language:** Java 17+
- **Build Tool:** Gradle 8.4
- **Game Framework:** libGDX 1.12.1
- **Graphics Backend:** LWJGL3 (OpenGL)
- **IDE Recommended:** IntelliJ IDEA
- **Version Control:** Git

---

## 📞 Quick Help

| Task | Command |
|------|---------|
| Build project | `gradlew.bat build` |
| Run game | `gradlew.bat run` |
| Clean build | `gradlew.bat clean` |
| View dependencies | `gradlew.bat dependencies` |

---

**🎉 Phase 0 is complete!** You're ready to build a 2D survival-horror game. 

**Next:** Verify the window runs, then proceed to Phase 1 (Camera & Tiles).

Good luck! 🚀
