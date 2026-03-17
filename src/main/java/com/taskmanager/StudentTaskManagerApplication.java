package com.taskmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
//@MapperScan("com.taskmanager.mapper")
public class StudentTaskManagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(StudentTaskManagerApplication.class, args);
	}

}
