# Phase 1: Core Loop, Camera & Chunked Tile World — Prep Guide

## Overview
Phase 1 focuses on:
1. **Camera System** — Render a portion of the world at the player's position
2. **Coordinate Spaces** — Understand world (tile) vs. screen (pixel) coordinates
3. **Tile Data Model** — Define what tiles are and their properties
4. **Chunk Architecture** — Organize tiles into efficient 16×16 chunks
5. **Chunk Culling** — Only render visible chunks
6. **Mouse Picking** — Place and break tiles with left/right click

## Suggested Implementation Order

### 1.1 — Coordinate Spaces & Camera
**Files to create:**
- `src/main/java/com/bioterra/game/core/CameraManager.java`

**Key concepts:**
```java
// World space (tiles) ← → Screen space (pixels)
// Use OrthographicCamera for 2D rendering
// Use ExtendViewport or FitViewport to handle different screen sizes
// Coordinate conversion: camera.unproject(screenCoords) → worldCoords
```

**libGDX APIs to learn:**
- `OrthographicCamera`
- `Viewport` / `ExtendViewport` / `FitViewport`
- `camera.update()`
- `camera.unproject(Vector3)` — mouse picking

### 1.2 — Tile Data Model
**Files to create:**
- `src/main/java/com/bioterra/game/world/TileType.java` (enum)

**Tile properties:**
```java
enum TileType {
    EMPTY,           // passable, no rendering
    DIRT,            // solid, destroyable
    STONE,           // solid, destructible
    STEEL,           // solid, indestructible barricade
    INFECTED_SOIL,   // solid, spore hazard
    // ... more types
}

// Each tile needs:
- id: int
- name: String
- isSolid: boolean
- isOpaque: boolean (blocks light)
- hardness: float (time to destroy)
- dropItemId: int (what item drops when destroyed)
- textureRegionId: int (which sprite to render)
```

### 1.3 — Chunk Architecture
**Files to create:**
- `src/main/java/com/bioterra/game/world/Chunk.java`

**Chunk design:**
```java
public class Chunk {
    static final int CHUNK_SIZE = 16;  // 16×16 tiles
    static final int CHUNK_PIXELS = CHUNK_SIZE * 16;  // if each tile is 16 pixels
    
    int chunkX, chunkY;  // Position in chunk coordinates
    
    // Store tiles as flat array: tiles[y * CHUNK_SIZE + x]
    byte[] foregroundTiles;  // Currently visible tiles
    byte[] backgroundWalls;  // Wall layer behind tiles
    
    // Mark dirty for re-rendering
    boolean isDirty;
    
    // Mesh cache for rendering (optional optimization)
    Mesh cachedMesh;
}
```

### 1.4 — Chunk Manager
**Files to create:**
- `src/main/java/com/bioterra/game/world/ChunkManager.java`

**Responsibilities:**
```java
public class ChunkManager {
    Map<Long, Chunk> chunks;  // ChunkKey (x, y) → Chunk
    
    // Load/create chunks around camera position
    void updateVisibleChunks(float playerX, float playerY);
    
    // Frustum culling: only render chunks in camera view
    List<Chunk> getVisibleChunks(OrthographicCamera camera);
    
    // Tile editing
    TileType getTile(float worldX, float worldY);
    void setTile(float worldX, float worldY, TileType type);
    void breakTile(float worldX, float worldY);
    void placeTile(float worldX, float worldY, TileType type);
}
```

### 1.5 — Rendering Pipeline
**Modify GameScreen to:**
```java
// In GameScreen.render(float delta):
camera.update();
batch.setProjectionMatrix(camera.combined);
batch.begin();
  for (Chunk chunk : chunkManager.getVisibleChunks(camera)) {
      renderChunk(batch, chunk);
  }
batch.end();
```

### 1.6 — Mouse Picking
**Add to GameScreen:**
```java
// Convert mouse screen coordinates to world coordinates
Vector3 mouseWorld = camera.unproject(new Vector3(
    Gdx.input.getX(),
    Gdx.input.getY(),
    0
));

float worldX = mouseWorld.x;
float worldY = mouseWorld.y;

// Convert to tile coordinates
int tileX = (int) (worldX / TILE_SIZE);
int tileY = (int) (worldY / TILE_SIZE);

// Place/break on click
if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
    chunkManager.breakTile(worldX, worldY);
}
if (Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT)) {
    chunkManager.placeTile(worldX, worldY, TileType.DIRT);
}
```

## Package Structure (Phase 1 Target)
```
src/main/java/com/bioterra/game/
├── core/
│   ├── BioTerraGame.java
│   ├── DesktopLauncher.java
│   └── CameraManager.java          ← NEW
├── screen/
│   ├── TitleScreen.java
│   └── GameScreen.java
└── world/                           ← NEW PACKAGE
    ├── TileType.java               ← NEW
    ├── Chunk.java                  ← NEW
    └── ChunkManager.java           ← NEW
```

## Testing Checklist for Phase 1

After Phase 1 completion, verify:
- [ ] Camera follows a player (or static position)
- [ ] Can pan the camera smoothly using arrow keys or mouse drag
- [ ] Tiles render at correct screen positions
- [ ] Left-click breaks tiles at mouse position
- [ ] Right-click places tiles at mouse position
- [ ] Chunks load/unload outside camera view (check with many chunks)
- [ ] No visible seams between chunks
- [ ] 60 FPS maintained with many visible tiles

## Milestone Achievement
**Phase 1 is complete when:**
> You can pan around a multi-chunk tile map, break blocks, and place barricades at a locked 60 FPS.

---

**Recommended Resources:**
- libGDX Camera & Viewport docs: https://github.com/libgdx/libgdx/wiki/Orthographic-camera
- Coordinate systems: https://gamedev.stackexchange.com/questions/labeled/screen-space
- Chunk-based level design: Terraria, Minecraft architecture patterns

**Start Phase 1 when:**
1. Phase 0 window runs successfully (60 FPS confirmed)
2. You understand camera projection matrices
3. You're ready to implement tile rendering
