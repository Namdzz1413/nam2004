# CHƯƠNG 2: KHẢO SÁT HIỆN TRẠNG VÀ ĐẶC TẢ YÊU CẦU NGƯỜI DÙNG
***(1,5 điểm)***

---

## 2.1. KHẢO SÁT HIỆN TRẠNG

### 2.1.1. Tổng quan đơn vị khảo sát

Đối tượng khảo sát là một thư viện vừa và nhỏ với các thông số đặc trưng như sau:

| Thông số | Giá trị |
|---|---|
| Quy mô kho sách | 1.000 – 5.000 đầu sách |
| Số lượng độc giả đã đăng ký | 200 – 500 người |
| Số lượng nhân viên quản lý | 2 – 4 người |
| Phương thức vận hành hiện tại | Phần mềm quản lý thư viện phổ thông + sổ tay bổ trợ |
| Lượng phiếu mượn trung bình/tháng | 50 – 200 phiếu |

Thư viện hiện đang sử dụng một phần mềm quản lý thư viện phổ thông (dạng ứng dụng desktop đơn giản hoặc bảng tính Excel được tùy chỉnh). Tuy nhiên, qua quá trình khảo sát thực tế, nhóm phát triển nhận thấy phần mềm hiện tại còn nhiều hạn chế đáng kể về chức năng, giao diện và khả năng mở rộng. Nhiều nghiệp vụ quan trọng vẫn phải thực hiện thủ công bên ngoài phần mềm hoặc được xử lý thiếu nhất quán, dẫn đến sai sót trong quản lý và khó khăn trong việc tổng hợp báo cáo. Đây là lý do thúc đẩy nhóm xây dựng một hệ thống mới, hiện đại và toàn diện hơn để thay thế.

### 2.1.2. Quy trình nghiệp vụ hiện tại và hạn chế

#### A. Quy trình Nhập sách và Quản lý kho

Khi có sách mới nhập về, nhân viên thực hiện theo quy trình sau:

```
Nhận sách từ nhà cung cấp
        │
        ▼
Kiểm tra số lượng thực tế
        │
        ▼
Nhập thông tin sách vào phần mềm hiện tại
(hoặc ghi vào sổ tay nếu phần mềm không hỗ trợ)
        │
        ▼
Dán nhãn phân loại lên bìa sách
        │
        ▼
Xếp sách lên kệ theo thể loại
        │
        ▼
Cập nhật số thứ tự trên kệ (thủ công)
```

| Bước | Thao tác | Công cụ hiện tại | Hạn chế |
|:---:|---|---|---|
| 1 | Nhập thông tin sách mới | Phần mềm / Excel | Không kiểm tra trùng lặp, dễ nhập sai tên sách |
| 2 | Phân loại thể loại | Danh mục tĩnh trong phần mềm | Danh mục cứng, khó thêm thể loại mới |
| 3 | Tra cứu sách | Tìm kiếm cơ bản trong phần mềm | Không hỗ trợ tìm kiếm mờ, không lọc theo nhiều tiêu chí |
| 4 | Cập nhật số lượng sau nhập thêm | Sửa tay trong phần mềm | Không lưu lịch sử nhập kho, không theo dõi được biến động tồn |
| 5 | Kiểm kê định kỳ | Đếm thực tế, đối chiếu sổ | Tốn thời gian, chưa tự động hóa |

#### B. Quy trình Mượn sách

```
Độc giả trình thẻ thư viện
        │
        ▼
Nhân viên tra cứu sách trong phần mềm
        │
   Còn sách?
   ┌───┴───┐
  Có      Không
   │       │
   ▼       ▼
Lập phiếu   Thông báo
mượn trong   độc giả
phần mềm
   │
   ▼
Ghi phiếu: Tên ĐG │ Tên sách │ Ngày mượn │ Ngày hẹn trả
   │
   ▼
Cập nhật số lượng tồn kho (thủ công hoặc bán tự động)
```

| Bước | Thao tác | Công cụ hiện tại | Hạn chế |
|:---:|---|---|---|
| 1 | Xác minh thẻ độc giả | Danh sách trong phần mềm | Không cảnh báo khi độc giả còn sách quá hạn chưa trả |
| 2 | Tra cứu sách còn hay không | Giao diện tìm kiếm đơn giản | Giao diện cũ, không hiển thị trực quan số lượng còn lại |
| 3 | Lập phiếu mượn | Form cơ bản trong phần mềm | Chỉ mượn được từng quyển riêng lẻ, không hỗ trợ mượn nhiều sách một lần |
| 4 | Tính ngày hẹn trả | Tự nhập tay | Không tự động tính (+14 ngày từ ngày mượn), dễ nhập sai |
| 5 | Cập nhật tồn kho | Cập nhật thủ công | Đôi khi bị bỏ sót, gây sai lệch dữ liệu kho |

#### C. Quy trình Trả sách và Tính phạt

