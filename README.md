# Cloud Shop — multi-cloud e-commerce demo

A small online shop (categories, products, cart, orders, admin product management) deployed on
**Azure + AWS**, with sign-in through **Microsoft Entra ID** and analytics through **Google Analytics 4**.
Built for the Cloud Computing course project. The grade is about the cloud architecture, so the
app is intentionally small.

> Status: work in progress. Sections marked _TODO_ are filled in as the infrastructure is built.

## Architecture

_TODO: diagram (docs/img/architecture.png)_

| Component | Cloud / service | Why |
|---|---|---|
| Web front end (Angular) | Azure Static Web Apps (Free) | Static hosting with CDN at no cost |
| API (Spring Boot, Java 17) | Azure Container Apps (Consumption) | Runs the container, scales to zero |
| Database | Azure Database for MySQL Flexible Server (B1ms) | App already uses MySQL/JPA |
| Secrets | Azure Key Vault | DB password etc.; read by the API's managed identity |
| Authentication | Microsoft Entra ID | API validates the bearer token; `Admin` app role |
| Product images | AWS S3 (private bucket) | Browser uploads via a presigned URL issued by the API |
| Event-driven function | AWS Lambda (S3 `ObjectCreated` trigger) | Creates thumbnails after upload |
| Analytics | Google Analytics 4 | Custom events `add_to_cart`, `purchase_complete` |
| Container image | GitHub Container Registry | Free (Azure Container Registry is not) |
| Infrastructure as code | Terraform, one stack per cloud, remote state in Azure Storage | |
| CI/CD | GitHub Actions with OIDC to Azure and AWS | No long-lived cloud keys |

## Repository layout

```
backend/    Spring Boot API (see docs/api.md for the endpoints)
frontend/   Angular app
infra/      Terraform: azure/ and aws/ stacks, bootstrap/ script for the state storage
functions/  AWS Lambda source                      (TODO)
.github/    GitHub Actions workflows               (TODO)
docs/       API contract, decisions, plan, presentation notes (Turkish)
```

## Run locally

Backend (in-memory H2 database; sign-in needs the Entra values below):

```bash
cd backend
ENTRA_TENANT_ID=<tenant-id> ENTRA_API_CLIENT_ID=<client-id> ./mvnw spring-boot:run
```

Tests (no cloud needed; tokens are simulated):

```bash
cd backend && ./mvnw test
```

Front end:

```bash
cd frontend && npm install && npx ng serve
```

## Deploy

_TODO_

## Resources created by hand

| Resource | How | Why not Terraform |
|---|---|---|
| Resource group `rg-cloudshop-tfstate` + storage account `stcloudshoptf03737` (container `tfstate`) | `infra/bootstrap/state-storage.sh` | Holds the Terraform state itself; Terraform cannot store its state in a resource it has not created yet. Shared keys disabled, Entra auth only, versioning + soft delete. |
| Budget alerts (Azure, AWS) | Portal | Required before any resource is created. |
| AWS IAM user `cloud-shop-admin` (console + MFA, no access keys) | Console | Used only for local `aws login`; CI uses an OIDC role instead. |

## Cost

_TODO: estimate table and a screenshot of the real cost._

## Demo video

_TODO: link_

## Contribution

Single-member project: Feyiz Ali Bozkurt — all parts.

## Origin of the code

The front end and the data model come from my own second-year project
(`E-Commerce-Website`). For this course it was reduced to the core shop features and the
back end was rewritten; see `docs/decisions.md`.
