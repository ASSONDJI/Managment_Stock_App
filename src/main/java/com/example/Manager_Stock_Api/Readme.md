## Rapport de Test et README - Manager_Stock_App

### 1. Présentation du projet

**Nom du projet :** Manager_Stock_App
**Description :** Application de gestion de stock et facturation avec multi-tenants, intégrant les fonctionnalités d'authentification, gestion des produits, factures et abonnements.

### 2. Environnement de test

* **Système :** Ubuntu 22.04
* **IDE :** VS Code
* **Base de données :** PostgreSQL 17 (via pgAdmin)
* **Serveur :** Spring Boot 3.5.6, port 8081
* **Outils de test :** Postman

### 3. Collection Postman

La collection Postman est ajoutée dans le dépôt et inclut tous les endpoints de l'application :

* AuthController
* ProductController
* InvoiceController
* TenantController

### 4. Endpoints testés

| Endpoint                                   | Méthode | Paramètres                                          | Description                                         |
| ------------------------------------------ | ------- | --------------------------------------------------- | --------------------------------------------------- |
| /api/auth/register                         | POST    | {companyName, email, password, firstName, lastName} | Créer un nouveau tenant et un utilisateur admin     |
| /api/auth/login                            | POST    | {email, password}                                   | Authentification et génération de JWT               |
| /api/v1/products                           | GET     | page, size, tenantId                                | Récupérer les produits paginés                      |
| /api/v1/products/low-stock                 | GET     | tenantId                                            | Produits avec stock faible                          |
| /api/v1/products/search                    | GET     | tenantId, searchTerm                                | Rechercher un produit                               |
| /api/v1/products                           | POST    | Product JSON                                        | Créer un produit                                    |
| /api/v1/invoices                           | POST    | Invoice JSON                                        | Créer une facture                                   |
| /api/v1/invoices/revenue                   | GET     | tenantId, startDate, endDate                        | Chiffre d'affaires par période                      |
| /api/v1/invoices/overdue                   | GET     | tenantId                                            | Factures impayées                                   |
| /api/tenants/register                      | POST    | companyName                                         | Créer un tenant avec période d'essai                |
| /api/tenants/{tenantId}/upgrade            | POST    | newPlan                                             | Mettre à jour l'abonnement du tenant                |
| /api/tenants/{tenantId}/subscription       | GET     | -                                                   | Obtenir le statut de l'abonnement                   |
| /api/tenants/{tenantId}/features/{feature} | GET     | -                                                   | Vérifier l'accès à une fonctionnalité               |
| /api/tenants/{tenantId}/limits/{resource}  | GET     | currentCount                                        | Vérifier si la limite d'une ressource est respectée |

### 5. Méthodologie de test

1. Lancer l'application avec `mvn spring-boot:run`.
2. Configurer Postman pour tester les endpoints.
3. Vérifier les réponses HTTP, le statut et le contenu JSON.
4. Comparer avec les données dans PostgreSQL via pgAdmin.
5. Documenter les bugs et anomalies observées.

### 6. Rapport de bugs

| Bug               | Endpoint           | Description                                                                                                              | Observations                                                             |
| ----------------- | ------------------ | ------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------ |
| Tenant dates null | /api/auth/register | Les champs trialStartDate, trialEndDate, subscriptionStartDate et subscriptionEndDate sont `null` après l'enregistrement | L'utilisateur est créé mais les dates d'abonnement ne sont pas générées. |
| Réponse vide      | /api/auth/register | La réponse HTTP ne contient pas le token ni les informations du tenant                                                   | Le client Postman reçoit un corps vide malgré la création en base        |
| Login par défaut  | /api/auth/login    | TenantId codé en dur                                                                                                     | Le login retourne toujours `tenantId=1` indépendamment du tenant réel    |

### 7. Liens utiles

* Repository Git : [https://github.com/ASSONDJI/Managment_Stock_App](https://github.com/ASSONDJI/Managment_Stock_App)
* Postman Collection : incluse dans le projet
