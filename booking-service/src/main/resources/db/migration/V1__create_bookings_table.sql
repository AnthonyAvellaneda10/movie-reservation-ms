CREATE TABLE IF NOT EXISTS bookings (
    id UUID PRIMARY KEY,
    screening_id UUID NOT NULL,
    movie_title VARCHAR(255) NOT NULL,
    customer_id UUID NOT NULL,
    status VARCHAR(50) NOT NULL,
    total_amount NUMERIC(10, 2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);