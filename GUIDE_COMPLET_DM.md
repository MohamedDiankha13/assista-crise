# 📘 Guide complet DM — Assista Crise
## KAIN8M03 Génie Logiciel — INFO4 — 2025/2026

---

## ✅ Prérequis à installer

```bash
# 1. Docker Desktop (obligatoire pour JHipster et SonarQube)
#    → https://docs.docker.com/get-docker/

# 2. Java 17 (obligatoire pour JHipster)
sudo apt install openjdk-17-jdk        # Ubuntu/Debian
# ou télécharger depuis https://adoptium.net

# 3. Node.js 18+
#    → https://nodejs.org/en/download

# 4. JHipster CLI
npm install -g generator-jhipster

# 5. PlantUML (pour générer le PNG du diagramme)
sudo apt install plantuml
# OU télécharger plantuml.jar : https://plantuml.com/download

# 6. CLOC
sudo apt install cloc    # Ubuntu/Debian
# OU : npm install -g cloc
```

---

## 📐 Exercice 1 — Diagramme UML

### Étape 1 : Générer le PNG depuis le .puml

```bash
# Option A : ligne de commande (si plantuml installé)
plantuml assista_crise.puml
# → génère assista_crise.png dans le même dossier

# Option B : avec le .jar
java -jar plantuml.jar assista_crise.puml

# Option C : en ligne (sans rien installer)
# → https://www.plantuml.com/plantuml/uml/
# Coller le contenu du .puml et télécharger le PNG
```

**Livrable :** `assista_crise.puml` + `assista_crise.png`

---

## 🗃️ Exercice 2 — Fichier JDL

Le fichier `assista_crise.jdl` est prêt.

**Vérification (optionnelle) :**
```bash
# Valider le JDL sans générer
jhipster jdl assista_crise.jdl --skip-install --dry-run
```

**Livrable :** `assista_crise.jdl`

---

## ⚙️ Exercice 3 — Génération JHipster

### Étape 1 : Préparer le répertoire de travail

```bash
mkdir assista-crise
cd assista-crise
cp ../assista_crise.jdl .
```

### Étape 2 : Lancer le générateur JHipster via Docker

```bash
docker pull jhipster/jhipster

docker run --rm -it \
  -v "$PWD":/home/jhipster/app \
  -w /home/jhipster/app \
  jhipster/jhipster \
  jhipster jdl assista_crise.jdl --skip-install
```

> ⚠️ `--skip-install` évite de télécharger les dépendances npm (gain de temps).
> Vous pouvez aussi interrompre le build Maven une fois les fichiers générés.

### Étape 3 : Compléter authority.csv

```bash
# Copier le fichier fourni dans le bon emplacement
cp authority.csv \
   assista-crise/src/main/resources/config/liquibase/data/authority.csv
```

Contenu du fichier :
```
name
ROLE_ADMIN
ROLE_USER
ROLE_SINISTRE
ROLE_CITOYEN
ROLE_AUTORITE
ROLE_AGENT_SECOURS
ROLE_ADMINISTRATEUR
```

### Étape 4 : Initialiser un dépôt Git et pousser

```bash
cd assista-crise
git init
git add .
git commit -m "Initial JHipster generation - Assista Crise"

# Créer un dépôt sur GitHub/GitLab puis :
git remote add origin https://github.com/VOTRE_LOGIN/assista-crise.git
git push -u origin main
```

**Mettez l'URL de votre dépôt dans `url.txt`**

**Livrable :** dossier généré (sans le `.git/`), `authority.csv`, `url.txt`

---

## 📊 Exercice 4 — Comptage CLOC

```bash
cd assista-crise

# Rendre le script exécutable
chmod +x run_cloc.sh

# Lancer depuis la racine du projet généré
./run_cloc.sh .
```

**Exemple de résultats attendus pour un projet JHipster typique :**

| Périmètre | Fichiers | Lignes (code) |
|---|---|---|
| Frontend (webapp) | ~150 | ~8 000 |
| Backend Java main | ~100 | ~5 000 |
| Backend Java test | ~60 | ~3 000 |
| Docker / DevOps | ~10 | ~300 |
| Resources (XML/SQL) | ~30 | ~1 500 |
| **TOTAL** | **~350** | **~18 000** |

**Livrable :** captures d'écran ou fichiers `cloc_*.txt`

---

## 🔍 Exercice 5 — SonarQube

### Étape 1 : Lancer SonarQube via Docker Compose

```bash
cd assista-crise

# Le fichier sonar.yml est déjà généré par JHipster
docker-compose -f src/main/docker/sonar.yml up -d

# Attendre ~1 minute que SonarQube démarre
# Accès : http://localhost:9001
# Login par défaut : admin / admin
```

### Étape 2 : Lancer l'analyse

```bash
# Avec Maven (dans le répertoire du projet)
./mvnw -Pprod clean verify sonar:sonar \
  -Dsonar.host.url=http://localhost:9001 \
  -Dsonar.login=admin \
  -Dsonar.password=admin

# OU avec Gradle si généré avec Gradle
./gradlew -Pprod clean check jacocoTestReport sonarqube \
  -Dsonar.host.url=http://localhost:9001
```

> ⚠️ Cette étape nécessite que le build complet s'exécute (téléchargement des dépendances
> Maven). Prévoir 10-20 minutes la première fois.

### Étape 3 : Consulter et capturer le rapport

1. Ouvrir http://localhost:9001
2. Aller dans le projet `assista-crise`
3. Capturer les écrans : **Overview**, **Issues**, **Security Hotspots**, **Coverage**
4. Exporter en PDF si disponible (version SonarQube Community)

**Livrable :** `exercice5_metriques_sonarqube.md` + captures d'écran SonarQube

---

## 📦 Structure du ZIP final à rendre

```
DM_AssistaCrise_NOM_Prenom.zip
├── exercice1/
│   ├── assista_crise.puml
│   └── assista_crise.png
├── exercice2/
│   └── assista_crise.jdl
├── exercice3/
│   ├── assista-crise/          ← projet généré (sans .git/)
│   │   ├── src/
│   │   │   └── main/resources/config/liquibase/data/authority.csv
│   │   └── ... (tous les fichiers générés)
│   └── url.txt
├── exercice4/
│   ├── run_cloc.sh
│   ├── cloc_frontend.txt
│   ├── cloc_backend_main.txt
│   ├── cloc_backend_test.txt
│   ├── cloc_devops.txt
│   └── cloc_total.txt
└── exercice5/
    ├── exercice5_metriques_sonarqube.md
    └── screenshots/
        ├── sonar_overview.png
        ├── sonar_issues.png
        └── sonar_coverage.png
```

---

## ⚡ Commande ZIP finale

```bash
zip -r DM_AssistaCrise_NOM_Prenom.zip \
    exercice1/ exercice2/ exercice3/ exercice4/ exercice5/ \
    --exclude "*/node_modules/*" \
    --exclude "*/.git/*" \
    --exclude "*/target/*"
```

---

## 🔗 Ressources utiles

- PlantUML en ligne : https://www.plantuml.com/plantuml/uml/
- JHipster JDL Studio : https://start.jhipster.tech/jdl-studio/
- JDL Reference : https://www.jhipster.tech/jdl/
- CLOC : https://github.com/aldanial/cloc
- SonarQube métriques : https://docs.sonarqube.org/latest/user-guide/metric-definitions/
- Complexité cyclomatique : https://fr.wikipedia.org/wiki/Complexit%C3%A9_cyclomatique
