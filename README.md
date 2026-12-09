# SintroReminder
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white) ![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white) ![PHP](https://img.shields.io/badge/PHP-777BB4?style=for-the-badge&logo=php&logoColor=white) ![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white) ![API](https://img.shields.io/badge/API-REST-6C757D?style=for-the-badge&logo=fastapi&logoColor=white)


Aplicación móvil para el seguimiento y recordatorio de la toma del Sintrom.

- [Descripción](#descripción)
- [Objetivos del proyecto](#objetivos-del-proyecto)
- [Funcionalidades principales](#funcionalidades-principales)
- [Alcance y limitaciones](#alcance-y-limitaciones)
- [Tecnologías utilizadas](#tecnologías-utilizadas)
- [Capturas de pantalla](#capturas-de-pantalla)
- [Instalación y ejecución](#instalación-y-ejecución)
- [Autoría](#autoría)



## Descripción
El proyecto consiste en crear una aplicación Android destinada a ayudar a las personas que siguen un tratamiento con acenocumarol, comercializado habitualmente bajo el nombre de Sintrom, y a sus familiares.

Su objetivo principal es facilitar el control, seguimiento y registro de la toma de la medicación, proporcionando una herramienta de apoyo para organizar el tratamiento y favorecer el cumplimiento de las pautas prescritas por los profesionales sanitarios.



## Objetivos del proyecto

El objetivo principal de SintroReminder es facilitar el seguimiento y control de la toma de acenocumarol (Sintrom), proporcionando una herramienta de apoyo para los pacientes y sus familiares en la gestión diaria del tratamiento.

Entre sus objetivos específicos se encuentran:

- Facilitar el registro y seguimiento de las tomas de medicación.
- Ayudar a organizar las dosis y los horarios del tratamiento.
- Mejorar el control de la medicación mediante recordatorios y notificaciones.
- Facilitar la implicación de familiares en el seguimiento del tratamiento.
- Proporcionar información sobre la evolución y el cumplimiento de las tomas.


## Funcionalidades principales

La aplicación incorpora las siguientes funcionalidades:

- **Registro de medicación:** registro diario de las dosis prescritas y de las tomas realizadas.
- **Recordatorios de toma:** avisos mediante alarmas para recordar al usuario cuándo debe tomar la medicación.
- **Notificaciones a familiares:** comunicación del seguimiento de las tomas para facilitar el acompañamiento del paciente.
- **Control de revisiones médicas:** registro de la próxima cita de control y recordatorios mediante notificaciones.
- **Control de existencias:** seguimiento del número de comprimidos disponibles y avisos para anticipar la necesidad de adquirir una nueva caja.
- **Seguimiento médico:** generación de un calendario con el historial de las tomas para facilitar su consulta por parte del personal sanitario.
- **Estadísticas del tratamiento:** visualización de datos sobre el seguimiento, como las tomas realizadas, los días de incumplimiento y la evolución de los valores de INR registrados.


## Alcance y limitaciones

SintroReminder está concebida como una herramienta de apoyo para la organización y el seguimiento del tratamiento con acenocumarol. Su alcance se limita a la gestión de la información introducida por el usuario y a la generación de recordatorios y estadísticas.

La aplicación no contempla las siguientes funcionalidades:

- **Diagnóstico médico:** no realiza diagnósticos ni sustituye las consultas con profesionales sanitarios.
- **Prescripción de medicamentos:** no prescribe medicamentos ni determina, modifica o ajusta las dosis de acenocumarol.
- **Monitorización en tiempo real del INR:** no mide ni obtiene automáticamente los niveles de INR, ya que estos requieren una prueba de análisis de sangre.

La interpretación de los resultados médicos y cualquier decisión relacionada con el tratamiento corresponden exclusivamente a los profesionales sanitarios.

## Tecnologías utilizadas
|Tecnología | Utilización|
|--- | --- |
| Kotlin | Lenguaje principal de desarrollo |
| Android | Plataforma de ejecución |
| Android Studio | Entorno de desarrollo |
| PHP | Desarrollo de la lógica del servidor y gestión de las peticiones. |
| API REST | Comunicación e intercambio de información entre la aplicación móvil y el servidor. |
| MySQL | Sistema gestor de bases de datos para almacenar y consultar la información. |
| JSON | Formato de intercambio de datos entre la aplicación y la API. |
| XML | Definición de interfaces y recursos de diseño de Android, si se utiliza el sistema tradicional de vistas. |


## Capturas de pantalla
Las siguientes imágenes se añadirán para mostrar la interfaz y las principales funcionalidades de la aplicación.

### Pantalla de inicio
Interfaz para seleccionar el tipo de usuario que va a utilizar la aplicación: paciente ou familiar.

<p align="center">
  <img src="assets/img/Pantalla_inicio.png" alt="`Pantalla de incio de la aplicación" width="250">
</p>
<p align="center">
  <em>Figura 1. Pantalla de inicio de la aplicación.</em>
</p>


### Pantalla de medicación
Interfaz donde se muestra, mediante una lista, las fechas de medicación junto con su dosis.

<p align="center">
  <img src="assets/img/Pantalla_medicacion.png" alt="Pantalla de medicaciónn" width="250">
</p>
<p align="center">
  <em>Figura 2. Pantalla de medicación de la aplicación.</em>
</p>

### Pantalla do calendario
Interfaz que muestra en un calendario los días que el usuario tomó o no la dosis desde la fecha de inicio del tratamiento hasta la fecha del control del médico.

<p align="center">
  <img src="assets/img/Pantalla_calendario.png" alt="Pantalla del calendario" width="250">
</p>
<p align="center">
  <em>Figura 3. Pantalla del calendario de la aplicación.</em>
</p>

### Pantalla de alarmas
Interfaz que muestra las alarmas que tiene configuradas el usuario, tanto las activas como las desactivadas y la configuración de cada una de ellas.

<p align="center">
  <img src="assets/img/Pantalla_alarmas.png" alt="Pantalla de alarmas" width="250">
</p>
<p align="center">
  <em>Figura 4. Pantalla de alarmas de la aplicación.</em>
</p>

### Pantalla de estadísticas
Interfaz que muestra un resumen del progreso del usuario.

<p align="center">
  <img src="assets/img/Pantalla_estatisticas.png" alt="Pantalla de estadísticas" width="250">
</p>
<p align="center">
  <em>Figura 5. Pantalla de estadísticas de la aplicación.</em>
</p>


### Pantalla de alarma
Interfaz que muestra la dosis a tomar.

<p align="center">
  <img src="assets/img/Pantalla_alarma.png" alt="Pantalla de recordatorio con la dosis de medicación" width="250">
</p>
<p align="center">
  <em>Figura 6. Pantalla de recordatorio con la dosis de medicación.</em>
</p>



## Instalación y ejecución

- Entorno de desarrollo Android Studio para el desarrollo de la aplicación móvil.
- Dominio para acceder a los servicios de la aplicación.
- Servidor web Apache para alojar y ejecutar la API.
- PHP 7.2 o superior para desarrollar la lógica del servidor y gestionar las peticiones de la API.
- Servidor de base de datos para almacenar y gestionar la información.
- MySQL como sistema gestor de bases de datos (SGBD).


### Configuración del servidor
- Instalar y configurar un servidor web utilizando Apache.
- Configurar PHP y comprobar que la extensión PDO está habilitada para permitir la conexión con la base de datos.
- Copiar los archivos PHP de la API en el directorio correspondiente al dominio configurado en el servidor web.
- Crear la base de datos e importar su estructura mediante el archivo .sql que contiene el modelo de datos de la aplicación.


### Instalación de la aplicación
- **Clonación del repositorio:** clonar el repositorio que contiene el código fuente de la aplicación en una carpeta.
- **Abrir el proyecto en Android Studio:** acceder a la opción File > Open del menú de Android Studio y seleccionar la carpeta del proyecto clonado.
- **Configuración de las dependencias:** comprobar que todas las dependencias están correctamente declaradas en el archivo build.gradle del módulo app y sincronizar el proyecto.
- **Configuración de la base de datos:** editar el archivo ConexionBD.php de la API para establecer la URL del servidor donde está alojada la base de datos, así como las credenciales de acceso correspondientes y editar el archivo Retrofit.kt de la aplicación móvil ubicado en la carpeta baseDatos para establecer la URL del servidor de base de datos.
- **Ejecución de la aplicación:** conectar un dispositivo Android o iniciar un emulador desde Android Studio. A continuación, pulsar el botón Run para compilar e instalar la aplicación.


## Autoría
Proyecto desarrollado como proyecto del ciclo superior de Desarrollo de Aplicaciones Multiplataforma (DAM).

El desarrollo de SintroReminder permitió aplicar y consolidar los conocimientos adquiridos durante la formación, especialmente en las siguientes áreas:

- Programación y desarrollo de aplicaciones mediante Kotlin.
- Desarrollo de aplicaciones móviles para Android.
- Diseño e implementación de interfaces móviles.
- Organización, planificación y desarrollo de proyectos de software.
- Creación de soluciones tecnológicas orientadas a resolver necesidades reales de los usuarios.

Esta experiencia permitió abordar las diferentes fases del desarrollo de una aplicación móvil, desde la definición de sus funcionalidades hasta su implementación y documentación.

<br>

---
Proyecto académico desarrollado con fines formativos. No constituye un dispositivo médico ni sustituye el seguimiento de profesionales sanitarios.