# Animation review & plan — launcher-tv (Nyawit Skill test)

Reviewed against Nyawit Skill module 29 (animation & motion) on 2026-12-13.
Skill installed with framework detection: `android-tv` (only that platform
module present). Choices recorded in `.nyawit-skill/config.md`.

## What is already professional

- `TvCenterCarousel`: real fake-3D ring — `sin/cos` placement, `rotationY`
  with camera distance, depth scale/alpha, draw-phase-only reads of the
  ring position (no relayout per frame), spring with damping 0.90.
- `HomeGrid`: `animateItem()` placement animation + animated scroll.
- `HomeCarousel`: color animated with a spring.
- Focus is kept outside style surfaces, so switching among the 20 theme
  styles never drops focus.

## Findings (physics/engineering gaps)

1. Focus scale (`FocusableTile`, `ThemeStyleCard`) uses `tween(120ms)`:
   fixed duration, no velocity continuity when focus moves rapidly across
   tiles — the scale restarts instead of retargeting with momentum.
2. No pressed-state feedback anywhere (`indication = null` and no press
   scale): pressing OK on the remote gives no physical response.
3. `TvList` slide uses `tween(150ms)` and resets offset to 0 on
   interruption: rapid remote presses cause a visible jump instead of
   carrying velocity.
4. Animation specs are scattered magic numbers (120, 150, StiffnessMedium)
   with no shared motion tokens — feel can drift per screen.
5. Settings detail transition is fade-only; no directional follow-through.
6. Theme/style switch swaps the backdrop instantly (hard cut).
7. No reduced-motion consideration.

## Plan

1. Add `Motion.kt` design tokens: focus spring, press spring, slide
   spring, carousel spring, fade spec — one source of truth, values with
   stated physics rationale.
2. Focus scale → damped spring (velocity continuity on retarget).
3. Add pressed scale feedback to `FocusableTile` (squash on OK press,
   spring back on release).
4. `TvList` slide → spring starting from the current offset (no jump on
   rapid presses).
5. Settings transition → fade + slight directional slide.
6. Backdrop crossfade on style change.
7. Record the architecture contract in `.nyawit-skill/custom/` so future
   AI work respects the 20-style component contract and motion tokens.
8. Verify: compile + unit tests in CI (no JDK on the agent VM — reported
   honestly, not claimed), then on-device check on the TV box.
