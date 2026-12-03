INSERT INTO product (sku, name, unit, min_stock) VALUES ('CSAV-M6-20', 'Hex bolt M6x20', 'pcs', 500);
INSERT INTO product (sku, name, unit, min_stock) VALUES ('ANYA-M6', 'Hex nut M6', 'pcs', 500);
INSERT INTO product (sku, name, unit, min_stock) VALUES ('KABEL-NYM-3X1.5', 'NYM cable 3x1.5', 'm', 100);
INSERT INTO product (sku, name, unit, min_stock) VALUES ('RAKLAP-EUR', 'EUR pallet', 'pcs', 10);

INSERT INTO stock_movement (product_id, quantity, type, created_at, note)
  SELECT id, 1000, 'IN', CURRENT_TIMESTAMP, 'Opening stock' FROM product WHERE sku = 'CSAV-M6-20';
INSERT INTO stock_movement (product_id, quantity, type, created_at, note)
  SELECT id, -650, 'OUT', CURRENT_TIMESTAMP, 'Order #1024' FROM product WHERE sku = 'CSAV-M6-20';
INSERT INTO stock_movement (product_id, quantity, type, created_at, note)
  SELECT id, 2000, 'IN', CURRENT_TIMESTAMP, 'Opening stock' FROM product WHERE sku = 'ANYA-M6';
INSERT INTO stock_movement (product_id, quantity, type, created_at, note)
  SELECT id, 80, 'IN', CURRENT_TIMESTAMP, 'Opening stock' FROM product WHERE sku = 'KABEL-NYM-3X1.5';
