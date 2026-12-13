### Servicios Técnicos
DSY1102 - Examen Transversa - CASO 03
### Descripción:
La aplicación permite registrar servicios tecnicos para la empresa (diagnóstico o reparación),
además de poder eliminar y/o actualizar los registros guardados en la base de datos.
### Tecnologías:
Java 21, JavaFX, Maven, Oracle, JDBC
### Estructura:
- model: - Diagnostico (Clase hija)
         - Reparacion (Clase hija)
         - ResultadoValor (Interfaz)
         - ServicioTecnico (Clase padre/abstracta)
- controller: - ServicioController (Clase)
- repository: - Application
              - Launcher
- dao: - ServicioTecnicoDAO (Interfaz DAO)
       - SqlServicioTecnicoDAO (Clase sql)
- conexionsql: - ConexionBD (Clase se conecta con SQL)
- exception: - PersistenciaException
             - ValidacionException
### Ejecutar:
1. Tener Oracle con PDB = XEPDB1 y usuario 'gmorales' (o cambiarlo en ConexionBD)
2. Ejecutar 'sql/script.sql'
3. Definir la variable del entorno 'DB_PASSWORD'
4. Ejecutar clase 'Launcher'

### Integrantes:
- Gonzalo Elías Morales Yáñez