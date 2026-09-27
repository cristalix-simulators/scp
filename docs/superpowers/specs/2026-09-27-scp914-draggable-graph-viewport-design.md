# Draggable Graph Viewport for SCP-914 Recipes

Date: 2026-09-27
Status: approved
Source: `~/IdeaProjects/cristalix/simulators/simulator-core` (branch `1.0.0-SNAPSHOT`)

## Problem

`SCP914RecipeMenu` is a 549-line monolith that hand-rolls a graph viewer: its own
pan/zoom viewport, its own layered layout, its own line geometry, and its own
arrowheads. Its links are straight centre-to-centre rotated `Rectangle`s that run
underneath the node buttons, and its parallel-edge separation is a single
`parallelShift` method with a reference-identity dependency on `Edge`.

We want the `DraggableContainer` graph widget from `simulator-core` in this repo,
with the link drawing replaced by elbow routing: one or two differently-coloured
elbow lines with arrowheads, depending on whether two items can be transformed into
each other.

## Goals

- Port `DraggableContainer` and the reusable part of the `graph` package into
  `commons-mod` and use it to render the SCP-914 recipe graph.
- Replace straight links with elbow links carrying arrowheads.
- Draw 1 or 2 differently-coloured lines per item pair, where the count reflects
  whether the two items can be transformed into each other.
- Make the link geometry unit-testable.
- Fix the pan/zoom interaction bugs that are visible in the current menu.

## Non-goals

- i18n. The recipe menu's hardcoded Russian header and the server-side hardcoded
  Russian tab names are unchanged. That is a separate change touching
  `SCP914RecipeMenuOpenListener`, `SCPi18n`, and `localization/en_US.json`.
- Cross-category recipe transforms (see Data findings).
- Self-loop rendering (see Link model).
- The quest-talent-specific classes in `simulator-core`'s graph package.

## Data findings

The live recipe config is at
`~/IdeaProjects/cristalix/scp/configs/game/scp/map/scp914.json`, bound through
`MapConfig.getScp914().getRecipes()` as
`Map<String /*inputItemName*/, Map<SCP914Mode, List<SCP914ProductProperties>>>`.

Analysis of all 53 product entries across 28 recipe inputs:

- **Zero cross-category transforms.** Every edge is intra-group, so per-tab scoping
  is lossless. Grouping happens in
  `SCP914RecipeMenuOpenListener.buildCategories`, which reads `ItemDefinition.getGroup()`
  from the *input* item only.
- **23 of the 24 non-self-loop pairs are bidirectional.** The config has 24 distinct
  non-self-loop item pairs carrying 51 arcs between them, and 45 emitted lanes across
  those pairs; 23 of the pairs have an arc in both directions, so the two-line case
  is the dominant case, not an edge case.
- **Two same-mode 2-cycles**: `ak <-> mtf-e11-sr` and `logicer <-> fr-mg-0` are UPGRADE
  in both directions.
- **Two four-arc pairs**: `9x19mm <-> 556x45mm` and `flash-grenade <-> frag-grenade`
  have all four arcs (both modes, both directions).
- **One one-directional pair**: `card-4` -> `card-6` is UPGRADE only. `card-4` lists
  `card-6` under `UPGRADE`; `card-6` has only a `DOWNGRADE` list, and it points at
  `card-5` and `hacking-device`, never back at `card-4`.
- **Two self-loops**: `micro-hid` is its own product in both modes.
- **One disconnected node**: `micro-hid` is the only GUN with no other edge, so it
  renders as a 1-node connected component.

Category node counts: GUN 11, GRENADE 2, BULLET 5, CONSUMABLE 3, CARD 7.

## Architecture

### Ported

Three classes, into `commons-mod/src/main/java/dev/matswuuu/scp/element/graph/`:

| Class | Source | Notes |
|---|---|---|
| `DraggableContainer<T>` | `simulator-core` `element/tree/DraggableContainer` | plus the fixes in Port fixes |
| `GraphNode<T>` | `simulator-core` `element/tree/Node<T>` | renamed from `Node` to avoid ambiguity in this repo's package |
| `GraphLinkRenderer` | `simulator-core` `element/graph/GraphLinkRenderer` | **rewritten**, not copied — see Link rendering |

