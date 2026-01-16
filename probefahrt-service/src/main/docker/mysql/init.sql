CREATE TABLE IF NOT EXISTS termin_events (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  request_id VARCHAR(50),
  event_type VARCHAR(50),
  vehicle VARCHAR(50),
  payload_xml TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
