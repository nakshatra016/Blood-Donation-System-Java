-- donors
CREATE TABLE IF NOT EXISTS donors (
  id IDENTITY PRIMARY KEY,
  name VARCHAR(255),
  blood_type VARCHAR(10),
  phone VARCHAR(50),
  email VARCHAR(255),
  latitude DOUBLE,
  longitude DOUBLE,
  donor_type VARCHAR(50),
  available BOOLEAN
);

-- hospitals
CREATE TABLE IF NOT EXISTS hospitals (
  id IDENTITY PRIMARY KEY,
  name VARCHAR(255),
  address VARCHAR(500),
  latitude DOUBLE,
  longitude DOUBLE
);

-- requests
CREATE TABLE IF NOT EXISTS requests (
  id IDENTITY PRIMARY KEY,
  requester_name VARCHAR(255),
  phone VARCHAR(50),
  email VARCHAR(255),
  blood_type VARCHAR(10),
  units INT,
  latitude DOUBLE,
  longitude DOUBLE,
  status VARCHAR(50),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);