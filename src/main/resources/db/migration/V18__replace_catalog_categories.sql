INSERT INTO categories (slug, name, description, image, active, display_order) VALUES
('wood-soul', 'Wood & Soul', 'Handcrafted wooden art with warmth, texture, and enduring character.', 'assets/images/WOOD & SOUL Wooden Art.png', TRUE, 1),
('wall-whispers', 'Wall Whispers', 'Layered wall art designed to give quiet corners a distinctive voice.', 'assets/images/WALL WHISPERS Wall Art.png', TRUE, 2),
('earth-form', 'Earth & Form', 'Sculptural sand and clay pieces shaped by natural materials.', 'assets/images/EARTH & FORM Sand & Clay Art.png', TRUE, 3),
('artful-prints', 'Artful Prints', 'Expressive posters and prints for thoughtfully collected walls.', 'assets/images/ARTFUL PRINTS Posters.png', TRUE, 4),
('blue-heritage', 'Blue Heritage', 'Jaipur blue pottery inspired by enduring craft traditions.', 'assets/images/BLUE HERITAGE Jaipur Blue Pottery.png', TRUE, 5);

UPDATE categories
SET image = 'assets/images/1.png', display_order = 0
WHERE slug = 'all';

UPDATE products
SET category_id = (SELECT id FROM categories WHERE slug = 'wood-soul')
WHERE category_id IN (SELECT id FROM categories WHERE slug IN ('sculptures'));

UPDATE products
SET category_id = (SELECT id FROM categories WHERE slug = 'wall-whispers')
WHERE category_id IN (SELECT id FROM categories WHERE slug IN ('wall-decor'));

UPDATE products
SET category_id = (SELECT id FROM categories WHERE slug = 'earth-form')
WHERE category_id IN (
  SELECT id FROM categories
  WHERE slug NOT IN ('all', 'wood-soul', 'wall-whispers', 'earth-form', 'artful-prints', 'blue-heritage')
);

DELETE FROM categories
WHERE slug NOT IN ('all', 'wood-soul', 'wall-whispers', 'earth-form', 'artful-prints', 'blue-heritage');
