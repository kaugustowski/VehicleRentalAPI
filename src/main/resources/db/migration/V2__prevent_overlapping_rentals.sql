-- The service checks overlaps, but check-then-insert is racy. Let the database enforce it too.
-- Rentals are inclusive on both ends, so [start_date, end_date] ranges must not intersect per vehicle.
-- Note: this fails if an existing database already contains overlapping rentals; fix that data first.
CREATE EXTENSION IF NOT EXISTS btree_gist;

ALTER TABLE rental
    ADD CONSTRAINT rental_no_overlap
    EXCLUDE USING gist (vehicle_id WITH =, daterange(start_date, end_date, '[]') WITH &&);
