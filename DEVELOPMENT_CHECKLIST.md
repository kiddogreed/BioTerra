# BioTerra Development Checklist

## Phase 0: Foundations & Tooling ✅ COMPLETE

- [x] Java 17+ installed (OpenJDK 17.0.21.1 Temurin)
- [x] Project structure created (`com.bioterra.game` package)
- [x] Gradle build configured (`build.gradle` with libGDX 1.12.1)
- [x] Gradle wrapper scripts created (`gradlew.bat`, `gradlew`)
- [x] Git repository initialized (`.git/`)
- [x] `.gitignore` configured (Gradle, IDE, OS artifacts)
- [x] BioTerraGame class (Game lifecycle manager)
- [x] DesktopLauncher class (main entry point)
- [x] TitleScreen implementation (1280×720, dark slate background)
- [x] GameScreen implementation (ready for gameplay)
- [x] Screen transitions (ENTER: title→game, ESC: game→title)
- [x] Delta time logging and clamping (≤ 0.05s)
- [x] 60 FPS target configuration

## Phase 0 Verification Tasks

### Before starting Phase 1, verify:
- [ ] Window opens successfully (1280×720)
- [ ] Background renders as dark slate (0.15, 0.17, 0.20)
- [ ] FPS counter shows ~60 in console logs
- [ ] Delta time values logged (should be ~0.016s at 60 FPS)
- [ ] ENTER key transitions to game screen
- [ ] ESC key returns to title screen
- [ ] Window closes cleanly with no memory leaks
- [ ] No compilation errors or warnings
- [ ] No runtime exceptions in console

### Git Commits (Phase 0)
- [ ] Configure git: `git config user.name` and `git config user.email`
- [ ] Commit Phase 0: `git add . && git commit -m "Phase 0: Initial libGDX project setup"`
- [ ] Verify commit: `git log --oneline` shows your commit

---

## Phase 1: Core Loop, Camera & Chunked Tile World (Ready to Start)

### 1.1 Camera System
- [ ] Create `src/main/java/com/bioterra/game/core/CameraManager.java`
- [ ] Import `com.badlogic.gdx.graphics.OrthographicCamera`
- [ ] Implement camera setup in GameScreen
- [ ] Test camera.unproject() for coordinate conversion
- [ ] Add WASD/Arrow keys for camera panning

### 1.2 Tile Data Model
- [ ] Create `src/main/java/com/bioterra/game/world/TileType.java` (enum)
- [ ] Define tile types: EMPTY, DIRT, STONE, STEEL, INFECTED_SOIL, etc.
- [ ] Add properties: id, name, isSolid, isOpaque, hardness, dropItemId, textureRegionId
- [ ] Create placeholder TextureRegion lookup

### 1.3 Chunk Architecture
- [ ] Create `src/main/java/com/bioterra/game/world/Chunk.java`
- [ ] Implement CHUNK_SIZE constant (16×16 or 32×32)
- [ ] Add foregroundTiles[] and backgroundWalls[] arrays
- [ ] Implement dirty flag for mesh regeneration
- [ ] Add getTile() and setTile() methods

### 1.4 Chunk Manager
- [ ] Create `src/main/java/com/bioterra/game/world/ChunkManager.java`
- [ ] Implement chunk loading/unloading around player
- [ ] Add frustum culling (getVisibleChunks)
- [ ] Implement breakTile() and placeTile()
- [ ] Handle chunk boundaries correctly

### 1.5 Chunk Rendering
- [ ] Generate simple tile sprites (or use colored quads)
- [ ] Implement chunk mesh generation
- [ ] Add batch rendering in GameScreen
- [ ] Render only visible chunks
- [ ] Test with multi-chunk world (at least 4×4 chunks)

### 1.6 Mouse Picking
- [ ] Implement mouse coordinate to world coordinate conversion
- [ ] Add left-click to break tiles
- [ ] Add right-click to place tiles
- [ ] Show visual feedback (highlight tile under mouse)

### 1.7 Testing
- [ ] Pan camera smoothly (60 FPS maintained)
- [ ] Break tiles at mouse position (left-click)
- [ ] Place tiles at mouse position (right-click)
- [ ] Verify chunk loading/unloading (no visible seams)
- [ ] Test performance with 100+ chunks
- [ ] Verify no memory leaks during extended play

### Phase 1 Milestone
- [ ] Can pan around multi-chunk tile map at 60 FPS
- [ ] Can break and place blocks smoothly
- [ ] No visible tile rendering errors or seams
- [ ] Camera follows smoothly (ready for player tracking)

---

## Phase 2: Physics, Collisions & Player Controller (Future)

