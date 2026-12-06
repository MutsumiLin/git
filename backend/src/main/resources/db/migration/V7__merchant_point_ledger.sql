CREATE TABLE merchant_point_account (
 merchant_id BIGINT PRIMARY KEY,
 balance BIGINT NOT NULL DEFAULT 0,
 updated_at DATETIME(6) NOT NULL,
 CONSTRAINT fk_merchant_account FOREIGN KEY(merchant_id) REFERENCES merchant(id),
 CONSTRAINT ck_merchant_point_balance CHECK(balance>=0)
);
CREATE TABLE merchant_point_ledger (
 batch_id BIGINT PRIMARY KEY,
 merchant_id BIGINT NOT NULL,
 delta BIGINT NOT NULL,
 balance_after BIGINT NOT NULL,
 created_at DATETIME(6) NOT NULL,
 CONSTRAINT fk_merchant_entry_batch FOREIGN KEY(batch_id) REFERENCES settlement_batch(id),
 CONSTRAINT fk_merchant_entry_owner FOREIGN KEY(merchant_id) REFERENCES merchant(id),
 CONSTRAINT ck_merchant_entry CHECK(delta>0 AND balance_after>=0)
);
CREATE INDEX idx_merchant_ledger ON merchant_point_ledger(merchant_id,created_at,batch_id);
