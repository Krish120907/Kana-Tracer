---
name: canvas-drawing
description: Use when implementing or tuning the kana tracing screen, touch input, stroke storage, matching and animation.
---

# Canvas drawing rules

- Screen layout: character, romaji and play button at top; square canvas below.
- Controls: stencil on/off, stroke animation, undo, clear, check.
- One touch-and-lift is one stroke. Store points in KanjiVG's 109 × 109 coordinate space.
- Resample each stroke to 32 points. Compare mean distance plus start and end point distances, in stroke order.
- Default starting tolerances: 12, 18, 18. Make them adjustable in settings.
- With stencil off, scale and centre the user's drawing before comparing.
- Practise combinations such as きゃ as their separate characters.
- Target 60 fps while drawing.
