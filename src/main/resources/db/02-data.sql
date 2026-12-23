USE lab3_db;
-- À exécuter après le premier démarrage de Spring Boot, sur une base de TP.
INSERT INTO categories (name)
SELECT 'Électronique' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name='Électronique');
INSERT INTO categories (name)
SELECT 'Livres' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name='Livres');
INSERT INTO products (name, price, category_id)
SELECT 'Smartphone', 699.99, MIN(id) FROM categories WHERE name='Électronique'
HAVING COUNT(*)>0 AND NOT EXISTS (SELECT 1 FROM products WHERE name='Smartphone');
INSERT INTO products (name, price, category_id)
SELECT 'Laptop', 1199.00, MIN(id) FROM categories WHERE name='Électronique'
HAVING COUNT(*)>0 AND NOT EXISTS (SELECT 1 FROM products WHERE name='Laptop');
INSERT INTO products (name, price, category_id)
SELECT 'Roman', 19.90, MIN(id) FROM categories WHERE name='Livres'
HAVING COUNT(*)>0 AND NOT EXISTS (SELECT 1 FROM products WHERE name='Roman');
