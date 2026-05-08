# CHƯƠNG 1: XÂY DỰNG KẾ HOẠCH DỰ ÁN
***(1 điểm)***

---

## 1.1. GIỚI THIỆU DỰ ÁN

### 1.1.1. Tên đề tài

**Hệ thống Quản lý Thư viện** (Library Management System)

### 1.1.2. Mô tả tóm tắt

Dự án tập trung vào việc xây dựng một giải pháp phần mềm toàn diện nhằm tối ưu hóa quy trình quản lý tại các thư viện quy mô vừa và nhỏ. Ứng dụng được phát triển trên nền tảng **Java Swing** cho giao diện người dùng và **Microsoft SQL Server** cho hệ quản trị cơ sở dữ liệu.

Các đặc điểm nổi bật của hệ thống bao gồm:
- **Nghiệp vụ cốt lõi:** Quản lý danh mục sách, hồ sơ độc giả, quy trình mượn/trả sách linh hoạt.
- **Tính an toàn & Bảo mật:** Áp dụng thuật toán băm **SHA-256** để bảo vệ mật khẩu và phân quyền người dùng (Role-based Access Control) chặt chẽ giữa **Admin** (Quản trị) và **Thủ thư (LIBRARIAN)**.
- **Tính toàn vẹn dữ liệu:** Sử dụng cơ chế **JDBC Transaction** để đảm bảo tính ACID trong các thao tác mượn/trả sách phức tạp.
- **Hỗ trợ quyết định:** Tích hợp module thống kê trực quan với biểu đồ **JFreeChart**, giúp ban quản lý theo dõi mật độ mượn sách và tình trạng sách quá hạn theo thời gian thực.

### 1.1.3. Bảng công nghệ sử dụng

Việc lựa chọn các công nghệ dưới đây nhằm mục tiêu đảm bảo tính ổn định, dễ bảo trì và khả năng mở rộng cho hệ thống:

| Nhóm | Công nghệ / Công cụ | Phiên bản | Vai trò / Lý do lựa chọn |
|---|---|---|---|
| **Lập trình** | **Java Development Kit (JDK)** | 17 LTS | Ngôn ngữ hướng đối tượng mạnh mẽ, hỗ trợ thư viện chuẩn phong phú. |
| **Giao diện** | **Java Swing** | Tích hợp | Thư viện đồ họa ổn định, dễ tùy chỉnh cho ứng dụng Desktop trên Windows. |
| **Lưu trữ** | **Microsoft SQL Server** | 2019 Exp | Hệ quản trị CSDL chuyên nghiệp, bảo mật cao và tương thích tuyệt đối với Driver MS. |
| **Kết nối** | **Microsoft JDBC Driver** | 12.x | Đảm bảo hiệu năng truy vấn và hỗ trợ Windows Authentication / SSL. |
| **Thống kê** | **JFreeChart** | 1.5.x | Giải pháp vẽ biểu đồ mã nguồn mở mạnh mẽ nhất cho ứng dụng Java Swing. |
| **Công cụ IDE** | **Apache NetBeans** | 21 | Hỗ trợ tốt cho việc thiết kế GUI (Swing Designer) và quản lý project Maven/Ant. |
| **Quản trị DB** | **SQL Server Management Studio** | 19.x | Công cụ quản lý, truy vấn và tối ưu hóa cơ sở dữ liệu chuyên dụng. |
| **Documentation** | **Draw.io / Lucidchart** | — | Thiết kế sơ đồ UML (Use Case, Class, Sequence, Activity) chuyên nghiệp. |
| **Version Control** | **Git / GitHub** | — | Quản lý phiên bản mã nguồn và theo dõi lịch sử thay đổi của dự án. |

---

## 1.2. PHÂN CHIA GIAI ĐOẠN DỰ ÁN

Dự án được chia làm **6 giai đoạn** theo mô hình phát triển phần mềm tuần tự có lặp:

