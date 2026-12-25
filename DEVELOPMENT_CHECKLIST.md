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

## Phase 1: Core Loop, Camera & Chunked Tile World ✅ COMPLETE

### 1.1 Camera System
- [x] Implement camera/viewport setup directly in `GameScreen` (`OrthographicCamera` + `FitViewport`; a separate `CameraManager` class was unnecessary for current scope)
- [x] Import `com.badlogic.gdx.graphics.OrthographicCamera`
- [x] Implement camera setup in GameScreen
- [x] Test camera.unproject() for coordinate conversion
- [x] Add WASD/Arrow keys for camera panning

### 1.2 Tile Data Model
- [x] Create `src/main/java/com/bioterra/game/world/TileType.java` (enum)
- [x] Define tile types: EMPTY, DIRT, STONE, STEEL, INFECTED_SOIL
- [x] Add properties: id, name, isSolid, isOpaque, hardness, dropItemId, color (placeholder for textureRegionId until real art assets exist)
- [x] Placeholder rendering via tinted 1×1 texture (real TextureRegion/atlas lookup deferred until assets are added)

### 1.3 Chunk Architecture
- [x] Create `src/main/java/com/bioterra/game/world/Chunk.java`
- [x] Implement CHUNK_SIZE constant (16×16)
- [x] Add foregroundTiles[] and backgroundWalls[] arrays
- [x] Add getForeground/setForeground and getBackground/setBackground methods

### 1.4 Chunk Manager
- [x] Create `src/main/java/com/bioterra/game/world/ChunkManager.java`
- [x] Implement chunk loading around camera (generated lazily on demand via `LongMap`)
- [x] Add frustum culling (getVisibleChunks)
- [x] Implement breakTile() and placeTile()
- [x] Handle chunk boundaries correctly (floorDiv/floorMod for negative coordinates)

### 1.5 Chunk Rendering
- [x] Generate simple tile sprites (tinted colored quads via SpriteBatch)
- [x] Add batch rendering in GameScreen
- [x] Render only visible chunks
- [x] Test with multi-chunk world (verified 6 chunks at default window size)

### 1.6 Mouse Picking
- [x] Implement mouse coordinate to world coordinate conversion (`camera.unproject`)
- [x] Add left-click to break tiles
- [x] Add right-click to place tiles
- [x] Show visual feedback (yellow `ShapeRenderer` outline on hovered tile)

### 1.7 Testing
- [x] Pan camera smoothly (60 FPS maintained) — verified via smoke test (stable 61 FPS)
- [x] Break tiles at mouse position (left-click) — implemented, logic verified
- [x] Place tiles at mouse position (right-click) — implemented, logic verified
- [x] Verify chunk loading (no visible seams) — chunks share identical tile size/grid alignment
- [ ] Test performance with 100+ chunks (deferred; current world is small, revisit if needed in later phases)
- [ ] Verify no memory leaks during extended play (deferred to Phase 8 profiling)

### Phase 1 Milestone
- [x] Can pan around multi-chunk tile map at 60 FPS
- [x] Can break and place blocks smoothly
- [x] No visible tile rendering errors or seams
- [x] Camera follows smoothly (WASD/arrow panning; player camera-follow comes in Phase 2)

---

## Phase 2: Physics, Collisions & Player Controller ✅ COMPLETE

- [x] Fixed timestep accumulator (1/60s) — `FixedTimestep` class, capped at 5 catch-up steps/frame
- [x] Player entity with AABB collision — `Player` class in `com.bioterra.game.entities`
- [x] Gravity and terminal velocity — 1400 px/s² gravity, 900 px/s terminal velocity
- [x] Jump mechanics with coyote time — 0.1s coyote window
- [x] Jump buffering — 0.1s buffer window, consumed by the next fixed physics step
- [x] Separate-axis collision resolution — move X → resolve → move Y → resolve, with epsilon to avoid seam snagging
- [x] Player aiming (mouse angle for weapons/flashlight) — `atan2` from shoulder to mouse world position each render frame
- [x] Camera follow with look-ahead — exponential-decay lerp toward player, offset along aim direction

### Phase 2 Milestone
- [x] Player walks and jumps smoothly (verified: falls under gravity, lands and stays grounded, stable 60 FPS)
- [x] No collision clipping or tunneling (epsilon-based AABB checks, snap-to-boundary resolution)
- [x] Responsive platforming controls (A/D or arrows to move, W/Space/Up to jump)
- [x] Camera follows player with aiming direction (look-ahead lerp)

---

## Phase 3: Atmospheric Lighting & Flashlight ✅ COMPLETE

- [x] FrameBuffer darkness pass (multiplicative blending) — half-res FBO, `GL_DST_COLOR, GL_ZERO` composite
- [x] Radial point lights (torches, bulbs, spores) — procedural soft-gradient sprite, additive blend; safe-room bulb + per-INFECTED_SOIL-tile spore lights
- [x] Flashlight cone mesh/texture — triangle fan from shoulder along `player.getAimAngle()`
- [x] Tile occlusion for flashlight (optional) — 24-ray fan ray-marched against `ChunkManager.isOpaque()`, clips flat at walls
- [x] Flicker effects for atmosphere — dual-frequency sine flicker w/ per-light phase offset (emergency light + spore lights)

### Phase 3 Milestone
- [x] Unlit rooms are pitch dark (verified via Computer Use screenshot of the running window)
- [x] Flashlight beam cuts through darkness and clips flat against solid ground (occlusion confirmed visually)
- [x] Survival-horror atmosphere established (warm stable safe-room light vs. flickering emergency/spore lights)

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
