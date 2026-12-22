# Bugs

Format and rules: fixed only when repeated in a new build and gone.

```
B-001 | open | small
What happens: resource packs with OptiFine-format custom items (CIT) show the normal items.
How to make it happen: use a pack with assets/minecraft/optifine/cit.
Found in build: from the source, when the OptiFine code was taken out.
Real cause: his source used OptiFine's own classes for it. We don't use OptiFine code.
Fix, and commit: none planned; would need our own implementation. 1.14.4 doesn't have it either.
Tested again in build:
```
