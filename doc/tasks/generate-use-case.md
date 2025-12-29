# 🧩 Tarea: Generar caso de uso

## 📝 Descripción

Ejecuta el goal `clean-arch:add-use-case` para crear **clases de caso de uso** dentro de la capa de **dominio**, siguiendo la estructura y convenciones de **Clean Architecture**.

Este task genera automáticamente la carpeta y la clase base del caso de uso, lista para inyección de dependencias y extensión de lógica de negocio.

---

## ⚙️ Parámetros principales

| Parámetro | Obligatorio | Descripción |
|----------|-------------|-------------|
| `-DuseCaseName` | Sí | Nombre del caso de uso |

---

## ▶️ Ejemplo de uso

```bash
mvn clean-arch:add-use-case \
  -DuseCaseName=CreatePolicy
```

---

## 📁 Resultado esperado

- 📂 Carpeta:
  ```
  src/main/java/<package>/domain/usecase/<useCaseNameLower>/
  ```

- 📄 Clase principal del caso de uso:
    - Anotada con `@RequiredArgsConstructor`
    - Lista para inyección de dependencias
    - Enfocada en lógica de negocio pura (sin infraestructura)

---

## ✅ Buenas prácticas

1. 🧠 Usa nombres claros y en singular:
    - `CreatePolicy`
    - `UpdateAccount`
    - `CalculateRisk`
2. 🧪 Agrega pruebas unitarias para cada caso de uso generado.
3. 📦 Mantén el caso de uso libre de dependencias de infraestructura.
4. 🔁 Si modificaste el plugin localmente, ejecuta:
   ```bash
   mvn clean install
   ```
   antes de usar el goal.

---

✨ Este task acelera la creación de la capa de dominio y promueve una arquitectura limpia, mantenible y testeable.
