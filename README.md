# 🧱 Maven Plugin – Scaffold Clean Architecture

![Maven](https://img.shields.io/badge/Maven-3.x-blue)
![Java](https://img.shields.io/badge/Java-17+-orange)
![Status](https://img.shields.io/badge/Status-Active-success)
![Architecture](https://img.shields.io/badge/Architecture-Clean-lightgrey)

Este repositorio contiene el **plugin Maven oficial de GFT** para la generación automática de proyectos basados en **Clean Architecture**, siguiendo buenas prácticas, convenciones y estructura estándar.

---

## 📌 ¿Qué hace este plugin?

✔ Genera la estructura base de proyectos Clean Architecture  
✔ Crea casos de uso, driven adapters, modelos de dominio y entry points  
✔ Reduce código repetitivo  
✔ Asegura consistencia entre equipos

---

## 📚 Documentación

La documentación está organizada dentro de la carpeta `doc/`:

### 🚀 Guías principales
- 🏁 [Primeros pasos](doc/getting-started.md)

### 🧩 Tasks disponibles
- 🏗️ [Generar proyecto base](doc/tasks/generate-project.md)
- 🚪 [Generar entry point](doc/tasks/generate-entry-point.md)
- 🔁 [Generar caso de uso](doc/tasks/generate-use-case.md)
- 🔌 [Generar driven adapter](doc/tasks/generate-driven-adapter.md)
- 🧠 [Generar modelo de dominio](doc/tasks/generate-domain-model.md)

---

## ⚙️ Requisitos

- Java 17 o superior
- Maven 3.x
- Conocimiento básico de Clean Architecture

---

## 🤝 Cómo contribuir

¡Las contribuciones son bienvenidas! 🙌

1. Revisa la documentación correspondiente en `doc/`.
2. Propón mejoras o correcciones mediante un **Pull Request**.
3. Mantén los ejemplos alineados con la lógica actual de los **Mojos**.
4. Antes de subir cambios, ejecuta:

```bash
mvn verify
