# 📘 Tarea: Agregar driven adapter

## 📝 Descripción

Genera un driven adapter para el proyecto existente. Actualmente el plugin soporta dos tipos principales:

- `mongodb`: driven adapter imperativo con Spring Data MongoDB.
- `s3`: driven adapter para interacción con Amazon S3 (AWS SDK).

La tarea crea las clases, configuraciones y artefactos necesarios bajo `infrastructure/adapter/<type>` y actualiza `pom.xml` y `application.yml` según el tipo seleccionado.

---

## ⚙️ Cómo ejecutarlo

Ejecuta desde la raíz del proyecto indicando el tipo de adapter y el nombre del dominio/adapter:

```bash
# MongoDB
mvn clean-arch:add-driven-adapter \
  -DadapterType=mongodb \
  -DadapterName=Account

# S3
mvn clean-arch:add-driven-adapter \
  -DadapterType=s3 \
  -DadapterName=Report
```

---

## 🔧 Parámetros

| Nombre | Tipo | Por defecto | Descripción | Requerido |
|--------|------|-------------|-------------|-----------|
| `-DadapterType` | string | — | Tipo de adapter a generar (`mongodb` o `s3`). | Sí |
| `-DadapterName` | string | — | Nombre del modelo de dominio o responsabilidad para el adapter (ej.: `Account`, `Report`). | Sí |
---

## 🧭 Tipos disponibles

| Tipo     | Descripción                                 |
|----------|---------------------------------------------|
| `mongodb`| Driven adapter imperativo usando Spring Data MongoDB (`MongoRepository`). |
| `s3`     | Adapter para operaciones sobre S3 usando AWS SDK (config, properties, operaciones). |

---

## ▶️ Ejemplos por tipo

### MongoDB

**Qué genera**

- Paquetes en `infrastructure/adapter/mongodb` organizados en `adapter`, `repository`, `document`, `config`, `helper`.
- Documento (`<Name>Document`), interfaz de repositorio `(<Name>MongoRepository)` y adapter `(<Name>RepositoryAdapter)`.
- Configuración en `config/ObjectMapperConfig` para mapeo con Jackson (no implica reactive stacks).
- Dependencias en `pom.xml`: `spring-boot-starter-data-mongodb` si faltaba.
- Bloque en `application.yml` con `spring.data.mongodb.uri`.

**Ejemplo de ejecución**

```bash
mvn clean-arch:add-driven-adapter \
  -DadapterType=mongodb \
  -DadapterName=Account
```

**Configuración generada (ejemplo)**

```yaml
spring:
  data:
    mongodb:
      uri: "mongodb://localhost:27017/test"
```

---

### S3

**Qué genera**

- Paquetes en `infrastructure/adapter/s3` organizados en `adapter`, `config`, `helper`/`operations`.
- Clases: `<Name>S3Adapter`, `S3Config`, `S3Operations`, y modelos de configuración `S3ConnectionProperties`.
- Añade dependencias AWS (por ejemplo `software.amazon.awssdk:s3`) y, si procede, inyecta el AWS BOM en `dependencyManagement`.
- Bloque en `application.yml` con propiedades de conexión (`bucketName`, `region`, `endpoint`, `access-key`, `secret-key`).

**Ejemplo de ejecución**

```bash
mvn clean-arch:add-driven-adapter \
  -DadapterType=s3 \
  -DadapterName=Report
```

**Configuración generada (ejemplo)**

```yaml
adapters:
  aws:
    s3:
      bucketName: "test-bucket"
      region: "us-east-1"
      endpoint: "http://localhost:4566"
      access-key: "test"
      secret-key: "test"
```

---

## 📁 Resultado esperado

- Para `mongodb`:
  - Código generado en `src/main/java/<package>/infrastructure/adapter/mongodb/` con subpaquetes `adapter`, `repository`, `document`, `config` y `helper`.
  - Interfaz de repositorio que extiende `MongoRepository` (enfoque imperativo) y clases de documento listas para mapear el modelo de dominio.
  - `application.yml` actualizado con `spring.data.mongodb.uri` si no existía.
  - `pom.xml` actualizado con `spring-boot-starter-data-mongodb` si hacía falta.

- Para `s3`:
  - Código generado en `src/main/java/<package>/infrastructure/adapter/s3/` con clases `S3Adapter`, `S3Config`, `S3Operations` y modelos de properties.
  - `application.yml` actualizado con propiedades de S3.
  - `pom.xml` actualizado con la dependencia `software.amazon.awssdk:s3` y, cuando se aplica, se añade o actualiza el AWS BOM en `dependencyManagement`.

---

## ✅ Recomendaciones

1. Para `mongodb`: ajusta el nombre de la colección (`adapterCollectionName`) y los campos del documento para mapear correctamente el modelo de dominio.
2. Para `s3`: revisa las credenciales y, en entornos locales, usa LocalStack o un endpoint mock; no dejes credenciales en texto plano en el repositorio.
3. Revisa `pom.xml` después de la inyección de dependencias para evitar duplicados o versiones incompatibles.
4. Añade pruebas unitarias e integración para las operaciones críticas del adapter.
5. Si generas cambios locales del plugin, ejecuta `mvn clean install` antes de usar el goal.