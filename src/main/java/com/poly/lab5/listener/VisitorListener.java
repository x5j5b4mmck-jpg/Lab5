package com.poly.lab5.listener;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

@WebListener
public class VisitorListener implements ServletContextListener, HttpSessionListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // Đọc file khi Server khởi động (Giữ nguyên như cũ)
        ServletContext app = sce.getServletContext();
        Integer visitors = 0;
        try {
            String path = app.getRealPath("/visitors.txt");
            byte[] data = Files.readAllBytes(Paths.get(path));
            visitors = Integer.valueOf(new String(data));
        } catch (Exception e) {
            visitors = 100; // Mặc định nếu chưa có file
        }
        app.setAttribute("visitors", visitors);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // Lưu khi tắt Server
        saveVisitorsToFile(sce.getServletContext());
    }

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        ServletContext app = se.getSession().getServletContext();
        Integer visitors = (Integer) app.getAttribute("visitors");
        if (visitors == null) visitors = 0;
        
        visitors++; // Tăng số đếm
        app.setAttribute("visitors", visitors);
        
        // --- CẬP NHẬT MỚI: Lưu file NGAY LẬP TỨC khi có khách mới ---
        // Giúp file visitors.txt luôn cập nhật số mới nhất mà không cần đợi tắt Server
        saveVisitorsToFile(app); 
        System.out.println(">>> Session mới! Đã cập nhật file visitor.txt lên số: " + visitors);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        // Khi đăng xuất (session bị hủy), ta cũng lưu file để chắc chắn dữ liệu an toàn
        saveVisitorsToFile(se.getSession().getServletContext());
        System.out.println(">>> Đã đăng xuất (Session hủy). Dữ liệu đã được lưu.");
    }

    // --- HÀM DÙNG CHUNG ĐỂ LƯU FILE ---
    private void saveVisitorsToFile(ServletContext app) {
        try {
            Integer visitors = (Integer) app.getAttribute("visitors");
            if (visitors == null) return;
            
            String path = app.getRealPath("/visitors.txt");
            // Ghi đè số mới vào file
            Files.write(Paths.get(path), String.valueOf(visitors).getBytes(), 
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}