### New, GL-free

| Class | Responsibility |
|---|---|
| `GraphLink` | Immutable link model: polyline points, colour, per-end arrowhead flags |
| `ElbowRouter` | Routing-B geometry. Consumes a pre-computed lane list. No GL, no enginex statics. |

`ElbowRouter` is **generic and knows nothing about SCP-914**. It receives node
geometry plus a caller-supplied list of lanes, where a lane is a colour and the two
direction flags, and returns positioned `GraphLink`s. Deriving lanes from
`SCP914Mode` is the caller's job and lives in `game-mod` (§ Menu rewiring). This
keeps the `commons-mod` graph package free of SCP types and reusable, and it is
what lets the lane model be unit-tested without an enginex element tree.

### The container's link seam

The port exposes
`setLineRenderer(BiConsumer<AbstractElement<?>, AbstractElement<?>>)`, called once
per connection from `renderConnections()`. That seam cannot batch, and the port's
own `renderLine` fallback is a straight grey line SCP-914 never wants.

Replace it with a batching seam and delete the fallback:

```java
@Setter
private Function<List<Connection>, List<GraphLink>> linkProvider = connections -> Collections.emptyList();
```

`renderConnections()` calls `linkProvider.apply(getConnections())` once and hands
the whole list to a `GraphLinkRenderer` owned by the container. The container keeps
ownership of link rendering, which preserves its z-order: links are emitted from the
inner context's `PreRenderEvent`, so they draw before the node children and nodes
stay on top. The menu supplies geometry only. `getConnections()` and the `Connection`
class are ported as they are — the port already exposes them for exactly this use.

### Not ported

`GraphBackgroundElement` (457 lines: parallax scene, decor sprites, halos, dotted
grid), `GraphNodeElement` (talent frames and lock states, no click handling),
`GraphLinkColors`, `GraphNodeFrames`, `GraphNodeState`, `GraphNodeKind`,
`GraphBackgroundMode`. All are quest-talent-specific; SCP-914 uses none of them.
Porting them would also require `SimulatorTexture`, `CompoundDisplay`, and the
`Display`/`TextureDisplay` DTOs.

`commons-mod` is the correct home: it is the only module with
`api("gg.cristalix:enginex:5.16.5")`, it is Java 8 (same toolchain as `game-mod`),
and it is already consumed by both `game-mod` and `lobby-mod` and hosts the shared
UI base classes.

### Menu rewiring

`SCP914RecipeMenu.rebuildTree()` currently runs three passes over the graph — lines,
nodes, arrowheads — and passes 1 and 3 recompute identical geometry. It becomes:
keep the existing layered-BFS layout, build `List<GraphNode<RecipeEntry>>`, call
`setNodes(...)`, and register a line renderer that asks `ElbowRouter` for lanes.

`SCP914RecipeLayout` (in `game-mod`) owns the SCP-914-specific half: building the
graph from `RecipeEntry`, grouping arcs into per-mode lanes, and computing node
positions. It is the only place `SCP914Mode` is consulted. `ElbowRouter` receives
its output and turns it into geometry.

The layout stays out of `DraggableContainer`: the container accepts positions, it
does not compute them.

### Where the link decision lives

`ElbowRouter` takes a node pair and a lane list. Who supplies the lanes, picks which
endpoint is the source, and maps a lane's arrow flags onto the link's start and end is
the menu's business, and it is a decision, not plumbing: getting the source backwards
draws links that look right and put every arrowhead on the wrong node.

That decision is `SCP914RecipeMenu.buildLinks(Map<String, V3> centers, List<Lane> lanes,
V3 nodeSize)`, a pure static taking node centres rather than enginex elements, so the
whole composition is unit-testable. `createLinks` is left as the part that cannot be —
it reads the centres off `treeContainer.getNodeElements()` and delegates, and that is
all it does.

