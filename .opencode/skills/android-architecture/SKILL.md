# Android Architecture Skill

Use this skill when modifying application architecture.

Rules:

- Prefer ViewModel + StateFlow.
- UI does not access Room directly.
- Use repositories for data access.
- Keep domain logic outside Composables.
- Keep Composables focused on rendering and user interaction.
- Avoid global mutable state.
- Avoid unnecessary abstraction.
- Preserve existing Focus architecture unless migration is explicitly required.

Before architectural changes:

1. Inspect existing code.
2. Identify dependencies.
3. Check whether the change affects Focus.
4. Check navigation.
5. Check persistence.

Never perform a large refactor only for stylistic reasons.
