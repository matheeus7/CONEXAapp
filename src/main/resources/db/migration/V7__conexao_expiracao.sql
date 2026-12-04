-- RF16: data de expiração automática de uma Conexão. Nulo significa sem expiração.
alter table conexao add column expira_em timestamp;
create index ix_conexao_expira_em on conexao (expira_em);
