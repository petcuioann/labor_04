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
        if (library.getId() == null || library.getId().isBlank()) {
            library.setId(idGenerator.generateId("lib"));
        } else if (libraries.findById(library.getId()) != null) {
            throw new IllegalStateException("Library already exists: " + library.getId());
        }
        return libraries.save(library);
    }

    public Library updateLibrary(String id, Library updated) {
        if (id == null || id.isBlank() || libraries.findById(id) == null) {
            throw new IllegalArgumentException("Library not found: " + id);
        }
        Library existing = libraries.findById(id);
        existing.setName(updated.getName());
        existing.setAddress(updated.getAddress());
        return libraries.save(existing);
    }

    public Library saveLibrary(Library library) {
        if (library.getId() != null && !library.getId().isBlank() && libraries.findById(library.getId()) != null) {
            return updateLibrary(library.getId(), library);
        }
        return createLibrary(library);
    }

    public List<Library> findAllLibraries() {
        return libraries.findAll();
    }

    public Library findLibrary(String id) {
        return libraries.findById(id);
    }

    public boolean deleteLibrary(String id) {
        Library library = libraries.findById(id);
        if (library == null) {
            return false;
        }
        boolean hasMembers = !library.getMembers().isEmpty()
                || !findMembersByLibrary(id).isEmpty();
        boolean hasItems = !library.getReadableItems().isEmpty();
        if (hasMembers || hasItems) {
            throw new IllegalStateException(
                    "Cannot delete library '" + library.getName()
                            + "' because it still has linked members or readable items. Delete child entities first.");
        }
        return libraries.delete(id);
    }

    public Member registerMember(Member member) {
        if (member.getId() == null || member.getId().isBlank()) {
            member.setId(idGenerator.generateId("mem"));
        } else if (members.findById(member.getId()) != null) {
            throw new IllegalStateException("Member already exists: " + member.getId());
        }
        Member savedMember = members.save(member);

        Library library = libraries.findById(savedMember.getLibraryId());
        if (library != null) {
            library.getMembers().removeIf(m -> savedMember.getId().equals(m.getId()));
            library.getMembers().add(savedMember);
            libraries.save(library);
        }
        return savedMember;
    }

    public Member updateMember(String id, Member updated) {
        if (id == null || id.isBlank() || members.findById(id) == null) {
            throw new IllegalArgumentException("Member not found: " + id);
        }
        Member existing = members.findById(id);
        String oldLibraryId = existing.getLibraryId();

        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setLibraryId(updated.getLibraryId());

        Member savedMember = members.save(existing);

        if (oldLibraryId != null && !oldLibraryId.equals(savedMember.getLibraryId())) {
            Library oldLibrary = libraries.findById(oldLibraryId);
            if (oldLibrary != null) {
                oldLibrary.getMembers().removeIf(m -> savedMember.getId().equals(m.getId()));
                libraries.save(oldLibrary);
            }
        }

        Library library = libraries.findById(savedMember.getLibraryId());
        if (library != null) {
            library.getMembers().removeIf(m -> savedMember.getId().equals(m.getId()));
            library.getMembers().add(savedMember);
            libraries.save(library);
        }
        return savedMember;
    }

    public List<Member> findAllMembers() {
        return members.findAll();
    }

    public Member findMember(String id) {
        return members.findById(id);
    }

    public List<Member> findMembersByLibrary(String libraryId) {
        List<Member> result = new ArrayList<>();
        for (Member member : members.findAll()) {
            if (libraryId != null && libraryId.equals(member.getLibraryId())) {
                result.add(member);
            }
        }
        return result;
    }

    public boolean deleteMember(String id) {
        Member member = members.findById(id);
        if (member == null) {
            return false;
        }
        boolean hasLoans = !member.getLoans().isEmpty()
                || loans.findAll().stream().anyMatch(l -> id.equals(l.getMemberId()));
        boolean hasReservations = !member.getReservations().isEmpty()
                || reservations.findAll().stream().anyMatch(r -> id.equals(r.getMemberId()));
        if (hasLoans || hasReservations) {
            throw new IllegalStateException(
                    "Cannot delete member '" + member.getName()
                            + "' because they still have loans or reservations. Delete child entities first.");
        }

        Library library = libraries.findById(member.getLibraryId());
        if (library != null) {
            library.getMembers().removeIf(m -> id.equals(m.getId()));
            libraries.save(library);
        }
        return members.delete(id);
    }
}
