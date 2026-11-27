# API Java de encuestas

API Spring Boot para consultar y administrar encuestas almacenadas en SQL Server.

En Azure App Service se recomienda usar una identidad administrada y configurar
`DB_URL` con autenticación `ActiveDirectoryMSI`. No se incluyen en este repositorio
los archivos de datos de las encuestas, ya que pueden contener información personal.

Para desarrollo local, la API puede usar autenticación integrada de Windows contra
SQL Server en `localhost:1433`.

Para compilar:

```powershell
mvn clean package
```

El paquete queda en `target` junto con la DLL de autenticación de SQL Server.

Para iniciar:

```powershell
java -Djava.library.path=target -jar target\encuestas-api-0.0.1-SNAPSHOT.jar
```

Endpoint de prueba:

```text
http://localhost:8080/api/encuestas
```
