# 🧾 Mini Facturation – Application de Gestion des Factures

## 📌 Présentation du projet

**Mini Facturation** est une application de bureau développée en Java permettant de simplifier la gestion de la facturation. Elle permet de gérer les informations liées aux factures et de générer des documents PDF.

Ce projet a été réalisé dans le cadre d'un travail pratique afin de mettre en application les concepts de programmation Java, de gestion des bases de données et de génération de documents.

## 🎯 Objectifs

- Automatiser certaines opérations de facturation.
- Faciliter la gestion des données.
- Assurer la connexion entre Java et une base de données.
- Générer des factures au format PDF.

## 🛠️ Technologies utilisées

- **Java** : langage de programmation.
- **MySQL** : système de gestion de base de données.
- **JDBC** : connexion entre Java et la base de données.
- **Maven** : gestion des dépendances et du projet.
- **PDF** : génération des documents de facturation.

## 📂 Structure du projet

```text
mini_facturation/
│
├── database/
│   └── DatabaseConnection.java
│
├── DatabaseConnection.java
├── Main.java
├── pom.xml
├── facture_13.pdf
└── rapport-project-mini-facturation.pdf
```

## ⚙️ Installation et exécution

### 1. Cloner le projet

```bash
git clone https://github.com/sihamelkhadir/mini_facturation.git
```

### 2. Ouvrir le projet

Ouvrir le dossier du projet dans **Visual Studio Code** ou **IntelliJ IDEA**.

### 3. Configurer la base de données

Configurer les paramètres de connexion MySQL dans `DatabaseConnection.java`.

### 4. Installer les dépendances

```bash
mvn clean install
```

### 5. Exécuter le projet

Lancer la classe principale :

```bash
mvn exec:java
```

## 📄 Documents

Le projet contient également :
- Un exemple de facture générée au format PDF.
- Un rapport présentant le projet.

## 👩‍💻 Auteur

**Siham El Khadir**

- GitHub : [@sihamelkhadir](https://github.com/sihamelkhadir)

## 📌 Statut du projet

Projet académique – Mini Facturation.

---

⭐ Merci de visiter mon projet !
