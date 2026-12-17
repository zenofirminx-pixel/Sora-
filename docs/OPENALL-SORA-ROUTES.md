# Routes complémentaires OpenAll pour Sora

Les routes API existantes `/api/sora/...` restent inchangées. Les routes ci-dessous sont les nouvelles routes attendues par le client Android. Elles utilisent le même jeton Firebase ID dans l’en-tête `Authorization: Bearer <token>`.

## Créer une branche
`POST /api/sora/conversations/:id/branches`

Corps JSON : `{}`. Réponse attendue : `{ "conversationId": "<nouvel-id>", "title": "..." }` (ou `{ "conversation": { "id": "<nouvel-id>" } }`). Le client ouvre ensuite la conversation retournée.

## Partager
`POST /api/sora/conversations/:id/share`

Corps JSON : `{}`. Réponse attendue : `{ "shareUrl": "https://..." }` ou `{ "url": "https://..." }`. Le client ouvre la feuille de partage Android avec ce lien.

## Messages éphémères
`POST /api/sora/conversations/:id/ephemeral`

Corps JSON : `{ "enabled": true }` ou `{ "enabled": false }`. Réponse attendue : `{ "enabled": true }`. Le serveur doit enregistrer le réglage pour la conversation et appliquer la politique de rétention définie côté serveur.

## Rechercher dans le chat
`GET /api/sora/conversations/:id/search?q=<texte-encodé>`

Réponse attendue : `{ "messages": [{ "role": "user", "content": "..." }] }` ou `{ "results": [...] }`.

## Supprimer le chat
`DELETE /api/sora/conversations/:id`

Réponse attendue : un JSON de confirmation, par exemple `{ "success": true }`. Le serveur doit vérifier que la conversation appartient à l’utilisateur authentifié.

Ces contrats sont les attentes du frontend ; ils ne signifient pas que les routes sont déjà déployées.
