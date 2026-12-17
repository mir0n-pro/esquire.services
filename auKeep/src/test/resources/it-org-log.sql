-- Minimal schema for the (c) integration test: the org audit-log table + its dedup index.
-- Mirrors db.seed create.log (relaxed data cols + the dedup unique index).
CREATE TABLE IF NOT EXISTS esq_org_log (
  orgl_action          VARCHAR(1)   DEFAULT 'I' NOT NULL,
  orgl_pk              BIGINT       DEFAULT 0 NOT NULL,
  orgl_et_pk           INT          DEFAULT 0 NOT NULL,
  orgl_name            VARCHAR(50),
  orgl_full_name       VARCHAR(150),
  orgl_org_pk          BIGINT,
  orgl_desc            VARCHAR(1024),
  orgl_change_no       BIGINT       NOT NULL,
  orgl_crl_id          VARCHAR(64),
  orgl_req_id          VARCHAR(64),
  orgl_uid             VARCHAR(16),
  orgl_action_ts       TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX esq_org_log_dedup_uk ON esq_org_log (orgl_pk, orgl_change_no);
