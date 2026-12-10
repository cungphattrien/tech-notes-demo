-- Cửa sổ trượt bằng sorted set: mỗi request là một phần tử, điểm là thời điểm (mili giây).
-- KEYS[1] = khóa; ARGV[1] = độ dài cửa sổ (ms); ARGV[2] = số request tối đa; ARGV[3] = mã duy nhất của request này.
-- Trả về { cho phép (1 hoặc 0), số request đang tính trong cửa sổ, số ms phải chờ nếu bị chặn }.
-- Cả script chạy như một lệnh duy nhất trên Redis nên không có request nào xen vào giữa.
local khoa = KEYS[1]
local cua = tonumber(ARGV[1])
local gioiHan = tonumber(ARGV[2])
local id = ARGV[3]

-- Lấy giờ của chính Redis, để nhiều bản ứng dụng có đồng hồ lệch nhau vẫn dùng chung một mốc thời gian.
local t = redis.call('TIME')
local bayGio = t[1] * 1000 + math.floor(t[2] / 1000)

-- Bỏ các request đã trôi ra ngoài cửa sổ.
redis.call('ZREMRANGEBYSCORE', khoa, 0, bayGio - cua)
local dem = redis.call('ZCARD', khoa)

if dem < gioiHan then
  redis.call('ZADD', khoa, bayGio, id)
  redis.call('PEXPIRE', khoa, cua)   -- khóa tự biến mất nếu không còn ai gọi
  return {1, dem + 1, 0}
end

-- Bị chặn: request cũ nhất trong cửa sổ sẽ trôi ra ngoài sau bao lâu?
local cuNhat = redis.call('ZRANGE', khoa, 0, 0, 'WITHSCORES')
local cho = tonumber(cuNhat[2]) + cua - bayGio
return {0, dem, cho}
