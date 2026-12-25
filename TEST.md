# TEST.md

# Documentación de pruebas de BetterTeams

Este archivo describe el sistema de pruebas automatizadas del proyecto **BetterTeams**, cómo ejecutarlas, cómo escribir nuevas pruebas y qué cobertura se mantiene actualmente.

---

## 1. Stack de pruebas

| Herramienta | Versión | Propósito |
|---|---|---|
| **JUnit 5 (Jupiter)** | 6.0.3 (BOM) | Framework de pruebas unitarias |
| **Mockito** | 5.23.0 (BOM) | Creación de mocks y espías |
| **AssertJ** | 3.27.7 | Assertiones fluidas y legibles |
| **JaCoCo** | 0.8.14 | Medición de cobertura de código |
| **Maven Surefire** | 3.5.5 | Ejecución de pruebas en el build |

Todas las dependencias de prueba están declaradas en el `pom.xml` del módulo principal (`BetterTeams/pom.xml`) bajo el scope `test`:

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

El código de prueba se encuentra en:

```
BetterTeams/src/test/java/com/booksaw/betterTeams/
├── extension/
│   ├── ExtensionClassLoaderTest.java
│   ├── ExtensionInfoTest.java
│   ├── ExtensionLoaderTest.java
│   ├── ExtensionManagerTest.java
│   ├── ExtensionTestUtil.java
│   └── TestExtensionImpl.java
└── integrations/
    └── placeholder/
        └── TeamPlaceholdersTest.java
```

### Paquetes de prueba

| Paquete | Qué prueba |
|---|---|
| `com.booksaw.betterTeams.extension` | Sistema de extensiones: cargador de clases, información de extensión, gestor, utilidades, implementación de prueba |
| `com.booksaw.betterTeams.integrations.placeholder` | Integración con PlaceholderAPI: `TeamPlaceholders` |

---

## 3. Cómo ejecutar las pruebas

Desde la raíz del repositorio (`BetterTeams/`):

```bash
# Ejecutar todas las pruebas del proyecto (módulo principal + extensiones)
mvn test

# Ejecutar pruebas solo del módulo principal del plugin
mvn -pl BetterTeams test

# Ejecutar pruebas y generar reporte de cobertura JaCoCo
mvn -pl BetterTeams test jacoco:report

# Ejecutar pruebas saltándose la compilación de prueba (solo si ya compilaste)
mvn -pl BetterTeams surefire:test

# Ejecutar una clase de prueba específica
mvn -pl BetterTeams test -Dtest=TeamPlaceholdersTest

# Ejecutar pruebas con salida detallada
mvn -pl BetterTeams test -Dtest=ExtensionManagerTest -DfailIfNoTests=false
```

### Donde se guardan los resultados

- **Informes de Surefire:** `BetterTeams/target/surefire-reports/`
- **Reporte de cobertura JaCoCo:** `BetterTeams/target/site/jacoco/` (después de ejecutar `mvn test` o `jacoco:report`)
- **Javadocs (perfil javadocs):** `target/site/apidocs/` (requiere el perfil `javadocs`)

---

## 4. Cómo escribir una nueva prueba

### Convenciones del proyecto

1. **Nombre de clase:** Termina en `Test` (ej. `MiClaseTest.java`), según la regla de EditorConfig `ij_java_test_name_suffix = Test`.
2. **Paquete:** Debe reflejar el paquete de la clase bajo prueba, dentro de `src/test/java/com/booksaw/betterTeams/`.
3. **Framework:** JUnit 5 (`org.junit.jupiter.api.*`).
4. **Mocks:** Mockito (`org.mockito.Mockito.*`, `org.mockito.junit.jupiter.MockitoExtension`).
5. **Assertiones:** AssertJ (`org.assertj.core.api.Assertions.*`).
6. **Cada prueba debe ser independiente:** no depender del estado de otras pruebas.

### Ejemplo de prueba unitaria (plantilla)

```java
package com.booksaw.betterTeams.micomponente;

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

> Nota: Como BetterTeams es un plugin de Bukkit/Spigot, muchas clases dependen del servidor (`Bukkit`, `Player`, `OfflinePlayer`, etc.). Usa Mockito para mockear estas dependencias en lugar de iniciar un servidor real.

### Directrices específicas

- No escribas pruebas de integración que requieran un servidor Minecraft real a menos que sea estrictamente necesario y esté justificado.
- Usa `@ExtendWith(MockitoExtension.class)` para inicializar mocks automáticamente.
- Usa `assertThat(...).isEqualTo(...)` / `isTrue()` / `isNull()` / `throws(...)` de AssertJ.
- Verifica interacciones con `verify(...)` cuando sea relevante.
- No dejes pruebas comentadas o `@Disabled` sin justificación en un comentario.

---

## 5. Cobertura de pruebas (JaCoCo)

El proyecto configura JaCoCo en el `pom.xml` del módulo principal:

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

Después de ejecutar `mvn test`, el reporte de cobertura HTML estará disponible en:

```
BetterTeams/target/site/jacoco/index.html
```

---

## 6. Integración continua (GitHub Actions)

El workflow `maven-build.yml` ejecuta `mvn --batch-mode clean verify` en cada push o pull request a `master` (cuando cambian archivos `.java` o `pom.xml`). Esto incluye:

1. Compilación del código fuente
2. Ejecución de pruebas unitarias (Surefire)
3. Generación de reporte de cobertura (JaCoCo)
4. Empaquetado del JAR (con maven-shade-plugin)

Si las pruebas fallan, el build se marca como fallido y el PR no debe mergearse hasta que se corrijan.

---

## 7. Checklist antes de enviar un PR con cambios de código

- [ ] Se ejecutaron todas las pruebas: `mvn -pl BetterTeams test`
- [ ] Todas las pruebas pasan (ningún fallo en Surefire)
- [ ] Se agregaron pruebas para la funcionalidad nueva o modificada
- [ ] Se siguió la convención de nombres `*Test.java`
- [ ] Se usaron JUnit 5 + Mockito + AssertJ
- [ ] Las pruebas son independientes y no comparten estado mutable
- [ ] Se mockearon las dependencias de Bukkit/Spigot en lugar de iniciar un servidor real
- [ ] Se revisó el reporte de cobertura JaCoCo para verificar que el código nuevo esté cubierto

---

## 8. Recursos relacionados

- **CONTRIBUTING.md** — Guía de contribución (incluye sección sobre pruebas)
- **AGENTS.md** — Instrucciones para agentes de IA (estructura, reglas de estilo, build)
- **README.md** — Documentación general del proyecto
- **CHANGELOG.md** — Historial de cambios (incluye correcciones de bugs relevantes para pruebas)
- **Javadocs:** https://betterteams.booksaw.dev/apidocs/index.html
