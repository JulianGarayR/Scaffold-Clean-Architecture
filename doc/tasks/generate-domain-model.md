# 📘 Tarea: Generar modelo de dominio

## 📝 Descripción

Crea las clases de modelo bajo `domain/model/<entidad>` junto con el contrato `gateways/<Entidad>Repository`. Las plantillas incluyen anotaciones de Lombok (`@Getter`, `@Setter`, `@AllArgsConstructor`, `@Builder`) para acelerar la definición del modelo y permitir la copia inmutable mediante `toBuilder`.

Este task facilita la creación de los POJOs de dominio y sus contratos para que los adapters los implementen.

---

## ⚙️ Cómo ejecutarlo

Ejecuta el goal desde la raíz del proyecto usando Maven:

```bash
mvn clean-arch:add-domain-model \
  -DmodelName=<NombreEntidad>
```

---

## 🔧 Parámetros

| Nombre | Tipo | Por defecto | Descripción | Requerido |
|--------|------|-------------|-------------|-----------|
| `-DmodelName` | string | — | Nombre de la entidad en singular (por ejemplo `Account`). | Sí |

---

## 📁 Resultado esperado

- 📂 Carpeta `src/main/java/<packagePath>/domain/model/<modelNameLower>/` con la clase ` <ModelName>.java` generada a partir de Mustache.
- 📄 Subcarpeta `gateways/` con la interfaz `<ModelName>Repository.java` lista para que la implementen los driven adapters.
- 🧩 Las clases incluyen los imports de Lombok y están listas para usarse en la capa de dominio.

---

## ✅ Recomendaciones

1. Usa nombres de entidad en singular y en PascalCase (`Account`, `PolicyHolder`).
2. Implementa el `gateway` en el driven adapter correspondiente (por ejemplo, `mongodb`, `jpa`).
3. Añade pruebas unitarias para la serialización/deserialización si usas mappers entre documento y modelo.