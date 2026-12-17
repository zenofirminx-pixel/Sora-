# Sora — Android

Application Android native Kotlin + Jetpack Compose, conçue selon la maquette fournie.

## Configuration obligatoire avant utilisation

1. Ouvrir `app/build.gradle.kts` et remplacer l'URL de secours `https://sorachat-two.vercel.app` par l'URL réelle du déploiement Sora, ou fournir la propriété Gradle `SORACHAT_API_BASE_URL`.
2. `app/google-services.json` est configuré pour le package `com.sorachat.app` et le projet Firebase `sora-21d86`.
3. Dans Firebase Console, activer le fournisseur **E-mail/Mot de passe** pour Firebase Authentication et vérifier que l'application Android `com.sorachat.app` est bien enregistrée.
4. Le serveur Sora (service OpenAll) doit être déployé et configuré avec ses variables Firebase Admin. L'application utilise `Authorization: Bearer <Firebase ID token>`.

## Routes utilisées

- `GET /api/sora/health`
- `POST /api/sora/chat`
- `GET /api/sora/conversations`
- `GET /api/sora/conversations/:conversationId/messages`

Le serveur fourni ne possède pas de routes mémoire ou de préférences distantes. Ces éléments ne sont donc pas présentés comme synchronisés. Les préférences d'apparence sont locales à l'application.

## Architecture
Le code Kotlin est réparti par responsabilité : `SoraApi.kt` centralise le réseau, `Models.kt` porte les modèles, `data/AttachmentReader.kt` traite les fichiers, `ui/` contient les écrans et composants Compose, et `MainActivity.kt` reste le point d'entrée. Firebase Authentication reste le mécanisme d'identité existant.

## Profil et rendu des réponses
Le profil utilise `GET/PUT /api/sora/profile` (contrat documenté dans `docs/OPENALL-SORA-ROUTES.md`). Le rendu Compose traite les liens, le gras, l'italique, le code clôturé avec copie et les délimiteurs de formules LaTeX en bloc visuel. Le serveur doit fournir les routes de profil pour que la synchronisation fonctionne.

## Pièces jointes

Images converties et compressées en JPEG, PDF, TXT UTF-8 et DOCX. Limite côté application : 3 Mio avant encodage Base64. L'aperçu est affiché avant envoi. La persistance historique dépend du contrat serveur documenté.

## Compilation

Ouvrir ce dossier dans Android Studio puis laisser Gradle synchroniser. La compilation nécessite Android SDK 35 et JDK 17.


L’authentification utilise les comptes OpenAll via Firebase. Les appels existants vers le serveur Sora (service OpenAll) (service OpenAll) sont conservés. Les actions de branche, partage, messages éphémères, recherche et suppression utilisent les routes prévues `/api/sora/conversations/:id/branches`, `/share`, `/ephemeral`, `/search` et `DELETE /api/sora/conversations/:id` ; ces routes doivent être ajoutées au serveur si elles ne sont pas encore disponibles.


## Vérification de livraison
La compilation `:app:assembleDebug` n'a pas pu être exécutée dans l'environnement de modification : le wrapper Gradle doit télécharger Gradle 8.9 depuis `services.gradle.org`, mais l'accès réseau était indisponible. Le projet n'est donc pas présenté comme compilé/testé. La compilation locale reste à effectuer dans Android Studio avec JDK 17 et Android SDK 35.

Les routes `GET/PUT /api/sora/profile` et la restitution des objets `attachment` dans l'historique sont des contrats client documentés, à implémenter/vérifier sur le serveur OpenAll existant. Aucune réponse serveur fictive n'est ajoutée.
