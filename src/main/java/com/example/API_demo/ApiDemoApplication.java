package com.example.API_demo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
@MapperScan("com.example.API_demo.mapper")  // 添加这一行
public class ApiDemoApplication {
	public static void main(String[] args) {
		SpringApplication.run(ApiDemoApplication.class, args);
	}
}