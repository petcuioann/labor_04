package com.example.library.service;

import com.example.library.model.Library;
import com.example.library.model.Loan;
import com.example.library.model.Member;
import com.example.library.model.Reservation;
import com.example.library.repository.CrudRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LibraryService {
    private final CrudRepository<Library> libraries;
    private final CrudRepository<Member> members;
    private final CrudRepository<Loan> loans;
    private final CrudRepository<Reservation> reservations;
    private final IdGenerator idGenerator;

    public LibraryService(
            CrudRepository<Library> libraries,
            CrudRepository<Member> members,
            CrudRepository<Loan> loans,
            CrudRepository<Reservation> reservations) {
        this(libraries, members, loans, reservations, new IdGenerator());
    }

    @Autowired
    public LibraryService(
            CrudRepository<Library> libraries,
            CrudRepository<Member> members,
            CrudRepository<Loan> loans,
            CrudRepository<Reservation> reservations,
            IdGenerator idGenerator) {
        this.libraries = libraries;
        this.members = members;
        this.loans = loans;
        this.reservations = reservations;
        this.idGenerator = idGenerator;
    }

    public Library createLibrary(Library library) {
        if (library.getId() == null || library.getId().isBlank()) library.setId(idGenerator.generateId("lib"));
        else if (libraries.findById(library.getId()) != null) throw new IllegalStateException("Library already exists: " + library.getId());
        return libraries.save(library);
    }

    public Library updateLibrary(String id, Library updated) {
        Library existing = requireExistingLibrary(id);
        existing.setName(updated.getName());
        existing.setAddress(updated.getAddress());
        return libraries.save(existing);
    }

    public Library saveLibrary(Library library) {
        if (library.getId() != null && !library.getId().isBlank() && libraries.findById(library.getId()) != null)
            return updateLibrary(library.getId(), library);
        return createLibrary(library);
    }

    public List<Library> findAllLibraries() { return libraries.findAll(); }

    public Library findLibrary(String id) { return libraries.findById(id); }

    public boolean deleteLibrary(String id) {
        Library library = libraries.findById(id);
        if (library == null) return false;
        ensureLibraryDeletable(library);
        return libraries.delete(id);
    }

    public Member registerMember(Member member) {
        requireExistingLibrary(member.getLibraryId());
        ensureEmailUnique(member.getEmail(), null);
        if (member.getId() == null || member.getId().isBlank()) member.setId(idGenerator.generateId("mem"));
        else if (members.findById(member.getId()) != null) throw new IllegalStateException("Member already exists: " + member.getId());
        Member savedMember = members.save(member);
        attachMemberToLibrary(savedMember, savedMember.getLibraryId());
        return savedMember;
    }

    public Member updateMember(String id, Member updated) {
        Member existing = requireExistingMember(id);
        requireExistingLibrary(updated.getLibraryId());
        ensureEmailUnique(updated.getEmail(), id);
        String oldLibraryId = existing.getLibraryId();
        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setLibraryId(updated.getLibraryId());
        Member savedMember = members.save(existing);
        syncMemberLibrary(savedMember, oldLibraryId);
        return savedMember;
    }

    public List<Member> findAllMembers() { return members.findAll(); }

    public Member findMember(String id) { return members.findById(id); }

    public List<Member> findMembersByLibrary(String libraryId) {
        List<Member> result = new ArrayList<>();
        for (Member member : members.findAll())
            if (libraryId != null && libraryId.equals(member.getLibraryId())) result.add(member);
        return result;
    }

    public boolean deleteMember(String id) {
        Member member = members.findById(id);
        if (member == null) return false;
        ensureMemberDeletable(member);
        detachMemberFromLibrary(id, member.getLibraryId());
        return members.delete(id);
    }

    private Library requireExistingLibrary(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Library not found: " + id);
        Library existing = libraries.findById(id);
        if (existing == null) throw new IllegalArgumentException("Library not found: " + id);
        return existing;
    }

    private Member requireExistingMember(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Member not found: " + id);
        Member existing = members.findById(id);
        if (existing == null) throw new IllegalArgumentException("Member not found: " + id);
        return existing;
    }

    private void ensureEmailUnique(String email, String excludedId) {
        if (email == null || email.isBlank()) return;
        String normalized = email.trim();
        for (Member member : members.findAll()) {
            if (excludedId != null && excludedId.equals(member.getId())) continue;
            if (member.getEmail() != null && normalized.equalsIgnoreCase(member.getEmail().trim()))
                throw new IllegalStateException("A member with email '" + normalized + "' already exists.");
        }
    }

    private void ensureLibraryDeletable(Library library) {
        boolean hasMembers = !library.getMembers().isEmpty() || !findMembersByLibrary(library.getId()).isEmpty();
        boolean hasItems = !library.getReadableItems().isEmpty();
        if (hasMembers || hasItems)
            throw new IllegalStateException("Cannot delete library '" + library.getName()
                    + "' because it still has linked members or readable items. Delete child entities first.");
    }

    private void ensureMemberDeletable(Member member) {
        String id = member.getId();
        boolean hasLoans = !member.getLoans().isEmpty() || loans.findAll().stream().anyMatch(l -> id.equals(l.getMemberId()));
        boolean hasReservations = !member.getReservations().isEmpty() || reservations.findAll().stream().anyMatch(r -> id.equals(r.getMemberId()));
        if (hasLoans || hasReservations)
            throw new IllegalStateException("Cannot delete member '" + member.getName()
                    + "' because they still have loans or reservations. Delete child entities first.");
    }

    private void attachMemberToLibrary(Member member, String libraryId) {
        if (libraryId == null || libraryId.isBlank()) return;
        Library library = libraries.findById(libraryId);
        if (library == null) return;
        library.getMembers().removeIf(m -> member.getId().equals(m.getId()));
        library.getMembers().add(member);
        libraries.save(library);
    }

    private void detachMemberFromLibrary(String memberId, String libraryId) {
        if (libraryId == null || libraryId.isBlank()) return;
        Library library = libraries.findById(libraryId);
        if (library == null) return;
        library.getMembers().removeIf(m -> memberId.equals(m.getId()));
        libraries.save(library);
    }

    private void syncMemberLibrary(Member member, String oldLibraryId) {
        if (oldLibraryId != null && !oldLibraryId.equals(member.getLibraryId()))
            detachMemberFromLibrary(member.getId(), oldLibraryId);
        attachMemberToLibrary(member, member.getLibraryId());
    }
}
