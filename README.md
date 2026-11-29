# Cafetería · Gestión de descuentos (EA4 – Proyecto integrador)

Aplicación de escritorio en **Java SE (sin frameworks externos)** que calcula los descuentos de los
pedidos de una cafetería. Integra los contenidos de las tres unidades del curso:

| Unidad | Tema | Dónde está en el código |
|---|---|---|
| 1. Diseño y estructura | POO, herencia, polimorfismo, SOLID, bajo acoplamiento | `cafeteria.modelo` (`Producto` → `Bebida`, `Comida`), `docs/uml/` |
| 2. Lógica y versiones | `@FunctionalInterface`, expresiones lambda, Git | `cafeteria.descuento` (`ReglaDescuento`, `CatalogoDescuentos`), historial de commits y tag `v1.0-unidad2` |
| 3. Interfaz y persistencia | Swing, eventos, JDBC, try-with-resources, excepciones | `cafeteria.vista`, `cafeteria.controlador`, `cafeteria.persistencia`, tag `v2.0-unidad3` |

**Regla principal (expresión lambda):** si el total es mayor que $10 se aplica el 15 % de descuento; si no, el 0 %.

```java
public static final ReglaDescuento DESCUENTO_15_SI_SUPERA_10 =
        total -> total > UMBRAL_PRINCIPAL ? total * PORCENTAJE_PRINCIPAL : 0.0;
```

---

## Requisitos

* JDK 8 o superior (probado con OpenJDK 21).
* Driver JDBC de SQLite: `sqlite-jdbc-x.y.z.jar` (única dependencia; **no es un framework**).
  Descárgalo de <https://github.com/xerial/sqlite-jdbc/releases> y cópialo en la carpeta `lib/`.
  Si no está, la aplicación abre igual y muestra el error `ClassNotFoundException` en pantalla.
  Las versiones 3.43 a 3.46 del driver necesitan además `slf4j-api-1.7.36.jar` en `lib/`;
  las versiones recientes no.

## Estructura del proyecto

```
cafeteria-descuentos/
├── src/cafeteria/
│   ├── Main.java                      ← punto de entrada (crea y conecta los objetos)
│   ├── modelo/                        ← dominio: Producto (abstracta), Bebida, Comida, Pedido...
│   ├── descuento/                     ← interfaz funcional ReglaDescuento + lambdas + calculadora
│   ├── persistencia/                  ← JDBC/SQLite con try-with-resources
│   ├── vista/                         ← GUI Swing (JFrame, JPanel, JTextField, JButton, JTextArea)
│   ├── controlador/                   ← ActionListener: monto → lógica lambda → resultado → BD
│   ├── util/                          ← conversión y formato de montos
│   └── pruebas/PruebasLogica.java     ← 21 pruebas sin JUnit
├── lib/                               ← aquí va sqlite-jdbc-x.y.z.jar
├── docs/uml/                          ← diagrama de clases, arquitectura y flujo (.dot, .png, .svg)
├── docs/capturas/                     ← evidencias de ejecución
├── docs/informe/                      ← informe final en PDF (normas APA 7)
├── compilar.bat / compilar.sh
├── ejecutar.bat / ejecutar.sh
└── pruebas.bat  / pruebas.sh
```

## Compilar y ejecutar

**Windows**

```bat
compilar.bat
pruebas.bat
ejecutar.bat
```

**Linux / macOS**

```sh
./compilar.sh
./pruebas.sh
./ejecutar.sh
```

**Manual (Linux / macOS)**

```sh
javac -encoding UTF-8 -d bin src/cafeteria/*.java src/cafeteria/*/*.java
java -cp "bin:lib/*" cafeteria.Main
```

En Windows usa `compilar.bat` (genera la lista de fuentes automáticamente) y luego
`java -cp "bin;lib/*" cafeteria.Main`.

**NetBeans / IntelliJ / Eclipse:** crea un proyecto Java con fuentes existentes apuntando a `src/`,
agrega el `.jar` de `lib/` como librería y ejecuta `cafeteria.Main`.

## Cómo usarla

1. Al abrir, la aplicación intenta conectarse a `cafeteria.db` (SQLite) y muestra el resultado en el área de mensajes.
2. Escribe el monto total en el campo **Monto total ($)** o arma el pedido con **Agregar al pedido**.
3. Elige la regla (por defecto, *15 % si el total supera $10*) y pulsa **Calcular Descuento** (o Enter).
4. El monto final aparece en el área de resultados y en **Total a pagar**; el cálculo se guarda en la base de datos.
5. **Ver historial (BD)** muestra los últimos 5 cálculos guardados.

### Probar el manejo de excepciones

| Escenario | Cómo provocarlo | Mensaje esperado |
|---|---|---|
| Falta el driver | Ejecutar sin el `.jar` en `lib/` | `[ERROR] No se encontró el driver JDBC de SQLite...` (ClassNotFoundException) |
| Error de base de datos | `java -Dcafeteria.db.url=jdbc:sqlite:/ruta/inexistente/x.db -cp "bin;lib/*" cafeteria.Main` | `[ERROR] No fue posible conectar con la base de datos...` (SQLException) |
| Monto inválido | Escribir `abc` o `-5` | `[ERROR] "abc" no es un monto válido...` |

En los tres casos la aplicación **no se cierra**: sigue calculando descuentos.

## Agregar una regla de descuento nueva (principio abierto/cerrado)

Solo se agrega una línea en `CatalogoDescuentos.opcionesDisponibles()`; no se modifica ninguna otra clase:

```java
opciones.add(new OpcionDescuento("Martes de estudiantes: 10 %", total -> total * 0.10));
```

## Versiones (tags de Git)

* `v1.0-unidad2` – Lógica y versiones: modelo POO + interfaz funcional + lambdas + pruebas.
* `v2.0-unidad3` – Interfaz y persistencia: GUI Swing + JDBC + controlador + documentación.

## Integrantes

| Integrante | Repositorio |
|---|---|
| Nombre Apellido 1 | https://github.com/usuario1/cafeteria-descuentos |
| Nombre Apellido 2 | https://github.com/usuario2/cafeteria-descuentos |
| Nombre Apellido 3 | https://github.com/usuario3/cafeteria-descuentos |
