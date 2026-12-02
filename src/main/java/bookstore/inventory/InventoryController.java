package bookstore.inventory;

import bookstore.catalog.Book;
import bookstore.catalog.BookCatalog;
import org.javamoney.moneta.Money;
import org.salespointframework.core.Currencies;
import org.salespointframework.inventory.InventoryItem;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@Controller
@PreAuthorize("hasRole('BOSS')")
class InventoryController {

	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final BookCatalog bookCatalog;

	InventoryController(UniqueInventory<UniqueInventoryItem> inventory, BookCatalog bookCatalog) {
		this.inventory = inventory;
		this.bookCatalog = bookCatalog;
	}

	@GetMapping("/stock")
	String stock(Model model) {
		model.addAttribute("stock", inventory.findAll());
		return "stock";
	}

	@PostMapping("/stock/restock")
	String restock(@RequestParam("itemId") InventoryItem.InventoryItemIdentifier itemId,
			@RequestParam(defaultValue = "5") long amount) {
		inventory.findById(itemId).ifPresent(item -> {
			item.increaseQuantity(Quantity.of(Math.max(1, amount)));
			inventory.save(item);
		});
		return "redirect:/stock";
	}

	@PostMapping("/stock/add-book")
	String addBook(@RequestParam String title,
			@RequestParam String author,
			@RequestParam String isbn,
			@RequestParam String publisher,
			@RequestParam BigDecimal price,
			@RequestParam String category,
			@RequestParam(defaultValue = "") String description,
			@RequestParam(defaultValue = "10") long stockAmount) {

		Book saved = bookCatalog.save(new Book(title, author, isbn, publisher,
				Money.of(price, Currencies.EURO), category, description));
		inventory.save(new UniqueInventoryItem(saved, Quantity.of(Math.max(0, stockAmount))));
		return "redirect:/stock";
	}
}
