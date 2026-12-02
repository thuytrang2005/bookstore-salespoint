package bookstore.catalog;

import jakarta.persistence.Entity;
import org.salespointframework.catalog.Product;
import org.salespointframework.quantity.Metric;

import javax.money.MonetaryAmount;

@Entity
public class Book extends Product {

	private String author;
	private String isbn;
	private String publisher;
	private String description;

	@SuppressWarnings("unused")
	protected Book() {}

	public Book(String title, String author, String isbn, String publisher,
			MonetaryAmount price, String category, String description) {
		super(title, price, Metric.UNIT);
		this.author = author;
		this.isbn = isbn;
		this.publisher = publisher;
		this.description = description;
		addCategory(category);
	}

	public String getAuthor() {
		return author;
	}

	public String getIsbn() {
		return isbn;
	}

	public String getPublisher() {
		return publisher;
	}

	public String getDescription() {
		return description;
	}
}
