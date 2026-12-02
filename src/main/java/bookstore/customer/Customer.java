package bookstore.customer;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import org.salespointframework.useraccount.UserAccount;

@Entity
public class Customer {

	@Id
	@GeneratedValue
	private Long id;

	@OneToOne
	private UserAccount userAccount;

	private String address;
	private String phone;

	@SuppressWarnings("unused")
	protected Customer() {}

	public Customer(UserAccount userAccount, String address, String phone) {
		this.userAccount = userAccount;
		this.address = address;
		this.phone = phone;
	}

	public Long getId() {
		return id;
	}

	public UserAccount getUserAccount() {
		return userAccount;
	}

	public String getAddress() {
		return address;
	}

	public String getPhone() {
		return phone;
	}
}
