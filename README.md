# 🍽️ Projet : Gestion de restaurant (RestManager)

## 🌍 Contexte  
Avec l’augmentation de l’activité dans le secteur de la restauration, la gestion manuelle des menus, des tables, des commandes et des paiements devient rapidement complexe et source d’erreurs.  
Les restaurants ont besoin d’un outil fiable permettant de centraliser les informations, d’assurer un suivi clair des commandes en cuisine et d’optimiser l’encaissement.

Ce projet propose une **application desktop JavaFX** de gestion de restaurant, intégrant une base de données relationnelle via **Hibernate**, afin d’améliorer l’efficacité opérationnelle et l’expérience client.

---

## ❗ Problématique  
La gestion traditionnelle d’un restaurant présente plusieurs limites :

- 🪑 Difficulté à suivre l’état des tables (libre, occupée, à encaisser).
- 🍽️ Gestion manuelle des commandes entraînant des erreurs en cuisine.
- 🕐 Manque de visibilité sur l’état des commandes (en attente, en préparation, prêtes).
- 💰 Encaissements parfois imprécis ou non tracés.
- 📉 Absence d’historique clair des ventes et des commandes.

Ces problèmes impactent la rapidité du service, la satisfaction client et la gestion interne.

---

## 🎯 Objectifs  

- 📋 Gérer les **catégories** et les **plats** du menu.
- 🪑 Gérer les **tables du restaurant** avec numéro unique.
- 🍽️ Prendre des **commandes par table** avec lignes de commande.
- 🔄 Suivre l’état des commandes (**en attente, en préparation, prêt, payé**).
- 💰 Calculer automatiquement le **total** des commandes.
- 🧾 Gérer l’**encaissement** et les paiements.
- 📊 Consulter les **ventes du jour** et l’historique des commandes.
- 🧩 Utiliser **Hibernate (JPA)** pour la persistance des données.

---

## 🛠️ Technologies utilisées  

- **Langage principal** : Java  
- **Interface graphique** : JavaFX  
- **ORM / Persistance** : Hibernate (JPA)  
- **Base de données** : MySQL  
- **Architecture** : MVC (Model – DAO – Service – Controller)  
- **Outils** : IntelliJ IDEA, Maven, phpMyAdmin  

---

## ⚙️ Diagramme de classe (UML)
*(À insérer après upload des images sur GitHub)*

---

## 🧩 Modèle de données  

- **Categorie** (id, nom)  
- **Plat** (id, nom, prix, categorie)  
- **TableResto** (id, numero)  
- **Commande** (id, tableResto, date, statut)  
- **LigneCommande** (id, commande, plat, quantite, prix)  
- **Paiement** (id, commande, montant, date)  

---

## 📌 Règles de gestion  

- ❌ Interdiction de supprimer un plat utilisé dans une commande payée.
- 🔄 Statut de commande cohérent avec les actions effectuées.
- ➕ Montants et quantités strictement positifs.
- 🔢 Numéro de table unique.
- 💳 Paiement possible uniquement pour une commande prête.

---

## 🖥️ Interfaces JavaFX  

- 📋 Carte / Menu  
- 🪑 Salle (tables du restaurant)  
- 👨‍🍳 Cuisine (suivi des commandes)  
- 💰 Caisse (paiement et encaissement)  

---

## 📌 Structure du projet  

```bash
GestionRestau/
│
├── src/
│   └── main/
│       ├── java/
│       │   ├── controller/        # Contrôleurs JavaFX
│       │   ├── dao/               # Accès aux données (DAO)
│       │   ├── model/             # Entités JPA (Hibernate)
│       │   ├── service/           # Logique métier
│       │   ├── util/              # Classes utilitaires (HibernateUtil)
│       │   └── org.example/       # Classe Main (JavaFX)
│       │
│       └── resources/
│           ├── view/              # Interfaces JavaFX (FXML)
│           ├── styles/            # Fichiers CSS
│           ├── images/            # Icônes et images
│           └── hibernate.cfg.xml  # Configuration Hibernate
│
├── pom.xml                        # Dépendances Maven
└── README.md

```

## 📌Vidéo Démonstrative


https://github.com/user-attachments/assets/72101191-ecf9-4e1f-9cc7-dad639933467


