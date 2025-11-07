# CP-6-Java — Integração de Pagamentos (Banco Tranquilo)

> Projeto de prova: backend Spring Boot que integra RabbitMQ para processamento assíncrono de pagamentos, persistência em Oracle e envio de e-mail de confirmação.

Observação: Este README está em Português. O projeto foi desenvolvido usando o IDE IntelliJ IDEA (Community ou Ultimate).

---

Sumário
- Descrição do projeto
- Arquitetura (diagrama + explicação)
- Tecnologias e dependências
- Estrutura do projeto (arquivos principais)
- Pré-requisitos
- Script Oracle (criar usuário/tabela/sequence/trigger)
- Configurações em `application.properties`
- Como compilar e executar (cmd.exe)
- Testes com Postman (exemplo JSON)
- Como verificar RabbitMQ e e-mails (MailDev)
- Troubleshooting comum
- Informações para enviar ao professor

---

Descrição do projeto

O objetivo deste projeto é implementar um backend (API) em Java com Spring Boot que orquestra transações de compras usando mensageria (RabbitMQ). O fluxo principal é:

- O cliente (Front Web / Mobile) cria uma requisição de compra via endpoint REST.
- A aplicação persiste a transação com status PENDING.
- A aplicação publica uma mensagem na fila `payments.request.queue` para processamento.
- Um componente consumidor (simulando a integração com o "Banco Tranquilo") consome a fila, processa a ordem e publica uma resposta na `payments.response.queue` com status CONFIRMED ou DECLINED.
- Quando a resposta CONFIRMED é processada, o backend atualiza o status no Oracle e envia um e-mail de confirmação ao comprador.

Arquitetura (diagrama)

Coloque a imagem do diagrama na pasta `docs/diagram.png` ou use a imagem fornecida na prova. No README, referencie a imagem assim:

![](docs/diagram.png)

Explicação do diagrama
- Front end / Mobile -> POST /api/payments -> BackEnd API
- O BackEnd grava no banco (Oracle) e publica a mensagem na exchange `payments-exchange` com routing key `payment.request` para a fila `payments.request.queue`.
- O componente de integração (simulado no projeto) consome requests e publica respostas na fila `payments.response.queue`.
- A aplicação consome as respostas, atualiza o banco e envia e-mail de confirmação quando apropriado.

Tecnologias e dependências
- Java 21 (JDK)
- Spring Boot 3.2.x
- Spring Web
- Spring Data JPA
- Spring AMQP (RabbitMQ)
- Spring Boot Starter Mail
- Hibernate (JPA)
- Oracle JDBC (ojdbc11/ojdbc8) — driver configurado no `pom.xml`
- Maven (build)

Estrutura do projeto (principais arquivos)
- `src/main/java/br/com/fiap/Main.java` — aplicação Spring Boot
- `src/main/java/br/com/fiap/config/RabbitConfig.java` — config RabbitMQ (exchange, queues, bindings)
- `src/main/java/br/com/fiap/controller/PaymentController.java` — endpoints REST
- `src/main/java/br/com/fiap/dto/` — DTOs: `PaymentRequest`, `PaymentMessage`, `PaymentResponse`
- `src/main/java/br/com/fiap/entity/PaymentTransaction.java` — entidade JPA (usa SEQUENCE para Oracle)
- `src/main/java/br/com/fiap/repository/PaymentTransactionRepository.java` — repositório JPA
- `src/main/java/br/com/fiap/service/PaymentService.java` — lógica de criação e atualização de pagamentos
- `src/main/java/br/com/fiap/service/EmailService.java` — envio de e-mail
- `src/main/java/br/com/fiap/listener/` — listeners que simulam integração e tratam respostas
- `create_oracle.sql` — script para criar usuário/tabela/sequência/trigger no Oracle
- `postman_sample.json` — coleção de exemplo para Postman
- `src/main/resources/application.properties` — configurações (Oracle, RabbitMQ, Mail)