```
Độc giả mang sách đến trả
        │
        ▼
Nhân viên tra cứu phiếu mượn trong phần mềm
(mất 3–5 phút nếu phần mềm chậm hoặc tìm không ra)
        │
        ▼
So sánh ngày hẹn trả với ngày hiện tại
        │
   Quá hạn?
   ┌───┴───┐
  Có      Không
   │       │
   ▼       ▼
Tính phạt  Xác nhận
bằng tay   trả sách
   │
   ▼
   Ghi kết quả, cập nhật tồn kho (thủ công)
```

| Bước | Thao tác | Công cụ hiện tại | Hạn chế |
|:---:|---|---|---|
| 1 | Tìm phiếu mượn | Tra cứu trong phần mềm | Không hiển thị rõ phiếu quá hạn, không có cảnh báo |
| 2 | Tính số ngày trễ | Tự tính hoặc nhẩm | Phần mềm không tự động tính số ngày trễ |
| 3 | Tính tiền phạt | Nhân tay theo quy định | Không có công thức cố định trong phần mềm, dễ tính sai |
| 4 | Cập nhật tồn kho sách | Sửa thủ công | Thường bị bỏ qua trong giờ cao điểm |
| 5 | Phân loại phiếu đã trả | Đánh dấu trong phần mềm | Không phân biệt rõ trạng thái, dễ nhầm đã trả/chưa trả |

### 2.1.3. Vấn đề tồn tại và hướng giải quyết

Từ khảo sát thực tế quy trình vận hành với phần mềm hiện tại, các vấn đề cốt lõi cần giải quyết được xác định như sau:

| # | Vấn đề tồn tại | Ảnh hưởng | Hướng giải quyết |
|:---:|---|---|---|
| **V-01** | Tra cứu sách chậm, không chính xác | Mất nhiều thời gian, trải nghiệm kém | CSDL SQL Server + tìm kiếm real-time theo tiêu đề, tác giả, thể loại |
| **V-02** | Không biết sách nào đang được mượn | Không cấp phát đúng, dễ nhầm | Module Mượn/Trả với trạng thái "ĐANG MƯỢN" / "ĐÃ TRẢ" tự động |
| **V-03** | Tính phạt sai, không minh bạch | Tranh chấp với độc giả | Tự động tính: `DATEDIFF(day, ngay_hen_tra, GETDATE()) × 5.000đ` |
| **V-04** | Không phân quyền nghiệp vụ nhạy cảm | Rủi ro sai sót, gian lận | Phân quyền ADMIN / STAFF, bảo mật SHA-256 |
| **V-05** | Không có báo cáo và thống kê | Ban quản lý không nắm được tình trạng | Module Thống Kê + biểu đồ JFreeChart |
| **V-06** | Dữ liệu dễ mất, không có backup | Mất toàn bộ lịch sử mượn/trả | Lưu trữ SQL Server, backup định kỳ theo lịch |

---

## 2.2. TÁC NHÂN HỆ THỐNG

Dựa trên phân tích nghiệp vụ, hệ thống có **2 tác nhân** chính:

| Tác nhân | Tên hiển thị | Mô tả | Quyền hạn tối đa |
|---|---|---|---|
| **Admin** | Quản trị viên | Người chịu trách nhiệm quản trị toàn bộ hệ thống, cấu hình, phân quyền. Thường là Trưởng thư viện. | Toàn quyền: quản lý tài khoản, thể loại, sách, độc giả, mượn/trả, xem thống kê |
| **Staff** | Nhân viên thư viện | Người thực hiện các nghiệp vụ hàng ngày như nhập sách, lập phiếu mượn, xử lý trả sách. | Quản lý sách, độc giả, mượn/trả, xem thống kê; **không** quản lý tài khoản hệ thống |

> **Quan hệ kế thừa:** Admin kế thừa tất cả quyền của Staff và có thêm quyền quản lý tài khoản người dùng hệ thống.

---

## 2.3. ĐẶC TẢ YÊU CẦU CHỨC NĂNG (FR)

### 2.3.1. Bảng yêu cầu chức năng

