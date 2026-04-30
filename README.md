# Answer Fission

Microservices-style Q&amp;A platform (Stack Overflow–like): **Eureka**, **API Gateway**, **Main** (users + JWT auth), **Question**, **Answer**, **Review** (votes + reports), and a **React** UI.

**Repository:** [github.com/JerryD24/Answer_Fission_MS](https://github.com/JerryD24/Answer_Fission_MS)

---

## If you only have this GitHub repo — full setup (step by step)

Assume you start with **nothing on disk** except this README open on GitHub. Follow in order.

### Step 1 — Download the project

**Option A — Git clone** (needs [Git for Windows](https://git-scm.com/download/win)):

```powershell
cd C:\Projects
git clone https://github.com/JerryD24/Answer_Fission_MS.git
cd Answer_Fission_MS
```

**Option B — ZIP download**

1. Open **https://github.com/JerryD24/Answer_Fission_MS**
2. Green **Code** → **Download ZIP**
3. Extract to a folder, e.g. `C:\Projects\Answer_Fission_MS`
4. Open PowerShell:

```powershell
cd C:\Projects\Answer_Fission_MS
```

Confirm you see **`pom.xml`** in this folder (project root).

---

### Step 2 — Install prerequisites on your PC

| Tool | Check | Install (Windows) |
|------|--------|-------------------|
| **Java 17+** | `java -version` | [Adoptium / Oracle JDK 17+](https://adoptium.net/) |
| **Maven** | `mvn -version` | [Maven install](https://maven.apache.org/install.html) or use IDE bundled Maven |
| **Node.js + npm** | `node -v` and `npm -v` | `winget install OpenJS.NodeJS.LTS --accept-package-agreements --accept-source-agreements` then **open a new terminal** |
| **MySQL 8** | Service running on **3306** | [MySQL Installer](https://dev.mysql.com/downloads/installer/) or skip Docker if it fails on your laptop |

---

### Step 3 — Create the databases

Default config expects **user** `root`, **password** `root`, **host** `localhost`, **port** `3306`.

Connect:

```powershell
& "C:\Program Files\MySQL\MySQL Server 8.1\bin\mysql.exe" -u root -p
```

(Adjust the path if your MySQL version folder differs.)

Run:

```sql
CREATE DATABASE IF NOT EXISTS main_db;
CREATE DATABASE IF NOT EXISTS question_db;
CREATE DATABASE IF NOT EXISTS answer_db;
CREATE DATABASE IF NOT EXISTS review_db;
EXIT;
```

If your password is **not** `root`, edit **`spring.datasource.password`** in:

- `main-service/src/main/resources/application.yml`
- `question-service/src/main/resources/application.yml`
- `answer-service/src/main/resources/application.yml`
- `review-service/src/main/resources/application.yml`

**Docker MySQL (optional):** only if Docker Desktop is running:

```powershell
docker compose up -d
```

---

### Step 4 — Build all Java modules (once)

From the **project root** (where `pom.xml` is):

```powershell
mvn clean install -DskipTests
```

Wait until it finishes successfully.

---

### Step 5 — Start every service

**Easiest (Windows):** double-click **`Run-All-Services.bat`** in the project root.

That opens **seven windows** (Eureka → Main → Question → Answer → Review → Gateway → Frontend). Wait **30–60 seconds** until logs show **Started**.

**Backend only** (no UI window):

```powershell
powershell -File scripts\run-all-services.ps1 -SkipFrontend
```

**Manual start** (one terminal per line, **in this order**):

```powershell
cd eureka-server; mvn spring-boot:run
```

Then in new terminals: `main-service` → `question-service` → `answer-service` → `review-service` → `api-gateway`.

---

### Step 6 — Frontend dependencies (first time)

If you did **not** use `Run-All-Services.bat`, or the UI window failed:

```powershell
cd frontend
npm install
npm run dev
```

---

### Step 7 — Verify

| What | URL |
|------|-----|
| **Web app** | http://localhost:3000 |
| **Eureka** | http://localhost:8761 |
| **API Gateway** | http://localhost:8080/actuator/health → should be **UP** |

---

### Step 8 — Use the app

1. **Sign up** → **Ask** → post a question  
2. Open the question → **answer** and **vote** (logged in)

---

## Architecture

| Component         | Port | Role |
|-------------------|------|------|
| Eureka Server     | 8761 | Service registry |
| API Gateway       | 8080 | Routes `/api/*` to services |
| Main Service      | 8081 | Register, login, `/api/users/me` |
| Question Service  | 8082 | Questions CRUD |
| Answer Service    | 8083 | Answers (validates question via Feign) |
| Review Service    | 8084 | Votes & content reports |
| UI (Vite + React) | 3000 | SPA (`/api` proxied to gateway in dev) |

---

## Replace everything on GitHub (remove old upload, publish fresh)

GitHub has **no “delete all 85 files at once”** in the web UI. Use one of these:

### Option A — Delete the repo and create it again (simplest for drag-and-drop users)

1. Open **https://github.com/JerryD24/Answer_Fission_MS**
2. **Settings** (repo) → scroll to **Danger Zone**
3. **Delete this repository** → confirm (you may need to type the repo name)
4. **New repository** → same name **`Answer_Fission_MS`** → leave it **empty** (no README if you will upload your own)
5. Upload your new project: **Add file** → **Upload files** → drag the **contents** of your fresh folder / extracted ZIP → **Commit**

You get a **clean tree** with only the new files.

---

### Option B — Overwrite using Git (best if you use Git on your laptop)

On your machine, in your **up-to-date project folder** (with `.git`):

```powershell
cd C:\path\to\Answer_Fission_MS
git remote -v
# If origin is missing:
git remote add origin https://github.com/JerryD24/Answer_Fission_MS.git

git add -A
git commit -m "Full project refresh"
git branch -M main
git push -u origin main --force
```

`--force` **replaces** the remote branch with your local files (you lose the old commit history on GitHub). Use only if you intend to replace everything.

---

### Option C — Clean ZIP pack (no junk), then upload after Option A

On your PC, from the project that has Git:

1. `git add -A` → `git commit -m "Update"` (save everything you want online)
2. Double-click **`Prepare-GitHub-Upload.bat`** → get **`Answer-Fission-GitHub-Upload.zip`** on your **Desktop**
3. Extract the ZIP
4. After **Option A** (empty repo) or after deleting old paths manually, **Upload files** with the extracted content

---

## Upload to GitHub without `git push` (corporate / blocked network)

If **push** never works, use **`Prepare-GitHub-Upload.bat`** → Desktop ZIP → extract → **Upload files** on GitHub (see **Option A** first if you need a clean slate).

---

## Publishing checklist (Git-friendly)

| Commit to Git | Do **not** commit |
|---------------|-------------------|
| Source code, `pom.xml`, `package.json`, **`frontend/package-lock.json`** when you have it | `**/target/`, **`frontend/node_modules/`**, `**/dist/` |

After dependency changes: `cd frontend` → `npm install` → commit **`package-lock.json`**.

---

## Troubleshooting

| Problem | What to check |
|--------|----------------|
| **`localhost:8080` Whitelabel error** | Normal before fix if you opened **`/`** only. Use **`/actuator/health`** or **`/api/questions`**. After pulling latest code, **`/`** shows JSON hints. **Rebuild/restart `api-gateway`** after updating. |
| **`localhost:3000` site cannot be reached** | The UI only runs when **`npm run dev`** is active. In **`frontend`**: `npm install` then **`npm run dev`**. Watch the terminal for `Local: http://127.0.0.1:3000`. |
| Services not in Eureka | Eureka started first; wait ~30s; firewall on localhost |
| MySQL errors | Service running; databases exist; password in `application.yml` |
| Docker pipe error | Use local MySQL instead |
| UI 404 / API errors | Gateway on **8080**; `npm run dev` for UI |
| `npm` not found | Install Node (winget line in Step 2); **new terminal** |

---

## Configuration notes

- **JWT:** `app.jwt.secret` must match in **main**, **question**, **answer**, **review** services’ `application.yml`.
- **Gateway** uses Eureka service names with Spring Cloud LoadBalancer.

---

## API overview

- `POST /api/auth/register`, `POST /api/auth/login`
- `GET /api/users/me` (Bearer token)
- `GET` | `POST` | `PUT` | `DELETE` `/api/questions` …
- `GET /api/answers/question/{questionId}`, `POST /api/answers` …
- `GET /api/reviews/votes/{QUESTION|ANSWER}/{id}`, `POST /api/reviews/votes`, `POST /api/reviews/reports`

---

## License

MIT (sample / portfolio project).
