-- Tạo cơ sở dữ liệu mới
CREATE DATABASE DuAn_QuanLyThuVien;
GO

-- Sử dụng cơ sở dữ liệu vừa tạo
USE DuAn_QuanLyThuVien;
GO

-- 1. Bảng users (Người dùng)
CREATE TABLE NguoiDung (
    user_id INT IDENTITY(1,1) PRIMARY KEY,
    ten_nguoi_dung NVARCHAR(50) NOT NULL UNIQUE,
    mat_khau NVARCHAR(256) NOT NULL, -- Dùng SHA-256 nên cần độ dài lớn
    vai_tro NVARCHAR(20) NOT NULL CHECK (vai_tro IN (N'ADMIN', N'LIBRARIAN'))
);
GO

-- 2. Bảng categories (Thể loại sách)
CREATE TABLE TheLoai (
    the_loai_id INT IDENTITY(1,1) PRIMARY KEY,
    ten_the_loai NVARCHAR(100) NOT NULL
);
GO

-- 3. Bảng books (Sách)
CREATE TABLE Sach (
    sach_id INT IDENTITY(1,1) PRIMARY KEY,
    tieu_de NVARCHAR(200) NOT NULL,
    tac_gia NVARCHAR(150),
    nha_xuat_ban NVARCHAR(150),
    nam_xuat_ban INT,
    so_luong INT NOT NULL,
    the_loai_id INT,
    ngay_nhap DATETIME DEFAULT GETDATE(), -- Ngày giờ nhập sách vào hệ thống (tự động)
    FOREIGN KEY (the_loai_id) REFERENCES TheLoai(the_loai_id)
);
GO


-- 4. Bảng readers (Độc giả)
CREATE TABLE DocGia (
    doc_gia_id INT IDENTITY(1,1) PRIMARY KEY,
    ho_ten NVARCHAR(150) NOT NULL,
    ngay_sinh DATE,
    dien_thoai VARCHAR(20),
    email VARCHAR(100)
);
GO

-- 5. Bảng borrow_tickets (Phiếu mượn)
CREATE TABLE PhieuMuon (
    phieu_muon_id INT IDENTITY(1,1) PRIMARY KEY,
    doc_gia_id INT NOT NULL,
    ngay_muon DATE NOT NULL,
    ngay_hen_tra DATE NOT NULL,
    ngay_tra_thuc_te DATE,
    trang_thai NVARCHAR(20) NOT NULL 
        CHECK (trang_thai IN (N'ĐANG MƯỢN', N'ĐÃ TRẢ')) 
        DEFAULT N'ĐANG MƯỢN',
    tien_phat INT DEFAULT 0,
    FOREIGN KEY (doc_gia_id) REFERENCES DocGia(doc_gia_id)
);
GO

-- 6. Bảng borrow_details (Chi tiết mượn sách)
CREATE TABLE ChiTietPhieuMuon (
    chi_tiet_id INT IDENTITY(1,1) PRIMARY KEY,
    phieu_muon_id INT NOT NULL,
    sach_id INT NOT NULL,
    so_luong_muon INT NOT NULL DEFAULT 1,
    FOREIGN KEY (phieu_muon_id) REFERENCES PhieuMuon(phieu_muon_id),
    FOREIGN KEY (sach_id) REFERENCES Sach(sach_id)
);
GO

--- DỮ LIỆU MẪU ---
-- Mật khẩu cho cả 2 tài khoản đều là '123'
-- Hash SHA-256 của '123' là: a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3
INSERT INTO NguoiDung (ten_nguoi_dung, mat_khau, vai_tro) VALUES
(N'admin', N'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', N'ADMIN'),
(N'thuthu01', N'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', N'LIBRARIAN');
GO

INSERT INTO TheLoai (ten_the_loai) VALUES
(N'Công nghệ thông tin'),
(N'Văn học'),
(N'Kỹ năng sống'),
(N'Kinh tế');
GO

