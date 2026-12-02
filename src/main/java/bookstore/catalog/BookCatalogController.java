package bookstore.catalog;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
class BookCatalogController {

	private final BookCatalog bookCatalog;
	private final UniqueInventory<UniqueInventoryItem> inventory;

	BookCatalogController(BookCatalog bookCatalog, UniqueInventory<UniqueInventoryItem> inventory) {
		this.bookCatalog = bookCatalog;
		this.inventory = inventory;
	}

	@GetMapping({"/", "/books"})
	String listBooks(@RequestParam(required = false) String q,
			@RequestParam(required = false) String category,
			Model model) {

		Iterable<Book> books;
		if (q != null && !q.isBlank()) {
			books = bookCatalog.findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(q.trim(), q.trim());
		} else if (category != null && !category.isBlank()) {
			books = bookCatalog.findByCategory(category);
		} else {
			books = bookCatalog.findAll();
		}

		model.addAttribute("books", books);
		model.addAttribute("q", q == null ? "" : q);
		model.addAttribute("selectedCategory", category == null ? "" : category);
		model.addAttribute("categories", List.of("CNTT", "Văn học", "Kỹ năng"));
		return "catalog";
	}

	@GetMapping("/book/{book}")
	String bookDetail(@PathVariable Book book, Model model) {
		Quantity stock = inventory.findByProduct(book)
				.map(UniqueInventoryItem::getQuantity)
				.orElse(Quantity.of(0));

		model.addAttribute("book", book);
		model.addAttribute("stock", stock);
		return "detail";
	}
}
