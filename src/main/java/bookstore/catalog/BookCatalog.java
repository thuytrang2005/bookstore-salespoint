package bookstore.catalog;

import org.salespointframework.catalog.Catalog;
import org.springframework.data.util.Streamable;

public interface BookCatalog extends Catalog<Book> {

	Streamable<Book> findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(String name, String author);
}
