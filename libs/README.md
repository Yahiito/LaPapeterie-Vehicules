# Jars locaux optionnels (tests)

Déposez ici les jars de votre modpack pour tester l'addon **avec MinePhone** via `./gradlew runClient`.
Ils ne sont jamais inclus dans le jar de l'addon ni dans ce dépôt.

| Fichier | Rôle |
|---|---|
| `minephone-1.4.0.jar` | MinePhone (son appli « Amendes » utilise `AmendesClientApi`). |
| `mcef-forge-2.1.6-1.20.1.jar` | Dépendance de MinePhone. |

Les versions attendues sont réglées dans `gradle.properties` (`minephone_version`, `mcef_version`).
