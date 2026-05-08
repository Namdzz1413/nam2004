/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package doan.qlthuvien;

/**
 *
 * @author Admin
 */
import doan.qlthuvien.view.GiaoDienDangNhap;
import javax.swing.UIManager;

public class App {
    public static void main(String[] args) {
        try {
            // Cài đặt Look and Feel cho đẹp hơn
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Chạy giao diện đăng nhập trên luồng giao diện người dùng
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new GiaoDienDangNhap().setVisible(true);
            }
        });
    }
}
