import { pathToFileURL } from "node:url";

// Write logs as JSON, one event per line. Readable by machines, and by people too.
export type Level = "info" | "warn" | "error";
export type Fields = Record<string, unknown>;

export type Logger = {
  info(msg: string, fields?: Fields): void;
  warn(msg: string, fields?: Fields): void;
  error(msg: string, fields?: Fields): void;
  // A new logger always writes these fields (for example requestId), so they need not be passed again on every line.
  child(fields: Fields): Logger;
};

export type ErrorInfo = { name: string; message: string; stack?: string; cause?: ErrorInfo };

const PROJECT_URL = pathToFileURL(process.cwd()).href + "/";

// Turn an error into plain data so JSON.stringify can write it. A real error has name/message/stack
// as non-enumerable properties, so JSON.stringify(new Error("x")) gives "{}".
// Follow the cause chain so the root error is not lost. The stack keeps only the first 4 lines to keep the log short.
export function describeError(error: unknown): ErrorInfo {
  if (!(error instanceof Error)) return { name: "NonError", message: String(error) };
  return {
    name: error.name,
    message: error.message,
    stack: error.stack?.split("\n").slice(1, 5).map((line) => line.trim().replace(PROJECT_URL, "")).join(" | "),
    ...(error.cause === undefined ? {} : { cause: describeError(error.cause) }),
  };
}

export function createLogger(write: (line: string) => void = console.log, base: Fields = {}): Logger {
  const emit = (level: Level, msg: string, fields: Fields = {}) =>
    write(JSON.stringify({ time: new Date().toISOString(), level, msg, ...base, ...fields }));
  return {
    info: (msg, fields) => emit("info", msg, fields),
    warn: (msg, fields) => emit("warn", msg, fields),
    error: (msg, fields) => emit("error", msg, fields),
    child: (fields) => createLogger(write, { ...base, ...fields }),
  };
}

export const silentLogger: Logger = createLogger(() => {});
