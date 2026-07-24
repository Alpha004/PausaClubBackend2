# reflect-config.json en Quarkus GraalVM Native

Guia completa sobre reflexion en modo nativo, por que es necesaria y como resolverla.

---

## Tabla de Contenidos

1. [El Problema: JVM vs Native](#el-problema-jvm-vs-native)
2. [Que es reflect-config.json](#que-es-reflect-configjson)
3. [Sintaxis y Opciones](#sintaxis-y-opciones)
4. [Casos de Estudio Reales](#casos-de-estudio-reales)
5. [Errores Comunes y sus Soluciones](#errores-comunes-y-sus-soluciones)
6. [Buenas Practicas](#buenas-practicas)

---

## El Problema: JVM vs Native

### Java normal (JVM)

En JVM clasico, Java tiene **reflexion completa en runtime**. Cualquier clase puede inspeccionarse a si misma, encontrar metodos, constructores, campos, etc. en tiempo de ejecucion:

```java
// Jackson: instanciar una clase dinamicamente
Class.forName("com.example.MiClase").getDeclaredConstructor().newInstance();

// RESTEasy: convertir un String a un Enum
MiEnum.valueOf("VALOR");

// Cosmos SDK: introspectar campos de una entidad
MiEntidad.class.getDeclaredFields();
```

Esto funciona porque el **ClassLoader** carga los metadatos completos de cada clase (bytecode + anotaciones + tipos) y los mantiene en memoria durante toda la vida de la aplicacion.

### GraalVM Native Image

GraalVM **compila Java a binario nativo** (similar a C/C++). El proceso es:

```
Java bytecode → Analisis estatico → Compilacion a C → Binario nativo
```

El binario final:
- **No tiene ClassLoader**
- **No tiene metadatos de clases**
- **No tiene bytecode**
- **No tiene capacidad de reflexion por defecto**

Es como compilar C o Go: una vez compilado, la informacion de tipos se pierde.

### Entonces, que pasa?

Cuando el codigo nativo encuentra:

```java
// Jackson intenta instanciar KafkaEvent
ObjectMapper.readValue(json, KafkaEvent.class);

// El SDK de Cosmos llama valueOf en un enum
Class.getMethod("valueOf", String.class);

// RESTEasy Reactive convierte un query param a enum
TipoMovimiento.valueOf("INGRESO");
```

Sin reflexion registrada, GraalVM lanza:

```
java.lang.NoSuchMethodException: com.example.MiClase.valueOf(java.lang.String)
  at java.lang.Class.checkMethod(DynamicHub.java:1343)
  at java.lang.Class.getMethod(DynamicHub.java:1337)

com.fasterxml.jackson.databind.exc.InvalidDefinitionException:
  Cannot construct instance of KafkaEvent: no delegate- or property-based Creator
  this appears to be a native image, in which case you may need to configure reflection
```

---

## Que es reflect-config.json

Es un archivo JSON que le dice a GraalVM: **"estas clases necesitan reflexion, incluye esta informacion en el binario nativo"**.

GraalVM lo lee **durante la compilacion nativa** y genera codigo nativo (C) que:

1. Registra constructores → para poder instanciar objetos
2. Registra campos → para poder leer/escribir valores
3. Registra metodos → para poder invocar get/set/valueOf/etc.

### Ubicacion estandar

```
src/main/resources/META-INF/native-image/<groupId>/<artifactId>/reflect-config.json
```

Ejemplo:
```
src/main/resources/META-INF/native-image/com.pausaclub/pclub-financial-movement-query-sapi/reflect-config.json
```

GraalVM escanea `META-INF/native-image/` automaticamente. No se necesita ningun flag adicional.

### Flujo interno

```
Compilacion nativa (mvn package -Pnative)
  │
  ├─ GraalVM encuentra META-INF/native-image/.../reflect-config.json
  │
  ├─ Para cada clase en el JSON, GraalVM genera en el binario:
  │   ├─ Codigo para instanciar con reflect-config.json
  │   ├─ Tabla de campos accesibles por reflexion
  │   ├─ Tabla de metodos invocables por reflexion
  │   └─ Metadatos de constructores disponibles
  │
  └─ Binario nativo listo con reflexion limitada pero funcional
```

---

## Sintaxis y Opciones

### Estructura basica

```json
[
  {
    "name": "com.example.MiClase",
    "allPublicConstructors": true,
    "allPublicMethods": true,
    "allDeclaredFields": true,
    "allDeclaredMethods": true,
    "allDeclaredConstructors": true,
    "methods": [
      {"name": "valueOf", "parameterTypes": ["java.lang.String"]},
      {"name": "values", "parameterTypes": []}
    ],
    "fields": [
      {"name": "nombre", "allowWrite": true}
    ]
  }
]
```

### Propiedades disponibles

| Propiedad | Que hace | Cuándo usarla |
|---|---|---|
| `allPublicConstructors` | Registra todos los constructores publicos | Cuando Jackson/CDI necesita instanciar la clase (`new MiClase()`) |
| `allDeclaredConstructors` | Registra TODOS los constructores (incluidos privados) | Cuando se necesita acceder a constructores privados |
| `allPublicMethods` | Registra todos los metodos publicos (incluye heredados) | Cuando se necesita invocar getters, setters, toString, etc. |
| `allDeclaredMethods` | Solo metodos declarados en la clase (NO hereda) | Cuando solo se necesitan metodos propios |
| `allDeclaredFields` | Registra todos los campos declarados | Cuando Jackson/MapStruct necesita acceder a campos directamente |
| `methods` | Registro **explicito** de metodos especificos | Cuando se necesita un metodo particular con su firma exacta |
| `fields` | Registro explicito de campos especificos | Cuando se necesita control de escritura (`allowWrite`) |

### Diferencia critica: allPublicMethods vs methods

Esta es la diferencia que nos tardo horas descubrir:

```json
// PROBLEMA: allPublicMethods NO incluye metodos estaticos heredados
{
  "name": "com.azure.cosmos.AggregateOperator",
  "allPublicMethods": true
}
// Class.getMethod("valueOf", String.class) → NoSuchMethodException

// SOLUCION: Registro explicito con firma
{
  "name": "com.azure.cosmos.AggregateOperator",
  "methods": [
    {"name": "valueOf", "parameterTypes": ["java.lang.String"]},
    {"name": "values", "parameterTypes": []}
  ]
}
// Class.getMethod("valueOf", String.class) → Funciona
```

**Por que?** `valueOf()` es un metodo **estatico heredado** de `java.lang.Enum`. `allPublicMethods` registra metodos publicos pero GraalVM no siempre incluye metodos estaticos heredados en la tabla de reflexion. El registro explicito con `methods` fuerza a GraalVM a incluirlo.

### Sintaxis de methods

```json
"methods": [
  {
    "name": "nombreDelMetodo",
    "parameterTypes": ["java.lang.String", "int"]
  }
]
```

- `name`: nombre exacto del metodo (case-sensitive)
- `parameterTypes`: array de tipos fully-qualified de los parametros
- Si el metodo no tiene parametros: `"parameterTypes": []`

### Sintaxis de fields

```json
"fields": [
  {
    "name": "nombreDelCampo",
    "allowWrite": true,
    "allowUnsafeAccess": false
  }
]
```

- `allowWrite`: permite hacer `field.set(objeto, valor)`
- `allowUnsafeAccess`: acceso unsafe (peligroso, rara vez necesario)

---

## Casos de Estudio Reales

### Caso 1: Enums del SDK de Azure Cosmos DB

**Error:**
```
java.lang.NoSuchMethodException:
  com.azure.cosmos.implementation.query.SortOrder.valueOf(java.lang.String)
```

**Causa:** `JsonSerializable.getList()` del SDK de Cosmos DB usa reflexion para convertir strings a enums:
```java
// Internamente en JsonSerializable.java linea 514:
Class.forName(enumClassName).getMethod("valueOf", String.class);
```

**Solucion:** Registro explicito de TODOS los enums del Cosmos SDK:

```json
{
  "name": "com.azure.cosmos.implementation.query.SortOrder",
  "methods": [
    {"name": "valueOf", "parameterTypes": ["java.lang.String"]},
    {"name": "values", "parameterTypes": []}
  ],
  "allDeclaredFields": true
}
```

**Enumeros registrados (21 en total):**

| Paquete | Enum |
|---|---|
| `query` | SortOrder, AggregateOperator, DistinctQueryType, QueryFeature, ItemType, IndexProperty |
| `implementation` | RemoteStorageType, DataType, SerializationFormattingPolicy, IndexKind, ContentSerializationFormat, CosmosResourceType, EnumerationDirection, UserAgentFeatureFlags |
| `routing` | PartitionKeyComponentType |
| `changefeed.common` | LeaseVersion, ChangeFeedStartFromTypes, StatusCodeErrorType, ChangeFeedMode |
| `changefeed` | ChangeFeedObserverCloseReason |
| `perPartitionCircuitBreaker` | LocationHealthStatus |

> **Nota:** `allPublicMethods` NO funciona para estos enums. Se requiere `methods` explicito porque `valueOf()` es estatico heredado de `java.lang.Enum`.

---

### Caso 2: Enums propios de la aplicacion

**Error:**
```
Failed to create enum: @QueryParam("tipoMovimiento") TipoMovimiento
```

**Causa:** RESTEasy Reactive necesita convertir query params string a enums en runtime.

**Solucion:** Registro con metodos propios + heredados:

```json
{
  "name": "com.pausaclub.infra.adapters.in.model.TipoMovimiento",
  "methods": [
    {"name": "valueOf", "parameterTypes": ["java.lang.String"]},
    {"name": "values", "parameterTypes": []},
    {"name": "fromString", "parameterTypes": ["java.lang.String"]},
    {"name": "value", "parameterTypes": []}
  ],
  "allPublicConstructors": true,
  "allDeclaredFields": true
}
```

> `fromString` y `value` son metodos propios del enum (con `@JsonCreator` y `@JsonValue`).

---

### Caso 3: Clases Lombok (KafkaEvent / KafkaMovimiento)

**Error:**
```
Cannot construct instance of KafkaEvent: cannot deserialize from Object value
(no delegate- or property-based Creator)
this appears to be a native image, in which case you may need to configure reflection
```

**Causa:** Lombok genera `@NoArgsConstructor` y `@AllArgsConstructor` en tiempo de compilacion Java. Pero GraalVM no los ve porque no hay metadatos de reflexion en el binario nativo. Jackson necesita el constructor vacio para instanciar.

**Solucion:**

```json
{
  "name": "com.pausaclub.infra.adapters.in.kafka.KafkaEvent",
  "allPublicConstructors": true,
  "allDeclaredFields": true,
  "allPublicMethods": true
},
{
  "name": "com.pausaclub.infra.adapters.in.kafka.KafkaMovimiento",
  "allPublicConstructors": true,
  "allDeclaredFields": true,
  "allPublicMethods": true
}
```

- `allPublicConstructors` → permite `new KafkaEvent()` (constructor no-arg de Lombok)
- `allDeclaredFields` → permite Jackson acceder a `tipoEvento`, `fechaCreacion`, etc.
- `allPublicMethods` → permite Jackson invocar `getTipoEvento()`, `setTipoEvento()`, etc.

---

## Errores Comunes y sus Soluciones

| Error | Causa | Solucion |
|---|---|---|
| `NoSuchMethodException: Clase.valueOf(String)` | Enum no registrado o `allPublicMethods` insuficiente | Registro explicito con `"methods": [{"name": "valueOf", "parameterTypes": ["java.lang.String"]}]` |
| `InvalidDefinitionException: no Creator` | Clase sin constructor registrado | `allPublicConstructors: true` |
| `InvalidDefinitionException: no setter/field` | Campos no registrados | `allDeclaredFields: true` + `allPublicMethods: true` |
| `ClassNotFoundException` en native | Clase no incluida en el analisis | Agregar al `reflect-config.json` o usar `@RegisterForReflection` en la clase |
| Funciona en JVM pero falla en native | Reflexion implicita en JVM, explicita en native | Siempre registrar clases que usen Jackson, JAX-RS params, o introspeccion |

### Comando para encontrar enums en un JAR

```bash
# Listar todas las clases de un JAR
jar tf mi-biblioteca.jar

# Verificar si una clase es enum
javap -cp mi-biblioteca.jar -p com.example.MiClase
# Si dice "extends java.lang.Enum" → es enum → necesita valueOf/values
```

---

## Buenas Practicas

### 1. Anotacion rapida en la clase (alternativa al JSON)

Si no quieres manejar el JSON, puedes anotar la clase directamente:

```java
@RegisterForReflection
public class MiClase {
    // GraalVM registra automaticamente campos, constructores y metodos
}
```

> Limitacion: `@RegisterForReflection` registra `allPublicMethods` y `allDeclaredFields`, pero NO resuelve el problema de `valueOf()` heredado en enums.

### 2. Orden de debug para errores de reflexion en native

```
1. Identificar la clase que falla (del stack trace)
2. Verificar si es enum (javap -p Clase → "extends java.lang.Enum")
3. Si es enum → methods con valueOf/values explicitos
4. Si es clase Lombok → allPublicConstructors + allDeclaredFields + allPublicMethods
5. Si es clase del SDK de terceros → methods explicitos
6. Rebuild nativo y probar
```

### 3. No mezclar allDeclaredMethods con allPublicMethods

```json
// NO HACER esto (redundante y confuso)
{
  "allDeclaredMethods": true,
  "allPublicMethods": true
}

// Para enums: usar methods explicitos
// Para clases Lombok/POJO: usar allPublicMethods + allPublicConstructors
```

### 4. Si un SDK usa reflexion extensivamente

Busca todas las clases que podria necesitar:

```bash
# Encontrar todos los enums de un JAR
javap -cp biblioteca.jar -p $(jar tf biblioteca.jar | grep '\.class$' | tr '/' '.' | sed 's/\.class//')
```

### 5. Diferencia con Spring Boot

**Spring Boot NO necesita reflect-config.json** porque en JVM, la reflexión está siempre disponible. Spring usa CGLIB/ByteBuddy para generación de proxy en runtime, y Jackson usa reflexión directamente. Todo funciona sin configuración extra.

**Quarkus Native** necesita reflexión explícita porque el binario nativo no tiene metadatos de clases. Es el trade-off por tener arranque en ~50ms y uso de memoria ~30MB vs los ~5s y ~300MB de Spring Boot en JVM.

```
Spring Boot (JVM):  Arranque lento, memoria alta, reflexion gratis
Quarkus (JVM):      Arranque rapido, memoria baja, reflexion gratis
Quarkus (Native):   Arranque instantaneo, memoria minima, reflexion explicita
```

---

## Archivo reflect-config.json final del proyecto

Ubicacion:
```
pclub-financial-movement-query-sapi/
  src/main/resources/META-INF/native-image/com.pausaclub/
    pclub-financial-movement-query-sapi/
      reflect-config.json
```

Contenido completo con 25 clases registradas:

- 21 enums del SDK de Azure Cosmos DB
- 2 enums propios (TipoMovimiento, EstadoMovimiento)
- 2 clases Lombok (KafkaEvent, KafkaMovimiento)

## Fuentes

- https://es.quarkus.io/guides/writing-native-applications-tips
