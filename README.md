# SIGARP — Sistema Integral de Gestión del Acervo de Residencias Profesionales

Aplicación web empresarial (EAR) hecha en NetBeans con Java EE y PrimeFaces.

|Tecnología|Versión|
|-|-|
|JDK|21|
|Servidor|Payara 7 (Jakarta EE 11)|
|Interfaz|Jakarta Faces 4 + PrimeFaces 16|
|Base de datos|MySQL 8|
|Proyecto|NetBeans · Java with Ant · Enterprise Application|

\---

## 1\. Qué necesitas instalar

1. **JDK 21**
2. **Apache NetBeans** (versión reciente)
3. **Payara Server 7** (descárgalo como `.zip` y descomprímelo, por ejemplo en `C:\\payara7`)
4. **MySQL 8** y algún cliente (MySQL Workbench, por ejemplo)
5. **Conector MySQL**: `mysql-connector-j-9.x.jar` (se descarga de la página oficial de MySQL)

\---

## 2\. Descargar el proyecto

```bash
git clone https://github.com/SaraiG247/sigarp.git
```

O en GitHub: **Code → Download ZIP** y descomprímelo.

\---

## 3\. Crear la base de datos

En la carpeta `bd/` están los scripts:

|Script|Para qué sirve|
|-|-|
|`estructura\_base`|Crea la base y todas las tablas (vacías)|
|`usuarios\_prueba.sql`|Crea los usuarios de prueba (ver paso 8)|

1. Abre MySQL Workbench y conéctate a tu servidor.
2. Abre `bd/01\_sigarp\_bd.sql` (**File → Open SQL Script**).
3. Ejecútalo completo (ícono del rayo ⚡).
4. Revisa que se hayan creado la base y sus tablas.

\---

## 4\. Preparar Payara

1. Copia el conector `mysql-connector-j-9.x.jar` en:

```
   payara7/glassfish/domains/domain1/lib/
   ```

2. En NetBeans, ve a **Tools → Servers → Add Server**, elige **Payara Server** y selecciona la carpeta donde descomprimiste Payara.
3. Inicia Payara (pestaña **Services → Servers →** clic derecho en Payara → **Start**).

\---

## 5\. Configurar la conexión a la base de datos (pool de Payara)

La conexión no está en el proyecto: se configura en el servidor.

Abre la consola de Payara: `http://localhost:4848`

**a) Crear el pool** → **Resources → JDBC → JDBC Connection Pools → New**

|Campo|Valor|
|-|-|
|Pool Name|`sigarpPool` (o el nombre que quieras)|
|Resource Type|`javax.sql.DataSource`|
|Database Driver Vendor|`MySQL`|

Pulsa *Next* y en **Additional Properties** deja solo estas (borra las demás si estorban):

|Name|Value|
|-|-|
|`URL`|`jdbc:mysql://localhost:3306/NOMBRE\_BD?useSSL=false\&allowPublicKeyRetrieval=true\&serverTimezone=UTC`|
|`User`|tu usuario de MySQL (ej. `root`)|
|`Password`|tu contraseña de MySQL|

Guarda y pulsa **Ping**. Debe decir *Ping Succeeded*.

**b) Crear el recurso** → **Resources → JDBC → JDBC Resources → New**

|Campo|Valor|
|-|-|
|JNDI Name|el mismo que aparece en `<jta-data-source>` del archivo `persistence.xml` del módulo `-ejb`|
|Pool Name|el pool que creaste|

\---

## 6\. Configurar el envío de correos (Gmail)

El sistema manda por correo la contraseña temporal a los usuarios nuevos.

**a) Contraseña de aplicación de Gmail**

1. En tu cuenta de Google → **Seguridad** → activa la **Verificación en dos pasos**.
2. En **Seguridad → Contraseñas de aplicaciones**, crea una llamada `SIGARP`.
3. Copia la contraseña de 16 letras **sin espacios** (no es tu contraseña normal de Gmail).

**b) JavaMail Session en Payara** → `http://localhost:4848` → **Resources → JavaMail Sessions → New**

|Campo|Valor|
|-|-|
|JNDI Name|`mail/sigarp`|
|Mail Host|`smtp.gmail.com`|
|Default User|`tucuenta@gmail.com`|
|Default Sender Address|`tucuenta@gmail.com`|
|Transport Protocol|`smtp`|