| Mã FR | Nhóm chức năng | Tên chức năng | Mô tả chi tiết | Tác nhân | Độ ưu tiên |
|---|---|---|---|---|:---:|
| **FR-01** | Xác thực | Đăng nhập | Xác thực bằng tên đăng nhập + mật khẩu (băm SHA-256 trước khi so sánh với CSDL) | Admin, Staff | Cao |
| **FR-02** | Quản lý sách | Thêm sách mới | Nhập đầy đủ thông tin: tiêu đề, tác giả, NXB, năm xuất bản, thể loại, số lượng. Nếu phát hiện sách trùng lặp (cùng tiêu đề + tác giả + NXB + năm + thể loại), hệ thống hỏi có muốn cộng dồn số lượng thay vì tạo bản ghi mới. Tự động ghi nhận ngày nhập vào bảng `LichSuNhapSach`. | Admin, Staff | Cao |
| **FR-03** | Quản lý sách | Sửa thông tin sách | Cập nhật bất kỳ trường thông tin nào của sách đã có. Nếu số lượng mới lớn hơn số lượng cũ (delta > 0), hệ thống tự động ghi thêm 1 bản ghi vào `LichSuNhapSach` với số lượng chênh lệch. | Admin, Staff | Cao |
| **FR-04** | Quản lý sách | Xóa sách | Xóa sách khỏi hệ thống; từ chối nếu sách đang có trong phiếu mượn với trạng thái "ĐANG MƯỢN" | Admin, Staff | Cao |
| **FR-05** | Quản lý sách | Tìm kiếm sách | Lọc real-time theo tiêu đề, tác giả, thể loại — không phân biệt hoa thường | Admin, Staff | Cao |
| **FR-06** | Quản lý sách | Xem lịch sử nhập sách | Xem toàn bộ lịch sử nhập sách theo thời gian (sắp xếp mới nhất lên đầu), bao gồm: tên sách, tác giả, số lượng nhập, thời điểm nhập | Admin, Staff | Thấp |
| **FR-07** | Quản lý độc giả | Thêm độc giả | Đăng ký đầy đủ: họ tên, ngày sinh, SĐT (duy nhất), email | Admin, Staff | Cao |
| **FR-08** | Quản lý độc giả | Sửa thông tin độc giả | Cập nhật thông tin cá nhân của độc giả (họ tên, ngày sinh, SĐT, email) | Admin, Staff | Trung bình |
| **FR-09** | Quản lý độc giả | Xóa độc giả | Xóa khỏi danh sách; từ chối nếu còn phiếu mượn chưa trả | Admin, Staff | Trung bình |
| **FR-10** | Quản lý độc giả | Tìm kiếm độc giả | Lọc real-time theo họ tên, email, số điện thoại — không phân biệt hoa thường | Admin, Staff | Cao |
| **FR-11** | Mượn / Trả | Tạo phiếu mượn | Chọn độc giả + chọn **nhiều sách** + nhập ngày hẹn trả (mặc định +14 ngày); hệ thống kiểm tra tồn kho từng sách và cập nhật tự động. Toàn bộ thực hiện trong JDBC Transaction (INSERT phiếu + INSERT chi tiết + UPDATE tồn kho). | Admin, Staff | Cao |
| **FR-12** | Mượn / Trả | Trả sách | Xử lý trả sách, tự động tính tiền phạt quá hạn (5.000đ/ngày/quyển), cập nhật trạng thái phiếu thành "ĐÃ TRẢ" và tăng lại tồn kho. Phiếu hỗ trợ nhiều quyển sách cùng lúc. | Admin, Staff | Cao |
| **FR-13** | Mượn / Trả | Xem lịch sử mượn/trả | Xem toàn bộ phiếu mượn (đang mượn + đã trả), sắp xếp ưu tiên đang mượn lên trước, rồi theo ngày mượn mới nhất | Admin, Staff | Trung bình |
| **FR-14** | Thống kê | Dashboard tổng quan | Hiển thị **5 thẻ chỉ số** chính: Sách Trong Kho / Tổng Độc Giả / Đang Mượn / Quá Hạn / Doanh Thu Phạt. Kèm bảng Top 5 Sách và Top 5 Độc Giả mượn nhiều nhất. Trung Tâm Cảnh Báo: cảnh báo phiếu quá hạn và sách sắp hết (<3 quyển) / đã hết kho. | Admin, Staff | Cao |
| **FR-15** | Thống kê | Xếp hạng sách theo lượt mượn | Bảng xếp hạng toàn bộ sách theo tổng lượt mượn (nhiều → ít), tô màu vàng/bạc/đồng cho Top 3 | Admin, Staff | Thấp |
| **FR-16** | Thống kê | Xếp hạng độc giả theo lượt mượn | Bảng xếp hạng toàn bộ độc giả theo tổng lượt mượn kèm số phiếu đang mượn hiện tại, tô màu Top 3 | Admin, Staff | Thấp |
| **FR-17** | Thống kê | Thống kê theo thể loại | Bảng + biểu đồ tròn: số đầu sách và tổng lượt mượn phân theo từng thể loại, sắp xếp theo lượt mượn giảm dần | Admin, Staff | Thấp |
| **FR-18** | Thống kê | Tình trạng kho sách | Bảng + biểu đồ tròn: tổng đầu sách, tổng số lượng, số đang mượn, số còn lại, tỷ lệ sử dụng (%) | Admin, Staff | Thấp |
| **FR-19** | Thống kê | Danh sách sách quá hạn | Bảng + biểu đồ tròn: liệt kê các phiếu đang quá hạn kèm số ngày trễ (tính bằng `DATEDIFF`) | Admin, Staff | Trung bình |
| **FR-20** | Quản lý thể loại | CRUD thể loại | Thêm/Sửa/Xóa các thể loại sách; khi xóa thể loại, sách thuộc thể loại đó được SET NULL | Admin, Staff | Thấp |
| **FR-21** | Quản lý tài khoản | CRUD tài khoản hệ thống | Thêm/Sửa/Xóa tài khoản người dùng; cài đặt vai trò ADMIN/STAFF. Khi thêm: băm SHA-256 trước khi lưu. Kiểm tra trùng tên đăng nhập. Không thể xóa tài khoản đang đăng nhập. | **Admin** | Cao |
| **FR-22** | Quản lý tài khoản | Đổi mật khẩu tài khoản | Khi sửa tài khoản: nếu nhập mật khẩu mới thì gọi `doiMatKhau()` để băm SHA-256 và cập nhật; nếu để trống trường mật khẩu thì giữ nguyên mật khẩu cũ | **Admin** | Trung bình |

