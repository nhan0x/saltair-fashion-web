package com.fashionweb.api.common;

import com.fashionweb.service.common.DBContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/** Mở sẵn kết nối MySQL khi Tomcat khởi động (không chặn khởi động) và đóng pool khi dừng. */
public class WarmupListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        Thread t = new Thread(DBContext::warmUp, "saltair-warmup");
        t.setDaemon(true);
        t.start();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DBContext.shutdown();
    }
}
