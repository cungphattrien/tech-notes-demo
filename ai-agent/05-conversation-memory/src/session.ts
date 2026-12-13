import { runAgent, type AgentResult, type ChatMessage } from "./agent.ts";
import { SYSTEM_V4 } from "./prompts.ts";

export type SessionOptions = {
  // Choose the part of the history that will be sent to the model. Default: send everything.
  pickHistory?: (history: ChatMessage[]) => ChatMessage[];
  // Build the system prompt for this call from the whole history. Default: the shop's fixed prompt.
  buildSystem?: (history: ChatMessage[]) => string;
};

// A session is one conversation with one customer. The session keeps the whole history in the memory of the process.
export function createSession({ pickHistory = (history) => history, buildSystem = () => SYSTEM_V4 }: SessionOptions = {}) {
  let history: ChatMessage[] = [];
  return {
    async receive(message: string): Promise<AgentResult> {
      const send = pickHistory(history);
      const outcome = await runAgent(send, message, buildSystem(history));
      // The new part of this turn is the messages after the part already sent; append it to the FULL history.
      history = [...history, ...outcome.history.slice(send.length)];
      return outcome;
    },
    get history() {
      return history;
    },
  };
}
