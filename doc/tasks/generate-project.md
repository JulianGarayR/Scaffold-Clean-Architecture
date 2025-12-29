# 🏗️ Tarea: Generar proyecto base

## 📝 Descripción

Ejecuta el goal `clean-arch:generate` para crear un **proyecto Java** basado en **Clean Architecture**.

---

## ⚙️ Cómo ejecutarlo

Ejecuta desde la raíz del proyecto:

```bash
mvn clean-arch:generate \
  -Dname=Demo \
  -Dpackage=com.gft.demo \
  -DjavaVersion=21 \
  -DoutputDirectory=C:\Users\gft\Workspace\Demo
```

---

## 🔧 Parámetros

| Nombre | Tipo | Por defecto | Descripción | Requerido |
|--------|------|-------------|-------------|-----------|
| `-Dname` | string | — | Nombre del proyecto y carpeta que se creará. | Sí |
| `-Dpackage` | string | — | Paquete base (ej.: `com.gft.demo`). | Sí |
| `-DjavaVersion` | string | — | Java 11, 17 o 21. | No |
| `-DoutputDirectory` | string | `${session.executionRootDirectory}` | Carpeta donde se generará el proyecto. | No |

---

## 📁 Resultado esperado

- Estructura de proyecto generada con `src/main/java`, `src/test/java`, `pom.xml`, `application.yml` y las plantillas iniciales.
- `pom.xml` configurado con dependencias y Java version según parámetro.
- README inicial con instrucciones básicas.

---

## ✅ Recomendaciones

1. Revisa y ajusta `pom.xml` según la política de versiones de tu organización.
2. Inicializa un repositorio Git y sube el proyecto a la plataforma de tu equipo.
3. Ejecuta `mvn clean install` para comprobar que el proyecto compila correctamente.