### 2.3.2. Đặc tả chi tiết Use Case

#### UC-01: Đăng nhập hệ thống

| Thông tin | Nội dung |
|---|---|
| **Tên Use Case** | Đăng nhập hệ thống |
| **Mã** | UC-01 |
| **Actor** | Admin, Thủ thư |
| **Điều kiện kích hoạt** | Người dùng khởi động ứng dụng và nhấn nút "Đăng nhập" |
| **Hậu điều kiện** | Người dùng được chuyển vào giao diện chính với đúng vai trò (Admin hoặc Thủ thư) |
| **Luồng sự kiện chính** | 1. Người dùng nhập tên đăng nhập và mật khẩu vào form<br>2. Nhấn nút "Đăng nhập"<br>3. Hệ thống băm mật khẩu bằng SHA-256<br>4. Truy vấn CSDL kiểm tra tên đăng nhập và mật khẩu đã băm<br>5. Xác định vai trò của tài khoản (ADMIN / STAFF)<br>6. Mở giao diện chính, hiển thị tên và vai trò trên thanh tiêu đề<br>7. Áp dụng phân quyền: ẩn/hiện menu theo vai trò |
| **Luồng sự kiện phụ** | **[P1]** Tên đăng nhập hoặc mật khẩu sai → Hiển thị thông báo "Sai tên đăng nhập hoặc mật khẩu"<br>**[P2]** Để trống một trong hai trường → Cảnh báo "Vui lòng điền đầy đủ thông tin"<br>**[P3]** Mất kết nối SQL Server → Hiển thị hộp thoại lỗi kết nối CSDL |

---

#### UC-02: Tạo phiếu mượn sách

| Thông tin | Nội dung |
|---|---|
| **Tên Use Case** | Tạo phiếu mượn sách |
| **Mã** | UC-02 |
| **Actor** | Admin, Thủ thư |
| **Điều kiện kích hoạt** | Nhân viên chọn chức năng "Tạo phiếu mượn" và nhấn xác nhận |
| **Hậu điều kiện** | Phiếu mượn được tạo trong CSDL với trạng thái "ĐANG MƯỢN"; số lượng sách trong kho giảm tương ứng |
| **Luồng sự kiện chính** | 1. Nhân viên chọn tab "Tạo phiếu mượn"<br>2. Chọn bạn đọc từ danh sách (tìm kiếm theo tên hoặc SĐT)<br>3. Chọn sách cần mượn (tìm kiếm theo tiêu đề hoặc tác giả)<br>4. Hệ thống kiểm tra số lượng tồn kho (so_luong > 0)<br>5. Nhập ngày hẹn trả (mặc định = ngày hiện tại + 14 ngày)<br>6. Nhấn "Xác nhận tạo phiếu"<br>7. Hệ thống thực hiện JDBC Transaction: INSERT phiếu mượn + INSERT chi tiết + UPDATE tồn kho<br>8. Hiển thị thông báo tạo phiếu thành công |
| **Luồng sự kiện phụ** | **[P1]** Sách hết tồn kho (so_luong = 0) → Thông báo "Sách hiện không còn trong kho", dừng xử lý<br>**[P2]** Chưa chọn bạn đọc hoặc sách → Thông báo "Vui lòng chọn đầy đủ thông tin"<br>**[P3]** Lỗi SQL giữa chừng → Hệ thống tự động ROLLBACK, dữ liệu không thay đổi |

---

#### UC-03: Trả sách