INSERT INTO Sach (tieu_de, tac_gia, nha_xuat_ban, nam_xuat_ban, so_luong, the_loai_id) VALUES
(N'Lập trình Java từ cơ bản đến nâng cao', N'Nguyễn Văn A', N'NXB Khoa học', 2022, 15, 1),
(N'Nhà giả kim', N'Paulo Coelho', N'NXB Văn học', 2018, 25, 2),
(N'Đắc nhân tâm', N'Dale Carnegie', N'NXB Trẻ', 2020, 30, 3),
(N'Tư duy nhanh và chậm', N'Daniel Kahneman', N'NXB Dân trí', 2019, 10, 4);
GO

INSERT INTO DocGia (ho_ten, ngay_sinh, dien_thoai, email) VALUES
(N'Trần Minh Hoàng', '2002-05-10', '0987654321', 'hoang.tm@email.com'),
(N'Lê Thị Bích Phương', '2003-11-22', '0912345678', 'phuong.ltb@email.com');
GO

INSERT INTO Sach (tieu_de, tac_gia, nha_xuat_ban, nam_xuat_ban, so_luong, the_loai_id) VALUES
-- Thể loại 1: Công nghệ thông tin
(N'Clean Code: A Handbook of Agile Software Craftsmanship', N'Robert C. Martin', N'NXB Thông tin và Truyền thông', 2020, 12, 1),
(N'Design Patterns: Elements of Reusable Object-Oriented Software', N'Erich Gamma, Richard Helm', N'NXB Khoa học và Kỹ thuật', 2018, 8, 1),
(N'Python Crash Course, 2nd Edition', N'Eric Matthes', N'NXB Trẻ', 2021, 20, 1),
(N'Cracking the Coding Interview', N'Gayle Laakmann McDowell', N'NXB Dân trí', 2019, 5, 1),
(N'The Pragmatic Programmer: Your Journey to Mastery', N'David Thomas, Andrew Hunt', N'NXB Lao Động', 2022, 7, 1),
(N'Introduction to Algorithms', N'Thomas H. Cormen', N'NXB Khoa học và Kỹ thuật', 2020, 3, 1),

-- Thể loại 2: Văn học
(N'Giết con chim nhại (To Kill a Mockingbird)', N'Harper Lee', N'NXB Văn học', 2017, 15, 2),
(N'1984', N'George Orwell', N'NXB Hội Nhà văn', 2019, 11, 2),
(N'Dế Mèn phiêu lưu ký (Bản đầy đủ)', N'Tô Hoài', N'NXB Kim Đồng', 2018, 35, 2),
(N'Rừng Na Uy', N'Haruki Murakami', N'NXB Hội Nhà văn', 2021, 9, 2),
(N'Số đỏ', N'Vũ Trọng Phụng', N'NXB Văn học', 2016, 13, 2),
(N'Chúa tể những chiếc nhẫn', N'J. R. R. Tolkien', N'NXB Lao Động', 2022, 0, 2), -- Ví dụ sách đã hết

-- Thể loại 3: Kỹ năng sống
(N'7 thói quen của người thành đạt', N'Stephen R. Covey', N'NXB Tổng hợp TP.HCM', 2021, 22, 3),
(N'Tâm lý học về tiền', N'Morgan Housel', N'NXB Trẻ', 2023, 18, 3),
(N'Tư duy ngược', N'Oli Luc', N'NXB Thế giới', 2022, 25, 3),
(N'Sức mạnh của sự tĩnh lặng', N'Thích Nhất Hạnh', N'NXB Kim Đồng', 2020, 17, 3),
(N'Nghĩ giàu và làm giàu', N'Napoleon Hill', N'NXB Tổng hợp TP.HCM', 2019, 40, 3),
(N'Trên đường băng', N'Tony Buổi Sáng', N'NXB Trẻ', 2017, 33, 3),

-- Thể loại 4: Kinh tế
(N'Kinh tế học hài hước (Freakonomics)', N'Steven D. Levitt', N'NXB Thế giới', 2018, 10, 4),
(N'Sapiens: Lược sử loài người', N'Yuval Noah Harari', N'NXB Dân trí', 2020, 16, 4),
(N'Quốc gia khởi nghiệp', N'Dan Senor & Saul Singer', N'NXB Thế giới', 2019, 28, 4),
(N'Nhà đầu tư thông minh', N'Benjamin Graham', N'NXB Kinh tế Quốc dân', 2021, 8, 4),
(N'Từ tốt đến vĩ đại', N'Jim Collins', N'NXB Trẻ', 2022, 14, 4),
(N'Factfulness', N'Hans Rosling', N'NXB Lao Động', 2021, 19, 4);

