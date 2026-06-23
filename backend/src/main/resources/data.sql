INSERT IGNORE INTO finished_good (id, sku, name, available_stock, reorder_threshold, low_stock_flag)
VALUES
  (1, 'FG-CHAIR-001', 'Ergo Chair', 120, 25, false),
  (2, 'FG-DESK-002', 'Standing Desk', 55, 15, false),
  (3, 'FG-LAMP-003', 'Task Lamp', 30, 20, false),
  (4, 'FG-FAN-004', 'Stand Fan',40, 15, false);
