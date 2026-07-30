# Checklist chuyển từ mock sang MB/PSP thật

## 1. Xác định đúng vai trò

- **MB là ngân hàng phát hành thẻ:** thẻ MB Visa/Mastercard có thể xuất hiện trong Google Wallet; việc merchant charge token vẫn đi qua PSP/acquirer của merchant.
- **MB là ngân hàng thanh toán/acquirer hoặc Payment Gateway:** cần MB cung cấp endpoint/SDK cụ thể có khả năng nhận Google Pay token.
- **MB Payment Hub MiniApp:** tài liệu công khai mô tả giao dịch mở trong MB App; không đồng nghĩa với API acquiring Google Pay token.

## 2. Thông tin phải xin từ MB hoặc PSP

1. Tên gateway chính xác dùng trong `tokenizationSpecification.parameters.gateway`.
2. `gatewayMerchantId` sandbox và production.
3. Merchant ID của Google Pay sau khi Google phê duyệt.
4. Endpoint sandbox để authorize/capture/refund/query.
5. Cơ chế ký request, mTLS/IP whitelist và rotation secrets.
6. Idempotency key và quy tắc sinh `transactionId`.
7. Callback/webhook và cách xác minh chữ ký.
8. Quy tắc tiền tệ VND, số tiền nguyên, timeout và retry.
9. Danh sách auth methods/networks được PSP hỗ trợ.
10. Quy trình certification/UAT và settlement/reconciliation.

## 3. Thay đổi Android khi production

- `ENVIRONMENT_TEST` → `ENVIRONMENT_PRODUCTION`.
- `gateway="example"` → gateway do PSP công bố.
- `gatewayMerchantId="exampleGatewayMerchantId"` → ID được cấp.
- Thêm `merchantId` Google Pay được cấp trong `merchantInfo`.
- App phải ký release, được duyệt Google Pay và phát hành đúng quy trình Google Play.
- Chỉ gọi backend qua HTTPS; bỏ cleartext HTTP.

## 4. Thay đổi backend khi production

- Không log/store raw Google Pay token ngoài thời gian xử lý cần thiết.
- Dùng secret manager; không hard-code credentials.
- Validate order/amount từ database phía server, không tin số tiền từ app.
- Dùng idempotency và trạng thái `PENDING/AUTHORIZED/CAPTURED/FAILED/REFUNDED`.
- Xác minh callback trước khi cập nhật thanh toán thành công.
- Có audit trail nhưng không chứa PAN/CVV/token nhạy cảm.
