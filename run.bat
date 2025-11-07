@echo off
REM Run checks, build and run the Spring Boot app (Windows cmd)

echo ===== Verificando Java e Maven =====
java -version
if %errorlevel% neq 0 echo Java nao encontrado. Configure JAVA_HOME e PATH.& goto end
javac -version
if %errorlevel% neq 0 echo javac nao encontrado. Instale JDK e configure JAVA_HOME.& goto end
mvn -version
if %errorlevel% neq 0 echo Maven nao encontrado. Instale o Maven e adicione ao PATH.& goto end

echo ===== Build do projeto =====
mvn -U -DskipTests package
if %errorlevel% neq 0 echo Build falhou. Verifique a saida acima.& goto end

echo ===== Rodando aplicacao =====
java -jar target\CP-6-Java-1.0-SNAPSHOT.jar

:end
echo ===== FIM =====
pause
