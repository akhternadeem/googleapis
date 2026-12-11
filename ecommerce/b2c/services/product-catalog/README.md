# Product Catalog Service

A generic B2C product catalog REST service built with Java 21 and Spring Boot. The application is independently buildable and deployable; the local database uses PostgreSQL, and custom product attributes are stored as JSONB so business-specific fields do not require schema changes.

## Features

- Product create, retrieve, replace, delete, and paginated search
- SKU uniqueness, price/currency validation, and draft/active/archived lifecycle
- Search by text, category, brand, and status
- Extensible JSON attributes and image URL list
- PostgreSQL schema managed by Flyway; health probes for Cloud Run

## Run locally

With Docker Compose:

```sh
docker compose up --build
```

Or run PostgreSQL separately, then start the application:

```sh
mvn spring-boot:run
```

The local defaults expect PostgreSQL at `localhost:5432`, database `product_catalog`, and user/password `catalog`. Override `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` for another database. Run tests with `mvn test`.

## REST API

Base path: `/api/v1/products`

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/api/v1/products` | Create a product; returns `201` and a `Location` header |
| `GET` | `/api/v1/products/{id}` | Retrieve a product |
| `GET` | `/api/v1/products` | Search and paginate products |
| `PUT` | `/api/v1/products/{id}` | Replace a product |
| `DELETE` | `/api/v1/products/{id}` | Delete a product |

Search parameters: `q`, `category`, `brand`, `status`, `page`, `size`, and `sort`. Page size is capped at 100. If omitted, status is not filtered. New products default to `DRAFT`.

Example:

```sh
curl -X POST http://localhost:8080/api/v1/products \
  -H 'Content-Type: application/json' \
  -d '{
    "sku": "shirt-001",
    "name": "Cotton Shirt",
    "description": "Everyday cotton shirt",
    "brand": "Example",
    "category": "Apparel",
    "price": 29.99,
    "currency": "USD",
    "status": "ACTIVE",
    "attributes": {"size": "M", "material": "cotton"},
    "imageUrls": ["https://cdn.example.com/shirt.jpg"]
  }'

curl 'http://localhost:8080/api/v1/products?q=shirt&category=Apparel&status=ACTIVE&page=0&size=20'
```

Validation errors and duplicate SKUs return `400` and `409` problem responses. Missing products return `404`. Health is available at `/actuator/health`.

## Deploy to Google Cloud Run

Build and push the container to Artifact Registry, then deploy it to Cloud Run with a PostgreSQL database reachable from the service (for example Cloud SQL with the appropriate network/connectivity configuration):

```sh
gcloud builds submit --tag REGION-docker.pkg.dev/PROJECT/REPOSITORY/product-catalog
gcloud run deploy product-catalog \
  --image REGION-docker.pkg.dev/PROJECT/REPOSITORY/product-catalog \
  --region REGION \
  --vpc-connector VPC_CONNECTOR \
  --set-env-vars SPRING_DATASOURCE_URL=jdbc:postgresql://DB_HOST:5432/product_catalog,SPRING_DATASOURCE_USERNAME=catalog \
  --set-secrets SPRING_DATASOURCE_PASSWORD=product-catalog-db-password:latest
```

Configure the Serverless VPC Access connector, database networking, TLS, and secret access for the deployment. This starter does not implement application-level authentication or authorization: do not expose catalog write operations directly to the public internet. Put the service behind an authenticated API gateway or add the business's identity and role model before production. Restrict actuator exposure if operational endpoints should not be public.

## Customization

Add business-specific product fields to the `attributes` object without changing the database schema. Promote fields to typed columns and add a Flyway migration when they need validation, indexing, or first-class query support. Categories are stored as a string to keep the catalog broadly portable; a business needing category hierarchy can introduce a category resource and reference it from products.
