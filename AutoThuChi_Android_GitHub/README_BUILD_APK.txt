HƯỚNG DẪN ĐÓNG GÓI AUTO-THU-CHI THÀNH FILE APK (ANDROID)
=========================================================

1. Cài đặt Android Studio (miễn phí tại https://developer.android.com/studio).
2. Giải nén thư mục AutoThuChi_Android này ra máy tính.
3. Mở Android Studio -> chọn "Open" -> chọn thư mục AutoThuChi_Android.
4. Chờ Gradle đồng bộ (Sync) xong (cần có mạng để tải thư viện AndroidX lần đầu).
5. Trên thanh menu chọn: Build -> Build Bundle(s) / APK(s) -> Build APK(s).
6. Khi build xong, bấm "locate" ở góc dưới phải để lấy file:
   app/build/outputs/apk/debug/app-debug.apk
7. Copy file app-debug.apk sang điện thoại Android và cài đặt.
8. Khi mở app lần đầu, bấm "Mở Cài đặt" để cấp quyền "Truy cập thông báo" (Notification Access) cho AutoThuChi.
   (Lưu ý trên Android 13/14/15: nếu bị ẩn nút bật quyền do cài APK ngoài, vào Cài đặt -> Ứng dụng -> AutoThuChi -> dấu 3 chấm góc trên phải -> "Cho phép cài đặt bị hạn chế" / Allow restricted settings, rồi quay lại bật quyền Truy cập thông báo).

CẤU TRÚC MÃ NGUỒN CHÍNH:
- app/src/main/assets/index.html : Toàn bộ giao diện AutoThuChi (Thu chi, Kho hàng, Công nợ, Quy tắc).
- app/src/main/java/com/autothuchi/app/BankNotificationListener.kt : Service chạy ngầm bắt thông báo ngân hàng VN.
- app/src/main/java/com/autothuchi/app/MainActivity.kt : Mở WebView và đẩy thông báo thật vào sổ thu chi tự động.