En **Additional Properties** (*Add Property*):

|Name|Value|
|-|-|
|`mail.smtp.auth`|`true`|
|`mail.smtp.starttls.enable`|`true`|
|`mail.smtp.port`|`587`|
|`mail.smtp.password`|la contraseña de aplicación de 16 letras|

Guarda y **reinicia Payara**.

> Si cambias la dirección del sistema (otro puerto u otro servidor), edita `sigarp.URL\_BASE` en `mx.edu.itoaxaca.sigarp-war/web/WEB-INF/web.xml`. Con ese valor se arma el enlace que llega en el correo.

\---

## 7\. Abrir y ejecutar en NetBeans

1. **File → Open Project** y selecciona la carpeta del proyecto. NetBeans abre también los módulos `-ejb` y `-war`.
2. Si aparece **"Resolve Problems"**, haz clic y selecciona el servidor Payara.
3. Si faltan librerías al compilar: en los módulos `-ejb` y `-war` ve a **Properties → Libraries** y agrega `jakarta.jakartaee-api-11.0.0.jar` (o los jars de `Payara/glassfish/modules/`), **sin marcar Package**.
4. Clic derecho en el proyecto principal → **Clean and Build**.
5. Clic derecho → **Run**. Se abrirá el navegador con el sistema.

\---

## 8\. Usuarios de prueba

Como la base viene vacía, primero hay que crear los usuarios de prueba.

**a) Ejecuta el script** `bd/03\_usuarios\_prueba.sql` en MySQL Workbench (igual que en el paso 3).

Se crean estos usuarios, todos con la contraseña **`Sigarp2026`**:

|Usuario|Rol|
|-|-|
|`admin@sigarp.mx`|Administrador|
|`docente@sigarp.mx`|Docente|
|`estudiante@sigarp.mx`|Estudiante (núm. de control `21160000`)|

**b) Entra al sistema** con cualquiera de ellos desde **Iniciar sesión**. Cada usuario llega a su propio panel según su rol.

**c) Crear más usuarios (desde el administrador)**

1. Entra con `admin@sigarp.mx` / `Sigarp2026`.
2. Ve a **Administración → Gestión de usuarios → Nuevo usuario**.
3. Captura el **correo** (usa uno real para recibir el mensaje), **nombre completo** y **rol**.
4. Pulsa **Generar contraseña segura** y luego **Guardar**.
5. Al correo llega *"SIGARP · Tu cuenta fue creada"* con el usuario, la contraseña temporal y el enlace (revisa también *Spam*).
6. Al entrar por primera vez, el sistema pide **cambiar la contraseña** antes de dejar pasar al panel.

Política de contraseñas nuevas: mínimo 8 caracteres, con al menos una mayúscula, un número y un carácter especial. Los usuarios de prueba (`Sigarp2026`) no la cumplen, pero sí pueden entrar: la política solo se aplica al crear o cambiar contraseñas.

En el listado de usuarios también puedes restablecer la contraseña (✉) y activar o desactivar cuentas.

\---

## Problemas comunes

|Problema|Solución|
|-|-|
|`ClassNotFoundException: com.mysql.cj.jdbc.Driver`|Falta el conector en `domains/domain1/lib/`. Cópialo y reinicia Payara.|
|El *Ping* del pool falla|Revisa usuario, contraseña y nombre de la base en la URL del pool.|
|`Access denied for user`|Usuario o contraseña de MySQL incorrectos en el pool.|
|`Unknown database`|No se ejecutó `bd/01\_sigarp\_bd.sql`, o el nombre en la URL no coincide.|
|No se puede iniciar sesión con los usuarios de prueba|Falta ejecutar `bd/03\_usuarios\_prueba.sql`.|
|`AuthenticationFailedException` al enviar correo|Usa la contraseña *de aplicación*, no la normal. Si sigue, agrega `mail.smtp.user` = tu correo en la JavaMail Session.|
|El proyecto aparece en rojo en NetBeans|Clic derecho → **Resolve Problems** y asigna el servidor Payara.|
|El puerto 8080 está ocupado|Cierra el otro programa o cambia el puerto en la consola de Payara.|