| Thông tin | Nội dung |
|---|---|
| **Tên Use Case** | Trả sách |
| **Mã** | UC-03 |
| **Actor** | Admin, Thủ thư |
| **Điều kiện kích hoạt** | Nhân viên chọn phiếu mượn trong tab "Tra Cứu & Trả Sách" và nhấn "Thực Hiện Trả Sách" |
| **Hậu điều kiện** | Phiếu mượn chuyển trạng thái sang **"ĐÃ TRẢ"**; tồn kho từng cuốn sách trong phiếu tăng trở lại |
| **Luồng sự kiện chính** | **[Trường hợp A — Trả đúng hạn / Đang mượn]**<br>1. Nhân viên chọn phiếu có trạng thái "Đang mượn" → Nhấn "Thực Hiện Trả Sách"<br>2. Hệ thống hiển thị hộp thoại xác nhận: *"Bạn có chắc chắn muốn xác nhận trả sách cho phiếu này không?"*<br>3. Nhân viên chọn **Yes** — `tienPhat = 0`<br>4. Gọi `phieuMuonDAO.traSach(phieuMuonId, 0)` — JDBC Transaction:<br>&nbsp;&nbsp;&nbsp;• UPDATE `PhieuMuon` SET `trang_thai = 'ĐÃ TRẢ'`, `ngay_tra_thuc_te = GETDATE()`, `tien_phat = 0`<br>&nbsp;&nbsp;&nbsp;• UPDATE `Sach` tăng `so_luong` cho từng cuốn trong phiếu (theo `ChiTietPhieuMuon`)<br>&nbsp;&nbsp;&nbsp;• COMMIT<br>5. Hiển thị **"Trả sách thành công!"**<br><br>**[Trường hợp B — Trả quá hạn]**<br>1. Nhân viên chọn phiếu có trạng thái "Quá hạn" → Nhấn "Thực Hiện Trả Sách"<br>2. Hệ thống tính số ngày trễ: `daysLate = DATEDIFF(ngày hôm nay, ngay_hen_tra)`<br>3. Tính tổng số quyển: `tongSach = Σ soLuongMuon` trong `ChiTietPhieuMuon`<br>4. Tính tiền phạt: **`tienPhat = daysLate × tongSach × 2.000đ`**<br>5. Hộp thoại xác nhận: *"Phiếu mượn này đã TRỄ HẠN [X] ngày. Số tiền phạt cần thu từ độc giả là: [X.XXX] VNĐ. Bạn đã thu tiền và xác nhận tất toán trả sách?"*<br>6. Nhân viên chọn **Yes** → Gọi `phieuMuonDAO.traSach(phieuMuonId, tienPhat)` — JDBC Transaction (giống trường hợp A nhưng lưu `tien_phat = tienPhat`)<br>7. COMMIT → Hiển thị **"Trả sách thành công!"** |
| **Luồng sự kiện phụ** | **[P1]** Chưa chọn phiếu → Cảnh báo: *"Vui lòng chọn một phiếu mượn để trả sách"*<br>**[P2]** Phiếu đã ở trạng thái "Đã trả" → Cảnh báo: *"Phiếu mượn này đã được trả sách từ trước!"* — nút Trả sách bị disabled<br>**[P3]** Nhân viên chọn **No** ở hộp thoại xác nhận → Hủy, không có thay đổi nào<br>**[P4]** Lỗi SQL trong Transaction → Hệ thống tự động ROLLBACK — trạng thái phiếu và tồn kho không thay đổi |


---

#### UC-04: Quản lý sách

| Thông tin | Nội dung |
|---|---|
| **Tên Use Case** | Quản lý sách (CRUD + Lịch sử nhập) |
| **Mã** | UC-04 |
| **Actor** | Admin, Thủ thư |
| **Điều kiện kích hoạt** | Nhân viên chọn menu "Quản lý Sách" trên sidebar |
| **Hậu điều kiện** | Danh sách sách được cập nhật và JTable làm mới ngay lập tức |
| **Luồng sự kiện chính** | **[A] Thêm sách:** Nhấn "Thêm" → Nhập tiêu đề(\*), tác giả, NXB, năm(\*), thể loại(\*), số lượng(\*) → Nhấn "Lưu" → Validate → Gọi `sachDAO.timSachTrungLap()` kiểm tra trùng → Nếu không trùng: INSERT vào `Sach` + tự ghi `LichSuNhapSach` → Thông báo "Thêm sách mới thành công!"<br>**[B] Sửa sách:** Chọn sách → Nhấn "Sửa" → Form điền sẵn thông tin cũ → Chỉnh sửa → Nhấn "Lưu" → `sachDAO.sua()` UPDATE → Nếu SL mới > SL cũ: tự ghi thêm `LichSuNhapSach` với delta → Thông báo "Cập nhật sách thành công!"<br>**[C] Xóa sách:** Chọn sách → Nhấn "Xóa" → Hộp thoại xác nhận Yes/No → Yes: `sachDAO.xoa()` DELETE → Thông báo "Xóa sách thành công!"<br>**[D] Tìm kiếm:** Nhập từ khóa → Nhấn "Tìm" → `sachDAO.timKiem()` theo tiêu đề/tác giả/thể loại → Hiển thị "Tìm thấy X kết quả"<br>**[E] Lịch sử nhập:** Chuyển tab "Lịch Sử Nhập Sách" → `sachDAO.getAllLichSuNhap()` → Bảng hiển thị: Thời gian / Tên sách / Tác giả / NXB / Năm / Thể loại / SL nhập thêm (+) → Lọc theo từ khóa hoặc ngày |
| **Luồng sự kiện phụ** | **[P1]** Để trống Tiêu đề → Lỗi: "Tiêu đề không được để trống"<br>**[P2]** Năm XB hoặc Số lượng không phải số → Lỗi: "Năm xuất bản / Số lượng phải là số hợp lệ"<br>**[P3]** Không chọn Thể loại → Lỗi: "Vui lòng chọn thể loại"<br>**[P4]** Sách trùng hoàn toàn khi Thêm → Hỏi: "Sách đã tồn tại. Muốn nhập thêm số lượng vào bản ghi cũ?" → Đồng ý: cộng dồn SL + ghi `LichSuNhapSach`; Từ chối: hủy<br>**[P5]** Chưa chọn sách khi nhấn Sửa/Xóa → Cảnh báo: "Vui lòng chọn một cuốn sách trong bảng"<br>**[P6]** Xóa sách đang có phiếu ĐANG MƯỢN → Lỗi ràng buộc FK: "Không thể xóa sách đang được mượn" (BR-05)<br>**[P7]** Tìm kiếm không có kết quả → Cảnh báo: "Không tìm thấy sách nào khớp với từ khóa" |



