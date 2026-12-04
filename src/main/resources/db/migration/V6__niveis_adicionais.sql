-- RF14: níveis Responsável e Administrador. "ADMINISTRADOR" tem 13 caracteres, então a coluna cresce.
alter table conexao alter column nivel set data type varchar(20);