The provider returns a **cached** list rather than rebuilding. `getNodeCenter` returns
context-*local* coordinates and the context's pos and scale are applied by the GL
transform at draw time, never baked into the points, so the geometry is constant
between `rebuildTree()` calls. Rebuilding it per frame was roughly four hundred
allocations a frame on the Оружие tab — two maps, a substring pair per pair, a list
per lane, and a `GraphLink` that defensively copies its points — to produce an equal
list every time. `rebuildTree()` populates the field at the end, where both inputs
already exist, and every early return resets it, so switching to an empty tab cannot
leave the outgoing tab's links on screen.

## Link model

For an unordered pair `{A, B}` within one tab, where `A` is the one that sorts first
by `String.compareTo` (the comparator `pairKey` already uses, so the choice is
consistent with existing code and stable for ASCII item names):

1. Collect every arc `(from, to, mode)` in the tab whose endpoints are both in
   `{A, B}` and `from != to`.
2. Let `modes` be the set of distinct `SCP914Mode` values, in canonical order
   `[UPGRADE, DOWNGRADE]`.
3. Emit **one lane per mode** in `modes`. For each lane record `hasAtoB` and
   `hasBtoA`: whether an arc exists in that direction with that mode.
4. Colour the lane by its mode. The colour lives on the menu
   (`LINE_COLOR_UPGRADE` = `#49DF74`, `LINE_COLOR_DOWNGRADE` = `#E73D4B`, both
   already present in `SCP914RecipeMenu`). The renderer accepts a colour and must
   not know about SCP-914.

**Invariant: a lane never has zero arrowheads.** A mode only enters `modes` if some
arc uses it, so every lane carries at least one direction.

**Invariant: lane count is 1 or 2.** `SCP914Mode` has exactly two constants.

Resulting behaviour on the real data, counting what the 24 non-self-loop pairs actually
contribute:

| Pair class | Pairs | Arcs each | Lanes | Result |
|---|---|---|---|---|
| One direction, one mode | 1 (`card-4` -> `card-6`) | 1 | 1 | one line, one arrowhead |
| One direction, both modes | 0 | 2 | 2 | two differently-coloured lines, one arrowhead each |
| 19 mixed-mode bidirectional pairs | 19 | 2 | 2 | two differently-coloured lines, one arrowhead each |
| 2 same-mode cycles (`ak <-> mtf-e11-sr`) | 2 | 2 | 1 | one line, two arrowheads, one at each end |
| 2 four-arc pairs (`9x19mm <-> 556x45mm`) | 2 | 4 | 2 | two lines, two arrowheads each |

Those account for all 24 non-self-loop pairs, 23 of them bidirectional, and for the 51
non-self-loop arcs and 45 lanes they emit. An earlier draft of this spec stated "23 of
~26" and gave the mixed-mode row a count of 21, so its rows accounted for 25 pairs
against the 23 it had just asserted; both figures are superseded by the table above,
which was re-derived from the config rather than from the earlier count.

**The one-direction case is not hypothetical.** An earlier draft asserted that no
one-direction pair occurs in the shipped config, on the grounds that every product is
also a recipe input in the same tab, and annotated both one-direction rows as
"specified for correctness, not because the current data exercises them". Being an
input is not the same as pointing back: `card-4` -> `card-6` is one-directional in a
config where every product *is* an input, because `card-6`'s only outputs are
`card-5` and `hacking-device`. The one-direction, one-mode row is therefore the one
case this data does exercise, and it is exercised on the card tab. The one-direction,
both-modes row is the one nothing exercises.

The four-arc case is why the model is *lane per mode* rather than *lane per
direction*. A lane-per-direction model would have to either drop two of the four
arcs — making the menu under-report what an item can become — or draw four lines,
violating the 1-or-2 rule.

### Self-loops

Skipped, matching the current `dist < 2` guard in `rebuildTree()`. `micro-hid` is
the only self-loop in the shipped config. Drawing it would require a loop-out-the-
side-and-back path plus its own lane, for one item.

## Routing

Routing B: leave the parent's side at the parent's row, run across, drop into the
child's **top** edge. The forward arrow points **down**, matching the graph's
top-to-bottom flow.

