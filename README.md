# BiblioTech — Sistema de Gerenciamento de Biblioteca

Aplicação Java Web (JSP + Servlets + MySQL) em arquitetura **MVC**, empacotada como `.war` com Maven e executada no **Apache Tomcat 9**.

## Tecnologias

- Java 17+ (compilado com `maven.compiler.release=17`)
- Servlets / JSP (namespace `javax.servlet` → Tomcat 9)
- JSTL 1.2
- MySQL 8 (driver `mysql-connector-j`)
- Maven (empacotamento `.war`)

## Estrutura (padrão Maven)

```
src/main/java/com/biblioteca/
  model/        Usuario, Livro, Emprestimo, Bibliotecario
  dao/          UsuarioDAO, LivroDAO, EmprestimoDAO, BibliotecarioDAO
  controller/   UsuarioServlet, LivroServlet, EmprestimoServlet,
                LoginServlet, LogoutServlet, AuthFilter
  util/         ConnectionFactory
src/main/webapp/
  WEB-INF/web.xml
  css/estilo.css
  views/*.jsp   telas (lista, form, relatorio, etc.)
  index.jsp     home
  login.jsp     tela de login
database/
  schema.sql    criacao do banco + seed do operador admin
```

## Funcionalidades

- **Usuários:** cadastro, busca por nome, edição, listagem, empréstimos por usuário
- **Livros:** cadastro, busca (título/autor/categoria), edição, disponibilidade
- **Empréstimos:** registrar, devolver, renovar, listar ativos/atrasados (com transação no estoque)
- **Login/autenticação:** sessão + filtro (`AuthFilter`), senha em hash SHA-256
- **Relatórios:** empréstimos por período

## Como executar

### 1. Banco de dados
```bash
mysql -u root -p < database/schema.sql
```
Credenciais de conexão em `src/main/java/com/biblioteca/util/ConnectionFactory.java`
(usuário `root`, senha `caroline` — ajuste se necessário).

### 2. Build do .war
```bash
mvn clean package
```
Gera `target/biblioteca.war`.

### 3. Deploy no Tomcat 9
Copie o `.war` para `TOMCAT/webapps/` e inicie o Tomcat.

### 4. Acessar
http://localhost:8080/biblioteca/

**Login padrão:** `admin` / `admin123`

---

## ⚠️ Importante: nome de usuário do Windows com acento

Se o usuário do Windows tiver **acento** no nome (ex.: `C:\Users\USUÁRIO`), o Tomcat
falha ao iniciar o conector HTTP com:

```
java.io.IOException: Unable to establish loopback connection
Caused by: java.net.SocketException: Invalid argument: connect
    at sun.nio.ch.UnixDomainSockets.connect0
```

**Causa:** o JDK (17+) cria o socket AF_UNIX do seletor NIO dentro da pasta temp,
e o acento no caminho quebra o socket.

**Solução:** apontar esse socket para um caminho sem acento. Já existe um
`bin/setenv.bat` no Tomcat deste projeto com:
```bat
set "CATALINA_OPTS=%CATALINA_OPTS% -Djdk.net.unixdomain.tmpdir=C:\Temp"
```
(crie a pasta `C:\Temp` antes de iniciar). Em outros ambientes/IDE, passe a mesma
opção `-Djdk.net.unixdomain.tmpdir=C:\Temp` na JVM do servidor.
