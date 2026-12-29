# AhMyth Server — Web Edition (Railway)

Serveur **headless** d'AhMyth (v2) : Express + socket.io v2 + interface web.
Remplace la version Electron pour un déploiement sur **Railway** (ou n'importe quel
serveur Node). Compatible avec le client Android modifié (`AhMyth-Client`, protocole v2 chiffré AES-128).

## 🚀 Déploiement Railway

1. Pousse ce dossier `AhMyth-Server-Web/` dans un dépôt GitHub (ou sous-dossier de ton repo).
2. Sur [railway.app](https://railway.app) : **New Project → Deploy from GitHub repo**.
3. Railway détecte `package.json` et lance `npm start` automatiquement.
   (Sinon : Settings → Deploy → Custom Start Command : `node server.js`)
4. Dans **Variables**, ajoute :
   | Variable | Valeur |
   |---|---|
   | `DASHBOARD_TOKEN` | un token secret (mets-en un vrai !) |
   | `PORT` | *(ne pas mettre — Railway l'injecte seul)* |
5. Railway génère un domaine public (onglet Settings → Networking → Generate Domain),
   ex. `https://ahmyth-xxx.up.railway.app`.

## 📱 Connecter le téléphone

1. Dans `AhMyth-Client/.../IOSocket.java`, change :
   ```java
   public static final String SERVER_URL =
           "https://ahmyth-xxx.up.railway.app?model=";
   ```
   *(garde le suffixe `?model=` — c'est le marqueur que l'outils de build attend)*
2. Compile et installe l'APK sur l'appareil.
3. Ouvre le dashboard : `https://ton-domaine.up.railway.app/?token=TON_TOKEN`

> ⚠️ Le protocole v2 (chiffré) nécessite le serveur web **et** le client modifiés
> ensemble. L'ancien serveur Electron ne parle pas le protocole v2.

## 🧪 Test local

```bash
cd AhMyth-Server-Web
npm install
DASHBOARD_TOKEN=test PORT=43210 node server.js
# dashboard: http://localhost:43210/?token=test
node test-integration.js   # simulateur téléphone + lab
```

## ✨ Fonctionnalités v2

| Feature | Commande | Notes |
|---|---|---|
| 📸 Snap avant/arrière | `x0000ca` `snapFront`/`snapBack` | photo en 1 commande |
| 📁 Fichiers ls/dl | `x0000fm` | existant, chiffré |
| ⬆️ Upload fichier | `POST /api/upload/:id` | push vers le téléphone |
| 💬 SMS / 📞 Appels / 👥 Contacts | existants | chiffrés |
| 🎤 Micro | `x0000mc` | chiffré (base64) |
| 📍 GPS unique | `x0000lm` | existant |
| 🛰️ Track GPS continu | `x0000lt` `start`/`stop` | trace sur carte + historique `/api/track/:id` |
| 📡 Scan WiFi | `x0000wf` | SSID/BSSID/signal |
| 🔔 Notifications | `x0000nt` | demande l'accord notifications sur le tel. |
| 📱 Apps installées | `x0000ap` | nom/package/version |
| 💻 Shell distant | `x0000sh` `{cmd}` | non-root, timeout 20s |
| 📺 **Écran en direct** | `x0000sc` `start`/`stop` | streaming MJPEG (~8fps) via MediaProjection ; tap/touches à distance via shell (`input tap`, root requis) |
| 🔐 Chiffrement | AES-128-CBC | toutes les commandes/réponses |
| 🔄 Reconnexion | backoff exponentiel | + wake lock, foreground service durci |

## 🔒 Sécurité

- **Dashboard** : protège avec `DASHBOARD_TOKEN` (sans token = défaut `ahmyth`, visible publiquement !).
- **Client ↔ serveur** : commandes/réponses chiffrées AES-128-CBC (clé dans `crypto.js` / `SecurityManager.java`).
- Les données (photos, audio, downloads, traces GPS) sont stockées dans `data/`
  — **éphémère sur Railway** : utilise un **Volume** Railway si tu veux les conserver.