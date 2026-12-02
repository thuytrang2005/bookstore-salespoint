package bookstore.customer;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(10)
class CustomerDataInitializer implements DataInitializer {

	private final UserAccountManagement userAccounts;
	private final CustomerManagement customerManagement;

	CustomerDataInitializer(UserAccountManagement userAccounts, CustomerManagement customerManagement) {
		this.userAccounts = userAccounts;
		this.customerManagement = customerManagement;
	}

	@Override
	public void initialize() {
		if (userAccounts.findByUsername("boss").isPresent()) {
			return;
		}

		userAccounts.create("boss", UnencryptedPassword.of("123"), Role.of("BOSS"));
		customerManagement.registerCustomer("customer", "123", "Nguyễn Văn A", "Hà Nội", "0901234567");
	}
}
