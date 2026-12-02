package bookstore;

import bookstore.catalog.Book;
import bookstore.catalog.BookCatalog;
import bookstore.customer.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.salespointframework.accountancy.Accountancy;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class BookStoreApplicationTests {

	@Autowired BookCatalog bookCatalog;
	@Autowired UniqueInventory<UniqueInventoryItem> inventory;
	@Autowired UserAccountManagement userAccounts;
	@Autowired CustomerRepository customers;
	@Autowired OrderManagement<Order> orderManagement;
	@Autowired Accountancy accountancy;

	@Test
	void initialDataAndCheckoutReuseSalespoint() {
		assertThat(bookCatalog.findAll()).hasSize(8);
		assertThat(customers.count()).isGreaterThanOrEqualTo(1);

		Book book = bookCatalog.findByName("Clean Code").stream().findFirst().orElseThrow();
		UserAccount customer = userAccounts.findByUsername("customer").orElseThrow();

		Quantity beforeStock = inventory.findByProduct(book).orElseThrow().getQuantity();

		Cart cart = new Cart();
		cart.addOrUpdateItem(book, 2);
		Order order = cart.createOrderFor(customer.getId());
		order.setPaymentMethod(Cash.CASH);

		orderManagement.payOrder(order);
		orderManagement.completeOrder(order);

		assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.COMPLETED);
		Quantity afterStock = inventory.findByProduct(book).orElseThrow().getQuantity();
		assertThat(afterStock).isEqualTo(beforeStock.subtract(Quantity.of(2)));
		assertThat(accountancy.findAll()).isNotEmpty();
	}
}
