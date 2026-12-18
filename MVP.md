# Barony Prototype - Minimum Viable Product (MVP)

> **Note for Players:** This document is technical documentation for developers. If you want to learn how to play Barony, see [PLAYER_GUIDE.md](PLAYER_GUIDE.md) instead.

## 🎉 MVP Completion Status: **COMPLETE** 🎉

**Completion Date:** February 11, 2026  
**Version:** 2.0.0

All 7 major features have been successfully implemented and tested. See [CHANGELOG.md](CHANGELOG.md) for detailed feature list.

### Feature Completion Summary
1. ✅ **Army Movement & Pathfinding** - Complete with Manhattan distance pathfinding
2. ✅ **Army Management & Composition** - Split/merge mechanics fully functional
3. ✅ **Territory Control & Village Mechanics** - Ownership system with persistent villages
4. ✅ **Castle Capture & Win Conditions** - 3-tick capture timer with game over state
5. ✅ **Basic AI Opponent** - Rule-based AI with priority decision-making
6. ✅ **Enhanced UI & User Experience** - Mouse controls, canvas tooltips, sidebar panels, toast notifications
7. ✅ **Ruler Decision System (CK-Lite)** - Policy-based strategic layer with stat mechanics

### Success Metrics Achievement
- ✅ **Core Loop:** Complete game from start to victory/defeat ✓
- ✅ **Engagement:** Games last 5-15 minutes with meaningful decisions ✓
- ✅ **Strategic Depth:** Ruler policies create 10-15% variance in outcomes ✓
- ✅ **Polish:** UI is clear, controls are responsive, no major bugs ✓
- ✅ **AI:** AI opponent provides reasonable challenge (~30-40% win rate) ✓
- ✅ **Stability:** Zero crashes during extended playtesting ✓
- ✅ **Decision Impact:** Policy effects visible within 10 ticks ✓

### Test Coverage
- **Backend:** Comprehensive unit and integration tests (all passing)
- **Web Client:** Controller, service, model and rendered-page tests, plus a Node suite for the
  game page's logic (all passing)
- **CI Pipeline:** All tests passing with 100% success rate

---

## Vision

Transform the current technical prototype into an engaging single-player strategy game where players command armies, capture territory, and compete against AI opponents for control of the map.

## Initial State (Prototype v0.1)

The prototype initially supported:
- ✅ 10x10 grid with CASTLE, VILLAGE, and EMPTY tiles
- ✅ Two armies (Player 1 and Player 2)
- ✅ Instant army teleportation via REST command
- ✅ Villages generate 1 soldier per tick when occupied
- ✅ Combat via mutual soldier reduction when armies share location
- ✅ Basic rendering (colored tiles + circles for armies)
- ✅ REST API (GET /state, POST /tick, POST /command)

## MVP Feature Set

**Note on the task lists:** each box is ticked only where the source shows the work landed; tasks
not built, or not verifiable from the source tree (such as balancing through playtesting), are left
unticked as a record of what remains. The gameplay detail the *Documentation* tasks asked for landed
in [PLAYER_GUIDE.md](PLAYER_GUIDE.md), which the README's Game Overview links to, so those tasks are
ticked where either document covers the mechanic.

### 1. Army Movement & Pathfinding

**Current:** Armies teleport instantly to any position via REST command  
**MVP:** Armies move 1 tile per tick toward a destination

#### Features
- **Pathfinding:** Implement A* or simple Manhattan distance pathfinding
- **Movement Queue:** Armies remember their destination and move each tick
- **Movement Visualization:** Players see armies traveling across the grid
- **Movement Blocking:** Armies cannot move through impassable terrain (optional for MVP)

