# Episode 1: What are HTTP and REST, calling your first API

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

This episode uses the short form of an order (`id`, `customer`, `item`, `quantity`), see `../../DOMAIN.md`.

## Files

- `OrderServer.java`: a tiny order API that uses only the JDK (no framework): list orders, view one order, create an order, delete an order.
- `try-api.sh`: the `curl` commands that try each case (success, not found, missing data, wrong method).
- `new-order.json`, `incomplete-order.json`, `edit-order.json`: request bodies, saved as UTF-8.

## Requirements

JDK 25 (tried with Eclipse Temurin 25.0.5 on Windows 11) and `curl`.

## Run

Open two command-line windows in this folder.

```bash
# Window 1: start the server (port 8080)
java -Dstdout.encoding=UTF-8 OrderServer.java

# Window 2: try it
bash try-api.sh
```

The server keeps data in memory: stop and start it again and the list goes back to the start (the orders of Lan and Hùng).

## Notes for Windows

Typing Vietnamese text straight into a `curl` command line can garble it (the operating system passes arguments in another encoding). So the request body lives in a UTF-8 `.json` file and is sent with `-d @file-name`.
