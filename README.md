# Vitals Outline

Draws a bracket around your character for each vital. As a vital drops, its
bracket drains away.

By default hitpoints takes the left and prayer the right. Run energy and special
attack can be added, closing the frame from below and above.

## How it is drawn

Each vital gets its own bracket: a long side with a short return turned inwards at
each end. Every side is configurable, and no two vitals may sit on the same side —
choosing an occupied side moves whatever was already there.

A bracket drains by tracing part of its own path rather than being clipped, so the
fill runs around the corners instead of being cut off by them. The uprights fill
from the bottom up; the flat brackets fill left to right. Where an upright meets a
flat bracket, the upright's fill stops short of the corner so the drain begins
where its neighbour ends rather than behind it.

Each stroke is laid down in passes — glow, dark rim, colour, bright core — because
a single stroke disappears against pale ground.

## Sizing

The brackets hang on a box the size of your character on screen. Two figures are
measured off the client every frame to build it:

- **Pixels per world unit**, from your tile polygon — a ruler of known size that the
  client hands over already projected. This is what tracks zoom and distance.
- **Camera squash**, from projecting a point level with your head and comparing it
  against that ruler. This is what tracks camera pitch.

Height is a fixed world height times both; width is a fixed body width times the
first.

The model's own silhouette is the obvious thing to measure and the wrong one. It is
the outline of everything the character carries, so a scythe is as much a part of it
as an arm — no allowance loose enough to keep a cape is tight enough to reject the
scythe. It is also lopsided by nature, with a weapon on one hip and a cape behind,
so brackets derived from it can never match side to side.

Measuring instead of tracing makes equipment structurally unable to change the
result: neither figure reads the model, so nothing you equip can move a number that
was never taken from it.

Both figures are cached. Projections fail when a point leaves the viewport at close
zoom, and the last good reading standing in is better than a frame that resizes.

This lives in `CharacterMeasure`, apart from the drawing, because it is the one part
of the plugin whose arithmetic can be checked without a client attached — and it is
the part that has been got wrong most often.

## Icons and values

Sprites are centred on their **artwork** rather than on their image. Game sprites
carry uneven padding, so a heart centred by its image box sits visibly off from a
number centred the same way. The opaque pixels are measured once per sprite and
cached, and both the icon and its number hang off that one point.

A bar's icon and its value share a single anchor, so moving the icon carries the
number with it — including with the icon switched off, which leaves the number
where the icon would have been.

Anything that can scale with the character has its own **Scale with character**
toggle. With it on, an icon keeps its proportion as you zoom; with it off it stays
a fixed pixel size.

## Settings

| Section | Covers |
| --- | --- |
| Segments | Colours, low thresholds and sides per vital, the optional run energy and special attack brackets, and the spec-ready pulse |
| Outline | Thickness, glow, width and height, return length, corner radius, drained colour, overall scale |
| Animation | Smooth draining and how fast brackets drop and recover |
| Alerts | Low-vital brightening, pulsing, the optional warning colour and sound |
| Visibility | Opacity in and out of combat, how long combat lasts, out-of-combat hide, and what an active prayer keeps up |
| Effects | Restore preview, damage flash, overheal, poison and venom tint |
| Text style | Opacity, font, outline thickness and colour, and whether numbers take their vital's colour |
| Values on brackets | Which vitals show a number, its style and size, and whether it scales with the character |
| Prayer icons | The active-prayer row: size, spacing, distance and nudges, and hiding overheads |
| Boost icons | Boosted combat levels, their per-skill colours, layout and placement, and the optional slayer task count |
| Bar icons | The orb icon on each bracket: which vitals carry one, its size and nudges, and lighting it up while that vital is active |

**Width** and **Height** are shares of your character rather than fixed pixels — 100
sits exactly on them, above that gives clearance. **Return length** sets how far the
short turn at each end reaches, capped so the two returns can never meet. **Corner
radius** sets how sharply it turns. **Scale (%)** moves everything at once.

**Show drained part** can be switched off to let a bracket simply disappear as its
vital empties, rather than dimming to a track colour.

**Combat lasts** and **Hide after** are separate on purpose: one controls when the
brackets brighten, the other when they disappear. Changing where they go should not
change how long they stay bright.

The alert sound fires once as a vital crosses its threshold downwards, and rearms
only when it recovers, so a stat hovering on the line does not chatter.

## Notes

- The restore preview reads the item under your cursor from the menu the client has
  already built, refreshed every client tick so it keeps up with the cursor. Values
  come from a name-keyed table, so doses, blighted copies and barbarian mixes all
  resolve to the same entry — but a client running in another language will not
  match, and the preview simply will not appear.
- A holy wrench, Ring of the gods (i), prayer cape or max cape is picked up from
  your equipment and added to prayer restore previews.
- Anglerfish is treated as its high-level heal rather than modelled per level.
- Overhealing past your maximum recolours the hitpoints bracket rather than
  extending it, since a full bracket has nowhere further to go.
- The special attack bracket can be told to read **ready** from the weapon in your
  hand rather than from a fixed percentage, falling back to the fixed figure for a
  weapon that is not in the table.
- The run energy icon is read live off the run orb, so it shows whatever the game is
  showing — walking or running, and the stamina symbol while a stamina is up. Every
  one of those states is also named in the API; reading the orb simply tracks it
  without this having to enumerate them, and the named set stands in when the orb is
  off screen.
- **Use the game's lit prayer icon** swaps the prayer icon for the game's own
  activated version while a prayer is on, which reads as part of the interface in a
  way a drawn effect cannot. The two sprites are padded differently, so the icon
  shifts a little as it swaps while the number stays put — the number is anchored,
  and the icon hangs off it.
- Poison and venom tint the heart as well as the hitpoints bracket, so the two never
  disagree about your state. The tint sits under the damage flash: a poisoned heart
  still flashes white when you are hit.
- **Light up when active** marks an icon while its vital is doing something, in one
  of two ways. Hitpoints washes towards white as a hit lands and fades out over the
  same moment the bracket's damage flash uses — a hit is an event, and a flash reads
  as one. Prayer and special attack instead take a border, held for as long as a
  prayer is on or the special attack is armed; a wash held that long would bury the
  symbol under it. **Brighten by (%)** sets the wash; the border takes its opacity
  from the alpha channel of **Active border colour**.
- Both are prepared copies of the sprite drawn over the original, built once and
  kept, so only the artwork is marked and its padding stays clear. The border grows
  outwards into the sprite's own padding rather than onto a larger canvas, which
  keeps it on the same centre as everything else — artwork running hard to the edge
  of its image loses its border along that edge.
- The hitpoints light does not depend on **Flash on damage** — turning the bracket's
  flash off leaves the icon working.
- Boost icons show only your true boosts. A combined potion supersedes the singles
  it contains, so a divine super combat does not also list attack, strength and
  defence.
- The prayer row uses the game's own icons for the standard book. Ruinous powers
  are drawn from a sheet the API does not name, so those fall back to a lettered
  chip.