Pré-requisitos
- JDK 21 (ou compatível com Java 21)
- Maven 3.8+
- Oracle Database (XE ou outro) com acesso TCP/IP
- RabbitMQ (pode ser local ou via Docker)
- (Opcional) Docker + Docker Compose
- (Opcional) MailDev / MailHog para testes de e-mail local

Script Oracle (arquivo: `create_oracle.sql`)

O script já está no repositório `create_oracle.sql`. Ele cria o usuário `tranquilo_user`, a sequência `PAYMENT_SEQ`, a tabela `payment_transaction` e uma trigger para popular o id automaticamente.

Para executar (exemplo usando SQL*Plus):

1) Conecte como SYS/SYSTEM:

```sql
-- exemplo com sqlplus
sqlplus sys/YourSysPassword@localhost:1521/XE as sysdba
START create_oracle.sql
```

2) Depois conecte como `tranquilo_user` para verificar:

```sql
sqlplus tranquilo_user/tranquilo_pass@localhost:1521/XE
SELECT * FROM payment_transaction;
```

Se preferir usar o Oracle SQL Developer, abra o arquivo `create_oracle.sql` e execute no console conectado como SYS.

Configurações em `application.properties` (o que ajustar)

Arquivo: `src/main/resources/application.properties`

Ajuste as linhas abaixo para o seu ambiente Oracle:

```
spring.datasource.url=jdbc:oracle:thin:@localhost:1521:XE
spring.datasource.username=tranquilo_user
spring.datasource.password=tranquilo_pass
spring.datasource.driver-class-name=oracle.jdbc.OracleDriver
spring.jpa.database-platform=org.hibernate.dialect.Oracle12cDialect
```

Se seu Oracle usa SERVICE_NAME em vez de SID, use a URL `jdbc:oracle:thin:@//host:1521/SERVICENAME`.

Configurar RabbitMQ (ajuste se não for localhost):

```
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

Configurar SMTP (para envio de e-mails). Para testes locais com MailDev:

```
spring.mail.host=localhost
spring.mail.port=1025
spring.mail.username=
spring.mail.password=
spring.mail.properties.mail.smtp.auth=false
spring.mail.properties.mail.smtp.starttls.enable=false
```

Como compilar e executar (cmd.exe)

1) Verifique JDK/Maven:

```cmd
java -version
javac -version
mvn -version
```

2) Se `javac` não estiver presente, instale o JDK e configure `JAVA_HOME`. Exemplo (temporário no cmd):

```cmd
set JAVA_HOME=C:\Program Files\Java\jdk-21
set PATH=%JAVA_HOME%\bin;%PATH%
```

3) Build (na pasta do projeto onde está `pom.xml`):

```cmd
cd "C:\Users\Pedro Ladeira\OneDrive\Documentos\fiap 2025\DevOps\CP-6-Java"
mvn -U -DskipTests package
```

4) Rodar a aplicação (modo 1):

```cmd
mvn spring-boot:run
```

Ou (após o package):

```cmd
java -jar target\CP-6-Java-1.0-SNAPSHOT.jar
```

Execução com Docker (opcional)

Se você prefere não instalar Oracle/Rabbit/Mail localmente, pode usar containers. Exemplo para RabbitMQ e MailDev:

```cmd
REM Iniciar RabbitMQ (management)
docker run -d --name rabbit -p 5672:5672 -p 15672:15672 rabbitmq:3-management

REM Iniciar MailDev para capturar e-mails (porta 1080 para UI, 1025 SMTP)
docker run -d --name maildev -p 1080:1080 -p 1025:1025 maildev/maildev
```

Para Oracle em container (opcional), existem imagens do Oracle XE, mas elas podem exigir passos extra. Posso gerar um `docker-compose.yml` com Oracle XE, RabbitMQ e MailDev se quiser — me peça que eu crio.

Testes com Postman

A coleção `postman_sample.json` está no repositório. Exemplo de requisição POST /api/payments (JSON):

```json
{
  "amount": 150.50,
  "cardNumber": "4111111111111111",
  "cardHolder": "Fulano de Tal",
  "expiry": "12/2026",
  "cvv": "123",
  "email": "cliente@example.com"
}
```

Endpoint: `POST http://localhost:8080/api/payments` — retorna `{ "transactionId": "..." }`.
Depois consulte: `GET http://localhost:8080/api/payments/{transactionId}` para ver status (PENDING -> CONFIRMED/DECLINED).

