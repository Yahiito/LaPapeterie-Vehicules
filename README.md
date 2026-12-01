<div align="center">

# 🚗 La Papeterie - Véhicules

**Addon pour [Immersive Vehicles](https://www.curseforge.com/minecraft/mc-mods/minecraft-transport-simulator) : radars automatiques, cartes grises et vraies stations-service payantes en euros.**

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A)
![Forge](https://img.shields.io/badge/Forge-47.x-E04E14)
![Immersive Vehicles](https://img.shields.io/badge/Immersive%20Vehicles-24.0.0%2B-1f8cff)
![Langue](https://img.shields.io/badge/langue-fran%C3%A7ais-1F3E8C)

</div>

---

## Sommaire

- [Fonctionnalités](#-fonctionnalités)
- [Prérequis et installation](#-prérequis-et-installation)
- [Guide de jeu](#-guide-de-jeu)
- [Commandes](#-commandes)
- [Configuration](#%EF%B8%8F-configuration)
- [Compiler le mod](#%EF%B8%8F-compiler-le-mod)
- [Fonctionnement technique](#-fonctionnement-technique)
- [Licence et crédits](#-licence-et-crédits)

## ✨ Fonctionnalités

### ⛽ Station-service
- **Pompe à essence** à poser : elle détecte le véhicule Immersive Vehicles le plus proche (8 blocs par défaut).
- Écran de pompe avec le **modèle**, la **plaque** et la **jauge du réservoir** du véhicule.
- Plusieurs carburants : **Gazole, SP95-E10, SP98, E85, recharge électrique** (liste entièrement configurable, liée aux carburants d'Immersive Vehicles).
- Quantité au choix (`+5`, `+10`, montant libre) ou **le plein**, avec une **estimation du prix** avant de payer.
- Paiement **par carte bancaire** ou **en espèces** (monnaie rendue), via *La Papeterie - Économie*.
- Vérifications réalistes : moteur incompatible avec le carburant, réservoir qui contient déjà un autre carburant, réservoir plein...
- **Espace gérant** (accroupi + clic droit) : le joueur qui a posé la pompe fixe **ses propres prix** et suit son **chiffre d'affaires**. Chaque vente est **créditée sur son compte en banque** : on peut ouvrir et gérer sa propre station.

### 📸 Radars automatiques
- **Radar fixe** à poser au bord de la route, réglable par son propriétaire ou un admin : **limitation** (30 à 130 km/h, ou au pas de 5) et **portée** de détection.
- Mesure la vitesse des véhicules Immersive Vehicles qui passent, avec la **marge technique française** (5 km/h jusqu'à 100 km/h, 5 % au-delà).
- **Barème inspiré du barème français** (configurable) :

  | Excès retenu | Amende par défaut |
  |---|---|
  | < 20 km/h, limite ≤ 50 km/h | 135 € |
  | < 20 km/h, limite > 50 km/h | 68 € |
  | 20 à 49 km/h | 135 € |
  | ≥ 50 km/h | 1 500 € |
  | Véhicule sans carte grise | +135 € |

- L'amende est **prélevée directement sur le compte du titulaire de la carte grise** (ou du conducteur si le véhicule n'est pas immatriculé).
- **Flash blanc à l'écran** du conducteur, particule de flash et déclic au niveau du radar.
- Message au conducteur et **avis de contravention** au titulaire s'il n'était pas au volant.
- Un même radar ne flashe pas deux fois le même véhicule pendant 10 s (configurable).
- **Radar mobile** (jumelles laser) pour la police : visez un véhicule et clic droit pour lire sa **vitesse**, sa **distance** et sa **plaque**.

### 🪪 Carte grise (certificat d'immatriculation)
- **Borne de la préfecture** : elle liste les véhicules garés à proximité.
- **Immatriculation** au format **SIV** (`AB-123-CD`, sans I, O ni U), unique sur le serveur.
- La plaque est **écrite automatiquement sur le véhicule** quand son modèle possède un champ texte de plaque (`plate`, `license`, `plaque`, `immat`...).
- L'objet **Carte grise** reprend les rubriques du vrai document : A. Immatriculation, B. Date, C.1 Titulaire, D.3 Modèle, numéro de formule.
- **Duplicata** en cas de perte, **cession** du véhicule à un autre joueur (nouvelle carte grise remise à l'acheteur).
- Anti-vol : pour immatriculer un véhicule, il faut **l'avoir conduit** (ou être admin).
- Paiement par **carte bancaire** des frais (immatriculation, duplicata, cession).
- `/immat <plaque>` permet aux forces de l'ordre (admins) de consulter le **fichier des immatriculations**.

## 📦 Prérequis et installation

| Mod | Version |
|---|---|
| Minecraft Forge | 1.20.1 (47.x) |
| [Immersive Vehicles](https://www.curseforge.com/minecraft/mc-mods/minecraft-transport-simulator) | 24.0.0 ou plus |
| [La Papeterie - Économie](https://github.com/Yahiito/LaPapeterie-Economie) | 1.0.0 ou plus |
| Un pack de véhicules pour Immersive Vehicles | au choix |

Placer les trois jars dans le dossier `mods/` **du serveur et des clients**. Les blocs sont dans l'onglet créatif **« La Papeterie - Véhicules »**.

## 🎮 Guide de jeu

**Faire le plein**
1. Garez-vous à côté d'une pompe et faites clic droit dessus.
2. Choisissez votre carburant, la quantité (ou laissez vide pour le plein).
3. Payez par carte (gardez-la dans l'inventaire) ou en espèces.

**Ouvrir sa station-service**
1. Posez des pompes : vous en êtes le gérant.
2. Accroupi + clic droit sur une pompe pour fixer vos prix et voir votre chiffre d'affaires.
3. L'argent des ventes arrive directement sur votre compte en banque.

**Immatriculer un véhicule**
1. Conduisez votre véhicule jusqu'à une borne de la préfecture.
2. Clic droit sur la borne puis **Immatriculer** : la plaque est générée, posée sur le véhicule et la carte grise vous est remise.
3. Pour vendre le véhicule : saisissez le pseudo de l'acheteur (connecté) puis **Céder**.

**Poser un radar**
1. Posez un radar automatique au bord de la route.
2. Clic droit (propriétaire ou admin) pour régler la limitation et la portée.

## 💬 Commandes

| Commande | Permission | Effet |
|---|---|---|
| `/mescartesgrises` | tous | Liste de vos véhicules immatriculés. |
| `/immat <plaque>` | 2 | Consulte le fichier : modèle, titulaire, date, n° de formule. |
| `/immat duplicata <plaque>` | 2 | Délivre une carte grise pour cette plaque. |
| `/immat supprimer <plaque>` | 2 | Annule une immatriculation. |

Les commandes bancaires (`/solde`, `/virement`, `/eco ...`) sont fournies par *La Papeterie - Économie*.

## ⚙️ Configuration

Fichier : `<monde>/serverconfig/lapapeterie_vehicules-server.toml`

**Station** : `carburants` (liste `"Nom|fluide|prix|unité"`), `mbParLitre` (1000 mB = 1 L par défaut), `porteePompe`.

```toml
carburants = [
  "Gazole|diesel|1.79|L",
  "SP95-E10|gasoline|1.82|L",
  "SP98|gasoline|1.93|L",
  "E85 (Superéthanol)|ethanol|0.84|L",
  "Recharge électrique|electricity|0.45|kWh"
]
```

Le **fluide** doit correspondre aux carburants acceptés par les moteurs dans la config d'Immersive Vehicles (section `fuels`).

**Préfecture** : `prixImmatriculation` (150 €), `prixDuplicata` (30 €), `prixCession` (50 €), `porteeBorne`.

**Radar** : `limiteParDefaut`, `porteeParDefaut`, `delaiEntreFlashs`, montants des amendes, `porteeRadarMobile`.

Les cartes grises sont sauvegardées dans `<monde>/data/lapapeterie_immatriculations.dat`.

## 🛠️ Compiler le mod

Prérequis : un JDK 17 ou plus récent (Gradle télécharge automatiquement un JDK 17 si besoin).

```bash
# 1. Publier l'économie en local (une seule fois, et à chaque mise à jour de l'économie)
git clone https://github.com/Yahiito/LaPapeterie-Economie
cd LaPapeterie-Economie && ./gradlew publishToMavenLocal && cd ..

# 2. Compiler l'addon
git clone https://github.com/Yahiito/LaPapeterie-Vehicules
cd LaPapeterie-Vehicules && ./gradlew build
# → build/libs/lapapeterie_vehicules-1.0.0.jar
```

Immersive Vehicles est récupéré automatiquement depuis CurseForge (via [CurseMaven](https://www.cursemaven.com/)), uniquement pour la compilation.

## 🔧 Fonctionnement technique

- Toutes les interactions avec Immersive Vehicles passent par une seule classe, [`MtsBridge`](src/main/java/fr/lapapeterie/vehicules/mts/MtsBridge.java) : lister les véhicules, lire la vitesse et le conducteur, remplir le réservoir, écrire la plaque. Si l'API d'Immersive Vehicles évolue, c'est le seul fichier à adapter.
- Le remplissage passe par le réservoir officiel du véhicule, donc la synchronisation client est gérée par Immersive Vehicles lui-même.
- Toute la logique (paiements, amendes, immatriculations) s'exécute côté serveur ; les écrans ne font qu'envoyer des demandes qui sont revérifiées par le serveur (distance, droits, solde).

## 📄 Licence et crédits

© Yahiito — Tous droits réservés.

Ce projet est un **addon indépendant** : il ne contient **aucun code ni fichier d'Immersive Vehicles** et ne le redistribue pas. Immersive Vehicles (anciennement *Minecraft Transport Simulator*) est la propriété de don_bruce, sous l'*Immersive Vehicles General Public License*, et doit être téléchargé depuis sa [page CurseForge officielle](https://www.curseforge.com/minecraft/mc-mods/minecraft-transport-simulator).
