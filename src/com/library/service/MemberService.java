package com.library.service;

import com.library.exception.DuplicateRecordException;
import com.library.exception.InvalidInputException;
import com.library.exception.RecordNotFoundException;
import com.library.model.Member;
import com.library.storage.FileManager;
import com.library.util.ValidationUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * MemberService - Business Logic Layer for member operations.
 * Handles register, update, delete, search, and retrieval of members.
 */
public class MemberService {

    private final FileManager fileManager;
    private List<Member> members;

    public MemberService(FileManager fileManager) {
        this.fileManager = fileManager;
        this.members = fileManager.readMembers();
    }

    /** Reload members from file */
    public void reload() {
        this.members = fileManager.readMembers();
    }

    /** Get all members */
    public List<Member> getAllMembers() {
        return new ArrayList<>(members);
    }

    /**
     * Register a new member after validation and duplicate check.
     */
    public void addMember(Member member)
            throws InvalidInputException, DuplicateRecordException {
        ValidationUtil.validateMember(member);
        if (findById(member.getMemberId()) != null) {
            throw new DuplicateRecordException(
                "Member ID '" + member.getMemberId() + "' already exists.");
        }
        members.add(member);
        fileManager.writeMembers(members);
    }

    /**
     * Update an existing member by ID.
     */
    public void updateMember(Member updatedMember)
            throws InvalidInputException, RecordNotFoundException {
        ValidationUtil.validateMember(updatedMember);
        boolean found = false;
        for (int i = 0; i < members.size(); i++) {
            if (members.get(i).getMemberId().equalsIgnoreCase(
                    updatedMember.getMemberId())) {
                members.set(i, updatedMember);
                found = true;
                break;
            }
        }
        if (!found) {
            throw new RecordNotFoundException(
                "Member ID '" + updatedMember.getMemberId() + "' not found.");
        }
        fileManager.writeMembers(members);
    }

    /**
     * Delete a member by ID.
     */
    public void deleteMember(String memberId) throws RecordNotFoundException {
        Member member = findById(memberId);
        if (member == null) {
            throw new RecordNotFoundException(
                "Member ID '" + memberId + "' not found.");
        }
        members.remove(member);
        fileManager.writeMembers(members);
    }

    /**
     * Find a member by exact ID (case-insensitive).
     */
    public Member findById(String memberId) {
        return members.stream()
            .filter(m -> m.getMemberId().equalsIgnoreCase(memberId))
            .findFirst()
            .orElse(null);
    }

    /**
     * Search members by keyword (name, email, phone, or ID).
     */
    public List<Member> search(String keyword) {
        String kw = keyword.toLowerCase();
        return members.stream()
            .filter(m -> m.getName().toLowerCase().contains(kw)
                      || m.getEmail().toLowerCase().contains(kw)
                      || m.getPhone().contains(kw)
                      || m.getMemberId().toLowerCase().contains(kw))
            .collect(Collectors.toList());
    }

    /** Count total members */
    public int countTotal() { return members.size(); }
}
