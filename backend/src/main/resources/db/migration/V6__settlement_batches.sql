CREATE TABLE settlement_batch (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 merchant_id BIGINT NOT NULL,
 client_request_id VARCHAR(64) NOT NULL,
 cutoff_day DATE NOT NULL,
 status VARCHAR(16) NOT NULL,
 total_points BIGINT NOT NULL,
 order_count INT NOT NULL,
 created_by BIGINT NOT NULL,
 confirmed_by BIGINT NULL,
 created_at DATETIME(6) NOT NULL,
 confirmed_at DATETIME(6) NULL,
 CONSTRAINT uk_settlement_request UNIQUE(merchant_id,client_request_id),
 CONSTRAINT fk_settlement_merchant FOREIGN KEY(merchant_id) REFERENCES merchant(id),
 CONSTRAINT fk_settlement_creator FOREIGN KEY(created_by) REFERENCES sys_user(id),
 CONSTRAINT fk_settlement_confirmer FOREIGN KEY(confirmed_by) REFERENCES sys_user(id),
 CONSTRAINT ck_settlement_state CHECK(status IN('DRAFT','CONFIRMED')),
 CONSTRAINT ck_settlement_positive CHECK(total_points>0 AND order_count>0 AND order_count<=500)
);
CREATE INDEX idx_settlement_merchant ON settlement_batch(merchant_id,id);
CREATE TABLE settlement_item (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 batch_id BIGINT NOT NULL,
 order_id BIGINT NOT NULL,
 points BIGINT NOT NULL,
 CONSTRAINT uk_settlement_order UNIQUE(order_id),
 CONSTRAINT fk_item_batch FOREIGN KEY(batch_id) REFERENCES settlement_batch(id),
 CONSTRAINT fk_item_order FOREIGN KEY(order_id) REFERENCES redemption_order(id),
 CONSTRAINT ck_item_points CHECK(points>0)
);
