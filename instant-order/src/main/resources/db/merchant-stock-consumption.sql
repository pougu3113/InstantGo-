CREATE TABLE IF NOT EXISTS merchant_stock_consumption (
    consumption_key VARCHAR(255) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    consumed_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (consumption_key)
) ENGINE=InnoDB;
