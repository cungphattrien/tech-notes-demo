// The question set used to score the search. `can` lists the policy sections that must be present for the answer to have enough information.
export type SampleQuestion = { sentence: string; required: string[] };

export const SAMPLE_QUESTIONS: SampleQuestion[] = [
  { sentence: "Đơn từ bao nhiêu tiền thì được miễn phí giao hàng?", required: ["Phí giao hàng"] },
  { sentence: "Quán giao sai món thì được hoàn tiền bao lâu?", required: ["Đổi món khi giao sai hoặc pha sai", "Hoàn tiền"] },
  { sentence: "Em hủy đơn chuyển khoản rồi, bao lâu thì tiền về?", required: ["Hủy đơn", "Hoàn tiền"] },
  { sentence: "Ly cà phê pha sai, em muốn quán đền tiền", required: ["Đổi món khi giao sai hoặc pha sai"] },
  { sentence: "Mình bị dị ứng sữa thì uống gì được?", required: ["Dị ứng và thành phần"] },
  { sentence: "Tết quán có bán không?", required: ["Giờ mở cửa và ngày lễ"] },
  { sentence: "Nhà em cách quán 8 cây số, quán có ship không?", required: ["Phí giao hàng"] },
  { sentence: "Em mang bình giữ nhiệt tới thì có được bớt không?", required: ["Ly tự mang"] },
  { sentence: "Điểm thưởng dùng được trong bao lâu?", required: ["Tích điểm"] },
  { sentence: "Em muốn đặt 30 ly cho công ty thì làm sao?", required: ["Đặt số lượng lớn"] },
  { sentence: "Quán có đưa số điện thoại của em cho ai khác không?", required: ["Bảo mật thông tin khách"] },
  { sentence: "Mã giảm giá dùng chung với điểm tích lũy được không?", required: ["Khuyến mãi và mã giảm giá"] },
];
