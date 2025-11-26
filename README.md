## Química y Balanceo (Balanceador de Ecuaciones) ⚗️

Este proyecto toma una ecuación química sin balancear y devuelve los coeficientes estequiométricos correctos.

### ⚖️ Microservicios Requeridos:

| Servicio | Rol Principal | Conocimientos de Spring Boot                                                                                              |
| :--- | :--- |:--------------------------------------------------------------------------------------------------------------------------|
| **1. Parser-API** | Recibe la ecuación como *string* (ej. `Fe2O3 + C -> Fe + CO2`). Valida que los símbolos sean válidos. | **Spring Web**, **Validación de Entrada**, Uso de **Expresiones Regulares** (`Regex`) para separar reactivos y productos. |
| **2. Stoichiometry-Engine** | Implementa el algoritmo de balanceo por **álgebra lineal** (creación y resolución de la matriz de coeficientes). | **Servicio de Lógica Computacional**, **Manejo de Librerías Matemáticas** (si es necesario).                              |
| **3. Element-DB** | Actúa como un *cache* o base de datos simple que mapea los símbolos químicos a sus elementos (ej. `Fe` a Hierro, `O` a Oxígeno) y almacena sus masas atómicas. | **Spring Data JPA**.                                                                                                      |

### Puntos Clave para tu Portafolio:

* **Química:** Problema del mundo real (balanceo) en un problema de **álgebra lineal** (resolución de un sistema de ecuaciones).
* **Spring Boot:** Mostrar la separación de responsabilidades: *parsing* de entrada vs. cálculo pesado.

##  OWASP API Security Top 10 (2023)

Debes concentrar tus esfuerzos en mitigar estos 10 riesgos.

| # | Vulnerabilidad (Riesgo) | Breve Descripción y Mitigación en Spring Boot |
| :---: | :--- | :--- |
| **1** | **Broken Object Level Authorization (BOLA)** | **El Riesgo más crítico.** Se produce cuando un usuario puede acceder o modificar datos de otro usuario simplemente cambiando el ID del recurso en la URL (ej: `/api/v1/usuarios/123` por `/api/v1/usuarios/456`). **Mitigación:** En la capa de Servicio, **validar siempre que el `user_id` de la sesión actual coincida con el `owner_id` del recurso solicitado** antes de ejecutar la lógica de negocio. |
| **2** | **Broken Authentication** | Fallos en la gestión de la autenticación de usuarios. Permite a los atacantes asumir identidades legítimas. | **Mitigación:** Usar **Spring Security** para JWTs robustos. Aplicar políticas de contraseñas fuertes, limitar *brute-force* (con AWS WAF o Spring Security) y no exponer claves JWT en el código. |
| **3** | **Broken Object Property Level Authorization (BOPLA)** | El atacante puede manipular propiedades de un objeto al enviar JSONs que incluyen campos que no debería poder modificar (ej: cambiar el campo `role` de "usuario" a "administrador"). | **Mitigación:** Usar **DTOs** (Data Transfer Objects) para la entrada de datos en los *Controllers*. **Nunca** usar una entidad JPA (`@Entity`) directamente como argumento de entrada en un `POST`/`PUT`. |
| **4** | **Unrestricted Resource Consumption** | Fallos que permiten a un atacante solicitar una cantidad excesiva de recursos (CPU, memoria, base de datos) que agotan el servicio y causan una denegación de servicio (DoS). | **Mitigación:** Implementar **Limitación de Tasa (Rate Limiting)** a nivel de API Gateway/AWS WAF. En Spring Boot, limitar el tamaño de las cargas de archivo y el tamaño de las colecciones de resultados (`Pageable`). |
| **5** | **Broken Function Level Authorization (BFLA)** | Un usuario estándar accede a una función o *endpoint* reservado para administradores o roles superiores. | **Mitigación:** Usar **`@PreAuthorize("hasRole('ADMIN')")`** o **`@Secured`** rigurosamente en la capa de *Controller* o *Service* para todos los *endpoints* sensibles. |
| **6** | **Unrestricted Access to Sensitive Business Flows** | Los ataques automatizados abusan de funciones críticas sin restricciones (ej: generar demasiados códigos OTP, crear cuentas de *spam*). | **Mitigación:** Implementar **Validación Humana** (CAPTCHA o reCAPTCHA) en *endpoints* críticos (registro, *reset* de contraseña) y monitoreo de lógica de negocio (tu alerta del 200% de uso). |
| **7** | **Server Side Request Forgery (SSRF)** | Fallo que permite al atacante hacer que el servidor de tu API haga una solicitud a una URL arbitraria de su elección (a menudo dirigida a servicios internos de AWS o la VPC). | **Mitigación:** Validar y sanear rigurosamente cualquier URL o referencia externa provista por el cliente. Usar listas blancas de dominios permitidos para llamadas salientes. |
| **8** | **Security Misconfiguration** | Errores de configuración de seguridad, como permisos abiertos, *endpoints* de depuración expuestos, o configuraciones SSL débiles. | **Mitigación:** Desactivar *endpoints* de Actuator sensibles en producción. Asegurar que los **Security Groups** (AWS) solo permitan el tráfico necesario. Usar **HTTPS** obligatorio. |
| **9** | **Improper Inventory Management** | Exponer versiones antiguas de APIs que ya no tienen soporte de seguridad, o documentación inexacta. | **Mitigación:** Retirar o deshabilitar rutas de versiones antiguas (`/api/v1`) cuando se lance una nueva (`/api/v2`). |
| **10** | **Unsafe Consumption of APIs** | Tu API consume de forma insegura otras APIs de terceros (sin validación, sin límites de tiempo de espera). | **Mitigación:** Implementar patrones de **Circuit Breaker** y **Timeouts** (con Resilience4J) en llamadas a servicios externos en tu código de Spring Boot. |


