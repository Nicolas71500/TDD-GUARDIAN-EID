# Test list: validation de l'EID

Stack: Java · JUnit 5 + AssertJ
Mode: inside-out, from the core rules outwards.
Contract: `Eid.parse(String)` → `Optional<Eid>`; refusal = `Optional.empty()`, never an exception.
Key = 97 − (first 6 digits mod 97).

## Rules (each example forces one more piece of code)

- [x] "" → Optional.empty()
- [x] "19800173" → valid EID (Sloubi, 98, n°001, key 73)
- [x] "1980017" → empty: exactly 8 characters
- [x] "1980017A" → empty: digits only
- [x] "49800194" → empty: sex must be 1, 2 or 3 (above 3)
- [x] "29800180" → valid: sex 2 (Gagna) accepted, triangulates the sex rule
- [ ] "09800166" → empty: sex below 1
- [ ] "19800074" → empty: serial 000 forbidden
- [ ] "19800172" → empty: control key must equal 97 − (198001 mod 97) = 73
- [ ] "19807301" → valid: key 01 (198073 mod 97 = 96), triangulates the key computation

## Boundaries (expected green on arrival, they document the rules)

- [ ] null → empty
- [ ] "198001730" → empty: 9 characters
- [ ] "39800187" → valid: sex 3 (Catact)
- [ ] "10000106" → valid: year 00
- [ ] "19900143" → valid: year 99
- [ ] "19899945" → valid: serial 999
- [ ] "19797797" → valid: 197977 mod 97 = 0 → key 97
- [ ] "19797700" → empty: key 00 never valid
