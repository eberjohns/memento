---
name: add-screen
description: Use when adding or changing a Compose screen. Applies the standard pattern: ViewModel with UiState, stateless screen composable, previews for all states, design tokens, accessibility, and a test.
---

# add-screen

1. **UiState:** immutable `data class` or sealed interface with `Loading`, `Empty`, `Content`, `Error` as needed.
2. **ViewModel:** exposes `StateFlow<UiState>` and functions for user actions; talks only to repositories/use cases; no Android UI classes inside.
3. **Screen composable:** stateless (`state` in, `onEvent` out), wrapped by a small stateful entry composable that collects the ViewModel's state.
4. **Previews:** one `@Preview` per state, light and dark.
5. **Tokens only:** colors, type and spacing from `designsystem`.
6. **Accessibility:** content descriptions, 48dp targets, works at 130% font scale.
7. **Navigation:** register the route in the navigation graph; document it in the feature file.
8. **Test:** a ViewModel unit test with a fake repository and, for key flows, a Compose UI test.
9. **Teach:** explain ViewModel, state hoisting and `collectAsStateWithLifecycle` the first time they appear.
