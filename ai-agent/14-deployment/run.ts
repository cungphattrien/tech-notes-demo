// Run the real service on your machine: node --env-file=.env run.ts   (or npm start)
// On SIGTERM/SIGINT, shut down gracefully. (On Windows, an outside SIGTERM kills the process at once; Ctrl+C runs this graceful shutdown.)
import { ConfigError, readConfig, type Config } from "./src/config.ts";
import { Log } from "./src/log.ts";
import { createService } from "./src/server.ts";
import { Meter } from "./src/meter.ts";
import { Switchboard } from "./src/switchboard.ts";

let config: Config;
try {
  config = readConfig();
} catch (error) {
  if (!(error instanceof ConfigError)) throw error;
  console.error(error.message);
  process.exit(1);
}

const log = new Log();
const switchboard = new Switchboard(log);
const { server, stop } = createService({ config, switchboard, meter: new Meter(), log });

server.listen(config.PORT, () => console.log(`Service listening on port ${config.PORT}${config.AGENT_OFF ? " (AGENT IS OFF, handing off straight to people)" : ""}`));

for (const signal of ["SIGTERM", "SIGINT"] as const) {
  process.on(signal, () => {
    console.log(`Received ${signal}, shutting down gracefully...`);
    stop().then(() => process.exit(0), () => process.exit(1));
  });
}
