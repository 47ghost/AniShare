package com.anishare;

import com.anishare.entity.User;
import com.anishare.repository.UserRepository;
import com.anishare.util.JwtUtils;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.security.crypto.password.PasswordEncoder;


@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
public class AniShareApplication {

	public static void main(String[] args) {
		SpringApplication.run(AniShareApplication.class, args);

/*		User admin = new User();
		admin.setId(1L);
		admin.setUsername("admin");
		admin.setRole("ROLE_ADMIN");
		System.out.println(JwtUtils.generateJwt(admin));*/
	}
	@Bean
	public CommandLineRunner dataInitializer(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder) {
		return args -> {
			// 如果 users 表中已有同名管理员，就不重复插入
			if (userRepository.findByUsername("admin").isEmpty()) {
				User admin = new User();
				admin.setUsername("admin");
				// 明文密码 "123456"，实际请根据需要修改
				admin.setPassword(passwordEncoder.encode("123456"));
				admin.setRole("ROLE_ADMIN");
				// 其他字段根据 User 实体定义补充
				userRepository.save(admin);
				System.out.println("已初始化管理员账号：admin / 123456");
			} else {
				System.out.println("管理员账号已存在，跳过初始化");
			}
		};
	}
}
