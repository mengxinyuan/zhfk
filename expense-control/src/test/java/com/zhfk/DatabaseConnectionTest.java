package com.zhfk;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@SpringBootTest
public class DatabaseConnectionTest {

    @Autowired
    private DataSource dataSource;

    @Test
    public void testDatabaseConnection() {
        System.out.println("========== 开始测试数据库连接 ==========");
        
        try (Connection connection = dataSource.getConnection()) {
            System.out.println("数据库连接成功!");
            System.out.println("数据库URL: " + connection.getMetaData().getURL());
            System.out.println("数据库用户: " + connection.getMetaData().getUserName());
            System.out.println("数据库产品名称: " + connection.getMetaData().getDatabaseProductName());
            System.out.println("数据库产品版本: " + connection.getMetaData().getDatabaseProductVersion());
            System.out.println("驱动名称: " + connection.getMetaData().getDriverName());
            System.out.println("驱动版本: " + connection.getMetaData().getDriverVersion());
            
            boolean valid = connection.isValid(5);
            System.out.println("连接有效性: " + (valid ? "有效" : "无效"));
            
        } catch (SQLException e) {
            System.err.println("数据库连接失败!");
            System.err.println("错误代码: " + e.getErrorCode());
            System.err.println("SQL状态: " + e.getSQLState());
            System.err.println("错误信息: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("数据库连接测试失败", e);
        }
        
        System.out.println("========== 数据库连接测试完成 ==========");
    }
}