The layout maps the BFS layer index to Y (`y = layer * NODE_SPACING_Y`) and the
intra-layer index to X, and enginex screen coordinates have +Y downward. So inputs
sit at the top and products flow downward, and routing B — which enters the child
from above — is what carries that flow. That is why routing B was chosen over
side-entry elbow routing. It is the shape for a pair that straddles two layers; a pair
that shares a column or a row cannot use it, and the correction below says what those
do instead.

**Correction, added during implementation.** "The forward arrow points down" holds
for a pair that straddles two layers, and not in general. A layered layout puts
several nodes at the same layer, so a pair can share a row. An earlier draft of this
spec asserted arrows always point down and did not consider that case. It is real: in
the shipped config's card tab, `card-5`, `hacking-device` and `card-6` are all at
layer 4. For a same-row pair the route above is wrong twice over — the final leg
points up by a node height, and the horizontal leg runs at the target's *centre*
height, straight across the target's own box, which the border requirement above
forbids.

A pair that shares a **column** is wrong in the same way for a different reason:
routing B's horizontal leg is zero-length, so the elbow degenerates and the link
becomes a plain vertical segment. That is not a special case to handle, it is
routing B evaluated on a pair whose two centres are already in line — and it is the
*common* case here, not a corner case. Re-deriving the shipped config's layout, the
Оружие tab's ten pairs are 4 same-column, 2 same-row and 4 elbows, and `com-15` ->
`com-18`, the first link on that tab, is a same-column vertical segment.

`ElbowRouter` therefore has two further branches, tested in this order: `|to.x -
from.x| < 2` collapses to a single vertical segment between the two facing top and
bottom edges, and `|to.y - from.y| < 2` routes a single straight horizontal leg
between the two facing side edges, with the lane offset applied to Y so lanes still
separate. The forward arrowhead points **down** for a pair that straddles layers and
**horizontally** for a same-row pair. That asymmetry is stated in the router's
javadoc rather than left to be inferred. Same-column is tested first, so the
same-column shape stays independent of vertical arrangement and a coincident pair
cannot draw a leg through the node body.

For a lane at index `i` of `n` lanes, with parent centre `a`, child centre `b`, and
node size `s`:

```
dy = (i - (n - 1) / 2.0) * LANE_PITCH      // LANE_PITCH = 8
dx = (i - (n - 1) / 2.0) * LANE_PITCH
```

n=1 gives `dy = dx = 0`; n=2 gives `-4` and `+4`.

Polyline:

1. **Exit** — if `b.x > a.x`, the parent's right edge at `(a.x + s.x/2, a.y + dy)`;
   if `b.x < a.x`, the parent's left edge at `(a.x - s.x/2, a.y + dy)`.
2. **Corner** — `(b.x + dx, a.y + dy)`.
3. **Entry** — the child's top edge at `(b.x + dx, b.y - s.y/2)`.

**Collinear collapse:** if `|b.x - a.x| < 2`, emit a single vertical segment from the
parent's bottom edge `(a.x, a.y + s.y/2)` to the child's top edge, skipping the
horizontal leg. This is the analogue of the ported `emitOrthogonal`'s axis-epsilon
guard.

### Accepted asymmetry

A lane is a **single polyline shared by both directions**. When a lane has both
`hasAtoB` and `hasBtoA`, the forward arrowhead points down into the child's top and
the reverse arrowhead points horizontally into the parent's side. Mirroring the
geometry to give two up-arrows would require two separate polylines per lane, which
destroys the one-line-two-heads property that motivates the lane-per-mode model.
The asymmetry is accepted as the honest depiction of a single shared route.

### Perpendicular math removed

`simulator-core`'s `parallelShift` offsets perpendicular to the straight
centre-to-centre vector. That assumption does not hold under elbow routing, and the
formulation fails to separate the horizontal runs when a pair is near-vertical.
`parallelShift` is deleted. `ElbowRouter` offsets the exit row and the drop column
directly, which separates both legs regardless of the pair's angle.

## Link rendering

`GraphLinkRenderer` is rewritten rather than copied:

- **Elbow routing is the only routing.** The renderer exposes no straight-line path.
  `simulator-core` offered both `renderLinks` (straight) and `renderOrthogonalLinks`;
  only the elbow form is carried over, and the straight form is not ported. There is
  no caller for it in this repo.
- **Arrowheads are new.** The ported renderer contains no `GL_TRIANGLES` code
  at all. Arrowheads are emitted as triangles, oriented along the final leg, sized
  from the line thickness.
- **Batched.** All links are emitted in one `Tessellator.begin`/`draw` pair per
  pass. `simulator-core` is already written to batch a whole `List<Link>`; the
  current menu defeats that by calling the renderer once per connection, producing
  one draw call per edge per frame.
- **Square-quad segments** are retained from the port (`SEGMENT_BASE = 3.0`,
  per-vertex colour via `buffer.color(...)`). The port's comment records that
  global `GlStateManager` colour does not reach these quads; per-vertex colour is
  required.
- **Attach at node borders, not centres.** The current menu draws centre-to-centre
  so lines run underneath the node buttons.

The current arrowhead approach — a `Texture.DROP_DOWN_ARROW` `Image` per link at
`renderLayer(1)` — is retired. It cannot follow an elbow, and render layer 1
composited arrows above the node buttons.

### Link colours

Retained on the menu, not hardcoded in the renderer:

- `LINE_COLOR_UPGRADE` = `#49DF74` (UPGRADE lane)
- `LINE_COLOR_DOWNGRADE` = `#E73D4B` (DOWNGRADE lane)

## Port fixes

Applied to the ported `DraggableContainer`:

- **Hover-gate the pan drag.** The port polls `Mouse.isButtonDown(0)` every frame
  with no hover check, so an LMB drag pans the graph even when the cursor is
  outside the mask.
- **`Mask.setClipsHover(true)`.** `Mask.clipsHover` defaults to `false`, so nodes
  scrolled outside the 904x534 viewport still receive hover and clicks. This is the
  likely cause of phantom node interactions.
- **Hover predicate.** Panning is gated on the viewport being hovered. An earlier
  draft gated on bare `isHover()`; that is wrong, because `InteractionManager` keys
  hovered elements by `hoverLayer` (default `0`, one winner per layer, deepest
  first) and forces every loser to `setHoverState(false)`. The container's own
  `updateHoverState` runs before `postRender` recurses into children, so any node
  under the cursor displaces it and panning stops dead over interactive nodes. Gate
  on `isHoveredOrHasHoveredChild()` instead, which is true when the cursor is over
  the viewport or any node. This is also a strict improvement on the menu it
  replaces, which could not even *start* a drag on a node: the pan handler polls
  raw `Mouse.isButtonDown(0)` rather than relying on element-dispatched
  `isLeftPressed`.

  That predicate is not containment on its own, so it takes a second term testing the
  container's own box. Without it, the default `Mask.clipsHover == false` lets a node
  outside the mask rect stay hoverable, and a drag begun there pans the viewport. The
  two terms together give: panning never happens with the cursor outside the mask's own
  rect, and a drag may have begun on a node. `updateMove` therefore takes the mouse
  coordinates `render(...)` was called with. The second term is
  `isMouseInsideViewport` rather than `getHover2d`, which is equivalent here and is
  explained in the next bullet — it is the wheel, not the pan, that forced the change.

  Both terms presuppose the container can be hovered, which it could not until
  `setInteractive(true)` was added to the constructor. `AbstractElement.updateHoverState`
  resolves hover to `false` for any element that is not interactive, and
  `registerEvent` only sets that flag for an `InteractiveEvent` — the container's one
  registration is a `PreRenderEvent`, so the flag was never set. A non-interactive
  container keeps no hover of its own, and `isHoveredOrHasHoveredChild()` then reduces
  to "a node is hovered": panning worked over a node and nowhere else, which is the
  inverse of what the first draft of this document predicted. `DraggableContainerHoverTest`
  pins the flag, since the rest of the gate needs a GL modelview to exercise.

