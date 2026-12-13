"use client";

import { useRef, useState } from "react";

import { SseReader } from "../lib/sse.js";

// The chat box: send the message to /api/chat, read the SSE stream and append each piece to the answer being shown.
export function ChatBox() {
  const [message, setMessage] = useState("");
  const [answerText, setAnswer] = useState("");
  const [receiving, setReceiving] = useState(false);
  const controller = useRef(null);

  async function send(formEvent) {
    formEvent.preventDefault();
    controller.current?.abort(); // the customer sends a new message: drop the old stream
    controller.current = new AbortController();
    setAnswer("");
    setReceiving(true);
    try {
      const response = await fetch("/api/chat", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ message }),
        signal: controller.current.signal,
      });
      const reader = response.body.getReader();
      // stream: true so that TextDecoder keeps the bytes of a character that was cut in half between two chunks.
      const decoder = new TextDecoder("utf-8");
      const sseReader = new SseReader();
      for (;;) {
        const { value, done } = await reader.read();
        if (done) break;
        for (const event of sseReader.push(decoder.decode(value, { stream: true }))) {
          if (event.name === "delta") setAnswer((before) => before + event.data.text);
        }
      }
    } catch (error) {
      if (error.name !== "AbortError") setAnswer("Xin lỗi, có lỗi xảy ra. Bạn thử lại giúp quán nhé.");
    } finally {
      setReceiving(false);
    }
  }

  return (
    <form onSubmit={send}>
      <label>
        Tin nhắn
        <input onChange={(e) => setMessage(e.target.value)} value={message} />
      </label>
      <button disabled={receiving} type="submit">
        Gửi
      </button>
      <p aria-live="polite">{answerText}</p>
    </form>
  );
}
