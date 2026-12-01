# DK Youth AI

**Trợ lý học tập Android cho ứng dụng Thanh niên Việt Nam** — hỗ trợ nhận diện câu hỏi trên màn hình, tra cứu ngân hàng câu hỏi do người dùng cung cấp và giải thích kiến thức bằng AI.

> DK Youth AI là dự án độc lập của cộng đồng/người dùng, không phải ứng dụng chính thức của Trung ương Đoàn, VNPT hay nhà phát triển ứng dụng Thanh niên Việt Nam. Không có liên kết hoặc bảo trợ chính thức.

## Trạng thái hiện tại

Đây là giai đoạn chuyển đổi từ mã nguồn TiJing (MIT). Các thành phần Android hiện có gồm:

- Ứng dụng Android Kotlin với WebView console.
- Dịch vụ chụp màn hình dựa trên MediaProjection.
- Accessibility Service có kiểm tra ứng dụng mục tiêu ở foreground.
- Cửa sổ nổi và bộ điều phối phiên nhận diện.
- Ngân hàng câu hỏi JSON lưu trong bộ nhớ riêng của ứng dụng, có nhập/xuất.
- OCR Instant bằng ML Kit chạy local, tự quét màn hình khoảng mỗi 0,9 giây và cập nhật khi nội dung câu hỏi thay đổi.
- Chế độ OCR Instant chỉ hiển thị chữ nhận diện; không tự chọn đáp án, không tự bấm, không cần ngân hàng câu hỏi và không cần API key.
- Kết nối mô hình tương thích OpenAI qua endpoint do người dùng cấu hình.
- Đã khai báo mã ứng dụng Thanh niên Việt Nam Android: `com.vnpt.tnvn`.

**Đã tích hợp trong source:** chế độ OCR Instant mặc định nhắm tới `com.vnpt.tnvn`, quét màn hình định kỳ khoảng 900 ms, so sánh nội dung OCR (bỏ qua chữ số thay đổi như đồng hồ đếm ngược) và cập nhật nội dung mới lên cửa sổ nổi. Chế độ này không gửi ảnh lên mạng và không thực hiện thao tác chọn đáp án.

**Chưa được coi là hoàn tất:** bộ dữ liệu kiến thức Đoàn đã kiểm chứng, bản địa hóa toàn bộ giao diện, kiểm thử tương thích thực tế trên máy thật và phát hành APK production đã ký riêng. OCR đã được thêm vào source nhưng chưa có kết quả build/kiểm thử thiết bị xác nhận.

## Build APK bằng GitHub Actions

Mỗi lần push lên `main`, GitHub Actions sẽ:

1. Cài Node.js 22, JDK 21, Android SDK 35 và Gradle 8.7.
2. Chạy bộ kiểm thử JavaScript.
3. Build web console và đồng bộ vào Android assets.
4. Chạy Android unit tests.
5. Build APK release.
6. Đưa APK vào artifact `DK-Youth-AI-APK`.

Mở tab **Actions** của repository, chọn workflow **Android APK**, sau đó tải artifact sau khi run thành công.

APK CI hiện được ký bằng debug signing key mặc định của Gradle khi chưa cấu hình keystore riêng. Chỉ dùng để thử nghiệm; trước khi phân phối rộng rãi cần tạo keystore riêng và lưu thông tin ký trong GitHub Secrets.

## Build thủ công

Yêu cầu: Node.js 22+, JDK 21, Android SDK 35, Gradle 8.7.

```bash
npm ci
npm test
npm run build
node scripts/sync-android-assets.mjs
gradle -p android :app:testProdDebugUnitTest
gradle -p android :app:assembleProdRelease
```

APK: `android/app/build/outputs/apk/prod/release/app-prod-release.apk`.

## AI và quyền riêng tư

- Ngân hàng câu hỏi lưu cục bộ trong vùng dữ liệu riêng của ứng dụng.
- OCR Instant chạy hoàn toàn trên thiết bị; không gửi ảnh/câu hỏi tới máy chủ.
- API endpoint và API key do người dùng tự cấu hình; không commit khóa bí mật vào Git.
- Khi dùng mô hình trực tuyến, ảnh/câu hỏi được gửi đến endpoint mà người dùng chọn. Không gửi dữ liệu nhạy cảm hoặc thông tin cá nhân nếu không cần thiết.
- Người dùng cần tự kiểm tra nội dung giải thích và xác nhận mọi hành động trong ứng dụng gốc.
- Không dùng công cụ để vượt cơ chế đăng nhập, OTP, CAPTCHA, kiểm soát truy cập hoặc quy chế thi.

## Mã nguồn nền và giấy phép

DK Youth AI kế thừa mã nguồn từ [futureYYY/TiJing](https://github.com/futureYYY/TiJing), phát hành theo MIT License. Giữ nguyên thông báo bản quyền và giấy phép MIT của dự án gốc; xem file [LICENSE](LICENSE).

## Ứng dụng mục tiêu

- Thanh niên Việt Nam (Android package: `com.vnpt.tnvn`).
- Hỗ trợ đọc và giải thích nội dung học tập; không thay thế ứng dụng chính thức.
