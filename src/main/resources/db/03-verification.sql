USE lab3_db;
SHOW TABLES;
SELECT * FROM categories;
SELECT * FROM products;
SELECT * FROM orders;
SELECT * FROM order_items;
SELECT p.id,p.name,p.price,c.name AS category
FROM products p JOIN categories c ON p.category_id=c.id;
SELECT o.id AS order_id,o.order_date,p.name AS product,oi.quantity
FROM orders o JOIN order_items oi ON oi.order_id=o.id
JOIN products p ON p.id=oi.product_id;