Verificando RabbitMQ

- Acesse o dashboard: http://localhost:15672 (usuário padrão: guest / guest)
- Verifique as filas: `payments.request.queue` e `payments.response.queue` e a exchange `payments-exchange`.

Verificando e-mails (MailDev)

- Se usar MailDev, abra http://localhost:1080 para ver os e-mails enviados.

Troubleshooting comum

- Erro "No compiler is provided in this environment. Perhaps you are running on a JRE rather than a JDK?":
  - Instale JDK e configure `JAVA_HOME`. Verifique `javac -version`.

- Erro "Non-resolvable parent POM" ao rodar o Maven:
  - Certifique-se de ter internet/proxy correto para acessar o Maven Central.
  - No `pom.xml` o parent usa `3.2.6` (Spring Boot) — ajuste se necessário.

- Driver Oracle (ojdbc) não baixado:
  - A dependência `com.oracle.database.jdbc:ojdbc11` geralmente está no Maven Central; se seu ambiente bloquear, baixe o JAR e instale no repositório local com:

```cmd
mvn install:install-file -DgroupId=com.oracle.database.jdbc -DartifactId=ojdbc11 -Dversion=21.9.0.0 -Dpackaging=jar -Dfile=C:\caminho\ojdbc11.jar
```

- Problemas de conexão com Oracle (ORA-xxxxx):
  - Verifique URL JDBC, listener do Oracle e firewall/porta.
  - Para Oracle XE local, URL padrão: `jdbc:oracle:thin:@localhost:1521:XE`.

- Se as filas não aparecerem no RabbitMQ:
  - Verifique se a aplicação está conectando ao RabbitMQ e se `spring.rabbitmq.*` aponta para o host correto.

Informações para enviar ao professor

- Configuração do BD (exemplo para postar ao professor):
  - JDBC URL: `jdbc:oracle:thin:@<host>:1521:XE` (ou `jdbc:oracle:thin:@//<host>:1521/<SERVICE_NAME>`)
  - Username: `tranquilo_user`
  - Password: `tranquilo_pass`
  - Dialect (Hibernate): `org.hibernate.dialect.Oracle12cDialect`

- Proverbio: "Quem ouve, esquece. Quem vê, lembra. Quem faz, aprende." — Provérbio chinês.

Checklist de cobertura dos requisitos (resumido)
- [x] Spring Boot + REST endpoint para criar pagamento
- [x] RabbitMQ com exchange/queues para requisição e resposta
- [x] Simulação de integração com Banco Tranquilo via listener (processamento assincrono)
- [x] Persistência em Oracle (tabela e sequence — script `create_oracle.sql`)
- [x] Envio de e-mail quando pagamento CONFIRMED (configurável via SMTP / MailDev)
- [x] Postman sample (`postman_sample.json`)

Arquivos importantes (localização)
- `pom.xml` — configura dependências
- `create_oracle.sql` — script Oracle
- `postman_sample.json` — coleção Postman
- `src/main/resources/application.properties` — configs

Se quiser que eu:
- gere um `docker-compose.yml` para subir RabbitMQ + MailDev + Oracle XE (opção recomendada para testes automatizados), ou
- crie um `run.bat` com os comandos de verificação/build/run para rodar rapidamente no Windows,

diga qual opção prefere (A: docker-compose ou B: run.bat) que eu implemento e adiciono ao repositório.

---

Desenvolvido com: IntelliJ IDEA (Community / Ultimate) — recomendado para abrir o projeto e rodar como projeto Maven.

Boas práticas e observações finais
- Mantenha as credenciais sensíveis fora do repositório (use `application-local.properties` ou variáveis de ambiente em produção).
- Para ambiente real, remova simulação do listener e implemente integração segura e idempotente com a plataforma de pagamentos.

---

Fim do README.

