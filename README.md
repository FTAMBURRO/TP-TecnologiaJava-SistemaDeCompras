# TP TecJava - Sistema de Compras

Sistema de gestión de compras y usuarios desarrollado en Java, con arquitectura cliente-servidor. Este proyecto fue realizado como trabajo práctico académico, pero está diseñado para ser una base sólida y profesional para sistemas similares.

## Características principales
- Gestión de usuarios (clientes y empleados)
- Gestión de artículos y compras
- Carrito de compras
- Validaciones de datos
- Arquitectura cliente-servidor con comunicación por sockets
- Interfaz gráfica para el cliente (Swing)
- Código modular y organizado

## Estructura del proyecto
```
proyecto-back_TecJava/
  src/
    comunicacion/        # Comunicación entre cliente y servidor
    contenedores/        # Contenedores de datos (usuarios, artículos, compras)
    modelos/             # Modelos de dominio (Usuario, Artículo, Compra, etc.)
    servicios/           # Lógica de negocio y servicios
    servidor/            # Lógica del servidor y sesiones
    validadores/         # Validaciones de datos
proyecto-front_TecJava/
  src/
    cliente/             # Lógica de conexión del cliente
    vistas/              # Interfaz gráfica (Swing)
```

## Tecnologías utilizadas
- Java SE 8+
- Swing (interfaz gráfica)
- Sockets TCP/IP
- Programación orientada a objetos

## Instalación y ejecución
1. Clona este repositorio:
   ```bash
   git clone https://github.com/tuusuario/TP-TecJava-SistemaDeCompras.git
   ```
2. Importa ambos proyectos (`proyecto-back_TecJava` y `proyecto-front_TecJava`) en tu IDE favorito (Eclipse, IntelliJ, VS Code, NetBeans).
3. Compila ambos proyectos.
4. Ejecuta primero el servidor:
   - Ejecuta la clase `MainServidor` en `proyecto-back_TecJava/src/`
5. Ejecuta el cliente:
   - Ejecuta la clase `LoginFrame` en `proyecto-front_TecJava/src/vistas/`


## Créditos
- Autor: Facundo Tamburro
- Trabajo Práctico de Tecnología Java
- Universidad Nacional de Lomas de Zamora

## Licencia
Este proyecto es de uso académico y libre para fines educativos.

---
¡No dudes en contactarme para sugerencias o mejoras!
