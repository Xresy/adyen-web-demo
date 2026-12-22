# Adyen Web Demo

A comprehensive Spring Boot application demonstrating Adyen payment integration with both **Sessions Flow** and **Advanced Flow** using the Adyen Web SDK v6.6.0.

**Live demo:** https://desongzhu.com/demo (Adyen TEST environment)

## Features

### 🚀 Dual Payment Flow Support
- **Sessions Flow**: Session-based payments with simplified integration
- **Advanced Flow**: Direct payment methods API with full control
- **Flow Selection UI**: Choose between integration approaches

### 💳 Payment Capabilities
- Adyen Drop-in Component integration
- Support for recurring payments and stored payment methods
- 3DS authentication (both native and redirect)
- Comprehensive payment method support
- Real-time payment status handling

### 🛠 Technical Features
- Clean separation of concerns (MVC pattern)
- Modern, responsive UI with Adyen green theme
- Modal-based payment experience
- Desensitized logging (full request/response JSON at debug level only)
- Input validation with JSON error responses (`{error, message}`; 400 for bad input, 502 for Adyen upstream errors)
- Context-path safe: the same build runs at `http://localhost:8080` locally and under a sub-path (e.g. `/demo`) behind a reverse proxy

## Technology Stack

- **Java 17**
- **Spring Boot 3.5.16**
- **Adyen Java API Library 39.0.0**
- **Adyen Web SDK 6.6.0**
- **Thymeleaf** templates
- **Lombok** for boilerplate reduction

## Project Structure

```
src/main/java/com/example/adyenwebdemo/
├── config/          # Application configuration
├── controller/      # REST and MVC controllers
│   ├── SessionsFlowController.java
│   ├── AdvancedFlowController.java
│   └── ApiExceptionHandler.java  # JSON error responses (400/502/500)
├── model/           # Data models/DTOs
├── service/         # Business logic services
│   ├── SessionsFlowService.java
│   └── AdvancedFlowService.java

src/main/resources/
├── static/          # Static resources (CSS, JS)
│   └── js/
│       ├── sessions-flow.js
│       └── advanced-flow.js
├── templates/       # Thymeleaf templates
│   ├── flow-selection.html
│   ├── sessions-flow.html
│   ├── advanced-flow.html
│   ├── success.html
│   ├── failed.html
│   ├── pending.html
│   ├── advanced-success.html
│   └── advanced-failed.html
└── application.properties
```

## Quick Start

### 1. Configure Adyen Credentials

Update `application.properties` with your Adyen API credentials:

```properties
adyen.api.key=YOUR_API_KEY
adyen.merchant.account=YOUR_MERCHANT_ACCOUNT
adyen.client.key=YOUR_CLIENT_KEY
adyen.hmac.key=YOUR_HMAC_KEY
adyen.api.environment=TEST
```

### 2. Build and Run

```bash
# Build the application
./mvnw clean package

# Run locally (http://localhost:8080)
./mvnw spring-boot:run
```

To run under a sub-path behind a reverse proxy (as in the live demo), set the
context path and the public base URL — `app.base.url` is used to derive the
payment `origin` and fallback `returnUrl`, so it must match how shoppers reach
the app:

```bash
java -jar target/adyen-web-demo-2.1.0.jar \
  --server.servlet.context-path=/demo \
  --app.base.url=https://desongzhu.com/demo
```

### 3. Access the Application

Navigate to `http://localhost:8080` to access the flow selection page.

### Amounts

The amount input on both flow pages is in **major units** (e.g. `10.00` for
€10.00, decimals supported) and defaults to `10.00`. The frontend converts
once to **minor units**; API request bodies therefore carry `amount` in minor
units (e.g. `1000` for €10.00), matching Adyen's API convention.

## Payment Flows

### 🔄 Sessions Flow
**Best for**: Simplified integration with minimal backend logic

1. User configures payment parameters (amount, currency, country)
2. Backend creates Adyen payment session via `/sessions` API
3. Frontend initializes Drop-in component with session data
4. Adyen handles payment processing and returns results
5. Backend retrieves final payment status via session result API

**Key Benefits**:
- Simplified backend implementation
- Adyen handles most payment logic
- Built-in 3DS and redirect handling

### ⚡ Advanced Flow
**Best for**: Full control over payment process and custom logic

1. User configures payment parameters
2. Backend fetches available payment methods via `/paymentMethods` API
3. Frontend displays payment methods using Drop-in component
4. User selects payment method and provides details
5. Backend processes payment via `/payments` API
6. Handle additional actions (3DS, redirects) via `/payments/details` API

