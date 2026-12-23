USE lab3_db;
CREATE TABLE IF NOT EXISTS users (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 username VARCHAR(50) NOT NULL UNIQUE,
 email VARCHAR(100) NOT NULL UNIQUE,
 password VARCHAR(255) NOT NULL,
 role VARCHAR(20) NOT NULL
);
-- Hibernate ddl-auto=update ajoute orders.user_id et sa clé étrangère.
-- Les anciennes commandes du LAB3 sans propriétaire restent accessibles aux ADMIN/MANAGER seulement.
-- Ne jamais créer d'utilisateur avec un mot de passe en clair dans la base.
