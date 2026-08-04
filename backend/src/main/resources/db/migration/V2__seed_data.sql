-- Colombo Fort to Badulla stations (approximate cumulative km)
INSERT INTO stations (code, name, sequence_order, distance_km) VALUES
('CMB', 'Colombo Fort', 1, 0),
('MDN', 'Maradana', 2, 4),
('RGM', 'Ragama', 3, 12),
('PLG', 'Polgahawela', 4, 72),
('PDJ', 'Peradeniya Junction', 5, 118),
('KDY', 'Kandy', 6, 124),
('NWP', 'Nawalapitiya', 7, 152),
('HTN', 'Hatton', 8, 178),
('NNO', 'Nanu Oya', 9, 208),
('PTP', 'Pattipola', 10, 224),
('ELA', 'Ella', 11, 272),
('BDL', 'Badulla', 12, 292);

-- 8 coaches: first 3 reserved (52 seats each), remaining 5 unreserved (no seat inventory)
INSERT INTO coaches (coach_number, type, seat_count) VALUES
(1, 'RESERVED', 52),
(2, 'RESERVED', 52),
(3, 'RESERVED', 52),
(4, 'UNRESERVED', 0),
(5, 'UNRESERVED', 0),
(6, 'UNRESERVED', 0),
(7, 'UNRESERVED', 0),
(8, 'UNRESERVED', 0);

-- Reserved coach seats
INSERT INTO seats (coach_id, seat_number)
SELECT c.id, s.seat_num
FROM coaches c
CROSS JOIN generate_series(1, 52) AS s(seat_num)
WHERE c.type = 'RESERVED';