INSERT INTO DocGia (ho_ten, ngay_sinh, dien_thoai, email) VALUES
(N'Phạm Thị Thùy Linh', '2002-08-15', '0905123456', 'linh.pham@email.com'),
(N'Lê Anh Tuấn', '2001-03-20', '0988776655', 'tuan.le@gmail.com'),
(N'Hoàng Minh Châu', '2003-11-01', '0334567890', 'chau.hm@outlook.com'),
(N'Vũ Tuấn Kiệt', '2002-07-25', '0778123987', 'kiet.vu@gmail.com'),
(N'Đặng Thu Hà', '2004-01-30', '0865432109', 'ha.dang@email.com'),
(N'Bùi Thế Vinh', '1999-12-12', '0559876543', 'vinh.bui@yahoo.com'),
(N'Trịnh Hồng Hạnh', '2000-09-09', '0911223344', 'hanh.th@gmail.com'),
(N'Ngô Bảo Long', '2003-05-18', '0398765123', 'long.ngo@email.com'),
(N'Doãn Thanh Tùng', '2001-06-22', '0707654321', 'tung.doan@outlook.com'),
(N'Hồ Thị Kim Oanh', '2002-04-14', '0934567123', 'oanh.ho@gmail.com'),
(N'Dương Hoài Nam', '1998-10-28', '0831234567', 'nam.duong@email.com'),
(N'Mai Phương Thảo', '2005-02-05', '0377890123', 'thao.mp@gmail.com'),
(N'Đinh Công Mạnh', '2001-08-08', '0945678901', 'manh.dinh@yahoo.com'),
(N'Giang Mỹ Lệ', '2003-07-07', '0791234567', 'le.giang@email.com'),
(N'Châu Tinh Trí', '1997-11-11', '0589876543', 'tri.chau@gmail.com');

INSERT INTO TheLoai (ten_the_loai) VALUES
(N'Lịch sử'),
(N'Triết học'),
(N'Tâm lý học'),
(N'Khoa học Tự nhiên'),
(N'Nghệ thuật'),
(N'Kinh doanh & Quản lý'),
(N'Khoa học Viễn tưởng');

DELETE FROM ChiTietPhieuMuon;
DELETE FROM PhieuMuon;

DECLARE @PhieuMuonID1 INT;
INSERT INTO PhieuMuon (doc_gia_id, ngay_muon, ngay_hen_tra, trang_thai)
VALUES (1, DATEADD(day, -1, GETDATE()), DATEADD(day, 6, GETDATE()), N'ĐANG MƯỢN');
SET @PhieuMuonID1 = SCOPE_IDENTITY(); -- Lấy ID của phiếu vừa tạo

INSERT INTO ChiTietPhieuMuon (phieu_muon_id, sach_id) VALUES
(@PhieuMuonID1, 1), -- Lập trình Java từ cơ bản đến nâng cao
(@PhieuMuonID1, 3); -- Đắc nhân tâm

---------------------------------
-- KỊCH BẢN 2: ĐANG MƯỢN (ĐÃ QUÁ HẠN) -- DỮ LIỆU QUAN TRỌNG CHO BÁO CÁO
---------------------------------
-- Phiếu mượn 2: Lê Thị Bích Phương mượn 1 cuốn, đã quá hạn 5 ngày
DECLARE @PhieuMuonID2 INT;
INSERT INTO PhieuMuon (doc_gia_id, ngay_muon, ngay_hen_tra, trang_thai)
VALUES (2, DATEADD(day, -12, GETDATE()), DATEADD(day, -5, GETDATE()), N'ĐANG MƯỢN');
SET @PhieuMuonID2 = SCOPE_IDENTITY();

INSERT INTO ChiTietPhieuMuon (phieu_muon_id, sach_id) VALUES
(@PhieuMuonID2, 9); -- 1984
GO

