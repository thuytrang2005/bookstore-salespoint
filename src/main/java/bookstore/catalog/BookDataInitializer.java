package bookstore.catalog;

import org.javamoney.moneta.Money;
import org.salespointframework.core.Currencies;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(20)
class BookDataInitializer implements DataInitializer {

	private final BookCatalog bookCatalog;
	private final UniqueInventory<UniqueInventoryItem> inventory;

	BookDataInitializer(BookCatalog bookCatalog, UniqueInventory<UniqueInventoryItem> inventory) {
		this.bookCatalog = bookCatalog;
		this.inventory = inventory;
	}

	@Override
	public void initialize() {
		if (bookCatalog.findAll().iterator().hasNext()) {
			return;
		}

		List<Book> books = List.of(
			new Book("Clean Code", "Robert C. Martin", "978-0132350884", "Prentice Hall",
				Money.of(14.99, Currencies.EURO), "CNTT", "Hướng dẫn viết mã nguồn sạch, dễ đọc và dễ bảo trì."),
			new Book("Design Patterns", "Erich Gamma et al.", "978-0201633610", "Addison-Wesley",
				Money.of(17.99, Currencies.EURO), "CNTT", "23 mẫu thiết kế hướng đối tượng kinh điển (GoF)."),
			new Book("Domain-Driven Design", "Eric Evans", "978-0321125215", "Addison-Wesley",
				Money.of(19.99, Currencies.EURO), "CNTT", "Thiết kế phần mềm theo mô hình miền nghiệp vụ."),
			new Book("Spring Start Here", "Laurentiu Spilca", "978-1617298691", "Manning",
				Money.of(16.99, Currencies.EURO), "CNTT", "Nền tảng Spring Framework và Spring Boot thực chiến."),
			new Book("Nhà Giả Kim", "Paulo Coelho", "978-6043652796", "NXB Hội Nhà Văn",
				Money.of(6.99, Currencies.EURO), "Văn học", "Hành trình theo đuổi vận mệnh và giấc mơ."),
			new Book("Đắc Nhân Tâm", "Dale Carnegie", "978-6043391503", "NXB Tổng Hợp",
				Money.of(7.50, Currencies.EURO), "Kỹ năng", "Nghệ thuật giao tiếp và ứng xử kinh điển."),
			new Book("Tuổi Trẻ Đáng Giá Bao Nhiêu", "Rosie Nguyễn", "978-6043440126", "NXB Hội Nhà Văn",
				Money.of(7.99, Currencies.EURO), "Kỹ năng", "Sách truyền cảm hứng học tập và trải nghiệm cho sinh viên."),
			new Book("Cây Cam Ngọt Của Tôi", "José Mauro de Vasconcelos", "978-6043589122", "NXB Hội Nhà Văn",
				Money.of(8.50, Currencies.EURO), "Văn học", "Câu chuyện cảm động về tuổi thơ của cậu bé Zezé.")
		);

		books.forEach(book -> {
			Book saved = bookCatalog.save(book);
			inventory.save(new UniqueInventoryItem(saved, Quantity.of(12)));
		});
	}
}
