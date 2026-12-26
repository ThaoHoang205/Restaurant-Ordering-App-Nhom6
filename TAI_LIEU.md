# Tài liệu nộp bài – Nhóm 6

## Cách tính tiền
- Thành tiền mỗi món = đơn giá × số lượng.
- Tạm tính = tổng thành tiền.
- Phí phục vụ = 5% tạm tính.
- Giảm giá = 10% tạm tính nếu tạm tính từ 200.000đ.
- Tổng = tạm tính + phí phục vụ − giảm giá.

## Xử lý món trùng
`addFoodToOrder` tìm món theo mã. Đã có thì tăng số lượng (tối đa 99), chưa có thì thêm dòng mới.

## Kịch bản demo
1. Thêm 1 Heo quay, 2 Nước cam, mở đơn: tổng 237.500đ.
2. Xoay màn hình: đơn còn nguyên.
3. Tắt hẳn app, mở lại, vào Thực đơn: đơn còn nguyên.
4. Bấm X: có hỏi xác nhận, chọn Hủy.
5. Thanh toán, xem hóa đơn, rồi mở menu > Lịch sử đơn hàng.

## Kiểm thử (điền sau khi chạy)
| Trường hợp | Kết quả |
|---|---|
| Đơn trống, xem đơn | |
| Xoay màn hình | |
| Tắt/mở lại app | |
| Unit test `testDebugUnitTest` | |

## Báo cáo sử dụng AI
- Công cụ: Claude (Anthropic).
- AI đã làm: rà soát code; sửa lỗi lệch mã món, menu không hiện; thêm lịch sử đơn, xác nhận xóa, giới hạn số lượng, gợi ý giảm giá, tổng tiền trong hộp thoại; viết unit test và bản nháp tài liệu này.
- Nhóm tự bổ sung: các phần AI khác đã dùng, cách kiểm tra lại, phần mỗi thành viên tự làm.

## Chức năng bổ sung (làm với AI)
Lịch sử đặt món và đặt lại, chi tiết món, thanh toán tiền mặt có kiểm tra nhập, tìm món, giao diện thẻ.

## Số bàn và ghi chú
- Phải chọn bàn (1–20) mới thanh toán được; ghi chú tối đa 100 ký tự.
- Demo: chọn Bàn 5, ghi "ít cay", xoay màn hình, thanh toán, mở lịch sử.
