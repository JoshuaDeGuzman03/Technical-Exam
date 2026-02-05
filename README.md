

# Technical Exam

This service supports payment checkout creation and payment status retrieval, including validation and error handling.

---

## 📌 Overview

- Create a payment checkout
- Redirect user to payment gateway
- Retrieve payment status using paymentId
- Validate UUID format
- Return clear error responses
- Tested using curl (Windows CMD)

---

## 🛠 Tech Stack

- Java / Kotlin (Quarkus)
- RESTful API (JAX-RS)
- JSON

---

## 📦 API Endpoints

---

## 1️⃣ Create Checkout

**POST** `/checkout`

Creates a payment checkout and returns a checkoutId and a redirectUrl.

### Headers

Content-Type: application/json


### Request Body
```json
{
  "totalAmount": {
    "value": 100,
    "currency": "PHP"
  },
  "buyer": {
    "firstName": "Juan",
    "lastName": "Dela Cruz",
    "email": "juan@test.com"
  },
  "requestReferenceNumber": "REF-12345",
  "redirectUrl": {
    "success": "http://localhost:8080/api/payments/callback/success",
    "failure": "http://localhost:8080/api/payments/callback/failure",
    "cancel": "http://localhost:8080/api/payments/callback/cancel"
  }
}
```
# Example
curl -i -X POST http://localhost:8080/api/payments/checkout ^
-H "Content-Type: application/json" ^
-d "{\"totalAmount\":{\"value\":100,\"currency\":\"PHP\"},\"buyer\":{\"firstName\":\"Juan\",\"lastName\":\"Dela Cruz\",\"email\":\"juan@test.com\"},\"requestReferenceNumber\":\"REF-12345\",\"redirectUrl\":{\"success\":\"http://localhost:8080/api/payments/callback/success\",\"failure\":\"http://localhost:8080/api/payments/callback/failure\",\"cancel\":\"http://localhost:8080/api/payments/callback/cancel\"}}"

Success Response:
{
  "checkoutId": "b2dda7fa-8a7f-4764-ba51-5720de027b1d",
  "redirectUrl": "https://payments-web-sandbox.maya.ph/v2/checkout?id=b2dda7fa-8a7f-4764-ba51-5720de027b1d"
}

# Get Payment Status

Example:
curl -i http://localhost:8080/api/payments/status/550e8400-e29b-41d4-a716-446655440000

{
  "code": "PY0009",
  "message": "Payment does not exist."
}


# Invalid Payment ID Format
curl -i http://localhost:8080/api/payments/status/abc123

{
  "error": "Invalid paymentId. Expected UUID format."
}

<img width="1161" height="138" alt="Screenshot 2026-02-05 181133" src="https://github.com/user-attachments/assets/af964a44-f322-4a33-b1c4-61993a532e3f" />
<img width="1508" height="141" alt="Screenshot 2026-02-05 181111" src="https://github.com/user-attachments/assets/c76132d2-4ee6-4242-8234-55f95583f568" />
<img width="1876" height="232" alt="Screenshot 2026-02-05 181048" src="https://github.com/user-attachments/assets/4e510989-b8ac-472e-81e6-c4628429537e" />