- **The same two-term gate on the wheel, and not a registered event.**
  `AbstractElement.wheel` fires a registered `MouseWheelEvent` only `if (isHover())`,
  and the hover displacement described above applies to it exactly as it applies to
  the pan: any node under the cursor takes hover layer 0 away from the container, so
  the ported zoom was dead over a node while the pan worked over one. Zooming now
  overrides `wheel(int)` and applies the same gate `updateMove` uses. `wheel(int)`
  carries no coordinates, so the containment term reads the mouse position cached by
  `render(...)`. This is not a regression against the menu it replaces, which had the
  same dead zone; it is here because this branch widened the *pan* gate to fix the
  same problem, and shipping a viewport where one works over a node and the other does
  not would be this branch's own asymmetry.

- **The containment term is not `getHover2d`, and the two gates share one helper for
  that reason.** `getHover2d` builds its rectangle from `GLUtils.getRenderPos()`, which
  reads the **live** GL modelview. That is only this element's rectangle between
  `preTransform` and `postRender`, which is why every enginex call site lives inside
  that window. `updateMove` is called from `render(...)` and is inside it, so
  `getHover2d` is correct there. `wheel(int)` is dispatched by `InteractionManager`
  from the input-event bus, after `postTransform` has popped — there the matrix is not
  this element's transform, so the rect is the container's *size anchored at the
  ambient origin*. For a container that is not at the origin that is a strict subset
  of the real box: the viewport here sits right of centre with a 340px details panel
  beside it and below a header and a 58px tab bar, so zoom would still die over the
  right and bottom of the panel, and the outside-the-mask case the second term exists
  to close would reopen for any caller leaving `clipsHover` false.

  The replacement is `isMouseInsideViewport(mouseX, mouseY)`: the same predicate as
  `getHover2d` with the rectangle's origin read from `getAbsolutePos2d()`, i.e. the
  `bakedMatrix` that `transform()` writes after applying this element's own
  translation, scale, rotation and origin. Inside the transform window that is the
  *same value* the live matrix holds, so the pan gate's behaviour is unchanged; outside
  it, the baked matrix persists between frames and still describes the real rectangle.
  `getAbsoluteScale()` and the focus check are field and state reads, valid any time.

  Both gates call it through one method, `isMouseOverViewport`, so "inside the
  viewport" has a single definition and the next caller cannot inherit the asymmetry
  that came from the two entry points having different ambient matrix state.

  The notch is forwarded with `super.wheel(dWheel)` whether or not the gate passed.
  The node factory is caller-supplied and `AbstractScrollView` handles the wheel by
  registering a `MouseWheelEvent`, which only arrives through that recursion, so
  consuming the notch would silently stop a `ScrollView` node scrolling. The one cost
  is a nested `DraggableContainer` node zooming as well as scrolling, which no caller
  does.

  One consequence worth stating: that gate makes a **non-zero size on the container
  functionally required**, where the port tolerated the default `(0, 0, 0)`. `Mask`
  only clips *children*, so a zero-size container's own nodes stay hoverable, but the
  containment rect is built from the container's `size`, so with a zero size that term
  is always false and the viewport neither pans nor zooms. The class javadoc now says
  both halves: leave the inner context at zero, set this one.

Deliberately unchanged, with explanatory comments added:

- **`getNodeCenter()`.** It is correct only because `context.getSize()` is never
  assigned and therefore stays `(0, 0, 0)`. Propagating a size to the inner
  context would shift every node position and every link endpoint.
- **Pan-clamp bounds arithmetic.** `updateBounds` uses `1 / scale` where the
  transform requires `scale`, and clamps against a fixed ±50 rather than the
  viewport half-size. The effective limits widen as the player zooms out. **Decision:
  leave as ported.** Correcting it requires knowing the intended pan range, and the
  correct formula depends on the viewport-size question that `getNodeCenter` makes
  moot. If panning turns out to let the graph drift entirely off-screen, that is a
  follow-up, and the fix is `updateBounds` plus a `context` size decision together —
  not a change smuggled in here. A comment records this.

## Layout determinism

