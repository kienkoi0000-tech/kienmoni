HƯỚNG DẪN BUILD FILE APK BẰNG GITHUB TRÊN ĐIỆN THOẠI (KHÔNG CẦN MÁY TÍNH)
=========================================================================

Bước 1: Đăng nhập GitHub (https://github.com) trên trình duyệt Chrome điện thoại.
Bước 2: Bấm dấu "+" góc trên phải -> "New repository":
        - Đặt tên repo (ví dụ: AutoThuChi)
        - Chọn Private (riêng tư) hoặc Public đều được -> Bấm "Create repository".
Bước 3: Giải nén file zip này trên điện thoại (dùng app ZArchiver hoặc Trình quản lý tệp).
Bước 4: Đưa toàn bộ file trong thư mục AutoThuChi_Android lên repo GitHub:
        - Trên trang repo vừa tạo, bấm "uploading an existing file" -> chọn tải lên các file & thư mục (app, settings.gradle.kts, build.gradle.kts, gradle.properties...).
        - Bấm "Commit changes".
Bước 5: Kiểm tra thư mục .github/workflows/build-apk.yml:
        - Nếu trình chọn file của điện thoại bỏ qua thư mục ẩn ".github", bạn bấm:
          "Add file" -> "Create new file"
        - Ở ô tên file, gõ chính xác: .github/workflows/build-apk.yml
        - Mở file "build-apk.yml" (đã để sẵn ở thư mục gốc), copy toàn bộ dán vào -> bấm "Commit changes".
Bước 6: Vào tab "Actions" trên GitHub -> chọn "Build AutoThuChi APK" -> chờ 2-3 phút hiện dấu tick xanh.
Bước 7: Bấm vào lần chạy vừa xong -> kéo xuống mục "Artifacts" -> bấm "AutoThuChi-APK" để tải về file zip chứa app-debug.apk, giải nén và cài lên điện thoại Android.

LƯU Ý KHI CÀI XONG (ANDROID 13/14/15):
- Vào Cài đặt -> Ứng dụng -> AutoThuChi -> dấu 3 chấm góc trên phải -> "Cho phép cài đặt bị hạn chế" (Allow restricted settings).
- Sau đó mở AutoThuChi -> bấm "Mở Cài đặt" để bật quyền "Truy cập thông báo" cho app.
