package bookstore.customer;

import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerManagement {

	public static final Role CUSTOMER_ROLE = Role.of("CUSTOMER");

	private final CustomerRepository customers;
	private final UserAccountManagement userAccounts;

	CustomerManagement(CustomerRepository customers, UserAccountManagement userAccounts) {
		this.customers = customers;
		this.userAccounts = userAccounts;
	}

	public Customer registerCustomer(String username, String password, String fullName, String address, String phone) {
		UserAccount account = userAccounts.create(username, UnencryptedPassword.of(password), CUSTOMER_ROLE);
		account.setFirstname(fullName);
		userAccounts.save(account);
		return customers.save(new Customer(account, address, phone));
	}
}
