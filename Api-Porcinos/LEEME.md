# API REST - Porcinos (tabla `cerdo`)

1. Ejecutar `database.sql` en MySQL:  mysql -u root -p < database.sql
2. Ajustar usuario/contraseña en api/src/main/resources/application.properties
3. cd api  ->  ./mvnw spring-boot:run   (Windows: mvnw.cmd spring-boot:run)

Endpoints (base http://localhost:8080/api/cerdos):
- GET    /api/cerdos?page=0&size=5
- GET    /api/cerdos/{id}
- POST   /api/cerdos
- PUT    /api/cerdos/{id}
- DELETE /api/cerdos/{id}

Ejemplo de body (POST/PUT):
{"arete":"CR-020","raza":"Duroc","sexo":"Macho","fechaNacimiento":"2025-11-01","peso":30.5,"etapa":"Lechón","estado":true}
