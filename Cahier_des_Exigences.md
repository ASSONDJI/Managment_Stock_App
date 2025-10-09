# Cahier des Exigences - API de Gestion de Stock Multi-Tenant

## 1. Introduction

### 1.1 Objet du projet
Le projet "Manager Stock API" est une application web REST API développée en Spring Boot permettant la gestion de stock pour les petites et moyennes entreprises (PME). L'application implémente une architecture multi-tenant avec un système d'abonnements permettant à plusieurs entreprises d'utiliser la plateforme de manière isolée.

### 1.2 Contexte
L'application vise à fournir une solution complète de gestion de stock incluant :
- Gestion des produits et inventaires
- Gestion des clients et facturation
- Suivi des mouvements de stock
- Système de notifications automatiques
- Tableaux de bord et métriques
- Architecture multi-tenant avec différents plans d'abonnement

### 1.3 Portée du projet
L'application couvre les fonctionnalités suivantes :
- Authentification et autorisation des utilisateurs
- Gestion multi-tenant avec isolation des données
- Gestion des produits avec seuils de stock minimum
- Gestion des clients (particuliers et entreprises)
- Création et gestion des factures
- Suivi des mouvements de stock (entrées/sorties)
- Système de notifications par email
- Métriques et tableaux de bord
- Gestion des abonnements et limites par plan

## 2. Exigences Fonctionnelles

### 2.1 Gestion des Utilisateurs et Authentification

#### 2.1.1 Inscription et Connexion
- **EF-1.1** : Les utilisateurs peuvent s'inscrire avec nom d'entreprise, email et mot de passe
- **EF-1.2** : Attribution automatique d'une période d'essai de 14 jours lors de l'inscription
- **EF-1.3** : Authentification JWT avec tokens d'accès
- **EF-1.4** : Gestion des rôles utilisateur (ADMIN, MANAGER, EMPLOYEE)

#### 2.1.2 Gestion des Profils
- **EF-1.5** : Modification des informations personnelles
- **EF-1.6** : Gestion de l'état actif/inactif des comptes

### 2.2 Architecture Multi-Tenant

#### 2.2.1 Isolation des Données
- **EF-2.1** : Chaque tenant (entreprise) a ses données complètement isolées
- **EF-2.2** : Filtrage automatique des données par tenant dans toutes les requêtes

#### 2.2.2 Gestion des Abonnements
- **EF-2.3** : Quatre plans d'abonnement : TRIAL, BASIC, PREMIUM, ENTERPRISE
- **EF-2.4** : Limites par plan (utilisateurs, produits, clients, factures/mois)
- **EF-2.5** : Fonctionnalités avancées selon le plan (reporting, API, support prioritaire)
- **EF-2.6** : Mise à niveau automatique des abonnements
- **EF-2.7** : Vérification des limites avant création de ressources

### 2.3 Gestion des Produits

#### 2.3.1 CRUD Produits
- **EF-3.1** : Création de produits avec nom, SKU, description, prix, quantité, seuil minimum
- **EF-3.2** : Modification des informations produit
- **EF-3.3** : Suppression logique des produits
- **EF-3.4** : Recherche et filtrage des produits

#### 2.3.2 Gestion des Stocks
- **EF-3.5** : Suivi automatique des niveaux de stock
- **EF-3.6** : Alertes automatiques quand stock ≤ seuil minimum
- **EF-3.7** : Pagination des listes de produits

### 2.4 Gestion des Clients

#### 2.4.1 CRUD Clients
- **EF-4.1** : Création de clients (particuliers ou entreprises)
- **EF-4.2** : Gestion des informations : nom, email, téléphone, adresse
- **EF-4.3** : Historique des achats par client

#### 2.4.2 Interactions Clients
- **EF-4.4** : Enregistrement des interactions avec les clients
- **EF-4.5** : Types d'interactions : APPEL, EMAIL, RENDEZ_VOUS, NOTE

### 2.5 Gestion des Factures

#### 2.5.1 Création et Gestion
- **EF-5.1** : Création de factures avec numéro automatique
- **EF-5.2** : Association client-facture
- **EF-5.3** : Gestion des dates d'émission et d'échéance
- **EF-5.4** : Calcul automatique des montants et taxes

#### 2.5.2 Statuts et Suivi
- **EF-5.5** : Statuts : DRAFT, SENT, PAID, OVERDUE
- **EF-5.6** : Calcul des revenus par période
- **EF-5.7** : Identification des factures en retard
- **EF-5.8** : Alertes automatiques pour factures impayées

### 2.6 Gestion des Mouvements de Stock

#### 2.6.1 Enregistrement des Mouvements
- **EF-6.1** : Types de mouvement : IN (entrée) et OUT (sortie)
- **EF-6.2** : Association automatique aux produits
- **EF-6.3** : Mise à jour automatique des quantités en stock

#### 2.6.4 Historique
- **EF-6.4** : Traçabilité complète des mouvements
- **EF-6.5** : Recherche par produit et période

### 2.7 Système de Notifications

#### 2.7.1 Types de Notifications
- **EF-7.1** : Alertes stock bas
- **EF-7.2** : Rappels factures en retard
- **EF-7.3** : Notifications d'expiration d'abonnement
- **EF-7.4** : Messages de bienvenue et réinitialisation mot de passe

#### 2.7.2 Canaux de Diffusion
- **EF-7.5** : Envoi par email
- **EF-7.6** : Extensible à SMS et notifications push

#### 2.7.3 Gestion des Templates
- **EF-7.7** : Templates d'emails personnalisables
- **EF-7.8** : Variables dynamiques dans les templates

