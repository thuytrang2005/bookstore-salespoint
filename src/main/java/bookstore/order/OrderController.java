package bookstore.order;

import bookstore.catalog.Book;
import org.javamoney.moneta.Money;
import org.salespointframework.accountancy.Accountancy;
import org.salespointframework.accountancy.AccountancyEntry;
import org.salespointframework.core.Currencies;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderCompletionFailure;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.money.MonetaryAmount;
import java.util.Optional;

@Controller
@SessionAttributes("cart")
class OrderController {

	private final OrderManagement<Order> orderManagement;
	private final Accountancy accountancy;

	OrderController(OrderManagement<Order> orderManagement, Accountancy accountancy) {
		this.orderManagement = orderManagement;
		this.accountancy = accountancy;
	}

	@ModelAttribute("cart")
	Cart initializeCart() {
		return new Cart();
	}

	@PostMapping("/cart")
	String addBook(@RequestParam("book") Book book,
			@RequestParam(defaultValue = "1") int number,
			@ModelAttribute Cart cart) {
		int amount = Math.max(1, number);
		cart.addOrUpdateItem(book, Quantity.of(amount));
		return "redirect:/cart";
	}

	@GetMapping("/cart")
	String showCart() {
		return "cart";
	}

	@PostMapping("/cart/remove")
	String removeItem(@RequestParam String id, @ModelAttribute Cart cart) {
		cart.removeItem(id);
		return "redirect:/cart";
	}

	@PostMapping("/checkout")
	String checkout(@ModelAttribute Cart cart,
			@LoggedIn Optional<UserAccount> userAccount,
			@RequestParam(defaultValue = "false") boolean expressDelivery,
			RedirectAttributes redirectAttributes) {

		if (userAccount.isEmpty()) {
			return "redirect:/login";
		}
		if (cart.isEmpty()) {
			redirectAttributes.addFlashAttribute("error", "Giỏ hàng đang trống.");
			return "redirect:/cart";
		}

		Order order = cart.createOrderFor(userAccount.get().getId());
		order.setPaymentMethod(Cash.CASH);
		if (expressDelivery) {
			order.addChargeLine(Money.of(2, Currencies.EURO), "Phí giao hàng nhanh");
		}

		orderManagement.payOrder(order);
		try {
			orderManagement.completeOrder(order);
			cart.clear();
			redirectAttributes.addFlashAttribute("message", "Đặt hàng và thanh toán thành công!");
			return "redirect:/orders";
		} catch (OrderCompletionFailure ex) {
			orderManagement.cancelOrder(order, "Không đủ số lượng tồn kho");
			redirectAttributes.addFlashAttribute("error", "Không đủ sách trong kho để hoàn tất đơn hàng.");
			return "redirect:/cart";
		}
	}

	@GetMapping("/orders")
	String listOrders(@LoggedIn UserAccount userAccount, Model model) {
		boolean isBoss = userAccount.hasRole(Role.of("BOSS"));
		model.addAttribute("isBoss", isBoss);

		if (isBoss) {
			model.addAttribute("orders", orderManagement.findAll(Pageable.unpaged()));
			var entries = accountancy.findAll();
			MonetaryAmount totalRevenue = entries.stream()
					.map(AccountancyEntry::getValue)
					.reduce(Currencies.ZERO_EURO, MonetaryAmount::add);
			model.addAttribute("entries", entries);
			model.addAttribute("totalRevenue", totalRevenue);
		} else {
			model.addAttribute("orders", orderManagement.findBy(userAccount));
		}
		return "orders";
	}
}
