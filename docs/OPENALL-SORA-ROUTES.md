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


## Profil utilisateur
`GET /api/sora/profile` retourne `{ "profile": { "displayName": "...", "username": "...", "bio": "...", "photoUrl": "..." } }`.
`PUT /api/sora/profile` accepte ces quatre champs dans le corps JSON et retourne le profil enregistré.
`photoUrl` peut contenir une URL ou une data URI `data:image/jpeg;base64,...` produite par le client. Le serveur doit valider et stocker cette donnée selon ses propres règles, puis retourner une URL durable si nécessaire. Ces routes doivent être implémentées côté OpenAll : le client ne prétend pas qu'elles sont déjà déployées.

## Pièces jointes du chat
`POST /api/sora/chat` reçoit `attachment: { name, mimeType, type, data }`, où `data` est le Base64 sans préfixe data URI. Le client compresse les images en JPEG et limite les fichiers à 3 Mio avant encodage. Pour conserver les pièces jointes dans l'historique, la réponse de `GET /api/sora/conversations/:id/messages` doit inclure le même objet `attachment` pour les messages concernés. La transmission et la persistance effectives restent à la charge du serveur.