**Key Benefits**:
- Full control over payment flow
- Custom business logic integration
- Detailed payment method handling
- Stored payment method support

## API Endpoints

Paths below are relative to the context path (empty locally, `/demo` in the live demo).

### Sessions Flow
- `GET /` - Flow selection page
- `GET /sessions` - Sessions flow page
- `POST /api/sessions` - Create payment session
- `POST /api/sessions/result` - Get session result
- `POST /api/payments/details` - Handle redirect results
- `POST /api/payments/3DSDetails` - Handle 3DS results
- `POST /api/payments/webhook` - Webhook receiver (HMAC verification not yet implemented)
- `GET /success`, `GET /failed`, `GET /pending`, `GET /result` - Result pages

### Advanced Flow
- `GET /advanced` - Advanced flow page
- `POST /advanced/api/paymentMethods` - Get available payment methods
- `POST /advanced/api/payments` - Process payment
- `POST /advanced/api/payments/details` - Handle additional payment actions (all detail fields are passed through)
- `GET /advanced/result`, `GET /advanced/success`, `GET /advanced/failed` - Result pages

### Error Responses

API errors return JSON: `{"error": "...", "message": "..."}` — `400` for
invalid input, `502` for Adyen upstream errors, `500` otherwise.

## Logging

Logging is desensitized by default: info level logs key fields only (merchant
account, amount, result codes). Full request/response JSON, `paymentData` and
webhook payloads are logged at **debug** level only — enable debug locally when
you need the raw payloads, and keep it off in shared/public deployments.

Example (info level):

```
=== ADYEN SESSIONS API REQUEST ===
Merchant Account: YourMerchantAccount
Amount: 1000 EUR (minor units, i.e. €10.00)
```
=== ADYEN SESSIONS API REQUEST ===
Merchant Account: YourMerchantAccount
Amount: 1000 EUR
Full Request JSON: {...}

=== ADYEN SESSIONS API RESPONSE ===
Session ID: CS123...
Full Response JSON: {...}
```

## Configuration Options

### Recurring Payments
- Enable via `enableRecurring` parameter
- Provide `shopperReference` for customer identification
- Automatic stored payment method detection

### 3DS Authentication
- **Sessions Flow**: Configured to prefer native 3DS
- **Advanced Flow**: Configurable 3DS behavior
- Support for both challenge and frictionless flows

## Development

- Spring Boot DevTools is not bundled in the production jar
- Comprehensive error handling and validation
- Clean separation between Sessions and Advanced flows
- Production-ready logging and monitoring

## Production Considerations

- Implement proper HMAC signature validation for webhooks
- Configure appropriate security headers
- Set up proper logging and monitoring
- Use environment-specific configuration
- Implement rate limiting and request validation

## Changelog

### v2.1.0 (2026-12-22)
- Context-path-safe URLs (Thymeleaf `@{}` + JS context path): same build runs on localhost and under `/demo`
- Payment `origin` and fallback `returnUrl` derived from `app.base.url` config instead of hardcoded localhost
- Amount semantics fixed: input in major units (default 10.00, decimals supported), API amounts in minor units; Drop-in display now matches the charged amount
- Input validation with JSON error responses (`{error, message}`; 400/502/500) instead of empty 400s and NPEs
- Advanced flow: added `onPaymentCompleted`/`onPaymentFailed` callbacks and advanced success/failed result pages
- Additional-details handling passes through all detail fields instead of only `threeDSResult`
- Sessions flow: unknown result goes to a polling pending page instead of the success page; `AUTHENTICATED` (3DS passed) is treated as an intermediate state, only `AUTHORISED` counts as success
- Fixed failed/pending templates referencing a missing `flowType` field
- Log desensitization: full JSON payloads moved to debug level
- Spring Boot 3.2.4 → 3.5.16; DevTools removed from the production jar
- Live demo deployed at https://desongzhu.com/demo

### v2.0.0
- Previous release (Sessions + Advanced dual flow)

## Resources

- [Adyen Sessions Flow Documentation](https://docs.adyen.com/online-payments/web-drop-in/sessions-flow/)
- [Adyen Advanced Flow Documentation](https://docs.adyen.com/online-payments/web-drop-in/advanced-flow/)
- [Adyen Web SDK Documentation](https://docs.adyen.com/online-payments/web-drop-in/)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
