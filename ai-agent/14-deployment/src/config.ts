// The service configuration is read from environment variables once, validated, and converted to types (same idea as episode 12 of the Skills series, no library needed).
// A secret value is never printed, not even in an error message.

export type Config = {
  PORT: number;
  /** The agent off switch: when true every message is handed straight to a person, and no model is called. */
  AGENT_OFF: boolean;
  /** Maximum number of messages of one conversation in one minute. */
  LIMIT_PER_MINUTE: number;
  MAX_MESSAGE_LENGTH: number;
  /** Simulated model latency (ms). A real service has this latency because it has to call the model; the default is 0. */
  MODEL_LATENCY_MS: number;
  ADMIN_KEY: string;
};

export class ConfigError extends Error {
  errors: string[];
  constructor(errors: string[]) {
    super(["Wrong configuration, the service will not start:", ...errors.map((l) => `  - ${l}`)].join("\n"));
    this.name = "ConfigError";
    this.errors = errors;
  }
}

type Env = Record<string, string | undefined>;
const trong = (v: string | undefined) => v === undefined || v === "";

export function readConfig(env: Env = process.env): Config {
  const error: string[] = [];
  const digits = (name: string, defaults: number, min: number, max: number): number => {
    const v = env[name];
    if (trong(v)) return defaults;
    if (!/^\d+$/.test(v!) || Number(v) < min || Number(v) > max) {
      error.push(`${name}: must be an integer from ${min} to ${max} (currently "${v}")`);
      return defaults;
    }
    return Number(v);
  };
  const boolean = (name: string): boolean => {
    const v = env[name];
    if (trong(v)) return false;
    if (v === "true" || v === "1") return true;
    if (v === "false" || v === "0") return false;
    error.push(`${name}: only accepts true, false, 1 or 0 (currently "${v}")`);
    return false;
  };
  const config = {
    PORT: digits("PORT", 3300, 1, 65535),
    AGENT_OFF: boolean("AGENT_OFF"),
    LIMIT_PER_MINUTE: digits("LIMIT_PER_MINUTE", 20, 1, 10000),
    MAX_MESSAGE_LENGTH: digits("MAX_MESSAGE_LENGTH", 1000, 1, 100000),
    MODEL_LATENCY_MS: digits("MODEL_LATENCY_MS", 0, 0, 60000),
    ADMIN_KEY: env.ADMIN_KEY ?? "",
  };
  if (config.ADMIN_KEY.length < 16) error.push("ADMIN_KEY: required, at least 16 characters long");
  if (error.length > 0) throw new ConfigError(error);
  return config;
}
