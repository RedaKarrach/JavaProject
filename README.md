# 🏥 Application de Gestion de Pharmacie

Application JavaFX moderne pour la gestion complète d'une pharmacie.

## 🚀 Démarrage rapide

### Lancer l'application

```bash
mvn clean javafx:run
```

### Connexion par défaut

- **Nom d'utilisateur** : `reda`
- **Mot de passe** : `reda123`

## 📋 Fonctionnalités

✅ Authentification avec rôles (Admin/Pharmacien)  
✅ Gestion des produits avec images  
✅ Gestion des ventes et stocks  
✅ Gestion des utilisateurs  
✅ Import/Export CSV  
✅ Base de données SQLite intégrée  

## 🔍 Tester la base de données

Pour afficher tout le contenu de la base de données :

```bash
java -cp target/classes ShowDatabaseContent
```

Ce programme affiche :
- 📦 Tous les produits sauvegardés
- 👥 Tous les utilisateurs
- 💰 Toutes les ventes enregistrées

## 📁 Structure

```
src/
├── dao/              # Accès aux données
├── database/         # Gestion SQLite
├── model/            # Modèles de données
├── service/          # Logique métier
├── ui/               # Interface JavaFX
└── utils/            # Utilitaires

data/                 # Fichiers CSV
images/               # Images des produits
pharmacie.db         # Base de données
```

## 🛠️ Prérequis

- Java 17+
- Maven
- JavaFX SDK 25.0.1

## 📖 Documentation complète

Consultez le [README principal](../README.md) pour plus de détails.

---

💊 Développé par **Reda Karrach**

