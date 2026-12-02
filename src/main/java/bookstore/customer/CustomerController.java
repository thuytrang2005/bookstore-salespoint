package bookstore.customer;

import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class CustomerController {

	private final CustomerManagement customerManagement;
	private final UserAccountManagement userAccounts;

	CustomerController(CustomerManagement customerManagement, UserAccountManagement userAccounts) {
		this.customerManagement = customerManagement;
		this.userAccounts = userAccounts;
	}

	@GetMapping("/register")
	String registerForm() {
		return "register";
	}

	@PostMapping("/register")
	String register(@RequestParam String username,
			@RequestParam String password,
			@RequestParam String fullName,
			@RequestParam String address,
			@RequestParam String phone,
			Model model) {

		if (username.isBlank() || password.isBlank() || fullName.isBlank()) {
			model.addAttribute("error", "Vui lòng nhập đầy đủ thông tin bắt buộc.");
			return "register";
		}
		if (userAccounts.findByUsername(username.trim()).isPresent()) {
			model.addAttribute("error", "Tên đăng nhập đã tồn tại.");
			return "register";
		}

		customerManagement.registerCustomer(username.trim(), password, fullName.trim(), address.trim(), phone.trim());
		return "redirect:/login?registered";
	}
}
