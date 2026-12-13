// The Mộc switchboard: the agent answers, and hands off to a real person when the rules in decision.ts say so.
// Every step goes through the log, so later we can find "why was this message handed off" or "why was it not".
import { findOrder } from "./data.ts";
import { fakeModel } from "./fake-model.ts";
import { Log } from "./log.ts";
import { decide, type Reason } from "./decision.ts";

export type Status = "agent" | "to-human" | "staff-handling" | "closed";
export type Line = { speaker: "customer" | "agent" | "staff"; content: string };
export type Conversation = { id: string; status: Status; history: Line[]; ticketId?: string };
export type Ticket = { id: string; conversationId: string; reason: Reason; summary: string; createdAt: Date; receivedBy?: { name: string; at: Date } };

const VN_OFFSET_HOURS = 7; // Vietnam is UTC+7 all year, there is no daylight saving time
/** The shop is open 7:00–21:00 Vietnam time. */
export function duringOpeningHours(at: Date): boolean {
  const hour = (at.getUTCHours() + VN_OFFSET_HOURS) % 24;
  return hour >= 7 && hour < 21;
}

const HANDOFF_REPLIES: Record<Reason, string> = {
  "allergy": "Với chuyện dị ứng, Mộc nhờ nhân viên xác nhận thành phần để chắc chắn cho bạn.",
  "customer-asked": "Mộc chuyển bạn cho nhân viên nhé.",
  "refund": "Chuyện hoàn tiền Mộc nhờ nhân viên xem đơn rồi trả lời bạn.",
  "complaint": "Mộc xin lỗi vì chuyện này. Mộc nhờ nhân viên xem ngay và trả lời bạn.",
  "repeated": "Có vẻ Mộc chưa trả lời đúng ý bạn. Mộc nhờ nhân viên hỗ trợ trực tiếp.",
  "agent-unsure": "Mộc chưa chắc về câu này nên nhờ nhân viên trả lời giúp bạn.",
  "agent-off": "Hôm nay Mộc nhờ nhân viên trả lời trực tiếp.",
};

export class Switchboard {
  readonly conversation = new Map<string, Conversation>();
  readonly tickets: Ticket[] = [];
  readonly log: Log;
  private readonly clock: () => Date;
  constructor(log: Log, clock: () => Date = () => new Date()) {
    this.log = log;
    this.clock = clock;
  }

  private get(id: string): Conversation {
    let h = this.conversation.get(id);
    if (!h) this.conversation.set(id, (h = { id, status: "agent", history: [] }));
    return h;
  }

  /** The customer sends one message; returns the sentence the customer sees. */
  customer(conversationId: string, message: string): string {
    const h = this.get(conversationId);
    this.log.record({ kind: "customer-receives", conversationId, content: message, status: h.status });
    const previousMessages = h.history.filter((d) => d.speaker === "customer").map((d) => d.content);
    h.history.push({ speaker: "customer", content: message });

    // Already handed off to a person: the agent stays silent, the customer's new messages are only collected into the ticket.
    if (h.status !== "agent") {
      const reply = "Mộc đã chuyển cho nhân viên rồi, bạn nhắn thêm gì cứ gửi ở đây nhé, nhân viên sẽ đọc.";
      this.log.record({ kind: "agent-silent", conversationId, ticketId: h.ticketId });
      h.history.push({ speaker: "agent", content: reply });
      return reply;
    }

    const answer = fakeModel(message);
    if (answer.tool) this.log.record({ kind: "call-tool", conversationId, ...answer.tool });
    const decision = decide(message, previousMessages, answer.confidence);
    this.log.record({ kind: "decision", conversationId, handOff: decision.handOff, reason: decision.handOff ? decision.reason : null, confidence: answer.confidence });

    if (!decision.handOff) {
      h.history.push({ speaker: "agent", content: answer.content });
      this.log.record({ kind: "agent-answered", conversationId, content: answer.content });
      return answer.content;
    }

    const at = this.clock();
    const ticket: Ticket = {
      id: `P${this.tickets.length + 1}`,
      conversationId,
      reason: decision.reason,
      summary: this.summary(h, decision.reason),
      createdAt: at,
    };
    this.tickets.push(ticket);
    h.status = "to-human";
    h.ticketId = ticket.id;
    const promise = duringOpeningHours(at) ? "Nhân viên sẽ trả lời bạn trong giờ mở cửa." : "Quán đang đóng cửa (mở 7:00–21:00), nhân viên sẽ trả lời bạn sau 7:00 sáng.";
    const reply = `${HANDOFF_REPLIES[decision.reason]} ${promise}`;
    h.history.push({ speaker: "agent", content: reply });
    this.log.record({ kind: "create-ticket", conversationId, ticketId: ticket.id, reason: decision.reason, summary: ticket.summary });
    return reply;
  }

