# Vitals Outline

Outlines your character and splits that outline into segments, each carrying a
vital. As a vital drops, its segment drains away.

By default it is split in half: light red for hitpoints, light blue for prayer.
Run energy can be added as a third segment, which splits the outline into thirds,
and special attack as a fourth.

## How it is drawn

Each vital gets its own bracket: a long side with a short return turned inwards at
each end. Hitpoints takes the left by default, prayer the right, and the optional
vitals close the frame from below and above — each side is configurable.

A bracket drains by tracing part of its own path rather than being clipped, so the
fill runs around the corners instead of being cut off by them. The uprights fill
from the bottom up; the flat brackets fill left to right.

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

## Settings

| Section | Covers |
| --- | --- |
| Segments | Colours, low thresholds and sides, the optional run energy and special attack brackets, and the spec-ready pulse |
| Outline | Thickness, glow, width and height, return length, corner radius, drained colour, overall scale |
| Animation | Smooth draining and how fast segments drop and recover |
| Alerts | Low-vital brightening, pulsing, the optional warning colour and sound |
| Visibility | Opacity in and out of combat, how long combat lasts, out-of-combat hide, and what an active prayer keeps up |
| Extras | Restore preview, damage flash, overheal, poison tint, value text, prayer row, target bar |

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
- The prayer row uses the game's own icons for the standard book. Ruinous powers
  are drawn from a sheet the API does not name, so those fall back to a lettered
  chip.
