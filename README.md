# Suivi Personnel

Application Android hors connexion pour suivre ses habitudes chaque jour.

- Sept habitudes de départ en français et en arabe, sans historique prérempli.
- Bouton **＋ Habitude** pour créer ses propres habitudes.
- Suivi quotidien, hebdomadaire et mensuel. Les habitudes ajoutées ne modifient pas les scores des jours antérieurs.
- Stockage sur l’appareil (SharedPreferences en Android), sans compte, sans serveur et sans permission Internet.
- Export manuel en JSON et CSV. Restauration JSON, y compris le format de la version 1.1.
- La sauvegarde automatique Android est désactivée. L’utilisateur choisit lui-même où enregistrer son export.

## Tester

```sh
node tests/habits.test.cjs
```

Ouvrir `android/assets/index.html` dans un navigateur moderne pour tester l’interface et le stockage local du navigateur. La version Android utilise son propre stockage privé.

## Compiler

Installer Android Studio, le SDK Android 35, JDK 17 et Gradle 8.9. Ouvrir le dossier racine, synchroniser Gradle, puis lancer :

```sh
gradle :android:assembleDebug
```

Le résultat se trouve dans `android/build/outputs/apk/debug/`. Une version de production doit être signée par son propriétaire ; aucune clé privée n’est incluse.

## Contributions

Les propositions d’amélioration sont les bienvenues. Ne joindre aucune sauvegarde personnelle, clé de signature ni donnée d’utilisateur aux tickets ou contributions.