  /** The agent off switch: no model, hand off straight to a person. Used when the model fails or is costing unusual amounts of money. */
  handOffDirectly(conversationId: string, message: string): string {
    const h = this.get(conversationId);
    this.log.record({ kind: "customer-receives", conversationId, content: message, status: h.status });
    h.history.push({ speaker: "customer", content: message });
    if (h.status !== "agent") return "Mộc đã chuyển cho nhân viên rồi, nhân viên sẽ đọc tin của bạn.";
    const at = this.clock();
    const ticket: Ticket = { id: `P${this.tickets.length + 1}`, conversationId, reason: "agent-off", summary: this.summary(h, "agent-off"), createdAt: at };
    this.tickets.push(ticket);
    h.status = "to-human";
    h.ticketId = ticket.id;
    this.log.record({ kind: "create-ticket", conversationId, ticketId: ticket.id, reason: "agent-off", summary: ticket.summary });
    const promise = duringOpeningHours(at) ? "Nhân viên sẽ trả lời bạn trong giờ mở cửa." : "Quán đang đóng cửa (mở 7:00–21:00), nhân viên sẽ trả lời bạn sau 7:00 sáng.";
    const reply = `${HANDOFF_REPLIES["agent-off"]} ${promise}`;
    h.history.push({ speaker: "agent", content: reply });
    return reply;
  }

  // A summary assembled by code from the history (without asking the model), so the receiver does not have to reread the whole conversation.
  private summary(h: Conversation, reason: Reason): string {
    const customer = h.history.filter((d) => d.speaker === "customer").map((d) => d.content);
    const orderCode = customer.join(" ").match(/(?<!\d)(\d{4})(?!\d)/u)?.[1];
    const order = orderCode ? findOrder(orderCode) : undefined;
    const orderText = order ? `order ${orderCode} (${order.status})` : orderCode ? `order ${orderCode} (not found)` : "no order code yet";
    const last = customer[customer.length - 1]!;
    return `Reason: ${reason}. ${orderText}. ${customer.length} customer message(s). Last message: "${last.length > 100 ? last.slice(0, 100) + "…" : last}"`;
  }

  staffReceive(ticketId: string, name: string): void {
    const p = this.getTicket(ticketId);
    p.receivedBy = { name, at: this.clock() };
    const h = this.get(p.conversationId);
    h.status = "staff-handling";
    this.log.record({ kind: "staff-receives", conversationId: p.conversationId, ticketId, name, waitSeconds: Math.round((p.receivedBy.at.getTime() - p.createdAt.getTime()) / 1000) });
  }

  staffReply(ticketId: string, content: string): void {
    const p = this.getTicket(ticketId);
    this.get(p.conversationId).history.push({ speaker: "staff", content });
    this.log.record({ kind: "staff-replies", conversationId: p.conversationId, ticketId, content });
  }

  /** Close the ticket: the conversation goes back to the agent. */
  closeTicket(ticketId: string): void {
    const p = this.getTicket(ticketId);
    const h = this.get(p.conversationId);
    h.status = "agent";
    h.ticketId = undefined;
    this.log.record({ kind: "close-ticket", conversationId: p.conversationId, ticketId });
  }

  private getTicket(id: string): Ticket {
    const p = this.tickets.find((x) => x.id === id);
    if (!p) throw new Error(`No ticket ${id}`);
    return p;
  }
}
