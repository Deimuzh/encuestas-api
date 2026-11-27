# Despliegue en servidor

La API usa autenticación de Windows y requiere que SQL Server acepte conexiones TCP/IP. En desarrollo, la instancia `FCVT` debe escuchar en el puerto `1433`.

## Crear el paquete

En la carpeta del proyecto:

```powershell
mvn clean package
```

El archivo para entregar al administrador será:

```text
target/encuestas-api-0.0.1-SNAPSHOT.jar
```

## Variables de producción

El administrador del servidor debe configurar:

```text
DB_URL=jdbc:sqlserver://SERVIDOR_SQL;databaseName=Encuestas_aplicacion_universitaria;encrypt=true;trustServerCertificate=true
DB_USER=api_encuestas
DB_PASSWORD=CONTRASENA_SEGURA
SERVER_PORT=8080
```

La API se inicia con:

```bash
java -Djava.library.path=. -jar encuestas-api-0.0.1-SNAPSHOT.jar
```

## Acceso

En el mismo servidor:

```text
http://localhost:8080/api/encuestas
```

Desde otra computadora, usando la IP o dominio del servidor:

```text
http://IP_DEL_SERVIDOR:8080/api/encuestas
```

En producción se recomienda usar HTTPS mediante IIS, Nginx o un proxy institucional.

## Base de datos

Ejecutar una sola vez `Encuestas_aplicacion_universitaria.sql` en SQL Server. La base de datos no debe exponerse directamente a los usuarios; solo la API debe conectarse a ella.