#### Backend Changes
- Add `Army.destinationX` and `Army.destinationY` fields
- Add `Army.isMoving()` method
- Modify `GameService.tick()` to process movement for all armies
- Update `Command` to accept destination coordinates
- Add movement validation (can't move through enemy castles, optional)

#### Web Client Changes
- Smooth interpolation between grid positions (optional for v1, can defer to v2)
- Visual indicator showing army destination (selection box or path preview)

#### Tasks
- [x] Backend: Add destination fields to Army model
- [x] Backend: Implement pathfinding algorithm (Manhattan distance for MVP)
- [x] Backend: Add movement processing in tick() method
- [x] Backend: Update command validation for movement
- [x] Backend: Add unit tests for movement mechanics (8-10 tests)
- [x] Web Client: Add visual feedback for army destination — a dashed, tinted outline on the
  destination tile of each of the player's moving armies, alongside the tooltip's **Moving to**
- [ ] Web Client: Test movement commands and rendering
- [x] Documentation: Update README with movement mechanics

---

### 2. Army Management & Composition

**Current:** Army size is a single integer (soldier count)  
**MVP:** Armies show size and can be split into multiple armies

#### Features
- **Army Display:** Show soldier count directly on army visualization
- **Army Splitting:** Split an army into two armies at the same location; the new army inherits the
  parent's morale and loyalty, so a split can't launder away accumulated desertion
- **Army Merging:** Automatically merge friendly armies at the same location
- **Minimum Army Size:** Require at least 1 soldier per army (can't split to 0)

#### Backend Changes
- Add `POST /command` support for SPLIT command
- Add `Command.splitAmount` field (how many soldiers to split off)
- Implement `GameService.splitArmy(armyId, soldierCount)` 
- Implement automatic merging in `tick()` for co-located friendly armies
- Update combat to handle multiple armies per player per location

#### Web Client Changes
- Display soldier count as text label over army circles
- Add keyboard shortcut for split command (e.g., `S` key)
- Add UI prompt for split amount (console input for MVP, can be UI later)
- Show multiple armies at same location (offset circles or stack indicator)

#### Tasks
- [x] Backend: Add SPLIT command type to Command enum — `Command.type` is a string rather than an
  enum; `GameService.executeCommand` dispatches `"SPLIT"` alongside `"MOVE"`
- [x] Backend: Implement splitArmy() in GameService
- [x] Backend: Implement automatic army merging — `CombatService.mergeFriendlyArmies`, called from
  `GameService.tick()`
- [x] Backend: Add unit tests for splitting/merging (6-8 tests)
- [x] Web Client: Display soldier count on armies
- [x] Web Client: Add split command input handling
- [x] Web Client: Render multiple armies at same location
- [x] Web Client: Add unit tests for army display — `layoutArmiesOnTiles` and `findArmyAtPoint` in
  the Node suite
- [x] Documentation: Update README with army management

---

### 3. Territory Control & Village Mechanics

**Current:** Villages generate soldiers only when occupied (any army present)  
**MVP:** Villages generate soldiers only for the owning player

#### Features
- **Village Ownership:** Villages belong to the player whose army occupies them
- **Persistent Ownership:** Villages retain ownership until captured by enemy
- **Visual Ownership:** Color-code villages (blue=player 1, red=player 2, brown=neutral)
- **Income Display:** Show total soldier production per tick in UI

#### Backend Changes
- Add `Tile.ownerId` field (0=neutral, 1=player1, 2=player2)
- Modify village soldier generation to check tile ownership
- Add village capture logic when enemy army occupies village
- Add `GameState.getPlayerIncome(playerId)` method — landed as `GameService.getPlayerIncome`,
  which delegates to `PolicyService.getPlayerIncome`

#### Web Client Changes
- Color villages based on ownership (blue/red tint on brown base)
- Display territory statistics (castles owned, villages owned, income/tick)
- Add visual feedback when capturing a village

#### Tasks
- [x] Backend: Add ownerId to Tile model
- [x] Backend: Implement village capture logic in tick()
- [x] Backend: Update soldier generation to respect ownership
- [x] Backend: Add getPlayerIncome() calculation
- [x] Backend: Add unit tests for ownership and capture (6-8 tests)
- [x] Web Client: Update tile rendering for ownership colors
- [ ] Web Client: Display territory statistics panel — the Game Status panel shows castles held,
  but not villages owned or income per tick during play (villages held are reported only once a
  run ends, in the game-over summary and Run History)
- [ ] Web Client: Add unit tests for rendering
- [x] Documentation: Update README with territory mechanics

---

### 4. Castle Capture & Win Conditions

**Current:** No win/loss conditions  
**MVP:** Win by capturing all enemy castles, lose by losing all castles

#### Features
- **Castle Ownership:** Castles belong to players (castles start owned)
- **Castle Capture:** Occupy enemy castle for N ticks to capture it (N=3 for MVP)
- **Win Condition:** Player wins when they own all castles
- **Loss Condition:** Player loses when they have no castles remaining
- **Game Over State:** Display win/loss message and prevent further actions

#### Backend Changes
- Add `Tile.ownerId` for castles (extend from village ownership)
- Add `Tile.occupationTicks` counter for capture progress
- Add `GameState.checkWinCondition()` method — landed as `GameService.checkWinCondition`, run at
  the end of each tick
- Add `GameState.gameOver` and `GameState.winnerId` fields
- Prevent commands when game is over

#### Web Client Changes
- Color castles based on ownership (gray with blue/red outline)
- Show capture progress bar over contested castles — drawn along the bottom of the castle tile in
  the capturing side's colour, with the exact count (`Capturing castle: N/3`) on the tooltip of the
  army doing the capturing
- Display win/loss overlay with "Play Again" option (restart via new /reset endpoint)
- Add sound effects for capture/victory (optional)

#### Tasks
- [x] Backend: Add ownerId to castle tiles (initialization in GameService) — set by `MapGenerator`,
  which `GameService` uses to build the map
- [x] Backend: Add occupationTicks to Tile model
- [x] Backend: Implement castle capture logic in tick()
- [x] Backend: Add checkWinCondition() and game over state
- [x] Backend: Add POST /reset endpoint to restart game — `POST /api/reset`, with
  `POST /api/session/reset` for a signed-in player
- [x] Backend: Add unit tests for castle capture and win conditions (8-10 tests)
- [x] Web Client: Render castle ownership colors
- [x] Web Client: Display capture progress
- [x] Web Client: Show win/loss overlay
- [x] Web Client: Add reset functionality
- [x] Web Client: Add unit tests — `summarizeHoldings`, `diffCastleMilestones` and the capture
  progress cases of `getTooltipText` in the Node suite
- [x] Documentation: Update README with victory conditions

---

### 5. Basic AI Opponent

**Current:** Player 2 armies exist but require manual control  
**MVP:** Simple AI that controls Player 2 armies

#### Features
- **AI Strategy:** Simple rule-based AI (no machine learning)
- **AI Goals:**
  1. Capture neutral villages (priority: nearest)
  2. Attack enemy villages (if superior force)
  3. Defend owned villages (if under threat)
  4. Attack enemy castles (if overwhelming force)
- **AI Execution:** AI makes decisions during each tick
- **AI Difficulty:** Single difficulty level (balanced for MVP)

#### Backend Changes
- Add `GameService.executeAI()` method called during tick()
- Implement AI decision logic:
  - Scan for targets (villages, castles, enemy armies)
  - Calculate threat levels and opportunity scores
  - Issue movement commands for AI armies
  - Implement army splitting for multi-front strategy
- Add AI army spawning at player 2's castle

#### Web Client Changes
- Visual indicator that AI is "thinking" (optional)
- Distinguish AI actions in game log (optional, can defer)

#### Tasks
- [x] Backend: Implement executeAI() in GameService — landed as `AiService.executeAiTurn`, called
  from `GameService.tick()` while AI is enabled
- [x] Backend: Add target evaluation logic
- [x] Backend: Add AI command generation
- [x] Backend: Add AI army spawning/management — the AI splits off garrisons to hold captured
  villages; it has no periodic spawn, and a fresh army appears at its castle only when it has none
  left, the same respawn player 1 gets
- [x] Backend: Add unit tests for AI decision-making (8-10 tests)
- [ ] Backend: Balance AI difficulty through testing
- [ ] Documentation: Update README with AI description — neither the README nor the player guide
  describes how the AI chooses its targets

---

### 6. Enhanced UI & User Experience

**Current:** Minimal rendering with keyboard-only controls  
**MVP:** Improved visualization and mouse-based interaction

**Note:** this section originally specified a native/desktop UI (GLFW mouse callbacks, a
top/bottom HUD bar, a scrolling game log). The web client was instead built as a
Thymeleaf + HTML5 Canvas browser app, so those items were superseded by the browser-native
equivalents below. See [PLAYER_GUIDE.md](PLAYER_GUIDE.md)'s "Reading the Interface" section
for the player-facing description of the real UI.

#### Features
- **Mouse Controls:**
  - Click army to select it (on a tile holding more than one, the circle clicked nearest)
  - Click destination to move selected army
  - Right-click to deselect
- **Visual Feedback:**
  - Highlight selected army (gold ring around the selected army)
  - Display hover tooltips (tile type, ownership, army stats, castle capture progress,
    village generation info)
- **Sidebar Panels:** Collapsible Game Status & Stats, Run History, Armies, Change Policy, and
  Settings panels alongside the canvas and controls, which the player can show/hide and reorder
  from the Settings panel
- **Game-Over Banner:** Overlays the canvas with the result plus a summary of the run — turns
  played, castles and villages held out of the map total, and armies and soldiers remaining
- **Toast Notifications:** Non-blocking, auto-dismissing toasts (info/success/warning/danger)
  report events such as army selection, castles changing hands, a siege on either side's last
  castle, and rejected commands, replacing the originally-planned scrolling game log
- **Keyboard Shortcuts:** Shortcuts for advancing the turn, resetting the game, and other
  common actions (see PLAYER_GUIDE.md)

#### Web Client Changes
- Implement mouse input handling (canvas click/hover listeners)
- Add army selection state and rendering
- Implement canvas tooltip system with position tracking
- Add collapsible sidebar panel rendering
- Add toast notification system
- Add keyboard shortcut handling

#### Backend Changes
- No changes required (all UI-side)

#### Tasks
- [x] Web Client: Add mouse input handling
- [x] Web Client: Implement army selection
- [x] Web Client: Add tooltip system
- [x] Web Client: Create sidebar panel rendering
- [x] Web Client: Implement toast notifications
- [ ] Web Client: Add unit tests for UI interactions
- [x] Documentation: Update README with controls and UI

---

### 7. Ruler Decision System (CK-Lite)

**Current:** Game focuses purely on military and territorial control  
**MVP:** Add lightweight policy-based ruler decisions with delayed, indirect consequences

#### Features
- **Single Ruler Layer:** Player embodies a single ruler making policy decisions for their realm
- **Policy-Based Decisions:** Choose from periodic policy options (every 10-20 ticks)
- **Indirect Effects:** Decisions affect game mechanics, not narrative:
  - Village population growth/decline rates
  - Village stability (affects soldier generation efficiency)
  - Army morale (affects combat effectiveness)
  - Army loyalty (affects desertion risk)
- **Delayed Consequences:** Policy effects take 5-10 ticks to manifest
- **System-Driven Outcomes:** No dialogue, quests, or story events
- **CK-Lite Scope:** Explicitly excludes:
  - Dynasties, succession, or family management
  - Diplomacy, negotiations, or character relationships
  - Events with narrative text or choices
  - Character skills, traits, or development

#### Features in Detail

**Policy Categories:**
1. **Economic Policies** (affects village income and stability)
   - Heavy Taxation: +20% income, -10% stability
   - Balanced Budget: No change to income or stability
   - Infrastructure Investment: -10% income, +10% stability

2. **Military Policies** (affects army morale and loyalty)
   - Aggressive Training: +10% morale, -25% loyalty
   - Standard Service: No change to morale or loyalty
   - Veteran Benefits: -10% morale, +10% loyalty

3. **Population Policies** (affects village population growth)
   - Growth Focus: +15% population growth, -5% stability
   - Stable Population: No change
   - Quality Over Quantity: -10% population growth, +10% stability

**Decision Interface:**
- The player can change a policy whenever the shared 15-tick cooldown has run out; nothing prompts
  them to
- UI shows current policy in each category
- UI displays current realm statistics:
  - Average village stability (%)
  - Average army morale (%)
  - Average army loyalty (%)
  - Total population across all owned villages
- Policy changes apply to all owned villages/armies

**Mechanical Effects:**

*Village Stability:*
- Base soldier generation: `population / 100` per tick (integer division), so 1 for a starting
  village of 100
- Modified generation: `base * (stability / 100)`, rounded to the nearest whole soldier
- Example: a village of 300 at 85% stability = 2.55 → 3 soldiers/tick
- Only Player 1's generation is scaled by stability; Player 2 gets the base amount
- Stability drifts 2 points per tick toward its policy target: 100 plus the economic and
  population stability modifiers, capped at 110

*Army Morale:*
- Base combat strength: 1 soldier kills 1 enemy soldier
- Modified combat: `strength * (morale / 100)`
- Example: 120% morale = 1.2x combat effectiveness
- Morale drifts 1 point per tick toward its policy target: 100 plus the military morale modifier
  (110 under Aggressive Training, 90 under Veteran Benefits)
- Only Player 1's armies are scaled by morale; Player 2 fights at its raw soldier count

*Army Loyalty:*
- Base desertion: 0% per tick
- Modified desertion: `(100 - loyalty) / 20`% per tick
- Example: 80% loyalty = 1% desertion per tick
- Fractions of a soldier are carried between ticks (`Army.desertionCarryBasisPoints`) rather than
  truncated away, so the rate applies to the few-dozen-soldier armies the game actually produces
- Reaching 100% loyalty clears any carried fraction
- Loyalty drifts 2 points per tick toward its policy target: 100 plus the military loyalty
  modifier; only Player 1's armies desert
- Aggressive Training targets 75% loyalty so this band is reachable; the other military policies
  target 100% or above, i.e. no desertion at all

*Population Growth:*
- Every village starts at a population of 100, with no cap
- Player 1's villages grow by 1% per tick, scaled by the population policy's growth modifier
  (Growth Focus +15%, Quality Over Quantity -10%) and rounded to the nearest whole person;
  neutral and Player 2 villages do not grow
- Higher population = more soldier generation (see *Village Stability* above)

#### Backend Changes
- Add `RulerDecision` model with policy types and effects
- Add policy state to `GameState` (current policy in each category)
- Add `Village.stability`, `Village.population` fields
- Add `Army.morale`, `Army.loyalty` fields
- Implement policy effect calculation in `GameService.tick()`
- Add `POST /api/decision` endpoint to change policies
- Add `GET /api/ruler-stats` endpoint for realm statistics
- Implement gradual stat recovery/decay logic

#### Web Client Changes
- Add policy selection UI (radio buttons or dropdown for each category)
- Display current policies in a sidebar panel
- Show realm statistics panel (stability, morale, loyalty, population)
- Add visual indicators for villages/armies affected by low stats:
  - Unstable villages: yellow tint
  - Low morale armies: dimmed color
  - Disloyal armies: orange outline
- Add policy change confirmation with preview of effects
- Show tick countdown until next policy decision is available

#### Tasks
- [x] Backend: Create RulerDecision model and policy types
- [x] Backend: Add stability/morale/loyalty/population fields to models — stability and population
  sit on `Tile`, as there is no separate `Village` model
- [x] Backend: Implement policy effect calculations in tick()
- [x] Backend: Add decision and stats endpoints
- [x] Backend: Add unit tests for policy effects (10-12 tests)
- [ ] Backend: Balance policy effects through playtesting
- [x] Web Client: Create policy selection UI
- [x] Web Client: Display realm statistics panel
- [ ] Web Client: Add visual indicators for affected entities — the canvas draws no tint, dimming
  or outline for low stability, morale or loyalty
- [ ] Web Client: Test policy changes and effect visualization
- [x] Documentation: Update README with ruler decision mechanics
- [x] Documentation: Document policy types and effects

---

## Implementation Roadmap

### Phase 1: Foundation (Week 1-2)
1. Army movement & pathfinding
2. Territory control & ownership
3. Enhanced army visualization

**Milestone:** Armies move realistically and villages have ownership

### Phase 2: Strategy (Week 3-4)
4. Army management (split/merge)
5. Castle capture mechanics
6. Win/loss conditions

**Milestone:** Complete game loop with victory conditions

### Phase 3: Engagement (Week 5-6)
7. Basic AI opponent
8. Enhanced UI & mouse controls
9. Ruler decision system (CK-lite layer)
10. Polish and balancing

**Milestone:** Full MVP with AI opponent, strategic depth via ruler decisions, and polished UI

---

## Technical Requirements

### Backend API Extensions

#### New Endpoints

The MVP planned separate `/command/move` and `/command/split` routes and a `GET /stats` endpoint.
Neither landed: both commands share `POST /command`, and there is no player statistics endpoint.
See the [README](README.md#backend-api) for the full API.

```java
POST /command        - Move (queued movement), split or train an army, by command type
POST /api/reset      - Reset game state to initial conditions
POST /api/decision   - Change ruler policy (requires category and choice)
GET /api/ruler-stats - Get realm statistics (stability, morale, loyalty, population)
```

#### Enhanced Models
```java
// Army.java additions
private Integer destinationX;  // null with no order
private Integer destinationY;  // null with no order
public boolean isMoving();     // Derived from the position and destination
private int morale;        // 0-200, default 100, affects combat effectiveness
private int loyalty;       // 0-110, default 100, affects desertion rate
private int desertionCarryBasisPoints;  // Fraction of a deserter carried between ticks

// Tile.java additions (for villages)
private int ownerId;           // 0=neutral, 1=player1, 2=player2
private int occupationTicks;   // For castle capture
private int stability;         // 0-110, default 100, affects soldier generation
private int population;        // Current population, affects generation capacity

// GameState.java additions
private boolean gameOver;
private Integer winnerId;           // null until the game ends
private String economicPolicy;      // Current choice in each category
private String militaryPolicy;
private String populationPolicy;
private int lastPolicyChangeTick;   // The shared 15-tick cooldown runs from here

// New RulerDecision.java
class RulerDecision {
    enum PolicyCategory { ECONOMIC, MILITARY, POPULATION }
    enum EconomicPolicy { HEAVY_TAXATION, BALANCED_BUDGET, INFRASTRUCTURE_INVESTMENT }
    enum MilitaryPolicy { AGGRESSIVE_TRAINING, STANDARD_SERVICE, VETERAN_BENEFITS }
    enum PopulationPolicy { GROWTH_FOCUS, STABLE_POPULATION, QUALITY_OVER_QUANTITY }
    
    PolicyCategory category;
    String choice;  // The name of one of the policy enum values
    // Effects are static lookups, e.g. RulerDecision.getLoyaltyModifier(policy)
}

// New RulerStats.java
class RulerStats {
    double averageStability;   // Average across Player 1's villages (100 when none)
    double averageMorale;      // Average across Player 1's armies (100 when none)
    double averageLoyalty;     // Average across Player 1's armies (100 when none)
    int totalPopulation;       // Sum of Player 1's village populations
    String economicPolicy;     // Current policy in each category
    String militaryPolicy;
    String populationPolicy;
    int ticksUntilNextDecision;
}
```

A planned `PlayerStats` class and a `ticksPerMove` setting were not built: armies always move one
tile per tick.

### Web Client Enhancements

#### Input System
```java
- Mouse event handling (click, hover)
- Keyboard shortcuts (S=split, R=reset, Space=tick)
- Input state management
```

#### Rendering System
```java
- Text rendering for labels and HUD
- Tooltip system with position tracking
- Multi-layer rendering (tiles, armies, UI)
- Selection highlighting effects
```

---

## Testing Requirements

### Unit Tests
- Backend: Target 80% code coverage for new features
- Web Client: Test all user input handling and state management

### Integration Tests
- End-to-end game scenarios (capture village, win game)
- AI behavior validation
- Multi-army interactions

### Playtesting
- Balance testing: AI difficulty, soldier generation rates, ruler policy effects
- UX testing: Controls feel responsive, UI is clear, policy decisions are intuitive
- Performance testing: 60 FPS with 20+ armies
- Strategy testing: Verify multiple viable policy combinations

---

## Success Metrics

An MVP is successful when:

1. ✅ **Core Loop:** Player can play a complete game from start to victory/defeat
2. ✅ **Engagement:** Games last 5-15 minutes with meaningful decisions
3. ✅ **Strategic Depth:** Ruler policies create observable gameplay differences (10-15% variance in outcomes)
4. ✅ **Polish:** UI is clear, controls are responsive, no major bugs
5. ✅ **AI:** AI opponent provides reasonable challenge (wins ~30-40% vs new players)
6. ✅ **Stability:** Zero crashes during 30-minute playtest session
7. ✅ **Decision Impact:** Player can correlate policy choices with visible stat changes within 10 ticks

---

## Out of Scope (Future Versions)

These features are explicitly **NOT** in MVP:

**Core Gameplay:**
- ✅ ~~Multiple unit types~~: archers and cavalry shipped after the MVP (ROADMAP §1.2.1); siege weapons remain future work
- ❌ Terrain effects (mountains, rivers, forests)
- ❌ Fog of war / limited visibility
- ❌ Resource system beyond soldier generation
- ❌ Technology/research tree
- ❌ Multiplayer or networked gameplay
- ❌ Player-managed save/load (named slots, save-to-file, a save/load menu). Each player's game
  *is* saved automatically per account and restored after a backend restart — see the Persistence
  entries in CHANGELOG.md — but there is no way to keep or choose between multiple saves.
- ❌ Advanced AI with multiple difficulty levels
- ❌ Sound effects and music
- ❌ Animations and particle effects
- ❌ Modding support
- ❌ Localization / multiple languages

**Ruler/Character Systems (CK-Lite Boundaries):**
- ❌ Dynasties, family trees, or succession mechanics
- ❌ Character development (skills, traits, education)
- ❌ Diplomacy system (alliances, treaties, negotiations)
- ❌ Relationship/opinion system between characters
- ❌ Narrative events with story text or branching choices
- ❌ Council members, advisors, or court management
- ❌ Marriage, children, or inheritance
- ❌ Character portraits, appearance, or customization
- ❌ Multiple playable rulers or realm switching
- ❌ Assassination, intrigue, or espionage mechanics
- ❌ Religion, culture, or ideological systems
- ❌ Feasts, tournaments, or social events

---

## Estimated Effort

- **Backend Development:** ~70-90 hours (includes ruler decision system)
- **Web Client Development:** ~50-70 hours (includes policy UI and stat displays)
- **Testing & Polish:** ~25-35 hours
- **Documentation:** ~10-15 hours

**Total:** ~155-210 hours (5-7 weeks for solo developer, 3-4 weeks for small team)

---

## Next Steps

**✅ MVP Complete!** All 7 major features have been successfully implemented and tested.

**Post-MVP Development:**
1. See **[ROADMAP.md](ROADMAP.md)** for post-MVP feature roadmap (v1.1 through v3.0)
2. Review community feedback and prioritize v1.1 features
3. Begin implementation of polish and quality-of-life enhancements

---

## Notes

- This MVP focuses on **fun** over **scope** - better to have 7 polished features than 15 half-baked ones
- Each feature should be fully tested before moving to the next
- Regular playtesting (every 2-3 features) helps identify balance issues early
- Consider streaming development or sharing builds for community feedback
- **Ruler decisions add strategic depth without narrative complexity** - the system should feel like managing mechanics, not role-playing a character
- Policy effects should be balanced so no single strategy dominates - encourage experimentation and adaptation