-- Phiếu mượn 3: Đặng Thu Hà mượn 3 cuốn, đã quá hạn 10 ngày
DECLARE @PhieuMuonID3 INT;
INSERT INTO PhieuMuon (doc_gia_id, ngay_muon, ngay_hen_tra, trang_thai)
VALUES (5, DATEADD(day, -20, GETDATE()), DATEADD(day, -10, GETDATE()), N'ĐANG MƯỢN');
SET @PhieuMuonID3 = SCOPE_IDENTITY();

INSERT INTO ChiTietPhieuMuon (phieu_muon_id, sach_id) VALUES
(@PhieuMuonID3, 7),  -- Clean Code
(@PhieuMuonID3, 15), -- 7 thói quen của người thành đạt
(@PhieuMuonID3, 23); -- Quốc gia khởi nghiệp
GO

---------------------------------
-- KỊCH BẢN 3: ĐÃ TRẢ (TRẢ ĐÚNG HẠN) --
---------------------------------
-- Phiếu mượn 4: Vũ Tuấn Kiệt mượn 1 cuốn và đã trả cách đây 1 tuần
DECLARE @PhieuMuonID4 INT;
INSERT INTO PhieuMuon (doc_gia_id, ngay_muon, ngay_hen_tra, ngay_tra_thuc_te, trang_thai)
VALUES (4, DATEADD(day, -15, GETDATE()), DATEADD(day, -8, GETDATE()), DATEADD(day, -7, GETDATE()), N'ĐÃ TRẢ');
SET @PhieuMuonID4 = SCOPE_IDENTITY();

INSERT INTO ChiTietPhieuMuon (phieu_muon_id, sach_id) VALUES
(@PhieuMuonID4, 2); -- Nhà giả kim
GO

---------------------------------
-- KỊCH BẢN 4: ĐÃ TRẢ (TRẢ TRỄ HẠN) --
---------------------------------
-- Phiếu mượn 5: Trịnh Hồng Hạnh mượn 2 cuốn và trả trễ 3 ngày
DECLARE @PhieuMuonID5 INT;
INSERT INTO PhieuMuon (doc_gia_id, ngay_muon, ngay_hen_tra, ngay_tra_thuc_te, trang_thai)
VALUES (7, DATEADD(day, -30, GETDATE()), DATEADD(day, -23, GETDATE()), DATEADD(day, -20, GETDATE()), N'ĐÃ TRẢ');
SET @PhieuMuonID5 = SCOPE_IDENTITY();

INSERT INTO ChiTietPhieuMuon (phieu_muon_id, sach_id) VALUES
(@PhieuMuonID5, 20), -- Nghĩ giàu và làm giàu
(@PhieuMuonID5, 21); -- Trên đường băng
GO


---------------------------------------------------
-- KỊCH BẢN 5: NHIỀU SÁCH VÀ NHIỀU PHIẾU ĐỂ THỐNG KÊ --
---------------------------------------------------
-- Sách "hot": "Đắc nhân tâm" (sach_id = 3) được mượn nhiều lần
-- Độc giả "tích cực": "Trần Minh Hoàng" (doc_gia_id = 1) mượn nhiều lần

-- Phiếu mượn 6 (Đã trả): Trần Minh Hoàng mượn "Đắc nhân tâm"
DECLARE @PhieuMuonID6 INT;
INSERT INTO PhieuMuon (doc_gia_id, ngay_muon, ngay_hen_tra, ngay_tra_thuc_te, trang_thai)
VALUES (1, DATEADD(day, -40, GETDATE()), DATEADD(day, -33, GETDATE()), DATEADD(day, -30, GETDATE()), N'ĐÃ TRẢ');
SET @PhieuMuonID6 = SCOPE_IDENTITY();
INSERT INTO ChiTietPhieuMuon (phieu_muon_id, sach_id) VALUES (@PhieuMuonID6, 3);
GO


