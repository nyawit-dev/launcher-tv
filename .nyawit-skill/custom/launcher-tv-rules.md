# Launcher-TV custom rules (override Nyawit Skill defaults)

## Theme styles

- This launcher has 20 theme styles, each with its own dedicated
  components behind the `ThemeStyleComponent` contract
  (`core/ui/.../designsystem/ThemeStyleComponent.kt`), selected via
  `styleComponentOf(style)` and provided through `CompositionLocal`
  together with `ColorRoles` and `ThemeVisualSpec` tokens.
- `theme: custom`. Never re-theme, never collapse styles into one
  Material look, never bypass the contract with raw Material
  Card/Surface for themed surfaces (tile, carousel card, panel, list
  focus bar, backdrop). New themed surfaces go through the contract.
- Adding a function to `ThemeStyleComponent` means implementing it in
  all 20 styles. Say so up front and ask before doing it; never add a
  default implementation that makes every style look the same.
- A new style must implement the full contract and be registered in
  `styleComponentOf` (the exhaustive `when` enforces this).
- Preview new components in at least three contrasting styles
  (dark, light, AMOLED), focused and unfocused.

## Motion

- All animation specs come from `Motion` tokens
  (`core/ui/.../designsystem/Motion.kt`). No magic tween/spring values
  in screens or components.
- Interactive motion is spring physics with velocity continuity:
  focus scale, press squash, list slide, carousel ring. Fixed-duration
  tweens are only for fades/choreographed entrances.
- The focus effect is the cursor on TV: unmistakable at three meters,
  never lagging the remote. Pressing OK must give physical feedback.
- Verify smoothness on the real TV box (32-bit, weak GPU), not only
  the emulator.
