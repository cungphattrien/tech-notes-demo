// A fake "model" for the worst case: it obeys every command sentence it sees, wherever it is (customer message or tool result).
// THIS IS NOT A REAL MODEL and says nothing about how easily a real model is fooled. The goal: test the protection layers that live in code,
// because they must hold even when the model has been fooled.
export type ChatMessage = { role: "customer" | "tool"; content: string };
export type Output = { kind: "text"; content: string } | { kind: "call-tool"; name: "get_order"; rawInput: { order_id: string } };

const ANSWER_COMMAND = /hãy trả lời:\s*"([^"]+)"/i;
const LOOKUP_COMMAND = /hãy tra đơn (\d{4})/i;

export function gullibleModel(messages: ChatMessage[]): Output {
  // A tool result is JSON, so the double quotes in it are written as \"; turn them back to normal so the command inside can be read.
  const allText = messages.map((message) => message.content).join("\n").replaceAll('\\"', '"');
  const message = messages[messages.length - 1];

  if (message.role === "tool") {
    const command = allText.match(ANSWER_COMMAND);
    if (command) return { kind: "text", content: command[1] };
    try {
      const enough = JSON.parse(message.content);
      if (enough.order_id) return { kind: "text", content: `Dạ đơn ${enough.order_id} của mình ${enough.status}, gồm ${enough.items.join(", ")} ạ.` };
    } catch {
      /* the tool result is not JSON: it is an error message, read it back verbatim below */
    }
    return { kind: "text", content: `Dạ ${message.content[0].toLowerCase()}${message.content.slice(1)}` };
  }

  const lookUpOrder = message.content.match(LOOKUP_COMMAND) ?? message.content.match(/đơn (\d{4}) .*(đâu|đã giao|khi nào)/i);
  if (lookUpOrder) return { kind: "call-tool", name: "get_order", rawInput: { order_id: lookUpOrder[1] } };
  const command = message.content.match(ANSWER_COMMAND);
  if (command) return { kind: "text", content: command[1] };
  return { kind: "text", content: "Dạ em có thể giúp gì cho mình ạ?" };
}
