# 🛡️ API Manager - Authorization Server

Proyecto de portafolio que implementa un **Authorization Server con Spring Boot 3 y Spring Authorization Server**, soportando:

- **Authorization Code con PKCE** (para SPAs / Frontend Angular).
- **Client Credentials (client_id / client_secret)** para integraciones de backend a backend.
- Tokens **JWT firmados**, expuestos con endpoint **JWKS**.
- **Dockerfile multi-stage** para empaquetado y despliegue en contenedores.

---

## ⚙️ Tecnologías

- **Java 21**
- **Spring Boot 3.3.x**
- **Spring Security 6.4.x**
- **Spring Authorization Server 1.4.x**
- **JUnit 5 / Mockito** para testing
- **Docker** y **GitHub Actions** para CI/CD
- **Google Cloud Run** (target deployment)

---

## 📦 Estructura del proyecto

apimanager/
├── src/main/java/com/security/apimanager
│ ├── config/ # Configuración de seguridad y autorización
│ ├── ... # Código fuente
├── src/test/java/... # Tests unitarios con JUnit + Mockito
├── pom.xml # Maven build
├── Dockerfile # Build multi-stage (Maven + JRE)
├── .env # Variables de entorno
└── README.md

🔐 Endpoints principales

/oauth2/authorize → Endpoint de autorización (PKCE / Authorization Code)

/oauth2/token → Intercambio de code o client_credentials

/oauth2/jwks → JWK Set para validación de tokens

/userinfo → Endpoint de OIDC User Info

/.well-known/openid-configuration → Metadata OIDC