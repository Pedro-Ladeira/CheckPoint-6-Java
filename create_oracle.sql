-- create_oracle.sql
-- Script para criar o usuário, sequência e tabela necessárias pelo projeto (Oracle)

-- Conecte como um usuário com privilégios (SYS / SYSTEM) e execute:
-- Exemplo: sqlplus sys/YourSysPassword@localhost:1521/XE as sysdba

-- 1) Cria usuário e dá privilégios mínimos
BEGIN
  EXECUTE IMMEDIATE 'CREATE USER tranquilo_user IDENTIFIED BY tranquilo_pass';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE = -01920 THEN NULL; ELSE RAISE; END IF; -- usuário já existe
END;
/

BEGIN
  EXECUTE IMMEDIATE 'GRANT CREATE SESSION TO tranquilo_user';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
  EXECUTE IMMEDIATE 'GRANT CREATE TABLE TO tranquilo_user';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
  EXECUTE IMMEDIATE 'GRANT CREATE SEQUENCE TO tranquilo_user';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
  EXECUTE IMMEDIATE 'GRANT UNLIMITED TABLESPACE TO tranquilo_user';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
-- 2) Cria sequência (usada pela JPA SequenceGenerator)
-- Verifica se já existe; se não, cria
DECLARE
  cnt NUMBER := 0;
BEGIN
  SELECT COUNT(*) INTO cnt FROM user_sequences WHERE sequence_name = 'PAYMENT_SEQ';
  IF cnt = 0 THEN
    EXECUTE IMMEDIATE 'CREATE SEQUENCE PAYMENT_SEQ START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE';
  END IF;
END;
/
-- 3) Cria tabela payment_transaction caso não exista
BEGIN
  EXECUTE IMMEDIATE 'CREATE TABLE payment_transaction (
    id NUMBER PRIMARY KEY,
    transaction_id VARCHAR2(100) UNIQUE NOT NULL,
    amount NUMBER(15,2) NOT NULL,
    email VARCHAR2(255) NOT NULL,
    status VARCHAR2(50) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE
  )';
EXCEPTION
  WHEN OTHERS THEN
    IF SQLCODE = -955 THEN NULL; ELSE RAISE; END IF; -- ORA-00955: name is already used by an existing object
END;
/
-- 4) Cria um trigger para usar a sequência e popular o id automaticamente (compatível com GenerationType.SEQUENCE)
BEGIN
  EXECUTE IMMEDIATE 'CREATE OR REPLACE TRIGGER trg_pay_trans_id
  BEFORE INSERT ON payment_transaction
  FOR EACH ROW
  WHEN (new.id IS NULL)
  BEGIN
    SELECT PAYMENT_SEQ.NEXTVAL INTO :new.id FROM dual;
  END;';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE = -4080 OR SQLCODE = -955 THEN NULL; ELSE RAISE; END IF; -- ignora se trigger já existe
END;
/
-- 5) Index adicional (transaction_id já único):
BEGIN
  EXECUTE IMMEDIATE 'CREATE UNIQUE INDEX idx_payment_transaction_txid ON payment_transaction(transaction_id)';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE = -955 THEN NULL; ELSE RAISE; END IF;
END;
/
-- 6) Teste de inserção (opcional) - execute após conectar como tranquilo_user
--
-- CONNECT tranquilo_user/tranquilo_pass@localhost:1521/XE
-- INSERT INTO payment_transaction (transaction_id, amount, email, status, created_at) VALUES ('test-tx-1', 10.00, 'teste@example.com', 'PENDING', SYSTIMESTAMP);
-- SELECT * FROM payment_transaction;

-- FIM do script

