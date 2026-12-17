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

## Pièces jointes

Images converties en JPEG, PDF, TXT UTF-8 et DOCX. Limite côté application : 3 Mio avant encodage base64.

## Compilation

Ouvrir ce dossier dans Android Studio puis laisser Gradle synchroniser. La compilation nécessite Android SDK 35 et JDK 17.


L’authentification utilise les comptes OpenAll via Firebase. Les appels existants vers le serveur Sora (service OpenAll) (service OpenAll) sont conservés. Les actions de branche, partage, messages éphémères, recherche et suppression utilisent les routes prévues `/api/sora/conversations/:id/branches`, `/share`, `/ephemeral`, `/search` et `DELETE /api/sora/conversations/:id` ; ces routes doivent être ajoutées au serveur si elles ne sont pas encore disponibles.
