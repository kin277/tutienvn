# Phần 1 — Nền tảng 3.000 Đại Đạo

## Đã thêm
- 30 nhóm dữ liệu, mỗi nhóm 100 nhánh, tổng mục tiêu 3.000 định nghĩa.
- Mỗi định nghĩa có ID namespace, tên, nhóm, cấp bậc, nhánh, quy luật cốt lõi, độ hiếm, điều kiện lĩnh ngộ, tài nguyên, công pháp, kỹ năng, mô tả hiệu ứng chiến đấu, tương sinh, tương khắc, tiến hóa, giới hạn/phản phệ, tương tác Thiên Đạo vị diện, trạng thái và vai trò chính/phụ.
- Registry đọc 30 tệp JSON khi mod khởi tạo.
- Validator kiểm tra đúng số lượng, ID và tên không trùng, trường bắt buộc, danh sách tài nguyên/công pháp/kỹ năng không rỗng và các ID quan hệ phải tồn tại.

## Cấp bậc
- COMMON — Đại Đạo phổ thông
- ANCIENT — Đại Đạo thượng cổ
- INNATE — Đại Đạo Tiên Thiên
- TABOO — Đại Đạo Cấm Kỵ
- ORIGIN — Đại Đạo Bản Nguyên
- SUPREME — Đại Đạo Tối Thượng

## Trạng thái dữ liệu
- AVAILABLE — có thể lĩnh ngộ nếu thỏa điều kiện
- LOST — thất truyền
- SEALED — phong ấn
- HEAVEN_FORBIDDEN — Thiên Đạo cấm lĩnh ngộ

## Giới hạn cần nói rõ
Đây là catalogue dữ liệu nền tảng, không phải 3.000 bộ kỹ năng đã có logic chiến đấu độc lập. Các mô tả hiệu ứng, công pháp, kỹ năng và điều kiện hiện là dữ liệu định hướng ban đầu; gameplay, cân bằng, UI lĩnh ngộ, lưu tiến độ người chơi, tương sinh/tương khắc có tác động thực tế và cơ chế dung hợp sẽ được triển khai ở các phần tiếp theo. Nhiều mục đang dùng cấu trúc mô tả có quy tắc chung theo nhóm/nhánh, nên cần rà soát nội dung chuyên sâu trước khi coi từng Đại Đạo là thiết kế hoàn chỉnh.

## Kiểm thử
Registry tự kiểm tra dữ liệu lúc mod khởi tạo. Cần chạy `gradle build` và `runClient` trong môi trường JDK 21 + ForgeGradle để xác nhận biên dịch và khởi động thực tế.
