# EduDesk Backend — Spring Boot

Backend REST API pour la plateforme de réclamations e-learning EduDesk.

---

## 📁 Structure du projet

```
edudesk-backend/
├── pom.xml                          ← Configuration Maven (dépendances)
└── src/main/
    ├── java/com/edudesk/
    │   ├── EdudeskApplication.java  ← Point d'entrée (main)
    │   ├── entity/
    │   │   └── Complaint.java       ← Représentation de la table BDD
    │   ├── repository/
    │   │   └── ComplaintRepository  ← Accès aux données (requêtes SQL auto)
    │   ├── service/
    │   │   └── ComplaintService     ← Logique métier
    │   ├── controller/
    │   │   └── ComplaintController  ← Endpoints REST (routes API)
    │   ├── dto/
    │   │   └── ComplaintDTO         ← Objets de transfert de données
    │   └── config/
    │       ├── CorsConfig.java      ← Autorise React à parler à Spring
    │       └── GlobalExceptionHandler.java ← Gestion centralisée des erreurs
    └── resources/
        ├── application.properties   ← Configuration (port, BDD, etc.)
        ├── data.sql                 ← Données initiales (chargées au démarrage)
        └── api.js                   ← Service API côté React (à copier)
```

---

## 🚀 Démarrage avec IntelliJ IDEA

### Prérequis
- **Java 17+** installé ([télécharger](https://adoptium.net/))
- **IntelliJ IDEA** (Community ou Ultimate)
- **Maven** (inclus dans IntelliJ)

### Étapes

1. **Ouvrir le projet dans IntelliJ**
   - File → Open → sélectionner le dossier `edudesk-backend`
   - IntelliJ détecte automatiquement le `pom.xml` → cliquer "Trust Project"

2. **Attendre que Maven télécharge les dépendances**
   - En bas à droite, une barre de progression s'affiche
   - Cela peut prendre 1-2 minutes la première fois

3. **Lancer l'application**
   - Ouvrir `EdudeskApplication.java`
   - Cliquer le bouton ▶ vert à gauche de la méthode `main`
   - OU : clic droit → "Run 'EdudeskApplication'"

4. **Vérifier que ça fonctionne**
   - Console IntelliJ : vous devriez voir "✅ EduDesk Backend démarré !"
   - Ouvrir : http://localhost:8080/api/complaints → liste JSON des réclamations

---

## 🗄️ Console H2 (voir la base de données)

1. Ouvrir http://localhost:8080/h2-console dans votre navigateur
2. Remplir :
   - **JDBC URL** : `jdbc:h2:mem:edudeskdb`
   - **User Name** : `sa`
   - **Password** : (laisser vide)
3. Cliquer "Connect"
4. Vous pouvez exécuter des requêtes SQL : `SELECT * FROM COMPLAINTS;`

---

## 📡 Endpoints API

| Méthode | URL | Description |
|---------|-----|-------------|
| GET | `/api/complaints` | Toutes les réclamations |
| GET | `/api/complaints?platform=Coursera` | Filtre par plateforme |
| GET | `/api/complaints?status=En%20attente` | Filtre par statut |
| GET | `/api/complaints?keyword=certificat` | Recherche textuelle |
| GET | `/api/complaints/stats` | Statistiques dashboard |
| GET | `/api/complaints/by-email?email=x@y.com` | Réclamations d'un étudiant |
| GET | `/api/complaints/{id}` | Une réclamation par ID |
| POST | `/api/complaints` | Créer une réclamation |
| PATCH | `/api/complaints/{id}/status` | Changer le statut |
| DELETE | `/api/complaints/{id}` | Supprimer |

### Exemple POST (créer une réclamation)
```json
POST http://localhost:8080/api/complaints
Content-Type: application/json

{
  "platform": "Coursera",
  "category": "Certificat non reçu",
  "priority": "high",
  "subject": "Mon certificat n'est pas arrivé",
  "firstName": "Ahmed",
  "lastName": "Benali",
  "studentId": "ETU-2025-0001",
  "email": "ahmed@uni.ma",
  "description": "J'ai terminé le cours il y a 3 semaines..."
}
```

### Exemple PATCH (changer le statut)
```json
PATCH http://localhost:8080/api/complaints/REC-2025-001/status
Content-Type: application/json

{
  "status": "En cours"
}
```

---

## 🔗 Connexion Frontend React ↔ Backend Spring Boot

### 1. Copier `api.js`
Copiez le fichier `src/main/resources/api.js` dans votre projet React :
```
votre-projet-react/
└── src/
    └── api.js   ← coller ici
```

### 2. Modifier App.js

**En haut du fichier, ajouter l'import :**
```javascript
import { complaintApi } from './api';
```

**Remplacer l'état initial des réclamations :**
```javascript
// AVANT (données codées en dur)
const [complaints, setComplaints] = useState(INIT_COMPLAINTS);

// APRÈS (chargement depuis le backend)
const [complaints, setComplaints] = useState([]);
const [loading, setLoading] = useState(true);

useEffect(() => {
  complaintApi.getAll()
    .then(data => setComplaints(data))
    .catch(err => console.error("Erreur:", err))
    .finally(() => setLoading(false));
}, []);
```

**Remplacer handleFormSubmit :**
```javascript
const handleFormSubmit = useCallback(async (data) => {
  try {
    const created = await complaintApi.create(data);
    setComplaints(prev => [created, ...prev]);
    setLastId(created.id);
    setView("success");
  } catch (err) {
    alert("Erreur : " + err.message);
  }
}, []);
```

**Remplacer handleChangeStatus :**
```javascript
const handleChangeStatus = useCallback(async (id, newStatus) => {
  try {
    const updated = await complaintApi.updateStatus(id, newStatus);
    setComplaints(prev => prev.map(c => c.id === id ? updated : c));
  } catch (err) {
    console.error("Erreur:", err);
  }
}, []);
```

### 3. Démarrer les deux serveurs

**Terminal 1 — Backend Spring Boot :**
```bash
cd edudesk-backend
mvn spring-boot:run
# Tourne sur http://localhost:8080
```

**Terminal 2 — Frontend React :**
```bash
cd votre-projet-react
npm start
# Tourne sur http://localhost:3000
```

---

## ⚙️ Architecture en couches

```
Frontend React (port 3000)
        ↕ HTTP / JSON
Controller (reçoit les requêtes HTTP, délègue au service)
        ↕
Service (logique métier : validation, génération IDs, transformation)
        ↕
Repository (requêtes SQL automatiques via JPA)
        ↕
Base H2 (en mémoire, réinitialisée au redémarrage)
```

---

## 💡 Notes importantes

- **H2 en mémoire** : les données sont perdues à chaque redémarrage du backend.
  Pour une persistance permanente, changer dans `application.properties` :
  ```
  spring.datasource.url=jdbc:h2:file:./edudeskdb
  ```

- **CORS** : la configuration dans `CorsConfig.java` autorise uniquement
  `localhost:3000` et `localhost:5173`. En production, remplacez par votre URL.

- **Sécurité admin** : actuellement, n'importe qui peut appeler les endpoints PATCH/DELETE.
  Pour la production, il faudrait ajouter Spring Security avec authentification JWT.
