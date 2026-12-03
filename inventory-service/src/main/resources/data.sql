INSERT INTO product (id, name, description, price, stock, version) VALUES
  (1, 'Wireless Mouse', 'Quiet ergonomic mouse for office work', 799, 25, 0),
  (2, 'Mechanical Keyboard', 'Tactile switches, good for programmers', 3499, 10, 0),
  (3, 'Noise Cancelling Headphones', 'Over-ear, useful for calls and focus', 5999, 5, 0)
ON CONFLICT (id) DO NOTHING;
