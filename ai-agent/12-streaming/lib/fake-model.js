// A fake model for the Mộc shop: no network call, no API key needed.
// It simulates the two delays of a real model: the time spent "thinking" before the first text, then pieces of text released at a steady pace.
// The numbers are my own choice to make measuring easy: 800 ms of waiting for the first text, 25 ms per piece (about 40 pieces per second).
export const FIRST_TEXT_DELAY_MS = 800;
export const EACH_PIECE_MS = 25;

export const ANSWER_TEXT =
  "Dạ, quán Mộc giao hàng trong bán kính 5 km với phí 15.000đ, đơn từ 150.000đ thì miễn phí giao hàng. " +
  "Nếu quán giao sai món hoặc pha sai so với đơn, bạn nhắn cho quán trong vòng 30 phút kể từ lúc nhận, kèm ảnh món đã giao. " +
  "Quán sẽ pha lại món đúng và giao lại miễn phí, hoặc hoàn tiền nếu bạn không muốn đợi. " +
  "Tiền hoàn về đúng phương thức bạn đã thanh toán trong ba ngày làm việc. " +
  "Món đã uống quá một nửa thì quán không đổi được, nên bạn nhớ nhắn sớm nhé.";

// Split the answer into small pieces (each word with a space after it), like a model releasing one token at a time.
export function splitPieces(text) {
  return text.match(/\S+\s*/gu) ?? [];
}

const sleep = (ms) => new Promise((done) => setTimeout(done, ms));

// Yields the pieces of text, each after a wait. `tin` is not used in the fake version: every question gets the same answer.
export async function* askFakeModel(message, { signal } = {}) {
  await sleep(FIRST_TEXT_DELAY_MS);
  for (const piece of splitPieces(ANSWER_TEXT)) {
    if (signal?.aborted) return;
    yield piece;
    await sleep(EACH_PIECE_MS);
  }
}
