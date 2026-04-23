#!/bin/bash
# ============================================================
# Script de comptage de lignes de code - Assista Crise
# Utilise CLOC : https://github.com/aldanial/cloc
# ============================================================

APP_DIR="${1:-.}"   # Passer le répertoire de l'appli en argument, sinon "."

echo "======================================================"
echo " CLOC - Comptage de lignes de code - Assista Crise"
echo " Répertoire analysé : $APP_DIR"
echo "======================================================"

# --- FRONTEND (src/main/webapp) ---
echo ""
echo ">>> FRONTEND (src/main/webapp)"
cloc "$APP_DIR/src/main/webapp" \
     --exclude-dir=node_modules,i18n \
     --report-file=cloc_frontend.txt
cat cloc_frontend.txt

# --- BACKEND Java Spring (src/main/java) ---
echo ""
echo ">>> BACKEND Java Spring (src/main/java)"
cloc "$APP_DIR/src/main/java" \
     --include-lang=Java \
     --report-file=cloc_backend_main.txt
cat cloc_backend_main.txt

# --- TESTS Java (src/test/java) ---
echo ""
echo ">>> TESTS Java (src/test/java)"
cloc "$APP_DIR/src/test/java" \
     --include-lang=Java \
     --report-file=cloc_backend_test.txt
cat cloc_backend_test.txt

# --- DEVOPS Docker (src/main/docker) ---
echo ""
echo ">>> DEVOPS / Docker (src/main/docker)"
cloc "$APP_DIR/src/main/docker" \
     --report-file=cloc_devops.txt
cat cloc_devops.txt

# --- RESSOURCES (src/main/resources) ---
echo ""
echo ">>> RESSOURCES (src/main/resources)"
cloc "$APP_DIR/src/main/resources" \
     --report-file=cloc_resources.txt
cat cloc_resources.txt

# --- TOTAL GLOBAL ---
echo ""
echo ">>> TOTAL GLOBAL (src/)"
cloc "$APP_DIR/src/" \
     --exclude-dir=node_modules \
     --report-file=cloc_total.txt
cat cloc_total.txt

echo ""
echo "======================================================"
echo " Rapports sauvegardés :"
echo "  cloc_frontend.txt"
echo "  cloc_backend_main.txt"
echo "  cloc_backend_test.txt"
echo "  cloc_devops.txt"
echo "  cloc_resources.txt"
echo "  cloc_total.txt"
echo "======================================================"
