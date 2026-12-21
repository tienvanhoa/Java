# Recruitment Platform

Maven quản lý phiên bản và danh sách module tại pom.xml gốc. Mỗi module tạo một Spring Boot JAR riêng.

| Module | Cổng | Trách nhiệm |
|---|---|---|
| infrastructure/api-gateway | 8081 | Spring Cloud Gateway, chuyển tiếp đến recruitment |
| services/recruitment-service | 8084 | REST API, JWT, nghiệp vụ và MySQL |
| services/pdf-service | 8082 | Đọc PDF tối đa 5 MB |
| services/ai-service | 8083 | Gọi Gemini |

## Chạy trên Windows

Dùng JDK 17+, Maven, Node.js. Giữ MySQL 8.4 ở cổng 3307 và nhập schema theo README nếu tạo DB mới. Dừng backend cũ để giải phóng cổng 8081. Đặt JWT_SECRET và GEMINI_API_KEY trong môi trường PowerShell trước khi chạy.

```powershell
cd C:\DACN
docker compose -f compose.mysql.yml up -d
.\start-dev.ps1
```

Script build và chạy bốn JVM, tự tạo INTERNAL_SERVICE_KEY cho phiên nếu chưa có. Ctrl+C dừng bốn JVM. Dùng -SkipBuild khi đã đóng gói. Kiểm tra http://localhost:8081/api/v1/health và /health tại cổng 8082, 8083. Mở terminal khác chạy npm ci rồi npm run dev trong frontend.

## Phát triển

- Build toàn bộ bằng mvn package -DskipTests. Chạy riêng một module từ gốc bằng mvn -pl services/recruitment-service spring-boot:run hoặc thay đường dẫn module. Dùng cùng INTERNAL_SERVICE_KEY cho ba service khi chạy riêng. Đặt working directory ở thư mục gốc khi chạy JAR hoặc IDE để giữ đường dẫn uploads.
- Chạy kiểm thử nghiệp vụ bằng mvn -pl services/recruitment-service "-Dtest=HoSoUngTuyenServiceTest,TinTuyenDungServiceTest,XuLyDanhGiaAiServiceTest" test.
- Gateway dùng RECRUITMENT_SERVICE_URL. Recruitment gọi PDF_SERVICE_URL và AI_SERVICE_URL qua POST /internal/pdf và /internal/ai kèm X-Service-Key. Mặc định các dịch vụ chỉ lắng nghe localhost. Khi triển khai nhiều máy cần mạng riêng và TLS.
- Thêm module mới vào pom.xml gốc, dùng parent recruitment-platform như pdf-service. Nếu có API công khai, đặt route cụ thể trước route /** và triển khai xác thực ở dịch vụ đích.
- Chỉ recruitment sở hữu MySQL và uploads. Tài khoản, tuyển dụng, phỏng vấn vẫn cùng một module. Không dùng chung entity JPA giữa các service.
