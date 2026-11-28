# Dianova

Organizador academico: un estudiante registra sus **materias**, da de alta sus
**tareas** con fecha de entrega y prioridad, las etiqueta, filtra el listado y
ve todo en un **calendario** que lee las fechas de entrega. Tres niveles de
acceso: administrador, docente y estudiante.

| | |
|---|---|
| Proyecto desplegado (HTTPS) | **[https://dianovaa.com](https://dianovaa.com)** |
| URL base de la API | **`https://dianovaa.com/api`** (salud: [`GET /api/salud`](https://dianovaa.com/api/salud)) |
| Prototipo navegable en Figma | **[Dianova en Figma](https://www.figma.com/design/Sz5DqCOxJm5mjzAloVFSTB/Login?node-id=0-1&p=f)** |
| Tablero de GitHub Projects | [Proyecto Final Dianova](https://github.com/users/HannHanna/projects/3) |
| Repositorio | [HannHanna/Proyecto-final-Dianova](https://github.com/HannHanna/Proyecto-final-Dianova) |
| Cuenta para evaluar | `admin@dianova.app` / `Dianova#2026` (todas las cuentas en [Credenciales de prueba](#credenciales-de-prueba)) |

## Contenido

1. [Equipo y organizacion](#equipo-y-organizacion)
2. [Estructura del repositorio](#estructura-del-repositorio)
3. [Tecnologias](#tecnologias)
4. [Diseno: prototipo, paleta y logotipo](#diseno-prototipo-paleta-y-logotipo)
5. [Frontend](#frontend)
6. [Diagrama Entidad-Relacion](#diagrama-entidad-relacion)
7. [Instalacion local](#instalacion-local)
8. [Credenciales de prueba](#credenciales-de-prueba)
9. [Roles y permisos](#roles-y-permisos)
10. [API REST](#api-rest)
11. [Pruebas](#pruebas)
12. [Respaldo de la base de datos](#respaldo-de-la-base-de-datos)
13. [Seguridad](#seguridad)
14. [Comunicacion con el usuario](#comunicacion-con-el-usuario)
15. [Despliegue en el VPS](#despliegue-en-el-vps)
16. [Pendientes](#pendientes)

---

## Equipo y organizacion

| Integrante (GitHub) | Responsabilidad |
|---|---|
| [@pavelrami](https://github.com/pavelrami) | Base de datos, usuarios y roles, backend (API REST, seguridad), comunicacion (correo y SMS), despliegue en el VPS y documentacion |
| [@HannHanna](https://github.com/HannHanna) | Frontend en React, prototipo en Figma, paleta y logotipo |

El trabajo se organiza en el tablero de
**[GitHub Projects](https://github.com/users/HannHanna/projects/3)**: cada
funcionalidad es una tarjeta que avanza por las columnas del tablero hasta
*Done*, y los commits del repositorio corresponden a esas tarjetas.

## Estructura del repositorio

```
Proyecto-final-Dianova/
├── backend/                 API REST en Spring Boot
│   └── src/main/
│       ├── java/...         controladores, servicios, repositorios, seguridad, DTOs
│       └── resources/
│           ├── db/migration/            V1 a V6 (Flyway)
│           └── application.properties.example
├── frontend/                React + Vite
│   └── src/
│       ├── api/client.js    Axios con el token y el manejo de errores
│       ├── context/         AuthContext (sesion, login, logout)
│       ├── components/      ProtectedRoute, ConfirmModal, AuthMarco
│       ├── layouts/         AppLayout (barra lateral + barra superior)
│       ├── pages/           una pagina por pantalla
│       ├── styles/          dianova.css (paleta y componentes)
│       └── utils/           validaciones.js
├── bruno/                   coleccion de pruebas (entornos Local y VPS)
├── database/                verificar.sql, pruebas_restricciones.sql, respaldo
├── deploy/                  servicio systemd, sitio de Nginx, plantilla de configuracion
└── docs/evidencias/         capturas de las pruebas
```

## Tecnologias

| Capa | Tecnologia |
|---|---|
| Base de datos | MySQL 8.0 (InnoDB, utf8mb4) |
| Migraciones | Flyway |
| Backend | Java 21 + Spring Boot 3.4 |
| Persistencia | Spring Data JPA / Hibernate |
| Seguridad | Spring Security + JWT (HS256) + BCrypt |
| Validacion | Bean Validation (Jakarta) |
| Frontend | React 19 + Vite 8 + React Router 7 + Axios |
| Correo (enlace para verificar la cuenta al registrarse) | JavaMailSender + Postfix propio en el VPS (SPF + DKIM) |
| SMS (contrasena olvidada) | API REST de Brevo (SMS transaccional) |
| Servidor | VPS Ubuntu 24.04, Nginx, systemd, HTTPS con Let's Encrypt (Certbot) |
| Pruebas de API | Bruno |
| Diseno y organizacion | Figma, GitHub Projects |

---

## Diseno: prototipo, paleta y logotipo

### Prototipo en Figma

**[Abrir el prototipo](https://www.figma.com/design/Sz5DqCOxJm5mjzAloVFSTB/Login?node-id=0-1&p=f)**
(para navegarlo: boton *Present* / ▶ en la esquina superior derecha).

| Pantalla en Figma | Pagina del frontend |
|---|---|
| Frame Login · Dianova 01 - Login | `/login` |
| Dianova 02 - Recuperar contrasena | `/recuperar` y `/restablecer` |
| Frame Dashboard · Dianova 03 - Dashboard | `/app/resumen` |
| Frame Tabla (Gestion de usuarios) | `/app/usuarios` |
| Dianova 05 - Calendario | `/app/calendario` |
| Dianova 04, 06, 07 y 08 | Tareas, materias y vistas complementarias |

El prototipo se hizo antes del codigo y fija la estructura que sigue el
frontend: barra lateral oscura con la navegacion, barra superior con el
usuario y area de contenido clara con tarjetas.

### Paleta de colores

Definida como variables CSS en [`frontend/src/styles/dianova.css`](frontend/src/styles/dianova.css),
las mismas que usa el prototipo:

| Color | Variable | Hex | Uso |
|---|---|---|---|
| Crema | `--bg-crema` | `#f8f3e8` | Fondo general |
| Blanco | `--bg-tarjeta` | `#ffffff` | Tarjetas, tablas y formularios |
| Arena | `--bg-suave` | `#f2e8d5` | Barra lateral de la app y tarjeta de acceso |
| Cafe oscuro | `--marron-oscuro` | `#3b2416` | Marca "Dianova" y titulos; barra lateral en el prototipo |
| Cafe medio | `--marron-medio` | `#6e472b` | Panel izquierdo de login y registro |
| Guinda | `--guinda` / `--guinda-hover` | `#631d19` / `#4b1512` | Botones principales, avatar y enlace activo del menu |
| Dorado | `--dorado` | `#c69c53` | Acentos del prototipo (tarjetas destacadas, recordatorios) |
| Texto | `--texto` / `--texto-muted` | `#231811` / `#6c5b4f` | Texto principal y secundario |
| Borde | `--borde` | `#e4d8c3` | Separadores y contornos de campos |
| Error / Exito | `--error` / `--exito` | `#b91c1c` / `#15803d` | Mensajes de validacion y confirmacion |

**Por que esta paleta:**

- **Colores calidos y sobrios.** El cafe y el guinda remiten a lo academico
  (cuero, madera, papel de biblioteca) y transmiten seriedad sin el tono frio
  de las paletas azules tipicas de los sistemas administrativos.
- **Fondo crema en lugar de blanco puro.** Cansa menos la vista en sesiones
  largas de estudio; el blanco queda solo para las tarjetas, que asi resaltan
  sobre el fondo.
- **Un solo color de accion.** El guinda se reserva para botones principales y
  el elemento activo del menu, asi el usuario siempre sabe donde hacer clic. El
  dorado acompana como acento sin competir con el.
- **Contraste accesible (WCAG 2.1).** Medido con la formula de luminancia
  relativa:

  | Combinacion | Contraste | Nivel |
  |---|---|---|
  | Texto `#231811` sobre crema `#f8f3e8` | 15.7 : 1 | AAA |
  | Blanco sobre guinda `#631d19` (botones) | 12.2 : 1 | AAA |
  | Crema sobre cafe oscuro `#3b2416` | 13.1 : 1 | AAA |
  | Cafe medio `#6e472b` sobre blanco | 8.1 : 1 | AAA |
  | Texto secundario `#6c5b4f` sobre crema | 5.8 : 1 | AA |
  | Dorado `#c69c53` sobre cafe oscuro | 5.7 : 1 | AA |

- **Rojo y verde solo para estados** (error y exito), nunca como decoracion,
  para que conserven su significado.

### Logotipo

El logotipo de Dianova es propio y esta en el archivo de Figma: la palabra
**Dianova** acompanada de su icono, en los colores de la paleta. En la
aplicacion aparece como marca en la barra lateral y en las pantallas de
acceso.

---

## Frontend

Aplicacion de una sola pagina (SPA) en React que consume la API con Axios.

| Ruta | Pantalla | Acceso |
|---|---|---|
| `/` | Inicio | publico |
| `/login` | Iniciar sesion | publico |
| `/registro` | Crear cuenta (nombre, correo, telefono, contrasena) | publico |
| `/verificar?token=` | Activa la cuenta con el enlace del correo | publico |
| `/recuperar` | Pide el telefono para enviar el SMS | publico |
| `/restablecer?token=` | Nueva contrasena con el enlace del SMS | publico |
| `/app/resumen` | Contadores y proximas entregas | autenticado |
| `/app/tareas` | CRUD de tareas con filtros y paginacion | autenticado |
| `/app/materias` | CRUD de materias | autenticado |
| `/app/calendario` | Entregas del mes por dia | autenticado |
| `/app/perfil` | Editar datos y cambiar contrasena | autenticado |
| `/app/usuarios` | ADMIN: gestion completa de usuarios · DOCENTE: consulta de estudiantes | ADMIN y DOCENTE |

Lo que cumple la interfaz:

- **Rutas protegidas.** `ProtectedRoute` manda al login a quien no tiene
  sesion y bloquea por rol (`rolesPermitidos`). El menu solo muestra los
  enlaces que el rol puede usar; aunque alguien escriba la URL a mano, la API
  responde 403.
- **Sesion.** `AuthContext` guarda el JWT, lo valida al recargar con
  `GET /auth/yo` y lo limpia si ya no sirve. Axios agrega el header
  `Authorization` en cada peticion.
- **Validaciones debajo de cada campo**, mientras se escribe, con las mismas
  reglas que el backend (correo, telefono E.164, contrasena segura con su lista
  de requisitos en vivo). Los errores que devuelve el servidor (`detalles`) se
  colocan tambien bajo el campo que corresponde. Ningun `alert()`.
- **Paginacion y filtros en el servidor.** Tareas y usuarios piden solo la
  pagina visible (`page`, `size`) con sus filtros (texto, materia, estado,
  prioridad, rol, activo); nunca se descarga la tabla completa. Materias usa
  `/materias/mias` porque cada estudiante tiene pocas.
- **Barra de navegacion** con el panel segun el rol, avatar (foto o
  iniciales), nombre que lleva a *Mi perfil*, y cerrar sesion.
- **Confirmacion antes de borrar** con un modal propio (`ConfirmModal`).
- **Estados de carga** ("Cargando...") y botones deshabilitados mientras se
  guarda, para evitar envios dobles.
- **Responsivo**: puntos de corte en 860 px y 1024 px; bajo 860 px la barra
  lateral pasa arriba con el menu en fila y las pantallas de acceso quedan en
  una sola columna.

---

## Diagrama Entidad-Relacion

```mermaid
erDiagram
    direction LR
    ROLES ||--o{ USUARIOS : clasifica
    USUARIOS ||--o{ MATERIAS : registra
    USUARIOS ||--o{ TAREAS : crea
    MATERIAS |o..o{ TAREAS : agrupa
    TAREAS ||--o{ TAREA_ETIQUETAS : etiquetada_en
    ETIQUETAS ||--o{ TAREA_ETIQUETAS : aplicada_en
    USUARIOS ||--o{ NOTIFICACIONES : recibe

    ROLES {
        bigint id PK
        varchar nombre UK "ADMIN | DOCENTE | ESTUDIANTE"
        varchar descripcion
    }
    USUARIOS {
        bigint id PK
        varchar correo UK
        varchar contrasena_hash "BCrypt coste 10"
        varchar telefono UK "E.164, obligatorio: SMS de recuperacion"
        varchar avatar_url "Imagen de perfil, nullable"
        bigint rol_id FK
        boolean activo
        boolean correo_verificado "Se activa con el enlace del correo"
        varchar token_verificacion UK "Token del enlace de registro"
        int token_version "El logout invalida los JWT previos"
        varchar reset_token UK "Recuperacion de contrasena"
        datetime reset_token_expira
    }
    MATERIAS {
        bigint id PK
        varchar nombre UK "Unico por usuario"
        varchar profesor
        varchar color "Hex #RRGGBB"
        bigint usuario_id FK
    }
    TAREAS {
        bigint id PK
        varchar titulo
        varchar descripcion
        datetime fecha_entrega "Alimenta el calendario"
        varchar prioridad "BAJA | MEDIA | ALTA"
        boolean completada
        bigint materia_id FK "Nullable"
        bigint usuario_id FK
    }
    ETIQUETAS {
        bigint id PK
        varchar nombre UK "Examen | Equipo | Urgente"
        varchar color
    }
    TAREA_ETIQUETAS {
        bigint tarea_id PK, FK
        bigint etiqueta_id PK, FK
    }
    NOTIFICACIONES {
        bigint id PK
        bigint usuario_id FK
        varchar canal "CORREO | SMS"
        varchar motivo "BIENVENIDA (correo) | RECUPERACION (SMS)"
        varchar destino
        varchar estado "ENVIADO | FALLIDO | SIMULADO"
        datetime creado_en
    }
```

### Tablas y relaciones

| # | Tabla | Para que sirve |
|---|---|---|
| 1 | `roles` | Catalogo de los tres niveles de acceso. |
| 2 | `usuarios` | Cuentas: correo verificado, hash BCrypt, telefono unico para el SMS de recuperacion, rol. |
| 3 | `materias` | Materias de cada usuario, con profesor y color para la interfaz. |
| 4 | `tareas` | Entidad central: titulo, descripcion, fecha de entrega, prioridad, estado. |
| 5 | `etiquetas` | Catalogo simple de etiquetas. |
| 6 | `tarea_etiquetas` | **Relacion muchos a muchos** entre tareas y etiquetas. |
| 7 | `notificaciones` | Bitacora de cada correo y SMS enviado por el sistema y su resultado. |

- `roles` **1 : N** `usuarios` — `ON DELETE RESTRICT`: no se borra un rol en uso.
- `usuarios` **1 : N** `materias` y **1 : N** `tareas` — `ON DELETE CASCADE`.
- `materias` **1 : N** `tareas` — `ON DELETE SET NULL`: `materia_id` es nullable, una tarea puede no tener materia.
- `tareas` **N : M** `etiquetas` via `tarea_etiquetas`, llave primaria compuesta `(tarea_id, etiqueta_id)`.
- `usuarios` **1 : N** `notificaciones` — `ON DELETE CASCADE`.

### Decisiones de diseno

**El esquema lo crea solo Flyway.** `spring.jpa.hibernate.ddl-auto=validate`:
Hibernate comprueba al arrancar que las entidades calcen con las tablas, pero
no las modifica nunca.

**Sin tablas extra para sesiones ni recuperacion de contrasena.**
`usuarios.token_version` es un contador; el logout lo incrementa y, como el JWT
lleva la version con la que se emitio, todos los tokens anteriores quedan
invalidos al instante. Cambiar la contrasena o desactivar una cuenta hacen lo
mismo. La recuperacion usa `reset_token` + `reset_token_expira` en la misma
fila, y la verificacion del correo `correo_verificado` + `token_verificacion`.
Columnas en lugar de tablas.

**Los indices estan hechos para la pantalla de tareas.** Los tres compuestos
empiezan por `usuario_id` (cada usuario solo ve lo suyo) y terminan en
`fecha_entrega`, para que el `ORDER BY` de la paginacion se resuelva con el
indice y no con `filesort`:

```sql
KEY idx_tareas_usuario_fecha    (usuario_id, fecha_entrega)
KEY idx_tareas_usuario_estado   (usuario_id, completada, fecha_entrega)
KEY idx_tareas_usuario_materia  (usuario_id, materia_id, fecha_entrega)
```

**Validacion tambien en la base de datos.** Ademas de Bean Validation en los
DTOs hay cinco `CHECK`: formato de correo, telefono en formato E.164
(`+52...`, con lada internacional para los SMS), colores
hexadecimales y prioridad dentro del catalogo.

**El calendario no necesita tabla propia.** Lee `tareas.fecha_entrega`; por eso
es `DATETIME` y no `DATE`, para poder mostrar la hora de entrega.

**Contra el problema N+1.** Las relaciones a materia y usuario son `LAZY` y se
traen con `left join fetch` en las consultas que las usan. La coleccion de
etiquetas lleva `@BatchSize(50)`: un listado de 10 tareas gasta una consulta
para las tareas y una para todas sus etiquetas, no once.

---

## Instalacion local

Requisitos: **Java 21**, **Maven 3.9+**, **MySQL 8** (no MariaDB; comprueba con `mysql -V`) y **Node.js 20+**.

```bash
git clone https://github.com/HannHanna/Proyecto-final-Dianova.git
cd Proyecto-final-Dianova
```

### Backend

```bash
# 1. Crear la base vacia (las tablas las crea Flyway al arrancar)
mysql -u root -p -e "CREATE DATABASE dianova_pf CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 2. Configurar credenciales (este archivo NO se versiona)
cd backend
cp src/main/resources/application.properties.example src/main/resources/application.properties
#    edita: usuario y contrasena de MySQL, y dianova.jwt.secreto
#    genera el secreto con:  openssl rand -base64 48

# 3. Arrancar: Flyway aplica V1 a V6 en el primer arranque
mvn spring-boot:run
```

La API queda en `http://localhost:8080/api`. Comprobacion rapida:

```bash
curl http://localhost:8080/api/salud
```

En local el correo y el SMS estan apagados: los avisos quedan como `SIMULADO`
y la respuesta del registro trae el token de verificacion (`tokenDemo`) para
poder activar la cuenta sin servidor de correo.

### Frontend

En otra terminal, con el backend corriendo:

```bash
cd frontend
npm ci            # instala las dependencias exactas del package-lock.json
npm run dev       # http://localhost:5173
```

Por defecto apunta a `http://localhost:8080/api`. Para otra API se define
`VITE_API_URL` (por ejemplo en `frontend/.env.local`):

```bash
VITE_API_URL=http://localhost:8080/api
```

Build de produccion: `VITE_API_URL=/api npm run build` (sale en `frontend/dist/`).

### Migraciones

| Archivo | Contenido |
|---|---|
| `V1__crear_esquema.sql` | Las 6 tablas, llaves foraneas, indices y 5 `CHECK`. |
| `V2__datos_iniciales.sql` | Catalogos (roles, etiquetas) y datos de prueba. |
| `V3__perfil_y_notificaciones.sql` | `usuarios.avatar_url`, tabla `notificaciones`, 4 etiquetas mas y 12 notificaciones de ejemplo. |
| `V4__quitar_whatsapp_y_recordatorios.sql` | Retira WhatsApp y los recordatorios: ajusta los `CHECK` y el historial de ejemplo. |
| `V5__comunicacion_registro_y_recuperacion.sql` | Deja dos avisos: correo al registrarse y SMS para la contrasena olvidada (`CHECK` que une cada motivo con su canal). |
| `V6__verificacion_de_correo_y_telefono.sql` | `correo_verificado` y `token_verificacion`; el telefono pasa a obligatorio y unico. Las cuentas de prueba quedan verificadas. |

Flyway lleva el control en la tabla `flyway_schema_history` y nunca repite una
migracion ya aplicada. Para volver a empezar de cero: borra la base y vuelve a
crearla.

---

## Credenciales de prueba

Las contrasenas estan guardadas con **BCrypt (coste 10)**; en la base de datos
nunca hay texto plano. Todas cumplen la politica del sistema: minimo 8
caracteres, una mayuscula, un numero y un caracter especial.

| Rol | Correo | Contrasena |
|---|---|---|
| **ADMIN** (cuenta de evaluacion) | `admin@dianova.app` | `Dianova#2026` |
| DOCENTE | `laura.mendoza@dianova.app` | `Docente#2026` |
| DOCENTE | `hector.salgado@dianova.app` | `Docente#2026` |
| ESTUDIANTE | `ana.torres@alumno.mx` | `Alumno#2026` |
| ESTUDIANTE | `luis.cruz@alumno.mx` | `Alumno#2026` |

Los demas estudiantes (`mariana.lopez@`, `diego.ramirez@`, `sofia.diaz@`,
`carlos.pena@`, `valeria.guzman@`, `jorge.nava@`, `renata.ibarra@`, todos
`@alumno.mx`) tambien usan `Alumno#2026`.

> Para la demo conviene entrar como **`ana.torres@alumno.mx`**: es la cuenta
> con mas datos (4 materias y 8 tareas, dos ya completadas), ideal para mostrar
> filtros, paginacion y calendario.

### Datos de prueba cargados

| Tabla | Registros |
|---|---|
| `roles` | 3 |
| `usuarios` | 12 (1 ADMIN, 2 DOCENTE, 9 ESTUDIANTE) |
| `materias` | 14 |
| `tareas` | 20 |
| `etiquetas` | 10 |
| `tarea_etiquetas` | 35 |
| `notificaciones` | 12 |

---

## Roles y permisos

| | ADMIN | DOCENTE | ESTUDIANTE |
|---|---|---|---|
| Gestion de usuarios | CRUD completo | Solo consulta, y solo de estudiantes | Sin acceso |
| Catalogo de roles | Si | Solo consulta | Sin acceso |
| Materias | Las suyas; consulta las de cualquiera con `?usuarioId=` | Las suyas | Las suyas |
| Tareas y calendario | Las suyas | Las suyas | Las suyas |
| Resumen | Si | Si | Si |
| Mi perfil y cambio de contrasena | Si | Si | Si |
| Bitacora de notificaciones | Todas, filtro `?usuarioId=` | Solo las suyas | Solo las suyas |

Se aplica en dos capas: reglas por ruta en `SecurityConfig` (`SecurityFilterChain`)
y `@PreAuthorize` en los metodos de `UsuarioController` y `RolController`.
Ademas, los servicios filtran por dueno: un usuario que pide una tarea ajena
recibe **404**, no 403, para no revelar que el recurso existe.

---

## API REST

| Entorno | URL base |
|---|---|
| Produccion | `https://dianovaa.com/api` |
| Local | `http://localhost:8080/api` |

### Autenticacion

| Metodo y ruta | Acceso | Descripcion |
|---|---|---|
| `POST /auth/login` | publico | Devuelve el JWT y los datos del usuario; 403 si el correo no esta verificado |
| `POST /auth/registro` | publico | Alta de estudiante (telefono obligatorio); responde 201 **sin JWT** y envia el correo con el enlace de verificacion |
| `POST /auth/verificar` | publico | Recibe el token del enlace y activa la cuenta (un solo uso) |
| `POST /auth/recuperar` | publico | Recibe el **telefono** registrado, genera el token y lo envia por SMS como enlace |
| `POST /auth/restablecer` | publico | Cambia la contrasena con ese token |
| `POST /auth/logout` | autenticado | Invalida el token actual y los anteriores |
| `GET /auth/yo` | autenticado | Datos del usuario del token |
| `GET /perfil` | autenticado | Datos para la navbar: nombre, correo, `avatarUrl` (null = avatar por defecto) |
| `PUT /perfil` | autenticado | Edita nombre, telefono y avatar |
| `PUT /perfil/contrasena` | autenticado | Pide la actual; revoca los tokens anteriores y responde con uno **nuevo** |

El token va en cada peticion protegida como `Authorization: Bearer <token>`.

### Materias, tareas y resumen

| Metodo y ruta | Descripcion |
|---|---|
| `GET /materias` | Paginado. Filtros: `q`, `usuarioId` (solo ADMIN) |
| `GET /materias/mias` | Lista completa sin paginar, para los combos |
| `POST /materias` · `GET/PUT/DELETE /materias/{id}` | CRUD |
| `GET /materias/{id}/conteo-tareas` | Cuantas tareas cuelgan de la materia |
| `GET /tareas` | Paginado. Filtros: `q`, `materiaId`, `estado`, `prioridad`, `desde`, `hasta` |
| `POST /tareas` · `GET/PUT/DELETE /tareas/{id}` | CRUD |
| `PATCH /tareas/{id}/completada` | Marca o desmarca la tarea |
| `GET /tareas/calendario?desde=&hasta=` | Tareas agrupadas por dia |
| `GET /tareas/etiquetas` | Catalogo de etiquetas |
| `GET /notificaciones` | Paginado. Filtros: `canal`, `estado`, `q`, `usuarioId` (solo ADMIN) |
| `GET /resumen` | Contadores y proximas tareas |
| `GET /usuarios` · `POST` · `GET/PUT/DELETE /usuarios/{id}` | Gestion de usuarios |
| `GET /roles` | Catalogo de roles |
| `GET /salud` | Publico; comprueba que la API responde |

Ejemplo de listado filtrado y paginado **en el servidor**:

```
GET /api/tareas?q=derivadas&estado=PENDIENTE&materiaId=1&page=0&size=10&sort=fechaEntrega,asc
```

La respuesta trae `contenido`, `pagina`, `tamano`, `totalElementos`,
`totalPaginas`, `primera` y `ultima`. El cliente nunca recibe la tabla
completa: los filtros y el `LIMIT/OFFSET` se resuelven en MySQL.

### Errores

Todos salen en JSON con el codigo correcto, desde un unico `@ControllerAdvice`:

```json
{
  "momento": "2026-11-27T02:10:33.512",
  "estado": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos invalidos en la peticion",
  "ruta": "/api/auth/registro",
  "detalles": [
    { "campo": "correo", "mensaje": "El correo no tiene un formato valido" }
  ]
}
```

| Codigo | Cuando |
|---|---|
| 400 | Peticion mal formada o campos invalidos (Bean Validation) |
| 401 | Sin token, token vencido o revocado, credenciales incorrectas |
| 403 | Token valido pero el rol no alcanza |
| 404 | El recurso no existe, no es del usuario autenticado, o la ruta no existe |
| 405 / 415 | Metodo HTTP no permitido / cuerpo que no es JSON |
| 422 | Peticion bien formada que rompe una regla del dominio |
| 500 | Error inesperado (se registra en el log, no se expone el detalle) |

---

## Pruebas

### API con Bruno

La coleccion esta versionada en `bruno/`. Abre Bruno, *Open Collection*,
elige esa carpeta y selecciona el entorno **Local** (API en tu maquina) o
**VPS** (API desplegada en `https://dianovaa.com/api`).

Orden: corre primero **01 Autenticacion** completo (guarda los tokens en
variables de entorno) y despues las demas carpetas.

| Carpeta | Que cubre |
|---|---|
| `01 Autenticacion` | Login de los tres roles, registro y verificacion del correo, uso del token, recuperacion por telefono, y que el logout deje el token inservible (401) |
| `02 Materias` | CRUD, busqueda y paginacion |
| `03 Tareas` | CRUD, filtros, paginacion y la relacion N:M con etiquetas |
| `04 Usuarios (admin)` | Gestion de usuarios y catalogo de roles |
| `05 Resumen y calendario` | Contadores, calendario y salud |
| `06 Errores a proposito` | 400 (x2), 401 (x2), 403 (x2), 404 (x3) y 422 (x4) |
| `07 Perfil y notificaciones` | Perfil, bitacora de correos y SMS del usuario y del admin |

### Evidencias de las pruebas en Bruno

Corrida completa de la coleccion contra la API local (`Run Collection`,
entorno **Local**). Las capturas estan en `docs/evidencias/`.

**Coleccion completa: todas las pruebas en verde**

![Corrida completa de la coleccion](docs/evidencias/01-coleccion-completa.png)

| Que demuestra | Peticion | Evidencia |
|---|---|---|
| Login y obtencion del JWT | `01 Autenticacion / 01 Login administrador` | ![Login](docs/evidencias/02-login-token.png) |
| Uso del token en una ruta protegida | `01 Autenticacion / 04 Mi usuario con el token` | ![Token en el header](docs/evidencias/03-token-en-peticion-protegida.png) |
| El logout invalida el token (401) | `01 Autenticacion / 08 Token revocado da 401` | ![Logout](docs/evidencias/04-logout-401.png) |
| 400: datos invalidos (Bean Validation) | `06 Errores a proposito / 01 400 datos invalidos en registro` | ![400](docs/evidencias/05-error-400.png) |
| 403: el rol no alcanza | `06 Errores a proposito / 04 403 estudiante entra a usuarios` | ![403](docs/evidencias/06-error-403.png) |
| 404: recurso no encontrado | `06 Errores a proposito / 06 404 tarea inexistente` | ![404](docs/evidencias/07-error-404.png) |
| 422: regla de negocio | `06 Errores a proposito / 08 422 correo ya registrado` | ![422](docs/evidencias/08-error-422.png) |
| Paginacion y filtros en el servidor | `03 Tareas / 02 Listado con filtros y paginacion` | ![Paginacion](docs/evidencias/09-paginacion-filtros.png) |

### Base de datos con SQL

```bash
# 8 comprobaciones: conteos, hashes, estructura, N:M, paginacion y plan de consulta
mysql -u root -p dianova_pf < database/verificar.sql

# Las 5 restricciones deben RECHAZAR los inserts (salen 5 errores, es lo correcto)
mysql -u root -p --force dianova_pf < database/pruebas_restricciones.sql
```

---

## Respaldo de la base de datos

`database/respaldo_dianova.sql` es un volcado completo con esquema y datos.

```bash
# Generar
mysqldump -u root -p --no-tablespaces --databases dianova_pf > database/respaldo_dianova.sql

# Restaurar (incluye el CREATE DATABASE)
mysql -u root -p < database/respaldo_dianova.sql
```

---

## Seguridad

- Contrasenas con **BCrypt coste 10**; la base nunca guarda texto plano y los DTOs de salida no exponen el hash.
- Politica de contrasena validada con la anotacion propia `@ContrasenaSegura` (Bean Validation), no con `if` dentro del controlador.
- **JWT HS256** con `jti`, emisor y caducidad. El claim `tv` se compara contra `usuarios.token_version` en cada peticion, asi que logout, cambio de contrasena y desactivacion de cuenta invalidan los tokens vigentes.
- API **sin estado**: no hay sesiones de servidor.
- `application.properties` esta en `.gitignore`; solo se versiona `application.properties.example` con valores de relleno. El secreto del JWT y la contrasena de MySQL se definen por entorno.
- Los filtros de ordenamiento van contra una lista blanca: un `?sort=` arbitrario del cliente no llega a la consulta.

---

## Comunicacion con el usuario

Todo aviso sale de `NotificacionService` y queda registrado en la tabla
`notificaciones` con su resultado. Ninguno se manda a mano: los dispara una
accion real del sistema.

El sistema envia exactamente dos avisos, cada uno en su canal:

| Accion del sistema | Canal | Contenido |
|---|---|---|
| Registro de una cuenta (`POST /auth/registro`) | **Correo** (Postfix) | Enlace `https://<dominio>/verificar?token=...` para activar la cuenta |
| Contrasena olvidada (`POST /auth/recuperar` con el telefono) | **SMS** (Brevo) | Enlace `https://<dominio>/restablecer?token=...`, vence en 30 min |

La base lo hace cumplir con un `CHECK`: un registro de `BIENVENIDA` solo
puede ser `CORREO` y uno de `RECUPERACION` solo puede ser `SMS`.

Flujo completo, como en cualquier pagina web:

1. El estudiante llena el formulario de crear cuenta (nombre, correo,
   contrasena y telefono). La cuenta queda **sin verificar** y le llega el correo.
2. Abre el enlace: la pagina `/verificar` del frontend llama a
   `POST /auth/verificar` y la cuenta se activa. Antes de eso el login da 403.
3. Si olvida la contrasena, en `/recuperar` escribe su telefono y recibe un
   SMS con el enlace a `/restablecer`, donde crea una nueva. Si el numero no
   existe la respuesta es la misma (no revela que cuentas hay) y no sale SMS.

- Los avisos se publican como evento y se envian
  **despues del commit y en otro hilo** (`@TransactionalEventListener` +
  `@Async`): la respuesta HTTP no espera al servidor de correo ni a Brevo.
- Cada canal se enciende en `application.properties`. Apagado, el mensaje se
  registra como `SIMULADO` y no sale: asi se desarrolla en local sin
  credenciales.

### Correo en el VPS (Postfix + OpenDKIM)

Postfix en el propio VPS, sin SendGrid ni Mailgun. Solo envia y escucha en
`127.0.0.1` (`inet_interfaces = loopback-only`): nadie de fuera puede usarlo
para mandar correo. OpenDKIM firma cada mensaje como milter en
`inet:8891@localhost`.

```bash
apt install postfix opendkim opendkim-tools          # "Internet Site", dianovaa.com
postconf -e "myhostname = dianovaa.com" "inet_interfaces = loopback-only" "inet_protocols = ipv4" \
  "smtpd_milters = inet:localhost:8891" "non_smtpd_milters = inet:localhost:8891" "milter_default_action = accept"
opendkim-genkey -b 2048 -d dianovaa.com -D /etc/opendkim/keys/dianovaa.com -s mail
```

Registros DNS de `dianovaa.com`:

| Tipo | Nombre | Valor |
|---|---|---|
| TXT | `@` | `v=spf1 ip4:179.66.153.232 -all` |
| TXT | `mail._domainkey` | `v=DKIM1; h=sha256; k=rsa; p=...` (llave publica de `mail.txt`) |
| TXT | `_dmarc` | `v=DMARC1; p=none; adkim=r; aspf=r` |
| PTR | `179.66.153.232` | `dianovaa.com` |

Comprobado con un correo real: Gmail reporta **SPF PASS, DKIM PASS (dianovaa.com) y DMARC PASS**,
y el correo de verificacion del registro llega a la bandeja de entrada.

### SMS con Brevo

Se activa con una API key de Brevo (*SMTP & API → API Keys*) y creditos de
SMS comprados en la cuenta. En `/etc/dianova-pf/application.properties`:

```properties
dianova.notificaciones.brevo.habilitado=true
dianova.notificaciones.brevo.api-key=xkeysib-...
dianova.notificaciones.brevo.remitente=Dianova
dianova.notificaciones.frontend-url=https://dianovaa.com
dianova.auth.exponer-token-recuperacion=false
dianova.auth.exponer-token-verificacion=false
```

El backend llama a `POST https://api.brevo.com/v3/transactionalSMS/send`
con el header `api-key`; el numero se manda con lada y sin el `+`.
Brevo no se usa para el correo: la rubrica exige Postfix propio.

---

## Despliegue en el VPS

VPS Ubuntu 24.04 con Java 21, MySQL 8, Nginx y Certbot. Los archivos estan en `deploy/`:

| Pieza | Donde vive en el VPS |
|---|---|
| Backend: `dianova-api.jar` como servicio [`dianova-pf.service`](deploy/dianova-pf.service) | `/opt/dianova-pf`, escucha solo en `127.0.0.1:8080` |
| Configuracion real (a partir de [`application-vps.properties.example`](deploy/application-vps.properties.example)) | `/etc/dianova-pf/application.properties`, permisos `640`; la contrasena de la BD y el secreto JWT se generan en el servidor con `openssl` |
| Frontend: build estatico de Vite (`VITE_API_URL=/api npm run build`) | `/var/www/dianova-pf` |
| Nginx con HTTPS de Let's Encrypt ([`nginx-dianova-pf.conf`](deploy/nginx-dianova-pf.conf)) | sirve el frontend y pasa `/api/` al JAR |
| Base de datos `dianova_pf` con su propio usuario | MySQL local; Flyway crea las tablas al arrancar |

Actualizar una version:

```bash
# en la maquina de desarrollo
mvn -f backend/pom.xml package -DskipTests
(cd frontend && VITE_API_URL=/api npm run build)
scp backend/target/dianova-api.jar root@179.66.153.232:/opt/dianova-pf/
scp -r frontend/dist/* root@179.66.153.232:/var/www/dianova-pf/
# en el VPS
chmod -R a+rX /var/www/dianova-pf && systemctl restart dianova-pf
```

Comprobar que todo responde:

```bash
systemctl status dianova-pf --no-pager      # servicio activo
curl -s https://dianovaa.com/api/salud      # API detras de Nginx
journalctl -u dianova-pf -n 50 --no-pager   # ultimas lineas del log
```

---

## Pendientes

- [x] **Frontend** React + Vite: login, registro con verificacion, recuperar/restablecer, resumen, tareas, materias, calendario, mi perfil y usuarios por rol (ADMIN gestiona, DOCENTE consulta estudiantes).
- [x] **VPS**: MySQL, el JAR con systemd, el build estatico con Nginx y HTTPS con Let's Encrypt en https://dianovaa.com.
- [x] **Correo** con Postfix + OpenDKIM (SPF, DKIM y DMARC en PASS).
- [ ] **SMS**: API key y creditos de Brevo en el VPS.
- [x] **Prototipo en Figma** con paleta y logotipo.
- [ ] **PTR** de `179.66.153.232` apuntando a `dianovaa.com` (se cambia en el panel de Hostinger).
