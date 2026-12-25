# TEST.md

# DocumentaciÃ³n de pruebas de AGX Clans

Este archivo describe el sistema de pruebas automatizadas del proyecto **AGX Clans**, cÃ³mo ejecutarlas, cÃ³mo escribir nuevas pruebas y quÃ© cobertura se mantiene actualmente.

---

## 1. Stack de pruebas

| Herramienta | VersiÃ³n | PropÃ³sito |
|---|---|---|
| **JUnit 5 (Jupiter)** | 6.0.3 (BOM) | Framework de pruebas unitarias |
| **Mockito** | 5.23.0 (BOM) | CreaciÃ³n de mocks y espÃ­as |
| **AssertJ** | 3.27.7 | Assertiones fluidas y legibles |
| **JaCoCo** | 0.8.14 | MediciÃ³n de cobertura de cÃ³digo |
| **Maven Surefire** | 3.5.5 | EjecuciÃ³n de pruebas en el build |

Todas las dependencias de prueba estÃ¡n declaradas en el `pom.xml` del mÃ³dulo principal (`AGX Clans/pom.xml`) bajo el scope `test`:

```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter-api</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter-engine</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.assertj</groupId>
    <artifactId>assertj-core</artifactId>
    <scope>test</scope>
</dependency>
```

---

## 2. Estructura de las pruebas

El cÃ³digo de prueba se encuentra en:

```
AGX Clans/src/test/java/com/booksaw/AGX Clans/
â”œâ”€â”€ extension/
â”‚   â”œâ”€â”€ ExtensionClassLoaderTest.java
â”‚   â”œâ”€â”€ ExtensionInfoTest.java
â”‚   â”œâ”€â”€ ExtensionLoaderTest.java
â”‚   â”œâ”€â”€ ExtensionManagerTest.java
â”‚   â”œâ”€â”€ ExtensionTestUtil.java
â”‚   â””â”€â”€ TestExtensionImpl.java
â””â”€â”€ integrations/
    â””â”€â”€ placeholder/
        â””â”€â”€ TeamPlaceholdersTest.java
```

### Paquetes de prueba

| Paquete | QuÃ© prueba |
|---|---|
| `com.booksaw.AGX Clans.extension` | Sistema de extensiones: cargador de clases, informaciÃ³n de extensiÃ³n, gestor, utilidades, implementaciÃ³n de prueba |
| `com.booksaw.AGX Clans.integrations.placeholder` | IntegraciÃ³n con PlaceholderAPI: `TeamPlaceholders` |

---

## 3. CÃ³mo ejecutar las pruebas

Desde la raÃ­z del repositorio (`AGX Clans/`):

```bash
# Ejecutar todas las pruebas del proyecto (mÃ³dulo principal + extensiones)
mvn test

# Ejecutar pruebas solo del mÃ³dulo principal del plugin
mvn -pl AGX Clans test

# Ejecutar pruebas y generar reporte de cobertura JaCoCo
mvn -pl AGX Clans test jacoco:report

# Ejecutar pruebas saltÃ¡ndose la compilaciÃ³n de prueba (solo si ya compilaste)
mvn -pl AGX Clans surefire:test

# Ejecutar una clase de prueba especÃ­fica
mvn -pl AGX Clans test -Dtest=TeamPlaceholdersTest

# Ejecutar pruebas con salida detallada
mvn -pl AGX Clans test -Dtest=ExtensionManagerTest -DfailIfNoTests=false
```

### Donde se guardan los resultados

- **Informes de Surefire:** `AGX Clans/target/surefire-reports/`
- **Reporte de cobertura JaCoCo:** `AGX Clans/target/site/jacoco/` (despuÃ©s de ejecutar `mvn test` o `jacoco:report`)
- **Javadocs (perfil javadocs):** `target/site/apidocs/` (requiere el perfil `javadocs`)

---

## 4. CÃ³mo escribir una nueva prueba

### Convenciones del proyecto

1. **Nombre de clase:** Termina en `Test` (ej. `MiClaseTest.java`), segÃºn la regla de EditorConfig `ij_java_test_name_suffix = Test`.
2. **Paquete:** Debe reflejar el paquete de la clase bajo prueba, dentro de `src/test/java/com/booksaw/AGX Clans/`.
3. **Framework:** JUnit 5 (`org.junit.jupiter.api.*`).
4. **Mocks:** Mockito (`org.mockito.Mockito.*`, `org.mockito.junit.jupiter.MockitoExtension`).
5. **Assertiones:** AssertJ (`org.assertj.core.api.Assertions.*`).
6. **Cada prueba debe ser independiente:** no depender del estado de otras pruebas.

