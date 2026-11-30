# MIRA – Parfumerie & Beauté (Mini Shop Manager)
Application Android (Kotlin + Jetpack Compose + Material 3 + Navigation Compose).

## Ouvrir le projet
1. Android Studio (Koala 2024.1 ou plus récent) → File > Open → dossier `MIRA`.
2. Attendre la synchronisation Gradle (accepter la proposition de mise à jour de Gradle si elle apparaît).
3. Choisir un émulateur ou un téléphone (Android 7.0+) et cliquer sur Run ▶.

## Écrans (11)
01 Bienvenue · 02 Connexion · 03 Créer un compte · 04 Accueil/Dashboard · 05 Liste des produits ·
06 Ajouter un produit · 07 Détails produit · 08 Modifier produit · 09 Gestion des ventes ·
10 Nouvelle vente · 11 Détails de la vente

## Fonctionnement
- Les données sont en mémoire (`Data.kt`, objet `Repo`) : elles se réinitialisent à la fermeture de l'app.
- Valider une vente diminue automatiquement le stock des produits.
- Photo produit : sélecteur de galerie intégré.
- Le logo MIRA est dessiné en texte : remplacez `MiraLogo` par votre image (res/drawable + Image).
