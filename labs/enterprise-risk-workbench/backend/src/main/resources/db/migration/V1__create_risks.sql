CREATE TABLE risks (
  tenant_id varchar(24) NOT NULL CHECK (tenant_id IN ('alpha', 'beta')),
  id uuid NOT NULL,
  title varchar(120) NOT NULL CHECK (length(trim(title)) > 0),
  severity varchar(12) NOT NULL CHECK (severity IN ('LOW','MEDIUM','HIGH')),
  status varchar(12) NOT NULL CHECK (status IN ('OPEN','MITIGATED')),
  PRIMARY KEY (tenant_id, id)
);
INSERT INTO risks (tenant_id, id, title, severity, status) VALUES
('alpha','00000000-0000-4000-8000-000000000001','Synthetic ventilation review','HIGH','OPEN'),
('alpha','00000000-0000-4000-8000-000000000002','Synthetic training follow-up','MEDIUM','MITIGATED'),
('beta','00000000-0000-4000-8000-000000000001','Synthetic equipment inspection','LOW','OPEN');
