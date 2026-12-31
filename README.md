# Clínica Integrada

API em Java 25 com Spring Boot e PostgreSQL. O Flyway cria o schema na primeira inicialização.

## Pré-requisitos

- JDK 25
- Maven 3.9 ou superior
- Docker Desktop com o Docker Engine iniciado

## Executar

No terminal, a partir da pasta que contém este README e `pom.xml`:

```powershell
docker compose up -d postgres
mvn spring-boot:run
```

A aplicação inicia em `http://localhost:8080`. O banco usa os valores locais abaixo por padrão:

| Variável | Padrão |
| --- | --- |
| `CLINICA_DB_URL` | `jdbc:postgresql://localhost:5432/clinica_integrada` |
| `CLINICA_DB_NAME` | `clinica_integrada` |
| `CLINICA_DB_USERNAME` | `clinica_app` |
| `CLINICA_DB_PASSWORD` | `clinica_dev` |
| `CLINICA_DB_PORT` | `5432` |

As variáveis `CLINICA_DB_*` podem ser definidas no ambiente para personalizar a conexão. Exemplo no PowerShell:

```powershell
$env:CLINICA_DB_PASSWORD = "uma-senha-local"
docker compose up -d postgres
mvn spring-boot:run
```

Para parar o banco, execute `docker compose down`. Os dados ficam em um volume Docker; `docker compose down -v` também apaga esse volume.

## IntelliJ IDEA

Importe esta pasta como projeto Maven, selecione um JDK 25 e aguarde a sincronização das dependências. Suba o banco com `docker compose up -d postgres` e execute `ClinicaIntegradaApplication`.