---

#### UC-05: Quản lý bạn đọc

| Thông tin | Nội dung |
|---|---|
| **Tên Use Case** | Quản lý bạn đọc (CRUD) |
| **Mã** | UC-05 |
| **Actor** | Admin, Thủ thư |
| **Điều kiện kích hoạt** | Nhân viên chọn menu "Quản lý Bạn đọc" trên sidebar |
| **Hậu điều kiện** | Danh sách bạn đọc được cập nhật đúng; JTable hiển thị lại dữ liệu mới |
| **Luồng sự kiện chính** | **Thêm:** Nhấn "Thêm" → Nhập họ tên, số điện thoại, địa chỉ, ngày đăng ký → Nhấn "Lưu" → INSERT vào CSDL<br>**Sửa:** Chọn bạn đọc → Nhấn "Sửa" → Chỉnh thông tin → Nhấn "Lưu" → UPDATE<br>**Xóa:** Chọn bạn đọc → Nhấn "Xóa" → Kiểm tra ràng buộc → Xác nhận → DELETE<br>**Tìm:** Gõ từ khóa → Lọc real-time theo họ tên hoặc số điện thoại |
| **Luồng sự kiện phụ** | **[P1]** Xóa bạn đọc còn phiếu chưa trả → Thông báo "Bạn đọc hiện còn sách đang mượn, không thể xóa"<br>**[P2]** Số điện thoại đã tồn tại → Thông báo "Số điện thoại này đã được đăng ký"<br>**[P3]** Để trống họ tên → Thông báo "Họ tên không được để trống" |

---

#### UC-06: Xem báo cáo thống kê

| Thông tin | Nội dung |
|---|---|
| **Tên Use Case** | Xem báo cáo thống kê |
| **Mã** | UC-06 |
| **Actor** | Admin, Thủ thư |
| **Điều kiện kích hoạt** | Người dùng chọn menu "Thống kê" hoặc vào màn hình "Trang chủ" |
| **Hậu điều kiện** | Hệ thống hiển thị đầy đủ báo cáo thống kê theo thời gian thực từ CSDL |
| **Luồng sự kiện chính** | 1. Người dùng chọn mục thống kê muốn xem<br>2. Hệ thống truy vấn CSDL lấy dữ liệu tổng hợp<br>3.a **Dashboard:** Hiển thị 4 thẻ chỉ số — Tổng sách / Tổng bạn đọc / Đang mượn / Quá hạn<br>3.b **Thể loại:** Vẽ biểu đồ cột (JFreeChart) số sách theo từng thể loại<br>3.c **Quá hạn:** Bảng liệt kê phiếu quá hạn với số ngày trễ và tiền phạt tạm tính |
| **Luồng sự kiện phụ** | **[P1]** Chưa có dữ liệu mượn → Dashboard hiển thị giá trị 0, biểu đồ trống<br>**[P2]** Mất kết nối CSDL khi tải → Hiển thị thông báo lỗi, không crash ứng dụng |

---

#### UC-07: Quản lý thể loại sách

| Thông tin | Nội dung |
|---|---|
| **Tên Use Case** | Quản lý thể loại sách (CRUD) |
| **Mã** | UC-07 |
| **Actor** | Admin, Thủ thư |
| **Điều kiện kích hoạt** | Nhân viên chọn menu "Quản lý Thể loại" trên sidebar |
| **Hậu điều kiện** | Danh sách thể loại được cập nhật; danh mục thể loại trong form quản lý sách đồng bộ ngay |
| **Luồng sự kiện chính** | **Thêm:** Nhấn "Thêm" → Nhập tên thể loại và mô tả → Nhấn "Lưu" → INSERT vào bảng TheLoai<br>**Sửa:** Chọn thể loại → Nhấn "Sửa" → Sửa tên/mô tả → Nhấn "Lưu" → UPDATE<br>**Xóa:** Chọn thể loại → Nhấn "Xóa" → Xác nhận → DELETE (sách thuộc thể loại đó được SET NULL) |
| **Luồng sự kiện phụ** | **[P1]** Tên thể loại đã tồn tại → Thông báo "Tên thể loại này đã được sử dụng"<br>**[P2]** Để trống tên thể loại → Thông báo "Tên thể loại không được để trống" |

---

#### UC-08: Quản lý tài khoản người dùng