| Giai đoạn | Tên giai đoạn | Nội dung chính | Thời gian dự kiến |
|:---:|---|---|---|
| **GĐ 1** | Khởi động & Khảo sát | Thu thập yêu cầu, phân tích hiện trạng, lập kế hoạch | Tuần 1 – 2 |
| **GĐ 2** | Phân tích hệ thống | Vẽ Use Case, đặc tả yêu cầu, phân tích đối tượng, Class Diagram | Tuần 3 – 4 |
| **GĐ 3** | Thiết kế hệ thống | Thiết kế CSDL (ERD, DDL), thiết kế giao diện, Sequence/Activity Diagram | Tuần 4 – 5 |
| **GĐ 4** | Lập trình | Cài đặt module, kết nối CSDL, viết unit test | Tuần 5 – 8 |
| **GĐ 5** | Kiểm thử | Kiểm thử chức năng, kiểm thử tích hợp, kiểm thử hiệu năng | Tuần 8 – 9 |
| **GĐ 6** | Hoàn thiện & Báo cáo | Sửa lỗi, hoàn chỉnh báo cáo, chuẩn bị demo | Tuần 9 – 10 |

---

## 1.3. RỦI RO VÀ BIỆN PHÁP XỬ LÝ

Việc nhận diện sớm các rủi ro tiềm ẩn giúp dự án chủ động trong việc kiểm soát tiến độ và chất lượng. Các rủi ro được phân loại và xử lý như sau:

### 1.3.1. Rủi ro Kỹ thuật (Technical Risks)

| Rủi ro | Mức độ | Biện pháp phòng ngừa và xử lý |
|---|:---:|---|
| **Lỗi kết nối SQL Server** (Windows Auth/Driver) | **Cao** | - Thực hiện kết nối thử nghiệm ngay trong tuần đầu tiên.<br>- Đảm bảo file `sqljdbc_auth.dll` được nạp đúng vào thư mục thư viện của project.<br>- Chuẩn bị sẵn phương án dùng "SQL Server Authentication" nếu Windows Auth không ổn định. |
| **Xung đột phiên bản thư viện** (JFreeChart/JDBC) | **Thấp** | - Sử dụng Maven hoặc quản lý thư viện tập trung trong NetBeans.<br>- Kiểm tra tính tương thích của thư viện với JDK 17 trước khi tích hợp chính thức. |
| **Logic nghiệp vụ mượn/trả phức tạp** (Transaction) | **Trung bình** | - Áp dụng triệt để mô hình DAO và JDBC Transaction.<br>- Viết Unit Test riêng cho module `PhieuMuonDAO` để kiểm tra các trường hợp ROLLBACK khi có lỗi xuất hiện. |

### 1.3.2. Rủi ro Vận hành & Tiến độ (Operational Risks)

| Rủi ro | Mức độ | Biện pháp phòng ngừa và xử lý |
|---|:---:|---|
| **Thời gian lập trình vượt kế hoạch** | **Trung bình** | - Áp dụng nguyên tắc "Cốt lõi trước, Phụ trợ sau" (Core functions first).<br>- Ưu tiên hoàn thành Module Mượn/Trả và Bảo mật trước các module Thống kê nâng cao. |
| **Sai lệch so với thiết kế UML ban đầu** | **Thấp** | - Định kỳ rà soát code so với Class Diagram hàng tuần.<br>- Cập nhật lại sơ đồ UML nếu có thay đổi logic bắt buộc trong quá trình code để đảm bảo tính đồng bộ của báo cáo. |

### 1.3.3. Rủi ro Dữ liệu (Data Risks)

| Rủi ro | Mức độ | Biện pháp phòng ngừa và xử lý |
|---|:---:|---|
| **Mất mát hoặc sai lệch dữ liệu khi test** | **Thấp** | - Tạo file script `.sql` khởi tạo CSDL mẫu để có thể khôi phục trạng thái ban đầu nhanh chóng.<br>- Thực hiện Backup CSDL định kỳ sau mỗi giai đoạn coding quan trọng. |
| **Lỗ hổng bảo mật mật khẩu** | **Trung bình** | - Không bao giờ lưu mật khẩu dạng bản rõ (plain-text).<br>- Sử dụng lớp `TrinhBaoMat` (SHA-256) ngay từ khi xây dựng chức năng Đăng ký/Đăng nhập. |

---

## 1.4. KẾT LUẬN CHƯƠNG 1

Chương 1 đã xác lập nền tảng cho toàn bộ dự án: bảng công nghệ rõ ràng (JDK 17, Java Swing, SQL Server, JFreeChart) và 6 giai đoạn phát triển có hệ thống. Kế hoạch này là cơ sở để theo dõi và đánh giá quá trình thực hiện ở các chương tiếp theo.
