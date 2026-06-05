# Aufgabe2: REST

## Konzeptionelle Routen
### (a) User
#### i. Neuen User anlegen
**HTTP-Verb:** `POST`

**URL:** `/users`

**Request (JSON - Beispiel):**
```json
{
    "username": "Darel",
    "email": "darel@gmail.de"
}
```

**Erfolgreiche Antwort:**

**Status-Code:** `201 Created`

Response (JSON - Beispiel):
```json
{
    "id": 1
    "username:" "Darel"
    "email:" "darel@gmail.de"
    "songs:" []
}
```
**Mögliche Fehler:**

`400 Bad Request`
Ungültige Eingabe(Z.B. username leer, email fehlt oder ungültig)

`409 Conflict`
 Wenn eine Mail Z.B. bereits existiert

#### ii. Alle User erhalten

**HTTP-Verb**: `GET`
**URL**: `/users`

**Erfolgreiche Antwort:**
**Status Code: `200 OK`
Response (JSON - Beispiel):
```json
**Beispiel-Response**
[
  {
    "id": 1,
    "username": "Darel",
    "email": "darel@gmail.de",
    "songs": []
  },
  {
    "id": 2,
    "username": "Anna",
    "email": "anna@gmail.de",
    "songs": []
  }
]
```
**Mögliche Fehler**
`401 Unauthorized`
```Json
{
  "error": "Authentication required"
}
```
`403 Forbidden`

```Json
{
  "error": "Access denied"
}
```
#### iii. Ein bestimmter User erhalten

**HTTP-Verb**: `GET`
**URL**: `/users/{id}`

**Erfolgreiche Antwort:**

**Status Code: `200 OK`

**Mögliche Fehler**
`404 NOT FOUND`
```JSON
{
  "status": 404,
  "error": "Not Found",
  "message": "User not found"
}
```
`403 FORBIDEN`
```JSON
{
  "error": "Access denied"
}
```

#### iv. Ein User löschen

**HTTP-Verb**: `DELETE`
**URL**: `/users/{id}`

**Erfolgreiche Antwort:**

**Status Code: `200 OK`

**Mögliche Fehler**
`404 NOT FOUND`
```JSON
{
  "status": 404,
  "error": "Not Found",
  "message": "User not found"
}
```
`403 FORBIDEN`
```JSON
{
  "error": "Access denied"
}
```
### (b) Songs


#### i. Route zum Anlegen eines Songs
**HTTP-Verb:** POST  
**Pfad:** `/songs`  
**Erfolgscode:** `201 Created`  

**Beispiel-Request**
{
  "name": "My New Song",
  "genre": "Pop",
  "creationDate": "2024-01-15"
}

**Beispiel-Response**
{
  "songId": 5,
  "name": "My New Song",
  "genre": "Pop",
  "creationDate": "2024-01-15"
}

**Fehlerfälle**
- 400 Bad Request – Ungültige Eingabe
- 500 Internal Server Error – Datenbankfehler


#### ii. Route zum Zuordnen eines Songs zu einem User
**HTTP-Verb:** POST  
**Pfad:** `/users/:userId/songs/:songId`  
**Erfolgscode:** `200 OK`  

**Beispiel-Response**
{
  "message": "Song erfolgreich dem User zugeordnet"
}

**Fehlerfälle**
- 400 Bad Request – Ungültige User- oder Song-ID
- 404 Not Found – User oder Song existiert nicht
- 409 Conflict – Song bereits zugeordnet


#### iii. Route zum Abrufen aller Songs eines Users
**HTTP-Verb:** GET  
**Pfad:** `/users/:userId/songs`  
**Erfolgscode:** `200 OK`  

**Beispiel-Response**
[
  {
    "songId": 5,
    "name": "My New Song",
    "genre": "Pop",
    "creationDate": "2024-01-15"
  },
  {
    "songId": 7,
    "name": "Another Song",
    "genre": "Rock",
    "creationDate": "2024-01-20"
  }
]

**Fehlerfälle**
- 400 Bad Request – Ungültige User-ID
- 404 Not Found – User existiert nicht oder hat keine Songs


#### iv. Route zum Entfernen eines Songs von einem User
**HTTP-Verb:** DELETE  
**Pfad:** `/users/:userId/songs/:songId`  
**Erfolgscode:** `200 OK`  

**Beispiel-Response**
{
  "message": "Song erfolgreich vom User entfernt"
}

**Fehlerfälle**
- 400 Bad Request – Ungültige User- oder Song-ID
- 404 Not Found – Zuordnung existiert nicht


#### v. Route zum Löschen eines Songs
**HTTP-Verb:** DELETE  
**Pfad:** `/songs/:songId`  
**Erfolgscode:** `204 No Content`  

**Beispiel-Response**  
Kein Body

**Fehlerfälle**
- 400 Bad Request – Ungültige Song-ID
- 404 Not Found – Song existiert nicht
- 409 Conflict – Song ist noch einem User zugeordnet



