# Traders Companion Review Notes

This repo is covered by the main shared architecture review here:

- [architecture-review-and-refactor-plan.md](C:\Users\Stamp\OneDrive\Documents\Ages Of Siege Control Mod\docs\architecture-review-and-refactor-plan.md)

## Repo-specific takeaways

- Keep traders as a separate mod from warfare/control.
- Do not merge for performance reasons.
- Replace `AgeOfSiegeAccess` string-keyed object-share usage with typed integration contracts.
- Externalize `TraderOfferRegistry` and `QuestRegistry` into data files.
- Keep `ScaledTradersHandledScreen` as the basis for trader handled screens, but migrate it onto a shared UI theme/layout package used by both mods.
- Split `TraderScreenHandler` and quest logic into smaller services so catalog lookup, sell/buy rules, display state, and guild progression are not all mixed together.
- Replace hardcoded siege target matching in quests with typed target resolvers built on stable tags/capabilities.
