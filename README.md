PAI App - README

Descripción:
PAI (Plataforma Académica Integral) es una aplicación Android que permite a los estudiantes registrarse, iniciar sesión y acceder a distintas funcionalidades académicas
para tener una organización en su calendario y horario acádemico durante el ciclo lectivo. 
Durante el desarrollo, se utiliza una API simulada para pruebas, evitando depender de un backend real.

Tecnologías:
- Android Studio con Kotlin y Jetpack Compose
- Hilt para inyección de dependencias
- Retrofit para consumir la API
- Prism para simular la API localmente
- Postman para pruebas de endpoints
- OpenAPI (YAML) para definir la estructura de la API

Apartado de API:
- Revisar archivo api_mock.yaml (carpeta data), ahí se encuentran la estructura del API.
- Instalar Prism en el bash con comando:  npm install -g @stoplight/prism-cli
- Simulación de Prism con comando: prism mock api_mock.yaml (ejecutarlo en la carpeta donde se encuentra api_mock.yaml)
- Por defecto corre el url: http://127.0.0.1:4010
