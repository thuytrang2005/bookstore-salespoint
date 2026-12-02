package bookstore;

import org.salespointframework.EnableSalespoint;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@EnableSalespoint
@SpringBootApplication
public class BookStoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(BookStoreApplication.class, args);
	}

	@Configuration
	@EnableMethodSecurity
	static class WebSecurityConfig implements WebMvcConfigurer {

		@Override
		public void addViewControllers(ViewControllerRegistry registry) {
			registry.addViewController("/login").setViewName("login");
		}

		@Bean
		SecurityFilterChain bookStoreSecurity(HttpSecurity http) throws Exception {
			return http
					.authorizeHttpRequests(auth -> auth
							.requestMatchers("/", "/books", "/book/**", "/cart/**", "/register", "/login", "/css/**").permitAll()
							.requestMatchers("/stock/**", "/admin/**").hasRole("BOSS")
							.anyRequest().authenticated())
					.formLogin(login -> login
							.loginPage("/login")
							.defaultSuccessUrl("/", true)
							.permitAll())
					.logout(logout -> logout
							.logoutUrl("/logout")
							.logoutSuccessUrl("/")
							.permitAll())
					.build();
		}
	}
}