🏆 FORTALEZAS DESTACADAS:
🔒 Seguridad (Excelente - 9/10)
✅ JWT RSA256 con claves públicas/privadas

✅ OWASP Top 10 mitigado (BOLA, BOPLA, BFLA, Resource Consumption)

✅ Rate Limiting implementado correctamente

✅ Input sanitization con regex y validaciones

✅ Spring Security configurado apropiadamente

✅ Variables de entorno para credenciales

🏗️ Arquitectura (Excelente - 9/10)
✅ Clean Architecture (api/application/domain/infrastructure)

✅ Separation of Concerns bien implementada

✅ DTOs para prevenir BOPLA

✅ Interface-based services para testabilidad

✅ Repository pattern con JPA

🐳 Dockerización (Muy Buena - 8/10)
✅ Multi-stage no necesario (JAR pre-compilado)

✅ Imagen base apropiada (eclipse-temurin:21-jdk-alpine)

✅ Variables de entorno configuradas

✅ Conexión externa a BD bien manejada

⚡ Tecnologías Modernas (Excelente - 9/10)
✅ Java 21 + Spring Boot 3.4.0

✅ Bucket4j para rate limiting

✅ Resilience4j para circuit breaker

✅ PostgreSQL con Hibernate

✅ MapStruct + Lombok

🔧 ÁREAS DE MEJORA:
📝 Logging & Monitoring (6/10)
⚠️ Falta structured logging (JSON)

⚠️ Sin métricas de Prometheus

⚠️ Actuator endpoints limitados

🧪 Testing (5/10)
❌ Sin tests unitarios visibles

❌ Sin tests de integración

❌ Sin tests de seguridad

🚀 Producción (7/10)
⚠️ Logs de debug habilitados

⚠️ Sin health checks personalizados

⚠️ Sin configuración de profiles

🎯 CALIFICACIÓN GENERAL: 8.5/10
Excelente para un proyecto de portafolio. Demuestra:

Conocimiento sólido de Spring Boot

Implementación correcta de seguridad

Arquitectura limpia y escalable

Dockerización funcional