### 2.8 Métriques et Tableaux de Bord

#### 2.8.1 Types de Métriques
- **EF-8.1** : Métriques : REVENUE, PROFIT, STOCK_VALUE, CUSTOMER_COUNT, PRODUCT_COUNT
- **EF-8.2** : Calcul automatique des métriques
- **EF-8.3** : Stockage historique des valeurs

#### 2.8.4 Périodes
- **EF-8.4** : Métriques quotidiennes, hebdomadaires, mensuelles

### 2.9 Gestion des Commandes (Extension Future)

#### 2.9.1 Workflow de Validation
- **EF-9.1** : Création de demandes de commande
- **EF-9.2** : Processus d'approbation (DRAFT → PENDING → APPROVED/REJECTED)
- **EF-9.3** : Notifications automatiques lors des changements de statut

## 3. Exigences Non-Fonctionnelles

### 3.1 Performance
- **ENF-1.1** : Temps de réponse < 500ms pour les opérations CRUD simples
- **ENF-1.2** : Support de 1000 utilisateurs simultanés en charge normale
- **ENF-1.3** : Pagination obligatoire pour les listes > 100 éléments

### 3.2 Sécurité
- **ENF-2.1** : Authentification JWT avec expiration des tokens
- **ENF-2.2** : Chiffrement des mots de passe (BCrypt)
- **ENF-2.3** : Protection CSRF désactivée pour API REST
- **ENF-2.4** : Isolation complète des données par tenant
- **ENF-2.5** : Validation des entrées utilisateur

### 3.3 Disponibilité
- **ENF-3.1** : Disponibilité 99.5% en moyenne mensuelle
- **ENF-3.2** : Maintenance planifiée en dehors des heures de bureau

### 3.4 Maintenabilité
- **ENF-4.1** : Code documenté et commentaires en français
- **ENF-4.2** : Architecture modulaire avec séparation des responsabilités
- **ENF-4.3** : Tests unitaires et d'intégration
- **ENF-4.4** : Migrations de base de données versionnées (Flyway)

### 3.5 Évolutivité
- **ENF-5.1** : Architecture stateless pour scaling horizontal
- **ENF-5.2** : Base de données PostgreSQL pour haute disponibilité
- **ENF-5.3** : Cache Redis (extension future)

### 3.6 Interface Utilisateur
- **ENF-6.1** : API RESTful avec conventions standard
- **ENF-6.2** : Codes de statut HTTP appropriés
- **ENF-6.3** : Messages d'erreur en français
- **ENF-6.4** : Documentation API avec Swagger/OpenAPI

## 4. Contraintes Techniques

### 4.1 Technologies
- **CT-1.1** : Java 17 minimum
- **CT-1.2** : Spring Boot 3.5.6
- **CT-1.3** : PostgreSQL 12+
- **CT-1.4** : JWT pour l'authentification
- **CT-1.5** : Quartz Scheduler pour les tâches planifiées

### 4.2 Environnements
- **CT-2.1** : Développement : H2 Database en mémoire
- **CT-2.2** : Production : PostgreSQL
- **CT-2.3** : Configuration externalisée (.env)

### 4.3 Déploiement
- **CT-3.1** : Application packagée en JAR exécutable
- **CT-3.2** : Support Docker (futur)
- **CT-3.3** : CI/CD avec GitHub Actions (futur)

## 5. Exigences d'Interface

### 5.1 API REST
- **EI-1.1** : Endpoints préfixés par `/api/v1/`
- **EI-1.2** : Authentification sur tous les endpoints sauf `/api/auth/**`
- **EI-1.3** : Paramètre `tenantId` obligatoire pour la plupart des requêtes

### 5.2 Formats de Données
- **EI-2.1** : JSON pour les échanges de données
- **EI-2.2** : Dates au format ISO 8601
- **EI-2.3** : Montants en BigDecimal pour la précision

## 6. Critères d'Acceptation

### 6.1 Fonctionnels
- [ ] Authentification et inscription fonctionnelles
- [ ] CRUD complet pour toutes les entités principales
- [ ] Isolation des données par tenant vérifiée
- [ ] Alertes automatiques opérationnelles
- [ ] Calculs des métriques corrects
- [ ] Notifications email envoyées correctement

### 6.2 Non-Fonctionnels
- [ ] Tests unitaires avec couverture > 80%
- [ ] Performance validée en charge
- [ ] Sécurité auditée (pas de vulnérabilités critiques)
- [ ] Documentation API complète

## 7. Risques et Dépendances

### 7.1 Risques Identifiés
- **R-1** : Complexité de l'architecture multi-tenant
- **R-2** : Gestion des migrations de base de données
- **R-3** : Performance avec forte charge
- **R-4** : Sécurité des données sensibles

### 7.2 Dépendances Externes
- **D-1** : Service de messagerie SMTP
- **D-2** : Base de données PostgreSQL
- **D-3** : Service de stockage (futur)

## 8. Plan de Développement

### 8.1 Phases
1. **Phase 1** : Authentification et multi-tenancy de base
2. **Phase 2** : Gestion des produits et stocks
3. **Phase 3** : Gestion des clients et factures
4. **Phase 4** : Notifications et métriques
5. **Phase 5** : Optimisations et déploiements

### 8.2 Livrables
- Code source complet
- Tests automatisés
- Documentation technique
- Documentation utilisateur
- Scripts de déploiement

---

**Version** : 1.0
**Date** : 9 octobre 2025
**Auteur** : Équipe de développement PME Manager by Xenteck, Cameroon