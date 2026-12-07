package com.example.library.service;

import com.example.library.model.Author;
import com.example.library.model.BookAuthor;
import com.example.library.model.BookDetails;
import com.example.library.model.Library;
import com.example.library.model.Loan;
import com.example.library.model.MagazineDetails;
import com.example.library.model.Publication;
import com.example.library.model.ReadableItem;
import com.example.library.model.Reservation;
import com.example.library.repository.CrudRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CatalogService {
    private final CrudRepository<Publication> publications;
    private final CrudRepository<ReadableItem> items;
    private final CrudRepository<Author> authors;
    private final CrudRepository<BookAuthor> bookAuthors;
    private final CrudRepository<Library> libraries;
    private final CrudRepository<Loan> loans;
    private final CrudRepository<Reservation> reservations;
    private final IdGenerator idGenerator;

    public CatalogService(
            CrudRepository<Publication> publications,
            CrudRepository<ReadableItem> items,
            CrudRepository<Author> authors,
            CrudRepository<BookAuthor> bookAuthors,
            CrudRepository<Library> libraries,
            CrudRepository<Loan> loans,
            CrudRepository<Reservation> reservations) {
        this(publications, items, authors, bookAuthors, libraries, loans, reservations, new IdGenerator());
    }

    @Autowired
    public CatalogService(
            CrudRepository<Publication> publications,
            CrudRepository<ReadableItem> items,
            CrudRepository<Author> authors,
            CrudRepository<BookAuthor> bookAuthors,
            CrudRepository<Library> libraries,
            CrudRepository<Loan> loans,
            CrudRepository<Reservation> reservations,
            IdGenerator idGenerator) {
        this.publications = publications;
        this.items = items;
        this.authors = authors;
        this.bookAuthors = bookAuthors;
        this.libraries = libraries;
        this.loans = loans;
        this.reservations = reservations;
        this.idGenerator = idGenerator;
    }

    public BookDetails createBook(BookDetails book) {
        ensureIsbnUnique(book.getIsbn(), null);
        if (book.getId() == null || book.getId().isBlank()) book.setId(idGenerator.generateId("book"));
        else if (publications.findById(book.getId()) != null) throw new IllegalStateException("Book already exists: " + book.getId());
        publications.save(book);
        return book;
    }

    public BookDetails updateBook(String id, BookDetails updated) {
        BookDetails existing = requireExistingBook(id);
        ensureIsbnUnique(updated.getIsbn(), id);
        existing.setTitle(updated.getTitle());
        existing.setIsbn(updated.getIsbn());
        existing.setPageCount(updated.getPageCount());
        publications.save(existing);
        return existing;
    }

    public BookDetails saveBook(BookDetails book) {
        if (book.getId() != null && !book.getId().isBlank() && publications.findById(book.getId()) != null)
            return updateBook(book.getId(), book);
        return createBook(book);
    }

    public MagazineDetails createMagazine(MagazineDetails magazine) {
        if (magazine.getId() == null || magazine.getId().isBlank()) magazine.setId(idGenerator.generateId("mag"));
        else if (publications.findById(magazine.getId()) != null) throw new IllegalStateException("Magazine already exists: " + magazine.getId());
        publications.save(magazine);
        return magazine;
    }

    public MagazineDetails updateMagazine(String id, MagazineDetails updated) {
        MagazineDetails existing = requireExistingMagazine(id);
        existing.setTitle(updated.getTitle());
        existing.setPublisher(updated.getPublisher());
        existing.setIssueNumber(updated.getIssueNumber());
        publications.save(existing);
        return existing;
    }

    public MagazineDetails saveMagazine(MagazineDetails magazine) {
        if (magazine.getId() != null && !magazine.getId().isBlank() && publications.findById(magazine.getId()) != null)
            return updateMagazine(magazine.getId(), magazine);
        return createMagazine(magazine);
    }

    public List<Publication> findAllPublications() { return publications.findAll(); }

    public Publication findPublication(String id) { return publications.findById(id); }

    public List<BookDetails> findAllBooks() {
        List<BookDetails> result = new ArrayList<>();
        for (Publication publication : publications.findAll())
            if (publication instanceof BookDetails book) result.add(book);
        return result;
    }

    public List<MagazineDetails> findAllMagazines() {
        List<MagazineDetails> result = new ArrayList<>();
        for (Publication publication : publications.findAll())
            if (publication instanceof MagazineDetails mag) result.add(mag);
        return result;
    }

    public boolean deletePublication(String id) {
        Publication publication = publications.findById(id);
        if (publication == null) return false;
        ensurePublicationDeletable(publication);
        if (publication instanceof BookDetails book) unlinkAllAuthorsFromBook(book);
        return publications.delete(id);
    }

    public ReadableItem addCopy(ReadableItem item, String libraryId) {
        requireExistingPublication(item.getPublicationId());
        if (libraryId != null && !libraryId.isBlank()) requireExistingLibrary(libraryId);
        ensureBarcodeUnique(item.getBarcode(), null);
        if (item.getId() == null || item.getId().isBlank()) item.setId(idGenerator.generateId("item"));
        else if (items.findById(item.getId()) != null) throw new IllegalStateException("Readable item already exists: " + item.getId());
        if (item.getStatus() == null) item.setStatus(ReadableItem.Status.AVAILABLE);
        if (libraryId != null && !libraryId.isBlank()) item.setLibraryId(libraryId);
        ReadableItem savedItem = items.save(item);
        attachCopyToPublication(savedItem);
        attachCopyToLibrary(savedItem, libraryId);
        return savedItem;
    }

    public ReadableItem updateCopy(ReadableItem updated, String libraryId) {
        ReadableItem existing = requireExistingItem(updated != null ? updated.getId() : null);
        requireExistingPublication(updated.getPublicationId());
        if (libraryId != null && !libraryId.isBlank()) requireExistingLibrary(libraryId);
        ensureBarcodeUnique(updated.getBarcode(), existing.getId());
        String oldPublicationId = existing.getPublicationId();
        existing.setPublicationId(updated.getPublicationId());
        existing.setLibraryId(libraryId != null && !libraryId.isBlank() ? libraryId : null);
        existing.setBarcode(updated.getBarcode());
        if (updated.getStatus() != null) existing.setStatus(updated.getStatus());
        ReadableItem savedItem = items.save(existing);
        syncCopyWithPublication(savedItem, oldPublicationId);
        syncCopyWithLibrary(savedItem, libraryId);
        return savedItem;
    }

    public String findLibraryIdForItem(String itemId) {
        if (itemId == null) return null;
        ReadableItem item = items.findById(itemId);
        if (item != null && item.getLibraryId() != null && !item.getLibraryId().isBlank()) return item.getLibraryId();
        for (Library lib : libraries.findAll())
            for (ReadableItem copy : lib.getReadableItems())
                if (itemId.equals(copy.getId())) return lib.getId();
        return null;
    }

    public List<ReadableItem> findAllItems() { return items.findAll(); }

    public ReadableItem findItem(String id) { return items.findById(id); }

    public List<ReadableItem> findItemsByStatus(ReadableItem.Status status) {
        List<ReadableItem> result = new ArrayList<>();
        for (ReadableItem item : items.findAll())
            if (item.getStatus() == status) result.add(item);
        return result;
    }

    public boolean deleteItem(String id) {
        ReadableItem item = items.findById(id);
        if (item == null) return false;
        ensureItemDeletable(item);
        detachCopyFromPublication(id, item.getPublicationId());
        detachItemFromLibraries(id);
        return items.delete(id);
    }

    public Author createAuthor(Author author) {
        if (author.getId() == null || author.getId().isBlank()) author.setId(idGenerator.generateId("auth"));
        else if (authors.findById(author.getId()) != null) throw new IllegalStateException("Author already exists: " + author.getId());
        return authors.save(author);
    }

    public Author updateAuthor(String id, Author updated) {
        Author existing = requireExistingAuthor(id);
        existing.setName(updated.getName());
        return authors.save(existing);
    }

    public Author saveAuthor(Author author) {
        if (author.getId() != null && !author.getId().isBlank() && authors.findById(author.getId()) != null)
            return updateAuthor(author.getId(), author);
        return createAuthor(author);
    }

    public List<Author> findAllAuthors() { return authors.findAll(); }

    public Author findAuthor(String id) { return authors.findById(id); }

    public boolean deleteAuthor(String id) {
        Author author = authors.findById(id);
        if (author == null) return false;
        ensureAuthorDeletable(author);
        return authors.delete(id);
    }

    public BookAuthor linkAuthor(String bookId, String authorId) {
        Publication publication = publications.findById(bookId);
        Author author = authors.findById(authorId);
        if (!(publication instanceof BookDetails book) || author == null) return null;
        for (BookAuthor existing : book.getBookAuthors())
            if (authorId.equals(existing.getAuthorId())) return existing;
        BookAuthor savedLink = bookAuthors.save(new BookAuthor(idGenerator.generateId("ba"), bookId, authorId));
        attachLinkToBookAndAuthor(book, author, savedLink);
        return savedLink;
    }

    public void updateBookPrimaryAuthor(String bookId, String authorId) {
        Publication publication = publications.findById(bookId);
        if (!(publication instanceof BookDetails book)) return;
        for (BookAuthor link : new ArrayList<>(book.getBookAuthors())) unlinkAuthor(link.getId());
        if (authorId != null && !authorId.isBlank()) linkAuthor(bookId, authorId);
    }

    public List<BookAuthor> findAllLinks() { return bookAuthors.findAll(); }

    public boolean unlinkAuthor(String linkId) {
        BookAuthor link = bookAuthors.findById(linkId);
        if (link == null) return false;
        detachLinkFromBookAndAuthor(link);
        return bookAuthors.delete(linkId);
    }

    private BookDetails requireExistingBook(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Book not found: " + id);
        if (!(publications.findById(id) instanceof BookDetails existing)) throw new IllegalArgumentException("Book not found: " + id);
        return existing;
    }

    private MagazineDetails requireExistingMagazine(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Magazine not found: " + id);
        if (!(publications.findById(id) instanceof MagazineDetails existing)) throw new IllegalArgumentException("Magazine not found: " + id);
        return existing;
    }

    private Author requireExistingAuthor(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Author not found: " + id);
        Author existing = authors.findById(id);
        if (existing == null) throw new IllegalArgumentException("Author not found: " + id);
        return existing;
    }

    private ReadableItem requireExistingItem(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Readable item not found: " + id);
        ReadableItem existing = items.findById(id);
        if (existing == null) throw new IllegalArgumentException("Readable item not found: " + id);
        return existing;
    }

    private void requireExistingPublication(String id) {
        if (id == null || id.isBlank() || publications.findById(id) == null)
            throw new IllegalArgumentException("Publication not found: " + id);
    }

    private void requireExistingLibrary(String id) {
        if (id == null || id.isBlank() || libraries.findById(id) == null)
            throw new IllegalArgumentException("Library not found: " + id);
    }

    private void ensureIsbnUnique(String isbn, String excludedId) {
        if (isbn == null || isbn.isBlank()) return;
        String normalized = isbn.trim();
        for (BookDetails book : findAllBooks()) {
            if (excludedId != null && excludedId.equals(book.getId())) continue;
            if (book.getIsbn() != null && normalized.equalsIgnoreCase(book.getIsbn().trim()))
                throw new IllegalStateException("A book with ISBN '" + normalized + "' already exists.");
        }
    }

    private void ensureBarcodeUnique(String barcode, String excludedId) {
        if (barcode == null || barcode.isBlank()) return;
        String normalized = barcode.trim();
        for (ReadableItem item : items.findAll()) {
            if (excludedId != null && excludedId.equals(item.getId())) continue;
            if (item.getBarcode() != null && normalized.equalsIgnoreCase(item.getBarcode().trim()))
                throw new IllegalStateException("A readable item with barcode '" + normalized + "' already exists.");
        }
    }

    private void ensurePublicationDeletable(Publication publication) {
        String id = publication.getId();
        boolean hasCopies = !publication.getCopies().isEmpty()
                || items.findAll().stream().anyMatch(i -> id.equals(i.getPublicationId()));
        if (hasCopies)
            throw new IllegalStateException("Cannot delete publication '" + publication.getTitle()
                    + "' because it still has readable item copies. Delete child items first.");
    }

    private void unlinkAllAuthorsFromBook(BookDetails book) {
        for (BookAuthor link : new ArrayList<>(book.getBookAuthors())) unlinkAuthor(link.getId());
        for (BookAuthor link : bookAuthors.findAll())
            if (book.getId().equals(link.getBookId())) unlinkAuthor(link.getId());
    }

    private void attachCopyToPublication(ReadableItem item) {
        Publication publication = publications.findById(item.getPublicationId());
        if (publication == null) return;
        publication.getCopies().removeIf(c -> item.getId().equals(c.getId()));
        publication.getCopies().add(item);
        publications.save(publication);
    }

    private void syncCopyWithPublication(ReadableItem item, String oldPublicationId) {
        if (oldPublicationId != null && !oldPublicationId.equals(item.getPublicationId()))
            detachCopyFromPublication(item.getId(), oldPublicationId);
        attachCopyToPublication(item);
    }

    private void attachCopyToLibrary(ReadableItem item, String libraryId) {
        if (libraryId == null || libraryId.isBlank()) return;
        Library library = libraries.findById(libraryId);
        if (library == null) return;
        library.getReadableItems().removeIf(c -> item.getId().equals(c.getId()));
        library.getReadableItems().add(item);
        libraries.save(library);
    }

    private void syncCopyWithLibrary(ReadableItem item, String libraryId) {
        for (Library lib : libraries.findAll()) {
            boolean removed = lib.getReadableItems().removeIf(c -> item.getId().equals(c.getId()));
            if (libraryId != null && libraryId.equals(lib.getId())) {
                lib.getReadableItems().add(item);
                libraries.save(lib);
            } else if (removed) libraries.save(lib);
        }
    }

    private void ensureItemDeletable(ReadableItem item) {
        String id = item.getId();
        boolean inLoan = item.getStatus() == ReadableItem.Status.BORROWED
                || loans.findAll().stream().anyMatch(l -> l.getItems().stream().anyMatch(i -> id.equals(i.getId())));
        boolean inReservation = item.getStatus() == ReadableItem.Status.RESERVED
                || reservations.findAll().stream().anyMatch(r -> id.equals(r.getReadableItemId()));
        if (inLoan || inReservation)
            throw new IllegalStateException("Cannot delete readable item '" + item.getBarcode()
                    + "' because it is referenced by a loan or reservation. Delete the loan/reservation first.");
    }

    private void detachCopyFromPublication(String itemId, String publicationId) {
        if (publicationId == null) return;
        Publication publication = publications.findById(publicationId);
        if (publication == null) return;
        publication.getCopies().removeIf(c -> itemId.equals(c.getId()));
        publications.save(publication);
    }

    private void detachItemFromLibraries(String itemId) {
        for (Library library : libraries.findAll())
            if (library.getReadableItems().removeIf(c -> itemId.equals(c.getId()))) libraries.save(library);
    }

    private void ensureAuthorDeletable(Author author) {
        String id = author.getId();
        boolean hasBooks = !author.getBooks().isEmpty()
                || bookAuthors.findAll().stream().anyMatch(ba -> id.equals(ba.getAuthorId()));
        if (hasBooks)
            throw new IllegalStateException("Cannot delete author '" + author.getName()
                    + "' because they still have linked books. Delete or unlink their books first.");
    }

    private void attachLinkToBookAndAuthor(BookDetails book, Author author, BookAuthor link) {
        book.getBookAuthors().add(link);
        publications.save(book);
        author.getBooks().add(link);
        authors.save(author);
    }

    private void detachLinkFromBookAndAuthor(BookAuthor link) {
        String linkId = link.getId();
        Publication publication = publications.findById(link.getBookId());
        if (publication instanceof BookDetails book) {
            book.getBookAuthors().removeIf(ba -> linkId.equals(ba.getId()));
            publications.save(book);
        }
        Author author = authors.findById(link.getAuthorId());
        if (author != null) {
            author.getBooks().removeIf(ba -> linkId.equals(ba.getId()));
            authors.save(author);
        }
    }
}
