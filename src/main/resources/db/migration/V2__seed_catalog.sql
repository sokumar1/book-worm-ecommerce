-- Sample catalog so the API is usable out of the box.

INSERT INTO categories (id, name, slug) VALUES
    (1, 'Fiction', 'fiction'),
    (2, 'Science Fiction', 'science-fiction'),
    (3, 'Mystery & Thriller', 'mystery-thriller'),
    (4, 'Non-Fiction', 'non-fiction'),
    (5, 'Technology', 'technology');

INSERT INTO authors (id, name) VALUES
    (1, 'Elena Marlowe'),
    (2, 'Rahul Verma'),
    (3, 'Chen Wei'),
    (4, 'Sofia Alvarez'),
    (5, 'Jonas Becker'),
    (6, 'Amara Okafor');

INSERT INTO books (id, title, isbn, description, publisher, published_date, page_count, price, format, language,
                   stock_quantity, cover_image_url, average_rating, rating_count) VALUES
    (1, 'The Last Lighthouse', '9780000000011', 'A keeper, a storm and a secret.', 'Harbor Press',
        DATE '2021-03-10', 352, 14.99, 'PAPERBACK', 'English', 40, NULL, 4.50, 120),
    (2, 'Orbital Drift', '9780000000028', 'First contact goes wrong in low orbit.', 'Nova Books',
        DATE '2022-07-01', 410, 19.99, 'HARDCOVER', 'English', 25, NULL, 4.20, 85),
    (3, 'Quiet Algorithms', '9780000000035', 'Practical software design for humans.', 'Byte & Bound',
        DATE '2023-01-15', 288, 29.50, 'EBOOK', 'English', 999, NULL, 4.70, 240),
    (4, 'Midnight on Baker Row', '9780000000042', 'A detective unravels a city-wide conspiracy.', 'Greyfriars',
        DATE '2020-10-31', 376, 12.49, 'PAPERBACK', 'English', 60, NULL, 4.00, 64),
    (5, 'La Casa del Mar', '9780000000059', 'Una saga familiar frente al océano.', 'Editorial Sol',
        DATE '2019-05-20', 298, 16.00, 'PAPERBACK', 'Spanish', 15, NULL, 4.30, 40),
    (6, 'Atomic Habits for Builders', '9780000000066', 'Small changes, remarkable engineering teams.', 'Byte & Bound',
        DATE '2024-02-05', 240, 24.00, 'HARDCOVER', 'English', 30, NULL, 4.60, 310),
    (7, 'Die Stille Stadt', '9780000000073', 'Ein Krimi aus Berlin.', 'Nordlicht Verlag',
        DATE '2021-11-11', 320, 13.75, 'PAPERBACK', 'German', 12, NULL, 3.90, 22),
    (8, 'Stars Beyond Lagos', '9780000000080', 'Afrofuturist epic across three galaxies.', 'Nova Books',
        DATE '2023-09-09', 452, 21.00, 'EBOOK', 'English', 999, NULL, 4.80, 190),
    (9, 'The Data Gardener', '9780000000097', 'Growing reliable data platforms.', 'Byte & Bound',
        DATE '2025-01-20', 310, 34.99, 'HARDCOVER', 'English', 18, NULL, 4.10, 33),
    (10, 'Fresh Ink', '9780000000103', 'Debut novel of the season.', 'Harbor Press',
        (CURRENT_DATE - 7), 280, 11.99, 'PAPERBACK', 'English', 100, NULL, 0.00, 0);

INSERT INTO book_authors (book_id, author_id) VALUES
    (1, 1), (2, 3), (3, 5), (3, 2), (4, 1), (5, 4), (6, 5), (7, 5), (8, 6), (9, 2), (10, 4);

INSERT INTO book_categories (book_id, category_id) VALUES
    (1, 1), (2, 2), (3, 5), (3, 4), (4, 3), (5, 1), (6, 4), (6, 5), (7, 3), (8, 2), (8, 1), (9, 5), (10, 1);

-- Keep identity sequences ahead of the seeded ids.
SELECT setval(pg_get_serial_sequence('categories', 'id'), (SELECT max(id) FROM categories));
SELECT setval(pg_get_serial_sequence('authors', 'id'), (SELECT max(id) FROM authors));
SELECT setval(pg_get_serial_sequence('books', 'id'), (SELECT max(id) FROM books));
