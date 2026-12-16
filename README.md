# MediCentro

Aplicación de escritorio para administrar productos farmacéuticos y dar seguimiento a sus despachos. El sistema vincula cada producto con un paciente, permite consultar el estado de preparación y aplica reglas de negocio según el tipo de producto.

## Funcionalidades

- Registrar, editar, buscar y eliminar productos y sus datos de paciente.
- Buscar por código interno, RUT o nombre del paciente, y filtrar por tipo de producto.
- Consultar el precio calculado y el total de los registros mostrados.
- Avanzar los despachos por sus estados: **Ingresado**, **En preparación**, **Listo para retiro** y **Entregado**.
- Generar una etiqueta informativa para cada tipo de producto.
- Proteger los registros entregados: no se pueden editar ni eliminar.

### Tipos de producto

- **Medicamento con receta:** principio activo, dosis y condición de venta.
- **Fórmula magistral:** forma farmacéutica y días de vigencia.
- **Producto dermocosmético:** tipo de piel y contenido.

## Tecnologías

- Java 17
- JavaFX 21 (FXML y CSS)
- Maven
- MySQL y MySQL Connector/J
- ControlsFX

## Requisitos

- JDK 17 o superior.
- MySQL instalado y en ejecución en `localhost:3306`.
- Una terminal o cliente SQL para preparar la base de datos.

## Configuración

1. Clona el repositorio y entra en su directorio:

   ```bash
   git clone https://github.com/RafaxWolf/MediCentro.git
   cd MediCentro
   ```

2. Crea la base de datos y sus tablas ejecutando `Scripts/CrearBaseDatos.sql` desde tu cliente MySQL. **Este script elimina la base de datos `medicentro` si ya existe y la vuelve a crear**, por lo que debes respaldar tus datos antes de ejecutarlo.

   Por ejemplo, en Linux o macOS:

   ```bash
   mysql -u root -p < Scripts/CrearBaseDatos.sql
   ```

3. Opcionalmente, carga los datos de demostración y consultas de ejemplo:

   ```bash
   mysql -u root -p < Scripts/DatosYConsultas.sql
   ```

   Si tu instalación no usa contraseña, puedes omitir `-p`.

La aplicación se conecta a `jdbc:mysql://localhost:3306/medicentro`. Por defecto usa el usuario `root` y contraseña vacía; puedes configurar otras credenciales con las variables de entorno `MEDICENTRO_DB_USER` y `MEDICENTRO_DB_PASSWORD` antes de iniciar la aplicación.

Ejemplo en Linux o macOS:

```bash
export MEDICENTRO_DB_USER=mi_usuario
export MEDICENTRO_DB_PASSWORD=mi_contraseña
```

En PowerShell:

```powershell
$env:MEDICENTRO_DB_USER = "mi_usuario"
$env:MEDICENTRO_DB_PASSWORD = "mi_contraseña"
```

## Ejecución

Con el wrapper de Maven incluido, ejecuta desde la raíz del proyecto:

```bash
./mvnw clean javafx:run
```

En Windows:

```powershell
.\mvnw.cmd clean javafx:run
```

## Reglas principales

- El código interno debe tener el formato `MED-` seguido de 4 a 8 dígitos.
- Cada despacho debe estar asociado a un paciente. El RUT debe usar el formato `12345678-9` y el teléfono debe tener 9 dígitos.
- El precio debe ser mayor que cero y el stock no puede ser negativo.
- Un paciente puede tener hasta 4 productos activos (no entregados).
- La capacidad activa es de hasta 10 medicamentos con receta, 5 fórmulas magistrales y 15 productos dermocosméticos.
- La dosis permitida para medicamentos con receta es de 1 a 2.000 mg; la vigencia de fórmulas magistrales, de 7 a 90 días; y el contenido dermocosmético, de 15 a 1.000 ml/g.

## Estructura del proyecto

```text
src/main/java/com/duoc/medicentro/
├── Conexion/       # Conexión con MySQL
├── Controller/     # Controladores de las vistas JavaFX
├── DAO/            # Contratos y excepciones de persistencia
├── Models/         # Paciente y tipos de producto
├── Service/        # Operaciones de negocio y acceso a datos
├── App.java        # Inicio de la interfaz
└── Launcher.java   # Lanzador de la aplicación

src/main/resources/com/duoc/medicentro/  # Vistas FXML y estilos CSS
Scripts/                                 # Creación de la base y datos de ejemplo
```

## Equipo

- Franco Muñoz
- Rafael Flores