Extracted to `SCP914RecipeLayout` (unit-testable) and corrected: `layoutComponent`
builds `layerMap` as a `HashMap` and `findConnectedComponents` derives its component
order from a `HashMap` keyset, so the **intra-layer X order and the vertical stacking
order of disconnected components are determined by `HashMap` iteration order rather
than by anything intentional.**

The earlier draft called these "package-private statics": the class and its two entry
points are `public`, and that is deliberate rather than a leftover. It is a read-only
boundary — `Lane`'s constructor is package-private, so a `Lane` can be read from
anywhere but only minted here — and narrowing the class to package-private would leave
its `public` getters unreachable from outside while changing nothing that is actually
enforced. Its inputs and outputs are all strings, enums and `V3`, so publishing it
exposes no SCP-914 internals. `ElbowRouter` next door is public too, but it is
generic and domain-free, so it has no such contract to protect.

Worth being clear about which half of the original claim survives: it is *not*
run-to-run jitter. `String.hashCode()` is specified and stable, and `HashMap`
iteration order is a pure function of hash, capacity, and insertion sequence — so the
order is stable in
practice. The defect is that it is **unspecified and accidental**: it is an
undocumented consequence of the map type, it looks arbitrary to anyone reading the
layout, and it would reorder silently on a JDK change, a capacity change from a
different map size, or a refactor that swaps the map type. Link geometry is a
function of these positions, so the fix matters.

Fix: `LinkedHashMap` where iteration order is observable, so the layout order is
the BFS discovery order and is intentional. `layerNodes` is already a `TreeMap` and
keeps ascending layer order.

Also removed: `pair.indexOf(edge)`'s dependence on `Edge` reference identity.
`Edge` does not override `equals`/`hashCode`, so `indexOf` only worked because
`buildPairEdges` and `rebuildTree` shared the same instances. `parallelShift` is
deleted outright, so the coupling goes with it.

## Edge cases and retained behaviour

**Product-only nodes.** A node can exist in the graph without being a recipe input
in this tab, in which case `entryMap.get(name)` returns `null` and the node renders
as a blank, non-clickable box. This does not occur in the shipped config, because
zero cross-category transforms means every product is also an input in the same
tab. The behaviour is **preserved unchanged** rather than fixed: a cross-category
recipe would need a payload schema change to render properly, which is a non-goal.
A comment records the invariant that currently guarantees it cannot happen.

**Empty tabs.** The server always emits all five categories, possibly with empty
entry lists. `rebuildTree()` clears the tree and returns early, leaving a blank
panel while the details panel keeps the previously selected item. **Preserved
unchanged.** The cleaner fix is for the server to stop emitting empty tabs, which
is a non-goal.

**Duplicate recipes for one input.** `buildGraph` accumulates outputs across
repeated `RecipeEntry` inputs for the same item name, so a config that lists the
same input twice merges both output lists into one node's edges. Preserved.

**`focusOn` is ported but not called.** The ported container exposes
`focusOn(element, targetScale)` for animating the camera to a node. Nothing in
SCP-914 needs it today. It is **retained** because it is part of the widget's
public API and this class is being added to `commons-mod` for reuse, not just for
this one menu. It carries no SCP-specific code. A reviewer should not read it as an
oversight.

**Zoom range.** The ported container defaults to `minScale = 0.1`,
`maxScale = 1.4`. The current menu uses `0.3`–`3.0`. The ported defaults are kept
in the widget, and `SCP914RecipeMenu` **sets `0.3`–`3.0` explicitly** to preserve
the zoom range players are used to. The widget default is not tuned to this menu.

**A drag may begin on a node or on background.** The earlier draft claimed the
opposite was a preserved limitation — that a drag beginning on a node button never
reaches the container — on the grounds that enginex dispatches mouse clicks
children-first with an early return. That reasoning does not apply here: `updateMove`
polls `Mouse.isButtonDown(0)` from `render(...)` and never sees a click event, so no
click dispatch stands between a press on a node and the pan. Both start points work, and
the hover gate — not click dispatch — is what decides them.

## Files

### Created — `commons-mod/src/main/java/dev/matswuuu/scp/element/graph/`

- `DraggableContainer.java`
- `GraphNode.java`
- `GraphLink.java`
- `ElbowRouter.java`
- `GraphLinkRenderer.java`