### Ejemplo de prueba unitaria (plantilla)

```java
package com.booksaw.AGX Clans.micomponente;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MiComponenteTest {

    @Mock
    private Main plugin; // mockea dependencias de Bukkit/Spigot

    private MiComponente componente;

    @BeforeEach
    void setUp() {
        componente = new MiComponente(plugin);
    }

    @Test
    void debeHacerAlgoCuandoSeCumpleLaCondicion() {
        // Arrange
        when(plugin.getConfig()).thenReturn(...);

        // Act
        boolean resultado = componente.metodo();

        // Assert
        assertThat(resultado).isTrue();
        verify(plugin, times(1)).getConfig();
    }
}
```

> Nota: Como AGX Clans es un plugin de Bukkit/Spigot, muchas clases dependen del servidor (`Bukkit`, `Player`, `OfflinePlayer`, etc.). Usa Mockito para mockear estas dependencias en lugar de iniciar un servidor real.

### Directrices especÃ­ficas

- No escribas pruebas de integraciÃ³n que requieran un servidor Minecraft real a menos que sea estrictamente necesario y estÃ© justificado.
- Usa `@ExtendWith(MockitoExtension.class)` para inicializar mocks automÃ¡ticamente.
- Usa `assertThat(...).isEqualTo(...)` / `isTrue()` / `isNull()` / `throws(...)` de AssertJ.
- Verifica interacciones con `verify(...)` cuando sea relevante.
- No dejes pruebas comentadas o `@Disabled` sin justificaciÃ³n en un comentario.

---

## 5. Cobertura de pruebas (JaCoCo)

El proyecto configura JaCoCo en el `pom.xml` del mÃ³dulo principal:

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.14</version>
    <executions>
        <execution>
            <goals><goal>prepare-agent</goal></goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals><goal>report</goal></goals>
        </execution>
    </executions>
</plugin>
```

DespuÃ©s de ejecutar `mvn test`, el reporte de cobertura HTML estarÃ¡ disponible en:

```
AGX Clans/target/site/jacoco/index.html
```

---

## 6. IntegraciÃ³n continua (GitHub Actions)

El workflow `maven-build.yml` ejecuta `mvn --batch-mode clean verify` en cada push o pull request a `master` (cuando cambian archivos `.java` o `pom.xml`). Esto incluye:

1. CompilaciÃ³n del cÃ³digo fuente
2. EjecuciÃ³n de pruebas unitarias (Surefire)
3. GeneraciÃ³n de reporte de cobertura (JaCoCo)
4. Empaquetado del JAR (con maven-shade-plugin)

Si las pruebas fallan, el build se marca como fallido y el PR no debe mergearse hasta que se corrijan.

---

## 7. Checklist antes de enviar un PR con cambios de cÃ³digo

- [ ] Se ejecutaron todas las pruebas: `mvn -pl AGX Clans test`
- [ ] Todas las pruebas pasan (ningÃºn fallo en Surefire)
- [ ] Se agregaron pruebas para la funcionalidad nueva o modificada
- [ ] Se siguiÃ³ la convenciÃ³n de nombres `*Test.java`
- [ ] Se usaron JUnit 5 + Mockito + AssertJ
- [ ] Las pruebas son independientes y no comparten estado mutable
- [ ] Se mockearon las dependencias de Bukkit/Spigot en lugar de iniciar un servidor real
- [ ] Se revisÃ³ el reporte de cobertura JaCoCo para verificar que el cÃ³digo nuevo estÃ© cubierto

---

## 8. Recursos relacionados

- **CONTRIBUTING.md** â€” GuÃ­a de contribuciÃ³n (incluye secciÃ³n sobre pruebas)
- **AGENTS.md** â€” Instrucciones para agentes de IA (estructura, reglas de estilo, build)
- **README.md** â€” DocumentaciÃ³n general del proyecto
- **CHANGELOG.md** â€” Historial de cambios (incluye correcciones de bugs relevantes para pruebas)
- **Javadocs:** https://AGX Clans.booksaw.dev/apidocs/index.html

