# My Money Core API Documentation

Current API version: `1.0`  
Base URL: `http://localhost:8080/api/v1` (Assuming gateway configuration, adjust as needed)

## Table of Contents
- [Authentication Service](#authentication-service)
- [Profile Service](#profile-service)
- [Expense Service](#expense-service)
- [Chat Service](#chat-service)

---

## Authentication Service
**Base URL:** `/auth`

### 1. Register Account
**Endpoint:** `POST /auth/signup`  
**Authorization:** `Public`  
**Description:** Register a new user account with personal details.

**Request Body** (`SignupRequest`)
| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `email` | String | Yes | Valid email address |
| `password` | String | Yes | Min 8 chars |
| `confirmPassword` | String | Yes | Must match password |
| `firstName` | String | Yes | User's first name |
| `lastName` | String | Yes | User's last name |
| `gender` | Enum | Yes | `MALE`, `FEMALE`, `OTHERS` |
| `dateOfBirth` | Date | Yes | Valid date (yyyy-MM-dd) |
| `deviceName` | String | No | Name of the device registering |

**Response** (`GeneralResponse<AuthenticationResponse>`)
```json
{
  "message": "Signup successful",
  "data": {
    "userId": "uuid-string",
    "accessToken": {
      "token": "jwt-token-string",
      "expiration": "timestamp",
      "tokenId": "uuid-string"
    },
    "refreshToken": {
      "token": "jwt-token-string",
      "expiration": "timestamp",
      "tokenId": "uuid-string"
    }
  }
}
```

### 2. Login
**Endpoint:** `POST /auth/login`  
**Authorization:** `Public`  
**Description:** Authenticate user and retrieve access/refresh tokens.

**Request Body** (`LoginRequest`)
| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `email` | String | Yes | User email |
| `password` | String | Yes | User password |
| `deviceName` | String | No | Name of the device logging in |

**Response** (`GeneralResponse<AuthenticationResponse>`)
```json
{
  "message": "Login successful",
  "data": {
    "userId": "uuid-string",
    "accessToken": { ... },
    "refreshToken": { ... }
  }
}
```

### 3. Refresh Token
**Endpoint:** `POST /auth/refresh-token`  
**Authorization:** `Public`  
**Description:** Get a new access token using a valid refresh token.

**Request Body** (`TokenRequest`)
| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `token` | String | No | Refresh token string |

**Response** (`GeneralResponse<AuthenticationResponse>`)
Returns new `accessToken` and `refreshToken`.

### 4. Check Token
**Endpoint:** `POST /auth/check-token`  
**Authorization:** `Public`  
**Description:** Verify if an access token is valid (not expired/revoked).

**Request Body** (`TokenRequest`)
| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `token` | String | No | Access token string |

**Response** (`GeneralResponse<Boolean>`)
```json
{
  "message": "Check token successful",
  "data": true
}
```

### 5. Get Devices
**Endpoint:** `GET /auth/devices`  
**Authorization:** 🔒 `Bearer Token`  
**Description:** List all active sessions/devices for the current user.

**Response** (`GeneralResponse<Map<String, SessionInformation>>`)
```json
{
  "message": "Retrieve devices successful",
  "data": {
    "refresh-token-id-1": {
      "deviceName": "iPhone 13",
      "lastAccessed": "timestamp"
    },
    "refresh-token-id-2": {
      "deviceName": "Chrome Browser",
      "lastAccessed": "timestamp"
    }
  }
}
```

### 6. Revoke Device
**Endpoint:** `DELETE /auth/devices/{refreshTokenId}`  
**Authorization:** 🔒 `Bearer Token`  
**Description:** Log out a specific device by revoking its refresh token.

**Path Parameters**
| Parameter | Type | Description |
|-----------|------|-------------|
| `refreshTokenId` | String | The unique ID of the refresh token to revoke |

**Response** (`GeneralResponse<Void>`)
```json
{
  "message": "Revoke device successful",
  "data": null
}
```

---

## Profile Service
**Base URL:** `/profile`

### 1. Get Profile
**Endpoint:** `GET /profile`  
**Authorization:** 🔒 `Bearer Token`  
**Description:** Retrieve current user's profile information.

**Response** (`GeneralResponse<ProfileDto>`)
```json
{
  "message": "Get profile successfully",
  "data": {
    "id": "uuid-string",
    "userId": "uuid-string-from-auth",
    "email": "user@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "dateOfBirth": "yyyy-MM-dd",
    "gender": "MALE"
  }
}
```

---

## Expense Service
**Base URL:** `/expensives` & `/expensive-categories`

### 1. Create Expense
**Endpoint:** `POST /expensives`  
**Authorization:** 🔒 `Bearer Token`  
**Description:** Add a new expense record.

**Request Body** (`ExpensiveRequest`)
| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `amount` | Double | Yes | Amount >= 0 |
| `note` | String | No | Optional note |
| `expensiveDate` | Date | Yes | Date of expense |
| `categoryId` | Integer | Yes | ID of the category |

**Response** (`GeneralResponse<ExpensiveResponse>`)
```json
{
  "message": "Create expensive successfully",
  "data": {
    "id": "uuid-string",
    "note": "Lunch",
    "amount": 50000.0,
    "expensiveDate": "timestamp",
    "userId": "uuid-string",
    "categoryId": 1,
    "categoryName": "Food",
    "createdAt": "timestamp",
    "updatedAt": "timestamp"
  }
}
```

### 2. Get Expenses
**Endpoint:** `GET /expensives`  
**Authorization:** 🔒 `Bearer Token`  
**Description:** Retrieve paginated list of expenses with optional filtering.

**Query Parameters**
| Parameter | Default | Description |
|-----------|---------|-------------|
| `page` | `0` | Page number |
| `size` | `10` | Items per page |
| `categoryId` | - | Filter by category ID |
| `sortBy` | `expensiveDate`| Field to sort by |
| `sortOrder` | `desc` | `asc` or `desc` |

**Response** (`GeneralResponse<PaginationResponse>`)
```json
{
  "message": "Get expensive successfully",
  "data": {
    "page": 0,
    "size": 10,
    "totalPages": 5,
    "totalElements": 48,
    "items": [
      {
        "id": "uuid-string",
        "note": "Coffee",
        "amount": 25000.0,
         "expensiveDate": "timestamp",
        "categoryName": "Drinks",
        ...
      }
    ]
  }
}
```

### 3. Update Expense
**Endpoint:** `PUT /expensives/{id}`  
**Authorization:** 🔒 `Bearer Token`  
**Description:** Update an existing expense.

**Path Parameters**
| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | String | Expense ID |

**Request Body**: Same as Create Expense.

**Response** (`GeneralResponse<ExpensiveResponse>`)

### 4. Delete Expense
**Endpoint:** `DELETE /expensives/{id}`  
**Authorization:** 🔒 `Bearer Token`  
**Description:** Remove an expense record.

**Path Parameters**
| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | String | Expense ID |

**Response** (`GeneralResponse<Void>`)
```json
{
  "message": "Delete expensive successfully",
  "data": null
}
```

### 5. Get Categories
**Endpoint:** `GET /expensive-categories`  
**Authorization:** 🔒 `Bearer Token`  
**Description:** List all available expense categories.

**Response** (`GeneralResponse<List<ExpensiveCategoryResponse>>`)
```json
{
  "message": "Get expensive categories successfully",
  "data": [
    {
      "id": 1,
      "categoryName": "Food",
      "description": "Daily meals",
      "userId": "uuid-string",
      "categoryType": "EXPENSE"
    }
  ]
}
```

### 6. Create Category
**Endpoint:** `POST /expensive-categories`  
**Authorization:** 🔒 `Bearer Token`  
**Description:** Add a new expense category.

**Request Body** (`ExpensiveCategoryRequest`)
| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `categoryName` | String | Yes | Name of category |
| `description` | String | No | Description |

**Response** (`GeneralResponse<ExpensiveCategoryResponse>`)

---

## Chat Service
**Base URL:** `/chats`

### 1. Send Message
**Endpoint:** `POST /chats`  
**Authorization:** 🔒 `Bearer Token`  
**Description:** Send a chat message.

**Request Body** (`String`)
Raw text string containing the message.

**Response** (`String`)
Returns the processed message string.
