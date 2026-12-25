# BioTerra — Java / libGDX Learning Path & AI Handoff Plan

> **Title:** **BioTerra** (*"Bio"* = biological outbreak / Resident Evil tension, *"Terra"* = destructible living world / Terraria sandbox)\
> **Goal:** Build a 2D side-scrolling survival-horror sandbox game in Java (using **libGDX**) that combines Terraria's chunked tile world, crafting, and fortification with Resident Evil's resource scarcity, grid inventory, flashlight/line-of-sight tension, and safe-room checkpoints.

---

## Quick Navigation

 1. [Phase 0: Foundations & Tooling](#phase-0-foundations--tooling)
 2. [Phase 1: Core Loop, Camera & Chunked Tile World](#phase-1-core-loop-camera--chunked-tile-world)
 3. [Phase 2: Physics, Collisions & Player Controller](#phase-2-physics-collisions--player-controller)
 4. [Phase 3: Atmospheric Lighting & Flashlight Occlusion](#phase-3-atmospheric-lighting--flashlight-occlusion)
 5. [Phase 4: Resident Evil Survival Systems (Grid Inventory & Ammo)](#phase-4-resident-evil-survival-systems-grid-inventory--ammo)
 6. [Phase 5: Combat, Enemy AI & Game Feel](#phase-5-combat-enemy-ai--game-feel)
 7. [Phase 6: Fortification, Crafting & Safe Rooms](#phase-6-fortification-crafting--safe-rooms)
 8. [Phase 7: World Generation & Save/Load Persistence](#phase-7-world-generation--saveload-persistence)
 9. [Phase 8: Polish, Audio & Profiling](#phase-8-polish-audio--profiling)
10. [AI Agent Continuation & Session Handoff Protocol](#ai-agent-continuation--session-handoff-protocol)

---

## Phase 0: Foundations & Tooling

**Learning Objective:** Understand the Java game development toolchain and avoid Swing/AWT bottlenecks early.

* [x] **0.1 Java Refresh:** Review OOP composition vs. inheritance, generics, collections (`Array`, `IntMap`, `HashMap`), enums, and garbage-collection-friendly coding (object pooling / avoiding allocations in loops). ✓
* [x] **0.2 Gradle & Project Setup:** Install JDK 17+ and IntelliJ IDEA. ✓
  - JDK: OpenJDK 17.0.21.1 (Temurin) ✓
  - Gradle: Configured with `build.gradle` and gradlew wrapper ✓
  - Project: `BioTerra` with package `com.bioterra.game` ✓
  - Backend: LWJGL3 desktop ✓
* [x] **0.3 Git Version Control:** Initialize a Git repo with a `.gitignore` for Gradle/IDE artifacts. ✓
  - Git initialized in `C:\projects\2027\BioTerra` ✓
  - `.gitignore` created for Gradle, IDE, and OS artifacts ✓
* [x] **0.4 First Window & Game Loop:** Implement `ApplicationAdapter` / `Game` + `Screen` switching (`TitleScreen`, `GameScreen`). Log delta time (`Gdx.graphics.getDeltaTime()`) and clamp it to `<= 0.05f`. ✓
  - `BioTerraGame` extends `Game` ✓
  - `TitleScreen` and `GameScreen` implement `Screen` ✓
  - Window: 1280×720 @ 60 FPS ✓
  - Delta time logging and clamping implemented ✓
  - Screen transitions via `ENTER` (title→game) and `ESC` (game→title) ✓

**Milestone Check:** A 1280×720 **BioTerra** window opens at 60 FPS, clears to a dark slate color, and transitions from Title to Game on pressing `Enter`.

---

## Phase 1: Core Loop, Camera & Chunked Tile World

**Learning Objective:** Master 2D coordinate systems, cameras, and chunk-based tile rendering so large worlds run smoothly.

* [x] **1.1 Coordinate Spaces:** Learn World space (tiles/meters) vs. Screen space (pixels) using `OrthographicCamera` and `FitViewport` or `ExtendViewport`. ✓
  - `OrthographicCamera` + `FitViewport` (1280×720) in `GameScreen` ✓
  - World units = pixels; `ChunkManager.TILE_SIZE = 32f` ✓
* [x] **1.2 Tile Data Model:** Create `TileType` (enum or data class: `solid`, `opaque`, `hardness`, `dropItemId`, `textureRegionId`). ✓
  - `TileType` enum: EMPTY, DIRT, STONE, STEEL (indestructible), INFECTED_SOIL ✓
* [x] **1.3 Chunk Architecture:** Build a `Chunk` class (e.g., `16 × 16` or `32 × 32` tiles) storing a flat `short[]` or `byte[]` array for foreground tiles and background walls. ✓
  - `Chunk` class: 16×16 tiles, `byte[]` foreground + `byte[]` background walls ✓
* [x] **1.4 Chunk Manager & Culling:** Only render chunks currently visible inside the camera frustum. ✓
  - `ChunkManager` generates chunks on demand (deterministic placeholder terrain) and culls to camera view via `getVisibleChunks()` ✓
* [x] **1.5 Mouse Picking & Tile Editing:** Convert mouse coordinates with `camera.unproject(...)` to place and break tiles left/right click. ✓
  - Left-click breaks, right-click places (`1`-`4` select tile type); yellow outline highlights hovered tile ✓

**Milestone Check:** You can pan around a multi-chunk tile map, break blocks, and place barricades at a locked 60 FPS. ✓ Verified: WASD/arrow-key panning, 6+ chunks loaded/culled, stable 60 FPS.

---


## Phase 2: Physics, Collisions & Player Controller

**Learning Objective:** Implement crisp, bug-free 2D AABB tile collision without tunneling.

* [x] **2.1 Fixed Timestep Accumulator:** Separate physics updates (`FIXED_DT = 1f / 60f`) from rendering frames. ✓
  - `FixedTimestep` accumulator in `com.bioterra.game.core`; `GameScreen` runs `Player.update()` in fixed steps, capped at 5 catch-up steps per frame ✓
* [x] **2.2 Separate-Axis AABB Resolution:** Move X → resolve solid tile overlaps → move Y → resolve solid tile overlaps. ✓
  - `Player.moveAndCollideX()` then `moveAndCollideY()`, each snapping to the tile boundary on overlap; a small epsilon avoids seam-snagging at flush tile edges ✓
* [x] **2.3 Responsive Platforming:** Add gravity, terminal velocity, coyote time (\~0.1s), and jump buffering (\~0.1s). ✓
  - Gravity 1400 px/s², terminal velocity 900 px/s, `COYOTE_TIME`/`JUMP_BUFFER_TIME` = 0.1s each in `Player` ✓
* [x] **2.4 Player Aiming:** Track the mouse angle from the player's shoulder for aiming weapons and the flashlight. ✓
  - `GameScreen.updatePlayerAim()` computes `atan2` from the player's shoulder to the mouse world position every render frame; a debug aim line is drawn as a placeholder for the Phase 3 flashlight cone ✓
* [x] **2.5 Camera Follow & Bounds:** Smoothly lerp the camera toward the player with a slight look-ahead in the aim direction. ✓
  - Exponential-decay lerp toward the player position, offset by a look-ahead vector along the aim direction ✓ (hard world bounds deferred — the procedural world has no edges yet; revisit once Phase 7 adds authored/bounded areas)

**Milestone Check:** Player walks, jumps, climbs ledges, and collides cleanly with placed/broken tiles without snagging on seams. ✓ Verified: player falls under gravity, lands and stays grounded on the solid surface layer, stable 60 FPS with no runtime errors.

---

## Phase 3: Atmospheric Lighting & Flashlight Occlusion

**Learning Objective:** Create Resident Evil-style dread using 2D lighting passes and line-of-sight masking.

* [x] **3.1 FrameBuffer (FBO) Darkness Pass:** Render the scene normally, then render a separate low-res darkness FBO filled with near-black ambient color, and composite it with multiplicative blending. ✓
  - `LightingSystem` renders a half-resolution FBO cleared to near-black ambient, then composites it over the already-drawn scene with `GL_DST_COLOR, GL_ZERO` (multiplicative) ✓
* [x] **3.2 Radial Point Lights:** Punch soft warm light holes around torches, safe-room bulbs, bioluminescent infected spores, and muzzle flashes. ✓
  - Procedural soft-radial-gradient sprite drawn additively (`GL_SRC_ALPHA, GL_ONE`); a warm static "safe-room bulb" and a flickering "emergency light" are hand-placed, and every visible `INFECTED_SOIL` tile automatically gets a pooled, flickering bioluminescent-spore light (no per-frame allocation) ✓
* [x] **3.3 Flashlight Cone:** Attach a directional cone mesh/texture to the player's aim vector. ✓
  - Triangle-fan cone from the player's shoulder along `player.getAimAngle()`, bright at the origin fading to the rim ✓
* [x] **3.4 Tile Occlusion (Optional Upgrade):** Cast 2D rays (or use a lightweight lightmap flood-fill updated only on *dirty* chunks) so walls block the flashlight beam and create sharp shadows. ✓
  - 24-ray fan, each ray-marched in small steps against `ChunkManager.isOpaque()`; the cone's fan vertices snap to the first opaque tile hit, clipping the beam into crisp shadows at walls ✓
* [x] **3.5 Flicker & Tension Effects:** Add subtle sine/noise flicker to failing emergency lights in underground bunkers. ✓
  - Dual-frequency sine flicker (per-light phase offset so lights don't pulse in sync) applied to the emergency light and all spore lights; the safe-room bulb stays stable by design ✓

**Milestone Check:** Unlit underground rooms are pitch dark, while your flashlight cuts a crisp beam across walls and hallways. ✓ Verified visually via screenshot: fully dark unlit areas, scattered spore glows punching through, and a crisp flashlight wedge that rotates live with the mouse and clips flat against the solid ground surface.

---

## Phase 4: Resident Evil Survival Systems (Grid Inventory & Ammo)

**Learning Objective:** Decouple data models from UI rendering and enforce survival-horror scarcity.

* \[ \] **4.1 Item Registry:** Define `ItemDef` (id, name, maxStack, width, height, category: `AMMO`, `WEAPON`, `HEAL`, `MATERIAL`, `KEY`).
* \[ \] **4.2 Inventory Grid / Attaché Case:** Implement `InventoryGrid` with fixed slot capacity (e.g., `6 × 4` or `8 × 5`). Support adding, stacking, moving, dropping, and quick-slots.
* \[ \] **4.3 Weapon & Ammo State:** Track `clipAmmo`, `reserveAmmo`, `reloadTime`, and `fireRate`. Reloading pulls directly from matching ammo stacks in `InventoryGrid`.
* \[ \] **4.4 Scene2D / Custom HUD:** Build a minimal survival HUD (health monitor/ECG bar, current weapon + ammo count) and a toggleable pause/inventory overlay (`Tab` or `I`).

**Milestone Check:** You can pick up loose ammo/bandages, organize them in a limited grid, reload your weapon, and run out of bullets.

---

## Phase 5: Combat, Enemy AI & Game Feel

**Learning Objective:** Build readable AI state machines and visceral combat feedback.

* \[ \] **5.1 Health & Damage Components:** Use simple composition (`HealthComponent`, `HitboxComponent`) so players, zombies, and destructible barricades share damage logic.
* \[ \] **5.2 Finite State Machine (FSM) for Infected AI:** Implement states: `IDLE` → `PATROL` → `INVESTIGATE` (reacts to gunshot noise/flashlight) → `CHASE` → `TELEGRAPH_ATTACK` → `STAGGERED` → `DEAD`.
* \[ \] **5.3 Combat Feel ("Juice"):** Add hitstop (20–40ms freeze on heavy hits), directional knockback, screen shake, blood/spark particles, and shell casings.
* \[ \] **5.4 Line-of-Sight Aggro:** Ensure enemies don't unfairly track you through solid walls unless they hear loud gunfire.

**Milestone Check:** A tense encounter where firing a pistol draws nearby infected from down a dark corridor, with clear knockback and reload pressure.

---

## Phase 6: Fortification, Crafting & Safe Rooms

**Learning Objective:** Merge Terraria's sandbox loop with Resident Evil's safe-room pacing.

* \[ \] **6.1 Barricades & Doors:** Add placeable wooden/steel barricades and interactive lockable doors with durability. Enemies can bash barricades down.
* \[ \] **6.2 Workbench Crafting:** Define recipes (`RecipeDef`) that consume materials from the player's inventory (or adjacent safe-room chest) to craft ammo, medkits, and stronger doors.
* \[ \] **6.3 Safe Room Zone:** Create a tagged bunker area where ambient lighting is warm, enemy spawning is suppressed, and a calm ambient loop plays.
* \[ \] **6.4 Storage Chest:** A larger persistent grid container inside safe rooms for stashing extra gear.

**Milestone Check:** You can scavenge materials in a dark wing, return to a lit safe room, store loot, craft ammo, and reinforce the hallway door.

---

## Phase 7: World Generation & Save/Load Persistence

**Learning Objective:** Serialize complex game state cleanly to disk without corruption.

* \[ \] **7.1 Hybrid World Generator:** Combine procedural caves/surface ruins (including infected soil & spore layers) with pre-authored bunker rooms/laboratories loaded from JSON or Tiled/ASCII templates.
* \[ \] **7.2 Keycard Progression Gates:** Place locked security doors requiring keycards hidden in deeper infected sectors.
* \[ \] **7.3 Save Terminal (Checkpoint System):** Instead of continuous autosave, save the player state, inventory, chest contents, and modified chunks when interacting with a Radio/Terminal in a safe room.
* \[ \] **7.4 Binary/JSON Serialization:** Store metadata in JSON (`save_slot_1.json`) and dirty chunk byte arrays in compact binary files for fast load times.

**Milestone Check:** You can unlock a door, barricade a hallway, save at a terminal, close the game, relaunch, and resume seamlessly.

---

## Phase 8: Polish, Audio & Profiling

**Learning Objective:** Optimize performance and elevate horror atmosphere through sound and profiling.

* \[ \] **8.1 Positional Horror Audio:** Lower/muffle zombie groans and footsteps based on distance from the player. Add distinct footsteps per tile type (concrete, dirt, metal).
* \[ \] **8.2 Object Pooling:** Pool bullets, particles, and floating text to eliminate GC spikes during swarms.
* \[ \] **8.3 Profiling:** Use IntelliJ Profiler or VisualVM to inspect frame times and memory allocations per second.
* \[ \] **8.4 Packaging:** Build a runnable `.jar` / native bundle with `jpackage` or `construo` for easy sharing.

---

## Suggested Package Structure

```text
src/main/java/com/bioterra/game/
 ├── core/          # BioTerraGame, ScreenManager, InputController, FixedTimestep
 ├── world/         # Chunk, ChunkManager, TileType, WorldGen, LightingSystem
 ├── entities/      # Player, ZombieEntity, Projectile, LootDrop, Components
 ├── survival/      # ItemDef, InventoryGrid, WeaponState, RecipeDef, SafeRoom
 ├── ui/            # HudOverlay, InventoryScreen, CraftingMenu
 ├── audio/         # SoundManager, SpatialAudioHelper
 └── io/            # SaveManager, ChunkSerializer
```

---

## AI Agent Continuation & Session Handoff Protocol

> **Instructions for any AI agent picking up this project:** Read this entire section before suggesting code or architectural changes. Keep changes modular, Java/libGDX-idiomatic, and aligned with the current milestone below.

### Project Context Summary

* **Project Name:** **BioTerra** (`com.bioterra.game`)
* **Concept:** 2D side-scrolling Terraria × Resident Evil survival-horror sandbox.
* **Tech Stack:** Java 17+, Gradle, **libGDX** (LWJGL3 desktop backend).
* **Key Design Pillars:**
  1. Chunked destructible/placeable tiles (`Chunk` + `TileType`), including bio-infected soil/spore layers.
  2. Limited grid inventory (`InventoryGrid` attaché case) & scarce ammo.
  3. Atmospheric 2D darkness FBO + flashlight cone/occlusion.
  4. Safe rooms with storage chests, crafting benches, and terminal-based saving.
* **Performance Rules:** Avoid heap allocations inside `render()` / fixed `update()` loops; only rebuild lightmaps or chunk meshes when marked *dirty*.

### Live Progress Tracker (Update at the end of every session)

```yaml
project_name: "BioTerra"
base_package: "com.bioterra.game"
current_phase: "Phase 3: Atmospheric Lighting & Flashlight Occlusion (COMPLETE)"
last_completed_task: "3.5 Flicker & Tension Effects (dual-frequency sine flicker on emergency/spore lights)"
next_recommended_task: "Phase 4: ItemDef registry and InventoryGrid, then weapon/ammo state and a minimal survival HUD"
blockers_or_questions: "None currently"
git_branch_or_commit: "main (Phase 0-2 pushed; Phase 3 changes ready to commit)"
files_created: [
  "build.gradle",
  "settings.gradle",
  "src/main/java/com/bioterra/game/BioTerraGame.java",
  "src/main/java/com/bioterra/game/DesktopLauncher.java",
  "src/main/java/com/bioterra/game/screen/TitleScreen.java",
  "src/main/java/com/bioterra/game/screen/GameScreen.java",
  "src/main/java/com/bioterra/game/world/TileType.java",
  "src/main/java/com/bioterra/game/world/Chunk.java",
  "src/main/java/com/bioterra/game/world/ChunkManager.java",
  "src/main/java/com/bioterra/game/world/PointLight.java",
  "src/main/java/com/bioterra/game/world/LightingSystem.java",
  "src/main/java/com/bioterra/game/core/FixedTimestep.java",
  "src/main/java/com/bioterra/game/entities/Player.java",
  ".gitignore",
  "README.md",
  "PHASE_0_NOTES.md"
]
```

### Session Handoff Log

*Copy and paste this template at the end of each coding session:*

```markdown
#### Session [Date] — [Brief Topic]
- **Completed:**
  - [Item 1]
  - [Item 2]
- **Files Added/Modified:**
  - `path/to/File.java` — summary of change
- **Known Bugs / Tech Debt:**
  - [Describe any issue]
- **Exact Next Step for Next Session / AI Agent:**
  - [One concrete, actionable instruction]
```

#### Session 2026-12-26 — Phase 1: Camera & Chunked Tile World
- **Completed:**
  - Fixed Phase 0 regressions: restored missing `DesktopLauncher.java` and fixed a `build.gradle` task conflict (`application` plugin's built-in `run` task vs. a duplicate custom one) that blocked all builds.
  - Implemented `TileType` enum (EMPTY, DIRT, STONE, STEEL indestructible, INFECTED_SOIL) with solid/opaque/hardness/dropItemId/color.
  - Implemented `Chunk` (16×16, byte-array foreground + background wall layers).
  - Implemented `ChunkManager`: deterministic placeholder terrain generation, `LongMap`-backed chunk storage (no boxed keys), camera-frustum chunk culling with a reused `Array` (no per-frame allocation).
  - Rewired `GameScreen` with `OrthographicCamera` + `FitViewport`, SpriteBatch tile rendering (foreground over dimmed background), WASD/arrow camera panning, number-key (1-4) tile selection, left/right-click break/place via `camera.unproject`, and a `ShapeRenderer` hover outline.
- **Files Added/Modified:**
  - `src/main/java/com/bioterra/game/world/TileType.java` — new tile data model
  - `src/main/java/com/bioterra/game/world/Chunk.java` — new chunk storage
  - `src/main/java/com/bioterra/game/world/ChunkManager.java` — new chunk loading/culling/editing
  - `src/main/java/com/bioterra/game/screen/GameScreen.java` — camera, rendering, input
  - `src/main/java/com/bioterra/game/DesktopLauncher.java` — recreated (was missing from Phase 0 commit)
  - `build.gradle` — fixed duplicate `run` task
- **Known Bugs / Tech Debt:**
  - World generation is a simple deterministic hash, not real noise-based terrain (expected — real generation is Phase 7).
  - No chunk eviction yet (loaded chunks stay resident forever); acceptable for now since Phase 1 only requires render culling, not memory unloading.
- **Exact Next Step for Next Session / AI Agent:**
  - Start Phase 2: add a fixed timestep accumulator (1/60s) and a player entity with separate-axis AABB collision against `ChunkManager` solid tiles, then camera-follow the player instead of free WASD panning.

#### Session 2026-12-26 — Phase 2: Physics, Collisions & Player Controller
- **Completed:**
  - Added `FixedTimestep` accumulator (`com.bioterra.game.core`): `FIXED_DT = 1/60f`, capped at 5 catch-up steps per frame to avoid a spiral of death after a stall.
  - Added `Player` entity (`com.bioterra.game.entities`): horizontal movement, gravity (1400 px/s²) with terminal velocity (900 px/s), coyote time + jump buffering (0.1s each), and separate-axis AABB collision (move X → resolve → move Y → resolve) with an epsilon to prevent seam-snagging at flush tile boundaries.
  - Added `ChunkManager.isSolid(tileX, tileY)` so entities can query tile solidity without needing the full `TileType`.
  - Rewired `GameScreen`: replaced free WASD/arrow camera panning with real player controls (A/D or arrows to move, W/Space/Up to jump — buffered and consumed by the next fixed step), player aim tracked every render frame via `atan2` from the shoulder to the mouse world position, and the camera now smoothly lerps (exponential decay) toward the player with a look-ahead offset along the aim direction. Player renders as a cyan rectangle with a white aim-direction debug line (placeholder for the Phase 3 flashlight cone).
- **Files Added/Modified:**
  - `src/main/java/com/bioterra/game/core/FixedTimestep.java` — new fixed-step accumulator
  - `src/main/java/com/bioterra/game/entities/Player.java` — new player physics/collision
  - `src/main/java/com/bioterra/game/world/ChunkManager.java` — added `isSolid()`
  - `src/main/java/com/bioterra/game/screen/GameScreen.java` — player controls, physics loop, aim, camera follow, player rendering
- **Known Bugs / Tech Debt:**
  - No world edge/bounds clamping on the camera yet — not meaningful until Phase 7 introduces bounded authored areas (bunkers/labs); free-roam procedural world has no edges to clamp against.
  - Player is a plain colored rectangle (no sprite/animation) — expected until art assets exist.
  - Movement has no acceleration/friction curve (instant velocity set) — acceptable for Phase 2 scope; revisit if "game feel" work in Phase 5 wants it.
- **Exact Next Step for Next Session / AI Agent:**
  - Start Phase 3: render the scene normally, then composite an FBO-based darkness pass (near-black ambient, multiplicative blend) over it, add radial point lights, and build a flashlight cone textured/meshed along `player.getAimAngle()` (reuse the existing aim-tracking code in `GameScreen.updatePlayerAim()`).

#### Session 2026-12-26 — Phase 3: Atmospheric Lighting & Flashlight Occlusion
- **Completed:**
  - Added `PointLight` (`com.bioterra.game.world`): mutable radial light data (position, radius, color, intensity, optional sine flicker with a per-light phase offset).
  - Added `LightingSystem`: builds a half-resolution FBO each frame — cleared to a near-black ambient color, then additive-blended (`GL_SRC_ALPHA, GL_ONE`) point-light sprites (procedural soft radial gradient, generated once via `Pixmap`) plus a ray-occluded flashlight triangle fan — and composites the result multiplicatively (`GL_DST_COLOR, GL_ZERO`) over the already-rendered scene. The flashlight ray-marches 24 samples across a 40° cone against `ChunkManager.isOpaque()` so the beam clips flat against solid tiles instead of passing through walls.
  - Added `ChunkManager.isOpaque(tileX, tileY)` for the occlusion raycasts.
  - Wired a stable warm "safe-room bulb" and a flickering "failing emergency light" into the test area, plus automatic flickering bioluminescent-spore lights for every visible `INFECTED_SOIL` tile (pooled, reused across frames — no steady-state allocation).
  - Rewired `GameScreen`: runs `lighting.syncEnvironmentLights()` / `renderLightPass()` before drawing the scene, then `lighting.compositeOntoScreen()` after, with the tile-hover outline drawn last so it stays visible regardless of lighting. Removed the Phase 2 debug aim line now that the real flashlight cone renders it.
- **Files Added/Modified:**
  - `src/main/java/com/bioterra/game/world/PointLight.java` — new light data class
  - `src/main/java/com/bioterra/game/world/LightingSystem.java` — new FBO darkness pass, point lights, flashlight occlusion/rendering, compositing
  - `src/main/java/com/bioterra/game/world/ChunkManager.java` — added `isOpaque()`
  - `src/main/java/com/bioterra/game/screen/GameScreen.java` — lighting integration, hand-placed test lights, removed the now-superseded debug aim line
- **Known Bugs / Tech Debt:**
  - Lighting verified visually via a Computer Use screenshot of the running window (confirmed correct darkness, point-light glows, and flashlight occlusion/orientation) rather than an automated test — no automated visual regression test exists yet for this system.
  - The flashlight cone currently only occludes against `isOpaque` tiles, not against other entities (not relevant until Phase 5 adds enemies).
- **Exact Next Step for Next Session / AI Agent:**
  - Start Phase 4: define an `ItemDef` registry and `InventoryGrid` (fixed-slot grid with stacking/move/drop), then weapon/ammo state (`clipAmmo`, `reserveAmmo`, `reloadTime`) and a minimal Scene2D HUD (health + ammo + toggleable inventory overlay).
```