### Created — `game-mod/src/main/java/dev/matswuuu/scp/map/scp914/menu/`

- `SCP914RecipeLayout.java` (extracted from `SCP914RecipeMenu`)

### Modified

- `game-mod/src/main/java/dev/matswuuu/scp/map/scp914/menu/SCP914RecipeMenu.java` —
  `rebuildTree()` rewired; `buildGraph`/`buildPairEdges`/`pairKey`/`parallelShift`/
  `findConnectedComponents`/`layoutComponent`/`computeLayout`/`drawArrow` removed or
  moved; `setClipsHover(true)` added.
- `commons-mod/build.gradle.kts` — add a `test` configuration.
- `game-mod/build.gradle.kts` — add a `test` configuration, for
  `SCP914RecipeLayout`.
- `.gitignore` — add `.superpowers/` (brainstorming-companion scratch output).

### Not modified

- `game-plugin/.../SCP914RecipeMenuOpenListener.java` — server side unchanged.
- `commons-game`, `commons-plugin` — no payload schema change. The wire format is
  unchanged, because the lane model is derived entirely from the existing
  `RecipeEntry` upgrade/downgrade lists.

## Testing

`commons-mod` and `game-mod` currently have no `src/test` and no test dependencies.
Add `testImplementation` for JUnit Jupiter 5.11.4 and AssertJ 3.26.3, mirroring
`map-loader-plugin/build.gradle.kts`, and add
`tasks.withType<Test> { useJUnitPlatform() }` to both.

Covered, all in the GL-free half (`ElbowRouter` and `GraphLink` in `commons-mod`,
`SCP914RecipeLayout` in `game-mod`):

**Lane model** (`SCP914RecipeLayout`)

- Lane count is 1 for one-direction one-mode pairs, 2 for one-direction both-mode
  pairs, 2 for mixed-mode bidirectional pairs, 1 for same-mode cycles, 2 for
  four-arc pairs.
- Arrowhead flags are correct in all five cases, and no lane is emitted with zero
  arrowheads.
- Self-loops are skipped.
- `micro-hid` yields a single-node component with no lanes.

**Geometry** (`ElbowRouter`)

- Routing-B corner and entry coordinates for `n = 1` and `n = 2`.
- Collinear collapse when `|b.x - a.x| < 2`.
- Lane separation: n=1 gives zero offset, n=2 gives -4 and +4.
- Left-hand routing when `b.x < a.x`.
- Arrowheads present at exactly the ends that have an arc.

**Link direction** (`SCP914RecipeMenu.buildLinks`)

- The whole shipped composition, not a re-implementation of it: group by pair, pick
  the source, map the arrow flags, route. Positions come from the real
  `computePositions`, so the Ys a pair is compared on are the layout's own.
- The two one-directional cases in both directions, which between them are what a
  swapped `from`/`to` cannot survive: a swap that left the geometry mirrored and the
  flags unmirrored would still look right on screen, so the arrowhead assertions are
  pinned separately from the point coordinates.
- Grouping: a flat multi-pair lane list gives the shared pair its two parallel lanes
  one `LANE_PITCH` apart while the other pairs keep their own shapes, which fails if
  the grouping key is coarser than the pair.
- The missing-endpoint filter drops that pair and no other.

**Layout** (`SCP914RecipeLayout`)

- Order is intentional, not incidental: positions come out in BFS discovery order
  for the real 11-node GUN component, and the test asserts the exact expected
  mapping so a swap back to `HashMap` is caught.
- Layer assignment for the shipped recipes, including the two same-mode cycles,
  which must terminate rather than loop.

Not covered: the `GL_QUADS` and `GL_TRIANGLES` emit path. There is no GL context in
CI, and no UI test infrastructure exists in this repo. This matches the current
state, where no menu, graph, or SCP-914 code has any test.

`gg.cristalix.enginex.math.V3` is used by the testable classes and is GL-free, so it
is safe on a unit-test classpath. `SCP914RecipeLayout` must stay free of element
construction for the same reason — it returns positions, not `Button`s.
