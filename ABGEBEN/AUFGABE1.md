# Normalisierung einer Datenbank – Lösung

## Ausgangstabelle (keine Normalform)

| album_ID | Album                    | Titelliste                                                                  | Erstellungsjahr |
|----------|--------------------------|-----------------------------------------------------------------------------|-----------------|
| 3718     | Blink-182 – One More Time | When We Were Young, Turpentine, Terrified                                   | 1992            |
| 5673     | Linkin Park – Meteora     | Hit the Floor, Easier to Run, Breaking the Habit                             | 1996            |

Das Hauptproblem besteht darin, dass die Spalte **Titelliste** nicht-atomare Werte enthält.

---

## 1. Erste Normalform (1NF)

**Regel:**  
- Jedes Attribut muss einen atomaren Wert enthalten.  
- Keine Listen oder mehrwertigen Attribute.

### Tabelle Album_Titel (1NF)

| album_ID | Album                    | Titel                  | Erstellungsjahr |
|----------|--------------------------|------------------------|-----------------|
| 3718     | Blink-182 – One More Time | When We Were Young     | 1992            |
| 3718     | Blink-182 – One More Time | Turpentine             | 1992            |
| 3718     | Blink-182 – One More Time | Terrified              | 1992            |
| 5673     | Linkin Park – Meteora     | Hit the Floor           | 1996            |
| 5673     | Linkin Park – Meteora     | Easier to Run           | 1996            |
| 5673     | Linkin Park – Meteora     | Breaking the Habit      | 1996            |

Möglicher Primärschlüssel: **(album_ID, Titel)**

---

## 2. Zweite Normalform (2NF)

**Regel:**
- Die Tabelle muss in 1NF sein  
- Kein Nicht-Schlüsselattribut darf nur teilweise vom Primärschlüssel abhängen

Problem:
- `Album` und `Erstellungsjahr` hängen nur von `album_ID` ab, nicht vom Titel.

### Tabelle Album

| album_ID | Album                    | Erstellungsjahr |
|----------|--------------------------|-----------------|
| 3718     | Blink-182 – One More Time | 1992            |
| 5673     | Linkin Park – Meteora     | 1996            |

### Tabelle Titel

| titel_Nummer | album_ID | Titel             |
|----------|----------|-------------------|
| 1        | 3718     | When We Were Young |
| 2        | 3718     | Turpentine         |
| 3        | 3718     | Terrified          |
| 1        | 5673     | Hit the Floor      |
| 2        | 5673     | Easier to Run      |
| 3        | 5673     | Breaking the Habit |

---

## 3. Dritte Normalform (3NF)

**Regel:**
- Die Tabelle muss in 2NF sein  
- Kein Attribut darf transitiv von einem Primärschlüssel abhängen

Die aktuellen Tabellen weisen **keine transitiven Abhängigkeiten** auf.

### Endgültiges Schema (3NF)

- **Album**(`album_ID`, Album, Erstellungsjahr)
- **Titel**(`titel_NUmmer`, album_ID, Titel)

Die Datenbank ist nun korrekt bis zur **dritten Normalform (3NF)** normalisiert.