-- Phiếu mượn 7 (Đã trả): Hoàng Minh Châu mượn "Đắc nhân tâm"
DECLARE @PhieuMuonID7 INT;
INSERT INTO PhieuMuon (doc_gia_id, ngay_muon, ngay_hen_tra, ngay_tra_thuc_te, trang_thai)
VALUES (3, DATEADD(day, -50, GETDATE()), DATEADD(day, -43, GETDATE()), DATEADD(day, -40, GETDATE()), N'ĐÃ TRẢ');
SET @PhieuMuonID7 = SCOPE_IDENTITY();
INSERT INTO ChiTietPhieuMuon (phieu_muon_id, sach_id) VALUES (@PhieuMuonID7, 3);
GO


-- CẬP NHẬT LẠI SỐ LƯỢNG SÁCH TỒN KHO CHO ĐÚNG VỚI CÁC PHIẾU "ĐANG MƯỢN"
-- Logic: Số lượng sách = số lượng ban đầu - số lần đang được mượn
UPDATE Sach
SET so_luong = so_luong - 1
WHERE sach_id IN (
    SELECT sach_id
    FROM ChiTietPhieuMuon
    WHERE phieu_muon_id IN (
        SELECT phieu_muon_id
        FROM PhieuMuon
        WHERE trang_thai = N'ĐANG MƯỢN'
    )
);

-- ================================================================
-- THÊM CỘT NGÀY NHẬP VÀO BẢNG SÁCH (cập nhật database đang có sẵn)
-- ================================================================
IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_NAME = 'Sach' AND COLUMN_NAME = 'ngay_nhap'
)
BEGIN
    ALTER TABLE Sach ADD ngay_nhap DATETIME DEFAULT GETDATE();
    -- Dùng dynamic SQL để tránh lỗi compile-time "Invalid column name"
    EXEC(N'UPDATE Sach SET ngay_nhap = GETDATE() WHERE ngay_nhap IS NULL');
    PRINT N'Đã thêm cột ngay_nhap vào bảng Sach thành công.';
END
ELSE
BEGIN
    PRINT N'Cột ngay_nhap đã tồn tại trong bảng Sach.';
END
GO

-- ================================================================
-- THÊM CỘT SỐ LƯỢNG MƯỢN VÀO BẢNG CHI TIẾT PHIẾU MƯỢN
-- ================================================================
USE DuAn_QuanLyThuVien;
GO

IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_NAME = 'ChiTietPhieuMuon' AND COLUMN_NAME = 'so_luong_muon'
)
BEGIN
    ALTER TABLE ChiTietPhieuMuon ADD so_luong_muon INT NOT NULL DEFAULT 1;
    PRINT N'Đã thêm cột so_luong_muon vào bảng ChiTietPhieuMuon thành công.';
END
ELSE
BEGIN
    PRINT N'Cột so_luong_muon đã tồn tại trong bảng ChiTietPhieuMuon.';
END
GO

-- ================================================================
-- THÊM CỘT TIỀN PHẠT VÀO BẢNG PHIẾU MƯỢN
-- ================================================================
USE DuAn_QuanLyThuVien;
GO

IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_NAME = 'PhieuMuon' AND COLUMN_NAME = 'tien_phat'
)
BEGIN
    ALTER TABLE PhieuMuon ADD tien_phat INT DEFAULT 0;
    PRINT N'Đã thêm cột tien_phat vào bảng PhieuMuon thành công.';
END
ELSE
BEGIN
    PRINT N'Cột tien_phat đã tồn tại trong bảng PhieuMuon.';
END
GO

-- ================================================================
-- TẠO BẢNG LỊCH SỬ NHẬP SÁCH
-- Ghi lại mỗi lần Admin tăng số lượng sách qua chức năng Sửa
-- ================================================================
USE DuAn_QuanLyThuVien;
GO

IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.TABLES
    WHERE TABLE_NAME = 'LichSuNhapSach'
)
BEGIN
    CREATE TABLE LichSuNhapSach (
        lich_su_id     INT IDENTITY(1,1) PRIMARY KEY,
        sach_id        INT NOT NULL,
        thoi_gian_nhap DATETIME DEFAULT GETDATE(),
        so_luong_nhap  INT NOT NULL,
        FOREIGN KEY (sach_id) REFERENCES Sach(sach_id)
    );
    PRINT N'Đã tạo bảng LichSuNhapSach thành công.';
END
ELSE
BEGIN
    PRINT N'Bảng LichSuNhapSach đã tồn tại.';
END
GO
