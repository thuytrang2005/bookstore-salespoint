package bookstore.customer;

import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface CustomerRepository extends CrudRepository<Customer, Long> {

	Optional<Customer> findByUserAccount(UserAccount userAccount);
}
