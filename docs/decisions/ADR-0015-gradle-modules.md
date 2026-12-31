# ADR-0015: Gradle modules: app, designsystem, data, core; spikes separate

Status: accepted

## Context
Pure logic must be testable fast and reusable; spikes must not pollute the app.

## Decision
`:app`, `:designsystem`, `:data`, `:core` (pure Kotlin), and standalone throwaway projects under `spikes/`. `:core` has no `android.*` imports.

## Consequences
Faster tests; easier desktop reuse. Slightly more build setup.

## Alternatives considered
Single module (grows messy); KMP from day one (slower start).
