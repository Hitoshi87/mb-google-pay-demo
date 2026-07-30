# MB Google Pay Demo

Project thử nghiệm luồng:

`Android app → Google Pay TEST sheet → sample token → local backend → mock MB adapter`

> Đây là demo độc lập, không phải sản phẩm hoặc SDK chính thức của MB Bank. Không có endpoint Google Pay acquiring của MB được suy đoán hoặc hard-code.

## Thành phần

- `android-app/`: app Kotlin, Google Pay API `ENVIRONMENT_TEST`, Visa/Mastercard, VND.
- `backend/`: Node.js 20+ không có dependency ngoài; nhận token và trả mock approval.
- `docs/MB_INTEGRATION_CHECKLIST.md`: dữ liệu cần xin MB/PSP để chuyển production.

## Điều kiện test

1. Thiết bị Android có Google Play Services và Google Wallet hoạt động.
2. Có ít nhất một thẻ hợp lệ trong Google Account/Google Wallet.
3. Google Pay `ENVIRONMENT_TEST` không dùng dữ liệu thẻ thật để charge; token trả về là sample token.
4. Huawei nội địa HarmonyOS 4 không phải môi trường test phù hợp vì thiếu Google Mobile Services/chứng nhận Google.

## Phiên bản mock (không cần Google Play Services)

Bản trong repo này đã bỏ phụ thuộc `play-services-wallet` để chạy được trên
thiết bị không có Google Play Services (ví dụ HarmonyOS nội địa không cài
GMS). Nút "Thanh toán" sinh một **mock token** cục bộ (không phải Google Pay
token thật) rồi gửi thẳng về backend, để test luồng app → backend → mock MB
adapter mà không phụ thuộc GMS. Khi chuyển sang app Google Pay thật, cần
khôi phục `PaymentsUtil`/`MainActivity` dùng Wallet API gốc và test trên
thiết bị có GMS.

## Build APK qua GitHub Actions (không cần cài Android Studio)

Repo có sẵn `.github/workflows/build-apk.yml`:

1. Tạo repo trên GitHub (public hoặc private), push toàn bộ thư mục này lên.
2. Vào tab **Actions**, chờ workflow "Build APK" chạy xong (~3-5 phút lần đầu).
3. Mở job vừa chạy → **Artifacts** → tải `mb-google-pay-demo-debug-apk`.
4. Giải nén, copy file `.apk` vào điện thoại và cài (cần bật "Cài từ nguồn không xác định").

Muốn chạy lại thủ công không cần push code mới: tab Actions → "Build APK" → **Run workflow**.

## Chạy backend

Yêu cầu Node.js 20 trở lên.

Windows:

```bat
cd backend
run-backend.bat
```

macOS/Linux:

```bash
cd backend
./run-backend.sh
```

Kiểm tra:

```bash
curl http://localhost:5050/health
```

## Chạy Android app

1. Mở thư mục `android-app` bằng Android Studio.
2. Dùng JDK 17, Android SDK 36 và Build Tools 35+.
3. Sync Gradle rồi Run trên máy Android/AVD có Google Play.
4. Backend URL mặc định là `http://10.0.2.2:5050`, phù hợp Android Emulator.
5. Với điện thoại thật, sửa `BACKEND_BASE_URL` trong `app/build.gradle.kts` thành IP LAN của máy tính, ví dụ `http://192.168.1.10:5050`.

## Kết quả mong đợi

- Google Pay sheet xuất hiện.
- Chọn thẻ Visa/Mastercard.
- App nhận sample token nhưng không hiển thị/log token đầy đủ.
- Backend trả:

```json
{
  "approved": true,
  "provider": "MOCK_MB_ADAPTER",
  "message": "Mock approved. No real money was charged."
}
```

## Giới hạn bắt buộc

- Demo không trừ tiền thật.
- `gateway="example"` chỉ dùng trong Google Pay TEST.
- Thẻ MB hỗ trợ Google Wallet không có nghĩa MB công khai API để merchant gửi trực tiếp Google Pay token.
- Muốn production phải có gateway/acquirer được Google Pay hỗ trợ hoặc môi trường Direct đạt PCI DSS, cùng merchant credentials và phê duyệt chính thức.
