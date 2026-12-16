# Skin Disease Mobile

Ứng dụng minh họa cho KLTN phân loại 6 nhóm bệnh da. Project sử dụng Kotlin Multiplatform và Compose Multiplatform để chia sẻ giao diện, model JSON và Ktor networking giữa Android/iOS.

## Chức năng hiện có

- Android: chọn ảnh bằng Photo Picker hoặc chụp bằng camera; chuẩn hóa JPEG (xoay theo EXIF,
  giới hạn kích thước, không giữ metadata), xoay 90° và cắt giữa, rồi xem trước trước khi gửi.
- iOS: giao diện dùng chung, PhotosPicker, camera, chuẩn hóa và chỉnh ảnh tối thiểu đã có mã nguồn.
  Phần iOS **chưa được build/kiểm thử trên macOS/Xcode**.
- Kết quả: nhóm dự đoán, 3 nhóm được xếp hạng cao nhất, điểm mô hình động,
  ảnh và lớp Grad-CAM có thanh điều chỉnh độ hiển thị, lưu/chia sẻ/phân tích lại.
  Điểm mô hình không phải xác suất mắc bệnh.
- Lịch sử là tùy chọn và chỉ lưu thông tin tóm tắt trên thiết bị, không lưu ảnh. Có thể xóa trong app.
- Có thể tìm trong lịch sử và xem danh mục 6 nhóm nhãn lấy trực tiếp từ API.
- Màn Thông tin chỉ hiển thị phạm vi nghiên cứu, điều khoản và quyền riêng tư.
  Trong bản **Android debug**, nhấn giữ tiêu đề `DERMA / RESEARCH` để mở cài đặt máy chủ;
  bản Android release không biên dịch giao diện cài đặt này. Bản iOS hiện chưa có màn cài đặt máy chủ.
- Màn giới thiệu ảnh xuất hiện ở lần đầu dùng. Android Photo Picker và iOS PhotosPicker
  chỉ chia sẻ ảnh được chọn nên không xin quyền đọc toàn bộ thư viện.
- Model chạy trên FastAPI backend, không nhúng trực tiếp vào điện thoại.

## Cấu trúc và hiệu năng

- `shared/.../domain`: repository contract và các use case kiểm tra ảnh, gọi phân tích, kiểm tra máy chủ, tải danh mục, lưu lịch sử và chuẩn hóa URL.
- `shared/.../data`: Ktor API và lưu tùy chọn; `shared/.../presentation`: ViewModel chung Android/iOS giữ `StateFlow` trạng thái màn hình. Composable chỉ hiển thị state và gửi sự kiện.
- `androidApp/.../di`: Hilt cấp dependency cho Android. iOS tạo cùng các dependency tại `MainViewController`, vì Hilt chỉ dùng cho Android.
- Đọc/chỉnh ảnh Android chạy trên `Dispatchers.IO`/`Default`; giải mã ảnh xem trước và Grad-CAM cũng ở `Default`. Network Ktor chạy bằng suspend function trong `viewModelScope`, có thể hủy khi rời màn hình hoặc thay ảnh.
- Chuyển màn hình, thẻ trang chủ, nút chính, ảnh xem trước và điểm mô hình có animation ngắn;
  tránh animation vô hạn khi chờ máy chủ. Thông báo dùng luồng sự kiện `SharedFlow<UiEvent>`.
- Icon Android/iOS dùng cùng mẫu từ `assets/derma-app-icon.svg`; icon native nằm trong
  resource của từng nền tảng vì hệ điều hành yêu cầu định dạng riêng. Các PNG fallback Android
  được tạo lại bằng `assets/Generate-AndroidFallbackIcons.ps1` khi đổi icon gốc. Màn khởi động iOS
  dùng cùng màu/biểu tượng; chạy `assets/Generate-IosLaunchMark.ps1` sau khi đổi icon fallback.

Project dùng Kotlin 2.3.21 + Hilt 2.58 với AGP 8.12.1, tương thích Android Studio hiện có. Không nâng Hilt lên 2.59+ khi chưa nâng AGP/Android Studio; bản đó yêu cầu AGP 9.

## Chạy Android

Khởi động backend trên máy Windows:

```powershell
cd "D:\Khóa Luận\skin-disease-kltn"
uv run uvicorn skin_disease.api.main:app --app-dir src --host 127.0.0.1 --port 8000
```

Sau đó mở thư mục `D:\Khóa Luận\skin-disease-mobile` bằng Android Studio, đợi Gradle Sync hoàn tất và chạy cấu hình `androidApp` trên Pixel 9a hoặc Android Emulator. Emulator gọi máy host qua `http://10.0.2.2:8000`. Ứng dụng hỏi xác nhận trước khi gửi ảnh.

Để chạy trên **điện thoại Android thật**, cho điện thoại và máy chủ cùng mạng, chạy backend với `--host 0.0.0.0`, cho phép cổng 8000 trong Windows Firewall nếu cần. Dùng **bản debug**, nhấn giữ tiêu đề app để đổi địa chỉ thành `http://<IP-LAN-của-máy-tính>:8000`. Chỉ dùng mạng tin cậy: HTTP không mã hóa ảnh trên đường truyền. Muốn phát hành bản release cho điện thoại thật phải cấu hình một backend HTTPS cố định; bản release hiện chưa phải sản phẩm triển khai công khai.

Có thể kiểm tra build từ PowerShell bằng lệnh sau (script tự xử lý đường dẫn có dấu):

```powershell
powershell -ExecutionPolicy Bypass -File "D:\Khóa Luận\skin-disease-mobile\build-android.ps1"
```

## Chạy iOS trên Mac

Mở `iosApp/iosApp.xcodeproj` bằng Xcode, để Xcode chạy Gradle script và chọn iPhone Simulator. Khởi động backend trên Mac tại `127.0.0.1:8000` trước khi thử ảnh. Camera không có trên Simulator; dùng PhotosPicker để thử hoặc iPhone thật cho luồng chụp. Việc build iOS, quyền camera/thư viện ảnh và kết nối API vẫn cần được xác nhận trên Mac trước khi coi là hoàn tất.

## Giới hạn

Đây là sản phẩm minh họa nghiên cứu, không phải thiết bị y tế và không thay thế bác sĩ. Model là closed-set classifier: luôn xếp hạng một trong 6 nhóm đã học và hiện không có lớp da bình thường. Một ảnh da bình thường vẫn có thể nhận một nhãn bệnh với xác suất cao. Grad-CAM chỉ cho thấy vùng ảnh ảnh hưởng đến mô hình, không phải vùng bệnh đã được xác nhận.
