# Bizbille

Le jeu de billes Bizbille : seul contre des bots, à plusieurs sur le même téléphone, ou en ligne avec un code de partie.

- **Android** : télécharger `bizbille.apk` dans la dernière version (page *Releases*), l'ouvrir et accepter l'installation.
- **iPhone** : ouvrir la page GitHub Pages du projet dans Safari, puis Partager → « Sur l'écran d'accueil ».

Chaque mise à jour de la branche `main` fabrique automatiquement les deux versions (onglet *Actions*).

Le dossier `www/` contient le jeu ; `android/` l'application Android (Capacitor) ;
`firebase-rules.json` les règles à coller dans Firebase (Realtime Database → Règles).

## Pour les programmeurs

- Tout le jeu est dans `www/game.html` (HTML, CSS et un seul script). Ce fichier est fabriqué : il met bout à bout les vraies sources, qui seront bientôt rangées ici aussi.
  Un changement fait à la main dans `www/` serait effacé à la version suivante. Le plan du code, les variables à connaître et
  « comment faire… » (changer une règle, ajouter un consommable, une apparence, un message en ligne) sont écrits en tête du script.
- `www/index.html` est le lanceur : il démarre la version signée la plus récente qui marche, et revient tout seul à celle d'avant si une mise à jour ne démarre pas. `www/version.json` contient la version, ses notes,
  l'empreinte de `game.html` et sa signature ; un jeu modifié sans la clé privée est refusé par l'application.
- Les règles (cases spéciales, pièces, bonus d'impact, consommables, prix) sont dans la partie 5 bis du script.
- En ligne, chaque téléphone calcule la même partie : rien, dans les règles, ne doit dépendre de l'heure, de l'écran ou de `Math.random`, et tout ce
  qui vient d'un autre téléphone est vérifié avant de servir (parties 7 et 5 bis).
- L'affichage suit ce qui se passe : toutes les images de l'écran pendant une chute, 30 par seconde quand rien ne bouge vite, et entre deux images le
  téléphone ne fait rien (`rythme`, `wake`, `effet` et `boucles`, partie 10). Une nouvelle animation doit passer par là : voir « Ajouter quelque chose qui bouge ».
- Un joueur parti sans le vouloir peut revenir : son téléphone relit les messages de la manche, gardés dans le salon (« Revenir dans sa partie », partie 7).
  Si c'est l'hôte qui ne revient pas, un autre téléphone devient l'arbitre (« L'hôte ne revient pas », juste avant).
