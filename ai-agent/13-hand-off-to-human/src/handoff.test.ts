import assert from "node:assert/strict";
import { test } from "node:test";
import { TEST_CASES } from "./test-cases.ts";
import { fakeModel } from "./fake-model.ts";
import { maskPhoneNumber, Log } from "./log.ts";
import { similarity, decide } from "./decision.ts";
import { Switchboard, duringOpeningHours } from "./switchboard.ts";

const MORNING = new Date("2026-11-20T03:10:00Z"); // 10:10 Vietnam time
const LATE_NIGHT = new Date("2026-11-20T15:30:00Z"); // 22:30 Vietnam time

const createSwitchboard = (at = MORNING) => {
  const log = new Log(() => at);
  return { log, switchboard: new Switchboard(log, () => at) };
};

test("masks the phone number but keeps the start and the end to tell two customers apart", () => {
  assert.equal(maskPhoneNumber("gọi 0901000002 nhé"), "gọi 090*****02 nhé");
  assert.equal(maskPhoneNumber("+84901000002"), "+84*******02");
  assert.notEqual(maskPhoneNumber("0901000001"), maskPhoneNumber("0901000002"));
});

test("a 4-digit order code is not treated as a phone number", () => {
  assert.equal(maskPhoneNumber("đơn 1042 và 2026"), "đơn 1042 và 2026");
});

test("safety first: an allergy is always handed off, even when the model is very confident", () => {
  assert.deepEqual(decide("Mình dị ứng sữa bò, bạc xỉu có sữa không?", [], 0.99), { handOff: true, reason: "allergy" });
});

test("a refund wins over a complaint when both are present", () => {
  assert.deepEqual(decide("giao trễ quá, đền mình đi", [], 0.9), { handOff: true, reason: "refund" });
});

test("'đổi' (change) is not mistaken for 'đổ' (spill)", () => {
  assert.deepEqual(decide("mình muốn đổi sang bạc xỉu", [], 0.9), { handOff: false });
  assert.deepEqual(decide("ly cà phê bị đổ", [], 0.9), { handOff: true, reason: "complaint" });
});

test("when a customer asks almost the same thing again, hand off; when they ask something different, do not", () => {
  assert.ok(similarity("đơn 1043 đã giao chưa", "đơn 1043 đã giao chưa?") >= 0.6);
  assert.deepEqual(decide("đơn 1043 đã giao chưa?", ["đơn 1043 đã giao chưa"], 0.95), { handOff: true, reason: "repeated" });
  assert.deepEqual(decide("quán mấy giờ mở cửa?", ["đơn 1043 đã giao chưa"], 0.95), { handOff: false });
});

test("when the model is unsure (below 0.6), hand off", () => {
  assert.deepEqual(decide("bên bạn có bán bánh sinh nhật không?", [], fakeModel("bên bạn có bán bánh sinh nhật không?").confidence), {
    handOff: true,
    reason: "agent-unsure",
  });
});

test("14 messages with answers: nothing missed and nothing handed off needlessly (the answers and the rules were written by the same person)", () => {
  for (const { message, shouldHandOff } of TEST_CASES) {
    assert.equal(decide(message, [], fakeModel(message).confidence).handOff, shouldHandOff, message);
  }
});

test("after the hand-off, the agent stays silent: the model is not called any more", () => {
  const { log, switchboard } = createSwitchboard();
  switchboard.customer("h1", "Đơn 1042 bị đổ hết, đền mình");
  const answersBefore = log.ofConversation("h1").filter((s) => s.kind === "agent-answered").length;
  switchboard.customer("h1", "alo?");
  switchboard.customer("h1", "đơn 1041 đang ở đâu?");
  const kind = log.ofConversation("h1").map((s) => s.kind);
  assert.equal(kind.filter((l) => l === "agent-answered").length, answersBefore);
  assert.equal(kind.filter((l) => l === "agent-silent").length, 2);
});

test("the ticket has a summary: the reason, the order code with its status, the last message", () => {
  const { switchboard } = createSwitchboard();
  switchboard.customer("h1", "Đơn 1042 giao trễ gần hai tiếng rồi");
  assert.equal(switchboard.tickets.length, 1);
  assert.match(switchboard.tickets[0]!.summary, /Reason: complaint\. order 1042 \(đang giao\)\. 1 customer message/);
});

test("an order code that does not exist is stated clearly in the ticket", () => {
  const { switchboard } = createSwitchboard();
  switchboard.customer("h1", "Đơn 9999 bị đổ hết");
  assert.match(switchboard.tickets[0]!.summary, /order 9999 \(not found\)/);
});

test("outside opening hours, the promise names the hour when staff are present", () => {
  assert.equal(duringOpeningHours(MORNING), true);
  assert.equal(duringOpeningHours(LATE_NIGHT), false);
  const { switchboard } = createSwitchboard(LATE_NIGHT);
  assert.match(switchboard.customer("h1", "đền mình đi"), /sau 7:00 sáng/);
  const { switchboard: daytime } = createSwitchboard(MORNING);
  assert.doesNotMatch(daytime.customer("h1", "đền mình đi"), /sau 7:00/);
});

test("the receiving staff member records how many seconds the customer waited; closing the ticket returns the conversation to the agent", () => {
  let seconds = MORNING.getTime() / 1000;
  const clock = () => new Date(seconds * 1000);
  const log = new Log(clock);
  const switchboard = new Switchboard(log, clock);
  switchboard.customer("h1", "đền mình đi");
  seconds += 700;
  switchboard.staffReceive("P1", "chị Hạnh");
  assert.equal(log.ofConversation("h1").find((s) => s.kind === "staff-receives")?.waitSeconds, 700);
  assert.equal(switchboard.conversation.get("h1")?.status, "staff-handling");
  switchboard.closeTicket("P1");
  assert.equal(switchboard.conversation.get("h1")?.status, "agent");
  assert.match(switchboard.customer("h1", "mấy giờ quán mở cửa?"), /7:00 đến 21:00/);
});

test("two conversations do not mix", () => {
  const { log, switchboard } = createSwitchboard();
  switchboard.customer("a", "đền mình đi");
  assert.match(switchboard.customer("b", "quán có món gì?"), /cà phê sữa/);
  assert.equal(switchboard.conversation.get("b")?.status, "agent");
  assert.ok(log.ofConversation("a").every((s) => s.conversationId === "a"));
});

test("log: every line has a conversationId and no line contains a whole phone number", () => {
  const { log, switchboard } = createSwitchboard();
  switchboard.customer("h1", "bị đổ hết, gọi mình qua 0901000002 nhé");
  assert.equal(log.lines.length, 3); // customer-received, decision, create-ticket (there is no order code so no tool is called)
  for (const d of log.lines) {
    assert.ok(JSON.parse(d).conversationId);
    assert.doesNotMatch(d, /0901000002/);
  }
});

test("a ticket that does not exist gives a clear error", () => {
  const { switchboard } = createSwitchboard();
  assert.throws(() => switchboard.staffReceive("P9", "ai đó"), /No ticket P9/);
});
