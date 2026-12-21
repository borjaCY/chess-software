# chess-software

Sistema de salas para jugar al ajedrez entre dos usuarios, con un frontend y un backend separados y arquitectura hexagonal en ambos.

Proyecto de Ingeniería del Software II (ULPGC).

## Estructura

| Módulo | Qué es |
| --- | --- |
| `game-service` | Backend: salas, partidas, validación de movimientos y persistencia (Javalin) |
| `chess-client` | Frontend: tablero, creación y unión a salas (en construcción) |

## Requisitos

- JDK 26
- Maven 3.9 o superior

## Compilar

```bash
mvn compile
```

> README en construcción: se irá completando con la arquitectura, el contrato de comunicación, las capturas y la verificación.
