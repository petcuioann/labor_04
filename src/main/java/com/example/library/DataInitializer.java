package com.example.library;

import com.example.library.model.Author;
import com.example.library.model.BookAuthor;
import com.example.library.model.BookDetails;
import com.example.library.model.Library;
import com.example.library.model.Loan;
import com.example.library.model.MagazineDetails;
import com.example.library.model.Member;
import com.example.library.model.ReadableItem;
import com.example.library.model.Reservation;
import com.example.library.repository.CrudRepository;
import com.example.library.service.CatalogService;
import com.example.library.service.CirculationService;
import com.example.library.service.IdGenerator;
import com.example.library.service.LibraryService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final LibraryService libraryService;
    private final CatalogService catalogService;
    private final CirculationService circulationService;
    private final CrudRepository<BookAuthor> bookAuthorRepository;
    private final CrudRepository<Loan> loanRepository;
    private final CrudRepository<Reservation> reservationRepository;
    private final CrudRepository<Member> memberRepository;
    private final IdGenerator idGenerator;

    public DataInitializer(
            LibraryService libraryService,
            CatalogService catalogService,
            CirculationService circulationService,
            CrudRepository<BookAuthor> bookAuthorRepository,
            CrudRepository<Loan> loanRepository,
            CrudRepository<Reservation> reservationRepository,
            CrudRepository<Member> memberRepository,
            IdGenerator idGenerator) {
        this.libraryService = libraryService;
        this.catalogService = catalogService;
        this.circulationService = circulationService;
        this.bookAuthorRepository = bookAuthorRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
        this.memberRepository = memberRepository;
        this.idGenerator = idGenerator;
    }

    @Override
    public void run(String... args) {
        if (!libraryService.findAllLibraries().isEmpty()) {
            return;
        }

        // 10 Libraries (last library has no members/items for easy delete testing)
        String[][] libData = {
            {"Central University Library", "Str. Clinicilor 2"},
            {"Mathematics & CS Branch", "Str. Mihail Kogalniceanu 1"},
            {"Observator Campus Library", "Str. Observatorului 34"},
            {"Hasdeu Student Reading Room", "Str. Bogdan Petriceicu Hasdeu 45"},
            {"Physics & Chemistry Branch", "Str. Arany Janos 11"},
            {"History & Philosophy Archive", "Str. Napoca 15"},
            {"Letters & Linguistics Library", "Str. Horea 31"},
            {"Economics & Business Hub", "Str. Teodor Mihali 58"},
            {"Law Faculty Reference Library", "Str. Avram Iancu 11"},
            {"Digital Annex Branch", "Bd. 21 Decembrie 1989 104"}
        };
        List<Library> libs = new ArrayList<>();
        for (String[] l : libData) {
            libs.add(libraryService.saveLibrary(new Library(null, l[0], l[1])));
        }

        // 10 Authors (last author has no linked books for easy delete testing)
        String[] authorNames = {
            "George Orwell",
            "J.R.R. Tolkien",
            "Robert C. Martin",
            "Martin Fowler",
            "Joshua Bloch",
            "Donald E. Knuth",
            "Thomas H. Cormen",
            "Erich Gamma",
            "Brian Goetz",
            "Bjarne Stroustrup"
        };
        List<Author> authors = new ArrayList<>();
        for (String name : authorNames) {
            authors.add(catalogService.saveAuthor(new Author(null, name)));
        }

        // 10 Books + 2 Magazines = 12 Publications (last book has no copies)
        Object[][] bookData = {
            {"1984", "978-0451524935", 328},
            {"The Hobbit", "978-0547928227", 310},
            {"Clean Code", "978-0132350884", 464},
            {"Refactoring", "978-0134757599", 448},
            {"Effective Java", "978-0134685991", 416},
            {"The Art of Computer Programming Vol. 1", "978-0201896831", 672},
            {"Introduction to Algorithms", "978-0262046305", 1312},
            {"Design Patterns", "978-0201633610", 395},
            {"Java Concurrency in Practice", "978-0321349606", 432},
            {"The C++ Programming Language", "978-0321563842", 1376}
        };
        List<BookDetails> books = new ArrayList<>();
        for (Object[] b : bookData) {
            books.add(catalogService.saveBook(new BookDetails(null, (String) b[0], (String) b[1], (Integer) b[2])));
        }
        catalogService.saveMagazine(new MagazineDetails(null, "Nature Vol. 612", "Springer Nature", 612));
        catalogService.saveMagazine(new MagazineDetails(null, "IEEE Software Vol. 41", "IEEE Computer Society", 41));

        // 10 BookAuthor links
        int[][] linkIndices = {
            {0, 0}, {1, 1}, {2, 2}, {3, 3}, {4, 4},
            {5, 5}, {6, 6}, {7, 7}, {8, 8}, {7, 3}
        };
        for (int[] lk : linkIndices) {
            BookDetails book = books.get(lk[0]);
            Author author = authors.get(lk[1]);
            BookAuthor savedLink = bookAuthorRepository.save(
                    new BookAuthor(idGenerator.generateId("ba"), book.getId(), author.getId()));
            book.getBookAuthors().add(savedLink);
            catalogService.saveBook(book);
            author.getBooks().add(savedLink);
            catalogService.saveAuthor(author);
        }

        // 14 ReadableItems across books 0..8 and libraries 0..8
        Object[][] copyData = {
            {0, "BC-101", 0}, {1, "BC-102", 0}, {2, "BC-103", 1}, {3, "BC-104", 1},
            {4, "BC-105", 2}, {5, "BC-106", 2}, {6, "BC-107", 3}, {7, "BC-108", 4},
            {8, "BC-109", 5}, {0, "BC-110", 6}, {1, "BC-111", 7}, {2, "BC-112", 8},
            {3, "BC-113", 0}, {4, "BC-114", 1}
        };
        List<ReadableItem> items = new ArrayList<>();
        for (Object[] c : copyData) {
            BookDetails book = books.get((Integer) c[0]);
            Library lib = libs.get((Integer) c[2]);
            items.add(catalogService.addCopy(new ReadableItem(null, book.getId(), (String) c[1]), lib.getId()));
        }

        // 10 Members (last member has no loans or reservations)
        Object[][] memberData = {
            {"Alice Martin", "alice.martin@example.org", 0},
            {"Bob Carter", "bob.carter@example.org", 0},
            {"Clara Novak", "clara.novak@example.org", 1},
            {"David Reed", "david.reed@example.org", 1},
            {"Emma Clark", "emma.clark@example.org", 2},
            {"Frank Miller", "frank.miller@example.org", 3},
            {"Grace Evans", "grace.evans@example.org", 4},
            {"Henry Brooks", "henry.brooks@example.org", 5},
            {"Iris Bennett", "iris.bennett@example.org", 6},
            {"Jack Foster", "jack.foster@example.org", 7}
        };
        List<Member> members = new ArrayList<>();
        for (Object[] m : memberData) {
            Library lib = libs.get((Integer) m[2]);
            members.add(libraryService.registerMember(new Member(null, ((String) m[0]).trim(), (String) m[1], lib.getId())));
        }

        // 10 Loans (first 8 returned; last 2 active on items 8, 9)
        LocalDate baseDate = LocalDate.of(2026, 10, 1);
        for (int i = 0; i < 8; i++) {
            Member mem = members.get(i);
            ReadableItem item = items.get(i);
            Loan loan = new Loan(idGenerator.generateId("loan"), mem.getId(), baseDate.plusDays(i + 1), baseDate.plusDays(i + 15));
            loan.setReturnDate(baseDate.plusDays(i + 11));
            loan.getItems().add(item);
            Loan saved = loanRepository.save(loan);
            mem.getLoans().add(saved);
            memberRepository.save(mem);
        }

        // Active loans 9 and 10
        for (int i = 8; i <= 9; i++) {
            Member mem = members.get(i - 1);
            ReadableItem item = items.get(i);
            item.setStatus(ReadableItem.Status.BORROWED);
            catalogService.updateCopy(item, catalogService.findLibraryIdForItem(item.getId()));

            Loan loan = new Loan(idGenerator.generateId("loan"), mem.getId(), LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 24));
            loan.getItems().add(item);
            Loan saved = loanRepository.save(loan);
            mem.getLoans().add(saved);
            memberRepository.save(mem);
        }

        // 10 Reservations (first 8 completed/cancelled; last 2 active on items 10, 11)
        for (int i = 0; i < 8; i++) {
            Member mem = members.get(i);
            ReadableItem item = items.get(i);
            Reservation res = new Reservation(idGenerator.generateId("res"), mem.getId(), item.getId(), baseDate.plusDays(i + 1));
            res.setStatus(i % 2 == 1 ? Reservation.Status.COMPLETED : Reservation.Status.CANCELLED);
            Reservation saved = reservationRepository.save(res);
            mem.getReservations().add(saved);
            memberRepository.save(mem);
        }

        for (int i = 8; i <= 9; i++) {
            Member mem = members.get(i - 1);
            ReadableItem item = items.get(i + 2); // items 10, 11
            item.setStatus(ReadableItem.Status.RESERVED);
            catalogService.updateCopy(item, catalogService.findLibraryIdForItem(item.getId()));

            Reservation res = new Reservation(idGenerator.generateId("res"), mem.getId(), item.getId(), LocalDate.of(2026, 11, 12));
            res.setStatus(Reservation.Status.ACTIVE);
            Reservation saved = reservationRepository.save(res);
            mem.getReservations().add(saved);
            memberRepository.save(mem);
        }
    }
}