- [ ] Fixed timestep accumulator (1/60s)
- [ ] Player entity with AABB collision
- [ ] Gravity and terminal velocity
- [ ] Jump mechanics with coyote time
- [ ] Jump buffering
- [ ] Separate-axis collision resolution
- [ ] Player aiming (mouse angle for weapons/flashlight)
- [ ] Camera follow with look-ahead

### Phase 2 Milestone
- [ ] Player walks and jumps smoothly
- [ ] No collision clipping or tunneling
- [ ] Responsive platforming controls
- [ ] Camera follows player with aiming direction

---

## Phase 3: Atmospheric Lighting & Flashlight (Future)

- [ ] FrameBuffer darkness pass (multiplicative blending)
- [ ] Radial point lights (torches, bulbs, spores)
- [ ] Flashlight cone mesh/texture
- [ ] Tile occlusion for flashlight (optional)
- [ ] Flicker effects for atmosphere

### Phase 3 Milestone
- [ ] Unlit rooms are pitch dark
- [ ] Flashlight beam cuts through darkness
- [ ] Survival-horror atmosphere established

---

## Phase 4: Inventory & Survival Systems (Future)

- [ ] ItemDef registry
- [ ] InventoryGrid (6×4 or 8×5 slots)
- [ ] Grid item placement and stacking
- [ ] Weapon + ammo system
- [ ] Scene2D HUD overlay
- [ ] Pause menu and inventory UI

### Phase 4 Milestone
- [ ] Can pick up items
- [ ] Limited inventory forces decisions
- [ ] Ammo scarcity creates tension

---

## Phase 5: Combat & Enemy AI (Future)

- [ ] Health and damage components
- [ ] Enemy FSM (Idle, Patrol, Investigate, Chase, Attack, Dead)
- [ ] Hitstop and knockback
- [ ] Screen shake and particles
- [ ] Line-of-sight aggro system

### Phase 5 Milestone
- [ ] Firing weapon draws nearby enemies
- [ ] Enemies chase and attack
- [ ] Clear feedback on hits and kills

---

## Phase 6: Fortification & Crafting (Future)

- [ ] Barricades with durability
- [ ] Interactive doors
- [ ] Workbench crafting system
- [ ] Safe room zones
- [ ] Storage chests

### Phase 6 Milestone
- [ ] Can gather materials, craft ammo
- [ ] Fortify safe rooms against enemies
- [ ] Resource management creates strategy

---

## Phase 7: World Generation & Save/Load (Future)

- [ ] Hybrid procedural + pre-authored generation
- [ ] Keycard progression gates
- [ ] Save terminal checkpoint system
- [ ] JSON/Binary serialization
- [ ] Load game state from disk

### Phase 7 Milestone
- [ ] Can explore generated world
- [ ] Progress persists across sessions
- [ ] Unlocking deeper areas feels rewarding

---

## Phase 8: Polish, Audio & Profiling (Future)

- [ ] Positional 3D audio
- [ ] Footstep sounds per tile type
- [ ] Object pooling for bullets/particles
- [ ] Profiling with IntelliJ Profiler / VisualVM
- [ ] Performance optimization
- [ ] Packaging (`.jar` / native bundle)

### Phase 8 Milestone
- [ ] Game feels polished and responsive
- [ ] Audio enhances atmosphere
- [ ] Runs smoothly on target hardware

---

## Resources & References

### libGDX Documentation
- Main Wiki: https://github.com/libgdx/libgdx/wiki
- Camera & Viewports: https://github.com/libgdx/libgdx/wiki/Orthographic-camera
- Coordinate Systems: https://gamedev.stackexchange.com/questions/labeled/screen-space
- Batch Rendering: https://github.com/libgdx/libgdx/wiki/Spritebatch%2C-Textureregions%2C-and-Sprites

### Game Design References
- Terraria (sandbox, tile-based destruction)
- Resident Evil (resource scarcity, safe rooms, inventory grid)
- Noita (lighting and visibility mechanics)

### Java Best Practices
- Avoid allocations in render loop (use object pooling)
- Use composition over inheritance
- Keep render methods pure (no side effects)
- Clamp delta time to prevent physics instability
- Profile early and often

---

## Development Log Template

Copy this for each session:

```
## Session [Date] — [Topic]

### Completed
- [ ] Task 1
- [ ] Task 2

### Files Created/Modified
- `path/to/File.java` — description

### Known Issues
- Issue description

### Next Steps
- Specific, actionable instruction
```

---

## Quick Commands Reference

```bash
# Build & Run
gradlew.bat build
gradlew.bat run

# Clean build
gradlew.bat clean build

# View dependencies
gradlew.bat dependencies

# Git commands
git add .
git commit -m "Brief description"
git log --oneline
git status
```

---

**Last Updated:** Phase 0 Complete
**Next Phase:** Phase 1 (Camera & Tiles)
**Status:** Ready to Develop 🚀
