# LAB4 — Spring Security et JWT

Extension du LAB3 : Java 21, Spring Boot 3.2.0, Spring Data JPA, MySQL,
Spring Security 6.2, JJWT 0.11.5 et BCrypt. Les entités et DTO du LAB3 sont
conservés ; User et le propriétaire de Order ont été ajoutés.

## 1. Démarrer

- Démarrer MySQL. Créer `lab3_db` avec `src/main/resources/db/01-create-database.sql`.
- Adapter DB_USER et DB_PASSWORD au serveur local. Hibernate met à jour les tables.
- Pour une base LAB3 existante, sauvegarder la base avant la migration.
  Le script 04-migration-utilisateurs.sql crée users si nécessaire ; Hibernate ajoute
  orders.user_id. Les anciennes commandes sans propriétaire sont visibles uniquement
  par les ADMIN/MANAGER.
- Ouvrir le projet Maven avec Java 21.

**Important : l'inscription publique ne permet que USER.** Pour créer les comptes
ADMIN et MANAGER, choisir deux mots de passe distincts (8 à 72 octets) et les fournir
à la configuration d'exécution de l'IDE ou aux variables d'environnement. Les comptes
privilégiés ne sont pas créés si leur mot de passe est vide.

Exemple PowerShell (remplacer les valeurs entre crochets par des secrets locaux) :

```powershell
$env:LAB_ADMIN_PASSWORD = "[mot de passe admin choisi]"
$env:LAB_MANAGER_PASSWORD = "[mot de passe manager choisi]"
mvn spring-boot:run
```

Les noms initiaux sont admin et manager. Aucun mot de passe n'est fourni dans
l'archive. Si ces comptes existent, leur mot de passe n'est jamais modifié à chaque
redémarrage.

Le secret JWT peut être défini par JWT_SECRET (au moins 32 octets aléatoires
encodés en Base64). S'il est absent, un secret aléatoire est généré au démarrage,
et les tokens sont donc invalides après le redémarrage. Ne pas publier le secret.
La configuration principale reste MySQL ; H2 est limité au profil de test.

## 2. Authentification

POST /api/auth/register :

```json
{"username":"alice","email":"alice@example.test","password":"MonMotDePasse-Exemple","role":"USER"}
```

Le mot de passe est haché avec BCrypt. La réponse 201 ne contient pas le mot de passe.
POST /api/auth/login reçoit username et password, puis renvoie token, tokenType et
expiresIn. Utiliser ensuite le header Authorization: Bearer <token>.

## 3. Matrice des rôles

| Action | USER | ADMIN | MANAGER |
| --- | --- | --- | --- |
| Lire produits / catégories | Oui | Oui | Oui |
| Créer produit | Non | Oui | Oui |
| Modifier/supprimer produit | Non | Oui | Non |
| Écrire catégories | Non | Oui | Non |
| Créer commande | Oui | Non | Non |
| Lire commandes | Les siennes | Toutes | Toutes |
| Supprimer commande | Non | Oui | Non |

La lecture des catégories est ouverte aux rôles authentifiés conformément au
contrôleur du sujet. La chaîne HTTP et @PreAuthorize appliquent les mêmes règles.

Exemple POST /api/orders avec un token USER :

```json
{"productIds":[1,1,2]}
```

Les répétitions représentent les quantités. Le propriétaire est déterminé par le
token, jamais par une valeur contrôlée par le client.

## 4. Tests Postman

Importer postman/Lab4-Auth.postman_collection.json et Lab4-Local.postman_environment.json.
Sélectionner Lab4 Local et renseigner userPassword, adminPassword et managerPassword.
Les mots de passe admin/manager doivent correspondre aux variables du serveur.
Exécuter dans l'ordre. Les scripts stockent les tokens et les IDs. Ne pas partager
ni exporter les valeurs des tokens ou mots de passe. La collection attend 401
sans token / token invalide, 403 pour un rôle insuffisant, 200/201/204 en succès.

## 5. Exercices

**MANAGER** : lecture des commandes et création de produits, mais pas de suppression.

**Refresh** : POST /api/auth/refresh avec un access token encore valide et proche de
l'expiration. Par défaut, durée 24 h et fenêtre de 10 min. Pour tester :
définir JWT_EXPIRATION_MS=60000 et JWT_REFRESH_WINDOW_MS=60000 AVANT le démarrage,
se connecter puis envoyer immédiatement le refresh. Un token expiré est refusé,
et un token loin de son expiration renvoie 400. Cette version pédagogique renouvelle
un access token ; elle ne met pas en œuvre la rotation de refresh tokens distincts.
L'ancien token reste valide jusqu'à l'expiration.

**Révocation** : en production, utiliser une liste de révocation contenant le
hash du jeton ou son jti et sa date d'expiration, vérifier cette liste dans le filtre,
purger les entrées expirées, réduire la durée des access tokens et prévoir une
rotation des secrets avec gestion des clés. Cette stratégie est documentée,
pas implémentée comme fonctionnalité de révocation dans ce lab.

## 6. CORS et sécurité

API sans session, Authorization Bearer uniquement, CSRF désactivé : ne pas
réutiliser cette configuration pour une authentification par cookie sans revoir
la protection CSRF. CORS autorise seulement localhost:3000 et 127.0.0.1:5500 ;
les cookies et credentials CORS ne sont pas nécessaires. Les rôles sont relus
depuis la base à chaque requête authentifiée. En production : HTTPS obligatoire,
gestion des secrets et limitation des tentatives de connexion, durées courtes,
versions des dépendances mises à jour et politique de révocation.

Références :
- https://docs.spring.io/spring-security/reference/servlet/architecture.html
- https://github.com/jwtk/jjwt
- https://cheatsheetseries.owasp.org/cheatsheets/JSON_Web_Token_for_Java_Cheat_Sheet.html

## 7. Validation

Le code a été compilé (Java 21 avec ECJ) puis réellement lancé sur H2 avec Spring
Boot 3.2.0. Les 30 appels HTTP de vérification, incluant les droits, l'accès aux
commandes, l'authentification et le rafraîchissement, ont renvoyé les statuts
attendus. Voir tests/resultats-http-h2.txt. Le profil MySQL et l'exécution Maven
complète restent à vérifier sur le poste.

Le script Python tests/verify_http.py est prévu UNIQUEMENT sur une base de test
vierge (profil test), avec LAB_ADMIN_PASSWORD, LAB_MANAGER_PASSWORD,
LAB_USER_TEST_PASSWORD définis. Pour ce script, JWT_REFRESH_WINDOW_MS=86400000
permet spécialement le test immédiat de refresh. Ne pas exécuter sur une base
de production.

Diagrammes UML : docs/uml.

Commande Maven pour démarrer uniquement le profil H2 de vérification (avec le
classpath de test) :

```powershell
mvn spring-boot:run "-Dspring-boot.run.useTestClasspath=true" "-Dspring-boot.run.profiles=test"
```
