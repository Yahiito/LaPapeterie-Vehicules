# Jars locaux optionnels

Ce dossier sert à compiler l'intégration **MinePhone** (appli « Amendes » dans le téléphone).
Ces jars ne sont pas redistribués dans ce dépôt.

| Fichier | Rôle |
|---|---|
| `minephone-1.4.0.jar` | Compile l'appli « Amendes » du téléphone. Sans lui, l'addon compile quand même (les avis restent accessibles avec `/amendes`). |
| `mcef-forge-2.1.6-1.20.1.jar` | Dépendance de MinePhone, utilisée seulement pour lancer `runClient` avec le téléphone. |

Les versions attendues sont réglées dans `gradle.properties` (`minephone_version`, `mcef_version`).
