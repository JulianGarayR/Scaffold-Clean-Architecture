# 🚀 Primeros pasos

Este repositorio contiene un **plugin Maven** de grado empresarial diseñado para automatizar la creación y evolución de microservicios Java bajo los principios de **Clean Architecture**. Su propósito es garantizar que cada proyecto nazca con una estructura robusta, consistente y alineada con los estándares de ingeniería de **GFT**.

A diferencia de un arquetipo estático, este plugin funciona como un **scaffolding dinámico** que permite tanto iniciar proyectos desde cero como evolucionarlos orgánicamente añadiendo componentes específicos en cualquier etapa del desarrollo.

---

## 🧩 Uso del Plugin

Para poder utilizar el plugin de scaffolding existen **dos escenarios principales**: instalarlo localmente desde el repositorio o integrarlo dentro de un proyecto existente.

---

### 📥 Instalación local del Plugin

El plugin **no se consume directamente desde un repositorio remoto**, por lo que primero debe instalarse en el repositorio Maven local.

1. Clona el repositorio del plugin:

```bash
git clone https://github.com/JulianGarayR/Scaffold-Clean-Architecture.git
cd scaffold-clean-architecture
```

2. Compila e instala el plugin en tu repositorio Maven local:

```bash
mvn clean install
```
Una vez completado este paso, el plugin quedará disponible para ser utilizado desde cualquier proyecto Maven en tu entorno local.

### 🧩 Uso en un proyecto existente

Si deseas aplicar el scaffolding sobre un proyecto ya creado, debes declarar el plugin en el pom.xml del proyecto donde se ejecutarán las tareas.

```xml
<plugin>
    <groupId>com.gft</groupId>
    <artifactId>scaffold-clean-architecture</artifactId>
    <version>1.0-SNAPSHOT</version>
    <configuration>
        <projectName>core</projectName>
        <basePackage>com.gft.base</basePackage>
        <architectureType>imperative</architectureType>
        <javaVersion>21</javaVersion>
        <outputDirectory>${project.basedir}</outputDirectory>
    </configuration>
</plugin>
```
Una vez configurado el plugin, podrás ejecutar cualquiera de los tasks disponibles (generate-project, generate-use-case, generate-entry-point, etc.) directamente desde Maven para evolucionar el proyecto de forma controlada y alineada con Clean Architecture.
## 📌 Parámetros de configuración

| Parámetro | Descripción |
|----------|-------------|
| `projectName` | Nombre lógico del proyecto o core |
| `basePackage` | Paquete base raíz para la generación de código |
| `architectureType` | Tipo de arquitectura (`imperative` o `reactive`) |
| `javaVersion` | Versión de Java objetivo |
| `outputDirectory` | Directorio base donde se generarán los artefactos |



---
## 🎯 Objetivos

* ✅ **Estandarización:** Garantizar una estructura de capas (`domain`, `application`, `infrastructure`) uniforme en todos los equipos.
* ⚡ **Agilidad (Time-to-Market):** Eliminar el "boilerplate" inicial y la configuración manual de dependencias y módulos.
* 🧩 **Modularidad Extensible:** Permitir el crecimiento del proyecto mediante la inyección de nuevos componentes sin romper la arquitectura establecida.
* 📦 **Centralización:** Mantener plantillas de código versionadas y probadas en un único punto de control.

---

## 🧱 Capacidades del Plugin

El plugin gestiona el ciclo de vida completo de la solución mediante diversos **Mojos** (tareas) que actúan sobre las diferentes capas:

### 🏗️ [Generar proyecto base](tasks/generate-project.md)


Permite crear el esqueleto completo del proyecto multi-módulo, configurando el `parent POM`, las dependencias core y los límites arquitectónicos recomendados:
* `domain` (Núcleo de negocio)
* `application` (Casos de uso)
* `infrastructure` (Implementaciones técnicas)

### 🛠️ Scaffolding de Componentes
El plugin permite inyectar piezas de software siguiendo el flujo de Clean Architecture:
* **[Domain Models:](tasks/generate-domain-model.md)** Generación de entidades y objetos de valor.
* **[Uses Cases:](tasks/generate-use-case.md)** Creación de lógica de negocio y definiciones de puertos (interfaces).
* **[Entry Points:](tasks/generate-entry-point.md)** Implementación de controladores REST, consumidores Kafka, etc.
* **[Driven Adapters:](tasks/generate-driven-adapter.md)** Conectores para persistencia (JPA, MongoDB) o clientes API externos.

### 🖨️ Motor de Plantillas
Utiliza **Mustache** para renderizar dinámicamente los artefactos, asegurando que cada nuevo componente incluya:
* Código Java boilerplate.
* Configuraciones de propiedades (`application.yml`).
* Pruebas unitarias base.
* Documentación técnica y contratos.

---