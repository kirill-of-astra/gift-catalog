# gift-catalog

Read-only list of Christmas gifts and their prices. Called by `order-service`.

## Requirements

| | |
|---|---|
| Language | Java 17 or newer: JDK to build, JRE is enough to run |
| Dependencies | None. No Maven or Gradle; only the JDK standard library |
| JDK module | `jdk.httpserver` (include it if you build a trimmed runtime with `jlink`) |
| Port | `8081`, HTTP |
| Storage | None. Stateless; gifts are defined in the code |
| Calls other services | No |

## Configuration

| Variable | Required | Default | Meaning |
|---|---|---|---|
| `PORT` | no | `8081` | Port to listen on (all interfaces) |

## Build

Run from the repository root, in a Linux shell:

```sh
javac --release 17 -d build/classes $(find src/main/java -name '*.java')
jar --create --file build/gift-catalog.jar --main-class com.northpole.catalog.CatalogServer -C build/classes .
```

Result: `build/gift-catalog.jar`, the only file needed at runtime.

## Run

```sh
java -jar build/gift-catalog.jar
```

## Operations

- **Health:** `GET /health` returns `200 {"status":"ok"}`
- **Logs:** stdout/stderr
- **Stop:** `SIGTERM`; the process must receive it directly
- **Privileges:** does not need root and writes no files

## API

| Request | Response |
|---|---|
| `GET /gifts` | All gifts |
| `GET /gifts/{id}` | One gift, or `404`. IDs: `train`, `teddy`, `globe`, `sled` |

```sh
curl http://localhost:8081/gifts/teddy
# {"id":"teddy","name":"Teddy bear","priceCents":2000}
```
