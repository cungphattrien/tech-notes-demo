// All of the server's configuration goes through here: read the environment variables ONCE, validate them, convert them to the right types.
// If anything is wrong the server stops right at startup and lists every problem in one go.
import { resolve } from "node:path";
import { fileURLToPath } from "node:url";
import { z } from "zod";

const PROJECT_ROOT = fileURLToPath(new URL("..", import.meta.url));

// A variable that is not set, or set to empty ("PORT="), counts as missing and uses the default value.
// The default is a STRING, so that it goes through the same validation as a value typed by a user.
const withDefault = <T extends z.ZodType>(fallback: string, schema: T) =>
  z.preprocess((value) => (value === undefined || value === "" ? fallback : value), schema);

const INTEGER = /^\d+$/;
const boolEnv = z
  .enum(["true", "false", "1", "0"], "only true, false, 1 or 0 are accepted")
  .transform((value) => value === "true" || value === "1");

const configSchema = z.object({
  PORT: withDefault("3000", z.string().regex(INTEGER, "must be an integer from 1 to 65535").transform(Number).pipe(z.number().min(1, "must be from 1 to 65535").max(65535, "must be from 1 to 65535"))),
  NODE_ENV: withDefault("development", z.enum(["development", "test", "production"], "only development, test or production are accepted")),
  LOG_LEVEL: withDefault("info", z.string().toLowerCase().pipe(z.enum(["debug", "info", "warn", "error"], "only debug, info, warn or error are accepted"))),
  LOG_REQUESTS: withDefault("false", boolEnv),
  // The path is relative to the project root, it does NOT depend on the folder you are standing in when you run the command.
  ORDERS_FILE: withDefault("data/orders.json", z.string().min(1)).transform((path) => resolve(PROJECT_ROOT, path)),
  // A secret: no default. If it is not set, stop, instead of running with a value that is easy to guess.
  ORDER_API_KEY: z.string("not set (required)").min(16, "must be at least 16 characters long"),
});

export type Config = z.infer<typeof configSchema>;

// Variables whose value must never be printed, not even in an error message.
const SECRET = new Set<string>(["ORDER_API_KEY"]);

export class ConfigError extends Error {
  errors: { variable: string; problems: string }[];

  constructor(errors: { variable: string; problems: string }[]) {
    super(["Invalid configuration, the server will not start:", ...errors.map(({ variable, error }) => `  - ${variable}: ${error}`)].join("\n"));
    this.name = "ConfigError";
    this.errors = errors;
  }
}

export function loadConfig(env: Record<string, string | undefined> = process.env): Config {
  const result = configSchema.safeParse(env);
  if (result.success) return result.data;
  throw new ConfigError(
    result.error.issues.map((issue) => {
      const variable = String(issue.path[0]);
      const entered = env[variable];
      const withValue = entered !== undefined && entered !== "" && !SECRET.has(variable) ? ` (currently "${entered}")` : "";
      return { variable, problems: issue.message + withValue };
    }),
  );
}

// A version that can be printed to the log at startup: a secret value keeps only its length.
export function describeConfig(config: Config): Record<string, string | number | boolean> {
  return { ...config, ORDER_API_KEY: `(set, ${config.ORDER_API_KEY.length} characters)` };
}
