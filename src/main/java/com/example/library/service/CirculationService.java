package com.example.library.service;

import com.example.library.model.Library;
import com.example.library.model.Loan;
import com.example.library.model.Member;
import com.example.library.model.Publication;
import com.example.library.model.ReadableItem;
import com.example.library.model.Reservation;
import com.example.library.repository.CrudRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CirculationService {
    private final CrudRepository<Loan> loans;
    private final CrudRepository<Reservation> reservations;
    private final CrudRepository<Member> members;
    private final CrudRepository<ReadableItem> items;
    private final CrudRepository<Publication> publications;
    private final CrudRepository<Library> libraries;
    private final IdGenerator idGenerator;

    public CirculationService(
            CrudRepository<Loan> loans,
            CrudRepository<Reservation> reservations,
            CrudRepository<Member> members,
            CrudRepository<ReadableItem> items,
            CrudRepository<Publication> publications,
            CrudRepository<Library> libraries) {
        this(loans, reservations, members, items, publications, libraries, new IdGenerator());
    }

    @Autowired
    public CirculationService(
            CrudRepository<Loan> loans,
            CrudRepository<Reservation> reservations,
            CrudRepository<Member> members,
            CrudRepository<ReadableItem> items,
            CrudRepository<Publication> publications,
            CrudRepository<Library> libraries,
            IdGenerator idGenerator) {
        this.loans = loans;
        this.reservations = reservations;
        this.members = members;
        this.items = items;
        this.publications = publications;
        this.libraries = libraries;
        this.idGenerator = idGenerator;
    }

    public Reservation reserve(String memberId, String itemId) {
        Member member = requireExistingMember(memberId);
        ReadableItem item = requireExistingItem(itemId);
        if (!item.isAvailable())
            throw new IllegalStateException("Readable item '" + item.getBarcode() + "' is not available for reservation.");

        item.setStatus(ReadableItem.Status.RESERVED);
        saveAndSyncItem(item);

        Reservation reservation = new Reservation(idGenerator.generateId("res"), memberId, itemId, LocalDate.now());
        Reservation savedReservation = reservations.save(reservation);
        syncMemberReservation(member, savedReservation);
        return savedReservation;
    }

    public Reservation updateReservation(Reservation updated) {
        Reservation existing = requireExistingReservation(updated != null ? updated.getId() : null);
        Member targetMember = requireExistingMember(updated.getMemberId());
        ReadableItem targetItem = requireExistingItem(updated.getReadableItemId());
        String oldMemberId = existing.getMemberId();
        String oldItemId = existing.getReadableItemId();
        Reservation.Status targetStatus = updated.getStatus() != null ? updated.getStatus() : existing.getStatus();

        if (targetStatus == Reservation.Status.ACTIVE
                && (!targetItem.getId().equals(oldItemId) || existing.getStatus() != Reservation.Status.ACTIVE)
                && !targetItem.isAvailable())
            throw new IllegalStateException("Readable item '" + targetItem.getBarcode() + "' is not available for reservation.");

        existing.setMemberId(targetMember.getId());
        existing.setReadableItemId(targetItem.getId());
        if (updated.getDate() != null) existing.setDate(updated.getDate());
        existing.setStatus(targetStatus);

        syncReservationItemStatuses(oldItemId, existing);
        Reservation saved = reservations.save(existing);

        if (oldMemberId != null && !oldMemberId.equals(saved.getMemberId()))
            detachMemberReservation(saved.getId(), oldMemberId);
        syncMemberReservation(targetMember, saved);
        return saved;
    }

    public Reservation cancelReservation(String id) {
        Reservation reservation = reservations.findById(id);
        if (reservation == null || !reservation.isActive()) return null;

        reservation.setStatus(Reservation.Status.CANCELLED);
        Reservation saved = reservations.save(reservation);
        releaseReservedItem(saved.getReadableItemId());
        syncMemberReservation(members.findById(saved.getMemberId()), saved);
        return saved;
    }

    public boolean deleteReservation(String id) {
        Reservation reservation = reservations.findById(id);
        if (reservation == null) return false;
        if (reservation.isActive()) releaseReservedItem(reservation.getReadableItemId());
        detachMemberReservation(id, reservation.getMemberId());
        detachReservationFromLoans(id);
        return reservations.delete(id);
    }

    public List<Reservation> findAllReservations() { return reservations.findAll(); }

    public Reservation findReservation(String id) { return reservations.findById(id); }

    public Loan borrow(String memberId, List<String> itemIds, LocalDate dueDate) {
        Member member = requireExistingMember(memberId);
        if (itemIds == null || itemIds.isEmpty())
            throw new IllegalArgumentException("At least one readable item must be selected.");
        LocalDate loanDate = LocalDate.now();
        validateLoanDates(loanDate, dueDate, null);

        List<ReadableItem> borrowedItems = collectAndMarkBorrowedItems(itemIds);
        Loan loan = new Loan(idGenerator.generateId("loan"), memberId, loanDate, dueDate);
        loan.getItems().addAll(borrowedItems);
        Loan savedLoan = loans.save(loan);
        syncMemberLoan(member, savedLoan);
        return savedLoan;
    }

    public Loan updateLoan(String id, String memberId, LocalDate date, LocalDate dueDate, LocalDate returnDate) {
        Loan existing = requireExistingLoan(id);
        Member targetMember = requireExistingMember(memberId);
        LocalDate effectiveDate = date != null ? date : existing.getDate();
        validateLoanDates(effectiveDate, dueDate, returnDate);
        String oldMemberId = existing.getMemberId();
        boolean wasReturned = existing.isReturned();

        existing.setMemberId(targetMember.getId());
        existing.setDate(effectiveDate);
        existing.setDueDate(dueDate);
        existing.setReturnDate(returnDate);

        if (!wasReturned && existing.isReturned()) updateLoanItemsStatus(existing, ReadableItem.Status.AVAILABLE);
        else if (wasReturned && !existing.isReturned()) updateLoanItemsStatus(existing, ReadableItem.Status.BORROWED);

        Loan saved = loans.save(existing);

        if (oldMemberId != null && !oldMemberId.equals(targetMember.getId())) detachMemberLoan(id, oldMemberId);
        syncMemberLoan(targetMember, saved);
        return saved;
    }

    public Loan returnLoan(String id) {
        Loan loan = loans.findById(id);
        if (loan == null || loan.isReturned()) return null;

        loan.setReturnDate(LocalDate.now());
        updateLoanItemsStatus(loan, ReadableItem.Status.AVAILABLE);
        Loan saved = loans.save(loan);
        syncMemberLoan(members.findById(saved.getMemberId()), saved);
        return saved;
    }

    public boolean deleteLoan(String id) {
        Loan loan = loans.findById(id);
        if (loan == null) return false;
        if (!loan.getReservations().isEmpty())
            throw new IllegalStateException("Cannot delete loan '" + loan.getId()
                    + "' because it still has linked reservations. Delete child reservations first.");
        if (!loan.isReturned()) updateLoanItemsStatus(loan, ReadableItem.Status.AVAILABLE);
        detachMemberLoan(id, loan.getMemberId());
        return loans.delete(id);
    }

    public List<Loan> findAllLoans() { return loans.findAll(); }

    public Loan findLoan(String id) { return loans.findById(id); }

    public List<Loan> findLoansByMember(String memberId) {
        List<Loan> result = new ArrayList<>();
        for (Loan loan : loans.findAll())
            if (memberId != null && memberId.equals(loan.getMemberId())) result.add(loan);
        return result;
    }

    public List<Loan> findOverdueLoans() {
        LocalDate today = LocalDate.now();
        List<Loan> result = new ArrayList<>();
        for (Loan loan : loans.findAll())
            if (loan.isOverdue(today)) result.add(loan);
        return result;
    }

    private Member requireExistingMember(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Member not found: " + id);
        Member existing = members.findById(id);
        if (existing == null) throw new IllegalArgumentException("Member not found: " + id);
        return existing;
    }

    private ReadableItem requireExistingItem(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Readable item not found: " + id);
        ReadableItem existing = items.findById(id);
        if (existing == null) throw new IllegalArgumentException("Readable item not found: " + id);
        return existing;
    }

    private void validateLoanDates(LocalDate loanDate, LocalDate dueDate, LocalDate returnDate) {
        if (dueDate == null || loanDate == null || !dueDate.isAfter(loanDate))
            throw new IllegalArgumentException("Due date must be after loan date.");
        if (returnDate != null && returnDate.isBefore(loanDate))
            throw new IllegalArgumentException("Return date cannot be before loan date.");
    }

    private Reservation requireExistingReservation(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Reservation not found: " + id);
        Reservation existing = reservations.findById(id);
        if (existing == null) throw new IllegalArgumentException("Reservation not found: " + id);
        return existing;
    }

    private Loan requireExistingLoan(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Loan not found: " + id);
        Loan existing = loans.findById(id);
        if (existing == null) throw new IllegalArgumentException("Loan not found: " + id);
        return existing;
    }

    private void saveAndSyncItem(ReadableItem item) {
        ReadableItem saved = items.save(item);
        syncItemInPublication(saved);
        syncItemInLibraries(saved);
    }

    private void syncItemInPublication(ReadableItem saved) {
        Publication pub = publications.findById(saved.getPublicationId());
        if (pub == null) return;
        for (int i = 0; i < pub.getCopies().size(); i++) {
            if (!saved.getId().equals(pub.getCopies().get(i).getId())) continue;
            pub.getCopies().set(i, saved);
            publications.save(pub);
            break;
        }
    }

    private void syncItemInLibraries(ReadableItem saved) {
        for (Library lib : libraries.findAll()) {
            for (int i = 0; i < lib.getReadableItems().size(); i++) {
                if (!saved.getId().equals(lib.getReadableItems().get(i).getId())) continue;
                lib.getReadableItems().set(i, saved);
                libraries.save(lib);
                break;
            }
        }
    }

    private void syncMemberReservation(Member member, Reservation reservation) {
        if (member == null) return;
        member.getReservations().removeIf(r -> reservation.getId().equals(r.getId()));
        member.getReservations().add(reservation);
        members.save(member);
    }

    private void detachMemberReservation(String reservationId, String memberId) {
        if (memberId == null) return;
        Member member = members.findById(memberId);
        if (member == null) return;
        member.getReservations().removeIf(r -> reservationId.equals(r.getId()));
        members.save(member);
    }

    private void syncMemberLoan(Member member, Loan loan) {
        if (member == null) return;
        member.getLoans().removeIf(l -> loan.getId().equals(l.getId()));
        member.getLoans().add(loan);
        members.save(member);
    }

    private void detachMemberLoan(String loanId, String memberId) {
        if (memberId == null) return;
        Member member = members.findById(memberId);
        if (member == null) return;
        member.getLoans().removeIf(l -> loanId.equals(l.getId()));
        members.save(member);
    }

    private void syncReservationItemStatuses(String oldItemId, Reservation reservation) {
        if (oldItemId != null && !oldItemId.equals(reservation.getReadableItemId())) {
            ReadableItem oldItem = items.findById(oldItemId);
            if (oldItem != null && oldItem.getStatus() == ReadableItem.Status.RESERVED) {
                oldItem.setStatus(ReadableItem.Status.AVAILABLE);
                saveAndSyncItem(oldItem);
            }
        }
        ReadableItem newItem = items.findById(reservation.getReadableItemId());
        if (newItem == null) return;
        if (reservation.getStatus() == Reservation.Status.ACTIVE) newItem.setStatus(ReadableItem.Status.RESERVED);
        else if (newItem.getStatus() == ReadableItem.Status.RESERVED) newItem.setStatus(ReadableItem.Status.AVAILABLE);
        saveAndSyncItem(newItem);
    }

    private void releaseReservedItem(String itemId) {
        if (itemId == null) return;
        ReadableItem item = items.findById(itemId);
        if (item == null) return;
        item.setStatus(ReadableItem.Status.AVAILABLE);
        saveAndSyncItem(item);
    }

    private void detachReservationFromLoans(String reservationId) {
        for (Loan loan : loans.findAll())
            if (loan.getReservations().removeIf(r -> reservationId.equals(r.getId()))) loans.save(loan);
    }

    private List<ReadableItem> collectAndMarkBorrowedItems(List<String> itemIds) {
        List<ReadableItem> itemsToBorrow = new ArrayList<>();
        for (String itemId : itemIds) {
            ReadableItem item = requireExistingItem(itemId);
            if (!item.isAvailable())
                throw new IllegalStateException("Readable item '" + item.getBarcode() + "' is not available for borrowing.");
            itemsToBorrow.add(item);
        }
        for (ReadableItem item : itemsToBorrow) {
            item.setStatus(ReadableItem.Status.BORROWED);
            saveAndSyncItem(item);
        }
        return itemsToBorrow;
    }

    private void updateLoanItemsStatus(Loan loan, ReadableItem.Status status) {
        for (ReadableItem loanItem : loan.getItems()) {
            ReadableItem item = items.findById(loanItem.getId());
            if (item != null) {
                item.setStatus(status);
                saveAndSyncItem(item);
            }
            loanItem.setStatus(status);
        }
    }
}
