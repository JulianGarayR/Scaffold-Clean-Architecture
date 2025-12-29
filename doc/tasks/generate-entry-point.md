# 📘 Tarea: Generar entry point

## 📝 Descripción

Este task genera **entry points de infraestructura** dentro de un proyecto existente, preparando las clases, configuraciones y dependencias necesarias para integrarlos en la **arquitectura limpia**.

---

## ⚙️ Cómo ejecutarlo

El task requiere **dos parámetros obligatorios** para cualquier tipo:

- `-DentryPointType`
- `-DentryPointName`

```bash
mvn clean-arch:add-entry-point \
  -DentryPointType=<tipo> \
  -DentryPointName=<NombreEntryPoint>
```

---

## 🔧 Parámetros

| Nombre | Tipo | Por defecto | Descripción | Requerido |
|--------|------|-------------|-------------|-----------|
| `-DentryPointType` | string | — | Tipo de entry point a generar (ej.: `restmvc`, `kafka`). | Sí |
| `-DentryPointName` | string | — | Nombre del entry point (ej.: `HealthController`, `DemoKafka`). | Sí |

---

## 🧭 Tipos disponibles

| Tipo     | Descripción                                 |
|----------|---------------------------------------------|
| `restmvc`| API REST (Spring Boot Starter WebMVC)       |
| `kafka`  | Kafka Consumer                              |

---

## ▶️ Ejemplos por tipo

### REST MVC

**Qué genera**

- Clases en `infrastructure/entrypoint/controller` nombradas según `entryPointName`.
- Configuración de **CORS**.
- Filtros de cabeceras HTTP.
- Propiedad `cors.allowed-origins` en `application.yml` o `application.properties` (si no existe).

**Ejemplo de ejecución**

```bash
mvn clean-arch:add-entry-point \
  -DentryPointType=restmvc \
  -DentryPointName=HealthController
```

**Configuración generada**

```yaml
cors:
  allowed-origins: http://localhost:4200,http://localhost:8080
```

---

### Kafka Consumer

**Qué genera**

- Clase en `infrastructure/entrypoint/kafka` basada en `entryPointName`.
- Dependencias necesarias si no existen:
    - `spring-kafka`
    - `reactor-kafka`

**Ejemplo de ejecución**

```bash
mvn clean-arch:add-entry-point \
  -DentryPointType=kafka \
  -DentryPointName=DemoKafka
```

**Configuración generada**

```yaml
# Kafka entry point defaults
adapters:
  kafka:
    consumer:
      topic: "demo-topic"
spring:
  kafka:
    consumer:
      bootstrap-servers: "localhost:9092"
      group-id: "demo-group"

```

---

## 📁 Resultado esperado

- Clases y configuraciones generadas en `src/main/java/<package>/infrastructure/entrypoint/...` según el tipo seleccionado.
- Dependencias añadidas al `pom.xml` si eran necesarias.
- Bloques de configuración en `application.yml` o `application.properties` según el entry point.

---

## ✅ Recomendaciones

1. Revisa las dependencias agregadas y evita duplicados en el `pom.xml`.
2. Añade pruebas de integración para entradas críticas (por ejemplo, endpoints de health o consumidores Kafka).
3. Personaliza `cors.allowed-origins` para entornos de desarrollo y producción.