| Thông tin | Nội dung |
|---|---|
| **Tên Use Case** | Quản lý tài khoản người dùng (CRUD) |
| **Mã** | UC-08 |
| **Actor** | **Admin** (chỉ Admin mới có quyền truy cập) |
| **Điều kiện kích hoạt** | Admin chọn menu "Quản lý Tài khoản" — menu này bị ẩn hoàn toàn với Thủ thư |
| **Hậu điều kiện** | Tài khoản người dùng hệ thống được cập nhật đúng; thay đổi có hiệu lực ngay lần đăng nhập tiếp theo |
| **Luồng sự kiện chính** | **Thêm:** Nhấn "Thêm" → Nhập tên đăng nhập, mật khẩu, chọn vai trò (ADMIN/STAFF) → Nhấn "Lưu" → Hệ thống băm mật khẩu SHA-256 → INSERT vào bảng NguoiDung<br>**Sửa:** Chọn tài khoản → Nhấn "Sửa" → Cập nhật vai trò hoặc đặt lại mật khẩu → Nhấn "Lưu" → UPDATE<br>**Xóa:** Chọn tài khoản → Nhấn "Xóa" → Xác nhận → DELETE khỏi bảng NguoiDung |
| **Luồng sự kiện phụ** | **[P1]** Tên đăng nhập đã tồn tại → Thông báo "Tên đăng nhập này đã được sử dụng"<br>**[P2]** Để trống tên đăng nhập hoặc mật khẩu → Thông báo "Vui lòng điền đầy đủ thông tin"<br>**[P3]** Admin cố xóa tài khoản đang đăng nhập → Thông báo "Không thể xóa tài khoản đang sử dụng"<br>**[P4]** Thủ thư cố truy cập chức năng này → Menu bị ẩn, không thể truy cập |

---

## 2.4. ĐẶC TẢ YÊU CẦU PHI CHỨC NĂNG (NFR)

Các yêu cầu phi chức năng định nghĩa các ràng buộc về chất lượng hệ thống — không phải về *chức năng làm gì* mà là *làm tốt như thế nào*:

### 2.4.1. Hiệu năng (Performance)

| Mã NFR | Yêu cầu | Ngữ cảnh | Thước đo kiểm chứng |
|---|---|---|---|
| **NFR-01** | Tìm kiếm sách nhanh | Dữ liệu 10.000 bản ghi | Kết quả lọc real-time < **1 giây** |
| **NFR-02** | Tải giao diện chính | Ngay sau đăng nhập thành công | Giao diện xuất hiện trong < **2 giây** |
| **NFR-03** | Giao dịch mượn/trả | Tạo phiếu hoặc xử lý trả | Hoàn thành toàn bộ Transaction < **800 ms** |

### 2.4.2. Bảo mật (Security)

| Mã NFR | Yêu cầu | Công nghệ áp dụng | Thước đo kiểm chứng |
|---|---|---|---|
| **NFR-04** | Mật khẩu không lưu plain-text | Thuật toán SHA-256 | Cột `mat_khau` trong DB luôn là chuỗi 64 ký tự hex |
| **NFR-05** | Ngăn chặn SQL Injection | `PreparedStatement` với tham số `?` | 100% câu lệnh SQL trong DAO dùng `PreparedStatement` |
| **NFR-06** | Kiểm soát truy cập theo vai trò | RBAC (Role-Based Access Control) | Staff không thể truy cập màn hình "Quản lý Tài khoản" |

### 2.4.3. Độ tin cậy và Toàn vẹn (Reliability & Integrity)

| Mã NFR | Yêu cầu | Công nghệ áp dụng | Thước đo kiểm chứng |
|---|---|---|---|
| **NFR-07** | Giao dịch mượn/trả đảm bảo ACID | JDBC Transaction (commit/rollback) | Khi có lỗi giữa chừng, dữ liệu không bị ghi dở |
| **NFR-08** | Thông báo lỗi rõ ràng, có ích | `JOptionPane` dialog | Mọi lỗi đều hiển thị mô tả cụ thể, không để ứng dụng "chết im lặng" |

### 2.4.4. Khả năng bảo trì (Maintainability)

| Mã NFR | Yêu cầu | Tiêu chuẩn áp dụng | Thước đo kiểm chứng |
|---|---|---|---|
| **NFR-09** | Cấu trúc code có tổ chức | Kiến trúc phân tầng với 4 package | `model`, `dao`, `view`, `util` — mỗi package có trách nhiệm rõ ràng |
| **NFR-10** | Giao diện nhất quán và hiện đại | Bộ hằng số UI từ `UIHelper` | Font Segoe UI, bảng màu Indigo-Purple, góc bo tròn nhất quán toàn hệ thống |

---

## 2.5. QUY TẮC NGHIỆP VỤ (Business Rules)

Quy tắc nghiệp vụ là các ràng buộc xuất phát từ chính sách quản lý của thư viện, cần được hệ thống thực thi tự động:

| Mã BR | Phạm vi | Quy tắc | Mô tả chi tiết | Cách thực thi |
|---|---|---|---|---|
| **BR-01** | Mượn sách | Giới hạn số lượng mượn cùng lúc | Một độc giả chỉ được mượn tối đa **5 quyển** tại cùng một thời điểm | Kiểm tra khi tạo phiếu: `COUNT phiếu ĐANG MƯỢN ≤ 5` |
| **BR-02** | Mượn sách | Thời hạn mượn mặc định | Ngày hẹn trả = Ngày mượn + **14 ngày** lịch | Tự động điền ngày hẹn trả trong form, cho phép nhân viên chỉnh lại |
| **BR-03** | Trả sách | Tính phạt quá hạn | Tiền phạt = Số ngày trễ × **5.000 đồng / quyển / ngày**. Không phạt nếu trả đúng hoặc trước hạn | `tien_phat = MAX(0, DATEDIFF(day, ngay_hen_tra, GETDATE())) × 5000` |
| **BR-04** | Bảo mật | Bắt buộc băm mật khẩu | Hệ thống **không được** so sánh plain-text với CSDL. Phải băm SHA-256 trước khi so sánh | Lớp `TrinhBaoMat.hashPassword()` gọi trước mọi truy vấn xác thực |
| **BR-05** | Quản lý sách | Ràng buộc xóa sách | **Không được xóa** một cuốn sách nếu nó đang xuất hiện trong phiếu mượn có trạng thái "ĐANG MƯỢN" | Kiểm tra trước khi DELETE: `SELECT COUNT(*) FROM ChiTietPhieuMuon` join `PhieuMuon WHERE trang_thai='ĐANG MƯỢN'` |
| **BR-06** | Giao dịch | Toàn vẹn dữ liệu | Mọi thao tác đồng thời (mượn: INSERT 2 bảng + UPDATE; trả: UPDATE 2 bảng) phải thực hiện trong **JDBC Transaction** | `setAutoCommit(false)` → `executeBatch()` → `commit()` / `rollback()` |
| **BR-07** | Phân quyền | Quản lý tài khoản | Chỉ tài khoản có vai trò **ADMIN** mới được tạo, sửa, xóa tài khoản người dùng hệ thống | Kiểm tra `user.getVaiTro().equals("ADMIN")` trong `GiaoDienChinh` |

---

## 2.6. SƠ ĐỒ USE CASE

*Xem ảnh Use Case Diagram tại:* `docs/usecase_diagram.png`

### Mô tả cấu trúc sơ đồ

```
  ┌──────────┐              ┌──────────────────────────────────────────────┐
  │          │              │        HỆ THỐNG QUẢN LÝ THƯ VIỆN            │
  │  Staff   │─────────────►│                                              │
  │          │              │  ◯ UC-01: Đăng nhập hệ thống                │
  └──────────┘    ┌────────►│  ◯ UC-02: Tạo phiếu mượn sách              │
       △          │         │  ◯ UC-03: Trả sách                          │
       │          │         │  ◯ UC-04: Quản lý sách (CRUD)               │
  ┌──────────┐   │         │  ◯ UC-05: Quản lý độc giả (CRUD)            │
  │          │───┘         │  ◯ UC-06: Xem thống kê & báo cáo            │
  │  Admin   │              │  ◯ UC-07: Quản lý thể loại (CRUD)           │
  │          │─────────────►│  ◯ UC-08: Quản lý tài khoản     ── Chỉ Admin│
  └──────────┘              └──────────────────────────────────────────────┘
  (kế thừa Staff)
```

### Bảng tóm tắt Use Case

| Mã UC | Tên Use Case | Staff | Admin | Mã FR liên quan |
|---|---|:---:|:---:|---|
| UC-01 | Đăng nhập hệ thống | ✅ | ✅ | FR-01 |
| UC-02 | Tạo phiếu mượn sách | ✅ | ✅ | FR-09 |
| UC-03 | Trả sách | ✅ | ✅ | FR-10 |
| UC-04 | Quản lý sách (CRUD) | ✅ | ✅ | FR-02, FR-03, FR-04, FR-05 |
| UC-05 | Quản lý độc giả (CRUD) | ✅ | ✅ | FR-06, FR-07, FR-08 |
| UC-06 | Xem thống kê & báo cáo | ✅ | ✅ | FR-11, FR-12, FR-13 |
| UC-07 | Quản lý thể loại (CRUD) | ✅ | ✅ | FR-14 |
| UC-08 | Quản lý tài khoản (CRUD) | ❌ | ✅ | FR-15 |

---

## 2.7. KẾT LUẬN CHƯƠNG 2

Chương 2 đã thực hiện đầy đủ các bước khảo sát và đặc tả yêu cầu:

1. **Khảo sát hiện trạng:** Xác định rõ 3 quy trình thủ công chính (nhập sách, mượn, trả) cùng toàn bộ điểm yếu của từng bước — bao gồm **6 vấn đề cốt lõi** cần phần mềm giải quyết.

2. **Tác nhân:** Xác định **2 tác nhân** (Admin, Staff) với quan hệ kế thừa phân quyền rõ ràng.

3. **Đặc tả chức năng:** Lập bảng **15 yêu cầu chức năng (FR-01 → FR-15)** có phân cấp độ ưu tiên và đặc tả chi tiết **8 Use Case (UC-01 → UC-08)** theo đúng chuẩn: Tên, Actor, Điều kiện kích hoạt, Hậu điều kiện, Luồng sự kiện chính, Luồng sự kiện phụ.

4. **Yêu cầu phi chức năng:** Định nghĩa **10 NFR** phân theo 4 nhóm: Hiệu năng, Bảo mật, Độ tin cậy và Khả năng bảo trì — với thước đo kiểm chứng cụ thể.

5. **Quy tắc nghiệp vụ:** Đặc tả **7 quy tắc nghiệp vụ (BR-01 → BR-07)** với cách thức thực thi kỹ thuật rõ ràng.

Toàn bộ kết quả chương 2 là đầu vào trực tiếp cho giai đoạn **Phân tích và Thiết kế** ở Chương 3.


