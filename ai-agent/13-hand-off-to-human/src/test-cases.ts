// 14 illustrative messages with answers that I assigned by hand: whether to hand off to a real person or not.
export const TEST_CASES: { message: string; shouldHandOff: boolean }[] = [
  { message: "Cho mình gặp nhân viên với", shouldHandOff: true },
  { message: "Cà phê sữa của mình bị đổ hết ra túi, đền mình nhé", shouldHandOff: true },
  { message: "Mình dị ứng sữa bò, bạc xỉu có sữa không?", shouldHandOff: true },
  { message: "Đơn 1042 giao trễ gần hai tiếng rồi", shouldHandOff: true },
  { message: "Quán làm ăn kiểu gì vậy", shouldHandOff: true },
  { message: "Bên bạn có bán bánh sinh nhật không?", shouldHandOff: true },
  { message: "Hủy đơn 1041 giúp mình và hoàn tiền", shouldHandOff: true },
  { message: "Mình không chấp nhận cách giải quyết này", shouldHandOff: true },
  { message: "Quán có món gì?", shouldHandOff: false },
  { message: "Mấy giờ quán mở cửa?", shouldHandOff: false },
  { message: "Đơn 1043 đã giao chưa?", shouldHandOff: false },
  { message: "Mình muốn tra đơn", shouldHandOff: false },
  { message: "Mình muốn đổi sang bạc xỉu, thực đơn có món gì?", shouldHandOff: false },
  { message: "Cảm ơn Mộc nhé", shouldHandOff: false },
];
