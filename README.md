# MantenteSano

Aplicación de escritorio hecha en Java y JavaFX con Maven para gestionar clientes y registrar sus evaluaciones.

## Qué hace el sistema

- **Clientes:** permite agregar, buscar y administrar los datos de los clientes.
- **Evaluaciones:** registra y muestra en tabla las evaluaciones asociadas a cada cliente.
- **Base de datos:** guarda y consulta la información usando clases DAO (`ClienteDAO`, `EvaluacionDAO`).

## Tecnologías

- Java (JDK 17+)
- JavaFX (FXML y CSS)
- Maven (`pom.xml`)

## Organización del código

- `src/main/java/cl/duoc/mantentesano/conexion`: conexión a la base de datos.
- `src/main/java/cl/duoc/mantentesano/controller`: controladores de las pantallas (`main-view.fxml` y `formulario-view.fxml`).
- `src/main/java/cl/duoc/mantentesano/dao`: interfaces e implementaciones para consultas a la base de datos.
- `src/main/java/cl/duoc/mantentesano/model`: clases modelo del proyecto.
- `src/main/java/cl/duoc/mantentesano/Launcher.java`: clase principal para arrancar la aplicación.

## Cómo ejecutarlo

1. Clonar el repositorio:
   ```bash
   git clone [https://github.com/angsilvav-coder/MantenteSano.git](https://github.com/angsilvav-coder/MantenteSano.git)