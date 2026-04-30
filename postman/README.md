# Postman collection — Answer Fission

Import this and you can drive the whole API end‑to‑end.

## Files

- **`Answer-Fission.postman_collection.json`** — all endpoints, with Bearer token auth and tests that auto-save IDs.

## Import

1. Open Postman.
2. **File → Import** (or top-left **Import** button).
3. Pick `postman/Answer-Fission.postman_collection.json`.
4. The collection appears under your workspace as **Answer Fission**.

## Variables (set on the collection)

| Variable | Default | What it is |
|----------|---------|------------|
| `baseUrl` | `http://localhost:8080` | Gateway URL |
| `token` | empty | JWT, auto-filled by Login/Register |
| `questionId` | `1` | Auto-filled when you create a question |
| `answerId` | `1` | Auto-filled when you create an answer |

If your gateway runs on a different host/port, edit `baseUrl` on the collection.

## Run order

1. **Auth → Register** (first time) **or Auth → Login** (next times).  
   The response token is saved automatically into `{{token}}`.
2. **Questions → Create question** — saves `questionId`.
3. **Answers → Create answer** — uses `questionId`, saves `answerId`.
4. **Reviews → Vote on question / answer**, **Vote stats**, **Report content**.

## Auth

- The collection’s top-level **Auth** is set to **Bearer Token** with `{{token}}`.
- Public endpoints (list, get, vote stats, register, login, health) override to **No Auth** in the request itself.

## Notes

- Backend uses gateway port **8080** — not the individual service ports.
- Vote `value`: `1` = up, `-1` = down, `0` = remove your vote.
- For all create/update/delete endpoints you must be logged in (token in header).

If you change the base port or add new endpoints, update the collection JSON and reimport.
