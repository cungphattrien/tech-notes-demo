// Choose the model by message content, in code. The default is the large model; only messages that are
// surely simple questions (menu, opening hours) and do not touch orders or money are sent to the small model.
import type { Model } from "./prices.ts";

const SIMPLE_QUESTION = /(thực đơn|món gì|có món|giờ mở cửa|mấy giờ (mở|đóng)|phí giao|giao.*bao xa)/iu;
const SENSITIVE = /(\d{4}|hoàn|đền|trả lại|hủy|đổi|tiền|bực|khiếu nại|người đặt|số điện thoại)/iu;

/** General question: the answer is the same for every customer (menu, opening hours), nothing to do with orders or money. */
export const isGeneralQuestion = (message: string): boolean => SIMPLE_QUESTION.test(message) && !SENSITIVE.test(message);

export const chooseModel = (message: string): Model => (isGeneralQuestion(message) ? "small" : "large");
