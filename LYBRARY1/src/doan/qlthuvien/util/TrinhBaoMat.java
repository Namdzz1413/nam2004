package doan.qlthuvien.util;

// Import các lớp xử lý mã hóa
import java.nio.charset.StandardCharsets; // Charset UTF-8
import java.security.MessageDigest; // Thuật toán băm
import java.security.NoSuchAlgorithmException; // Exception khi không tìm thấy thuật toán

/*
 * Lớp TrinhBaoMat - Xử lý mã hóa mật khẩu
 * Sử dụng thuật toán SHA-256 để băm mật khẩu
 * Mật khẩu sẽ được chuyển thành chuỗi hex 64 ký tự
 */
public class TrinhBaoMat {

    /*
     * Phương thức băm mật khẩu bằng SHA-256
     * 
     * @param password - Mật khẩu gốc (plain text)
     * 
     * @return String - Chuỗi hex 64 ký tự (đã mã hóa)
     * 
     * @throws RuntimeException nếu không tìm thấy thuật toán SHA-256
     */
    public static String hashPassword(String password) {
        try {
            // Tạo đối tượng MessageDigest với thuật toán SHA-256
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // Băm mật khẩu thành mảng byte
            // Sử dụng UTF-8 để đảm bảo tính nhất quán
            byte[] encodedhash = digest.digest(password.getBytes(StandardCharsets.UTF_8));

            // Chuyển đổi mảng byte thành chuỗi hex
            return bytesToHex(encodedhash);

        } catch (NoSuchAlgorithmException e) {
            // Ném RuntimeException nếu không tìm thấy SHA-256
            // (Trường hợp này hiếm khi xảy ra vì SHA-256 là thuật toán chuẩn)
            throw new RuntimeException("Không tìm thấy thuật toán băm SHA-256.", e);
        }
    }

    /*
     * Phương thức chuyển đổi mảng byte thành chuỗi hex
     * 
     * @param hash - Mảng byte cần chuyển đổi
     * 
     * @return String - Chuỗi hex (mỗi byte = 2 ký tự hex)
     */
    private static String bytesToHex(byte[] hash) {
        // Tạo StringBuilder với độ dài = 2 * số byte
        // (Mỗi byte = 2 ký tự hex, ví dụ: FF, A3, 0C...)
        StringBuilder hexString = new StringBuilder(2 * hash.length);

        // Duyệt qua từng byte
        for (byte b : hash) {
            // Chuyển byte thành int dương (0-255) rồi sang hex
            String hex = Integer.toHexString(0xff & b);

            // Nếu hex chỉ có 1 ký tự (0-F) thì thêm số 0 đầu
            // Ví dụ: 5 -> 05, A -> 0A
            if (hex.length() == 1) {
                hexString.append('0');
            }

            hexString.append(hex);
        }

        // Trả về chuỗi hex hoàn chỉnh (64 ký tự cho SHA-256)
        return hexString.toString();
    }
}
