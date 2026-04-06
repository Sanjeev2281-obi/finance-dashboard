package com.example.service;


import com.example.dto.DashboardSummary;
import com.example.dto.FinancialRecordDto;
import com.example.dto.PagedResponse;
import com.example.entity.FinancialRecord;
import com.example.entity.FinancialRecord.RecordType;
import com.example.entity.User;
import com.example.exception.AccessDeniedException;
import com.example.exception.ResourceNotFoundException;
import com.example.repository.FinancialRecordRepository;
import com.example.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class FinancialRecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    public PagedResponse<FinancialRecordDto.Response> getRecords(
            RecordType type, LocalDate from, LocalDate to, Pageable pageable) {
        User requester = currentUser();
        Long filterUserId = requester.getRole() == User.Role.VIEWER ? requester.getId() : null;
        Page<FinancialRecordDto.Response> page = recordRepository
                .findAllFiltered(filterUserId, type, from, to, pageable)
                .map(this::toResponse);
        return PagedResponse.of(page);
    }

    public FinancialRecordDto.Response getRecord(Long id) {
        FinancialRecord record = getRecordById(id);
        checkReadAccess(record);
        return toResponse(record);
    }

    public FinancialRecordDto.Response createRecord(FinancialRecordDto.Request request) {
        User user = currentUser();
        FinancialRecord record = FinancialRecord.builder()
                .description(request.getDescription())
                .amount(request.getAmount())
                .type(request.getType())
                .date(request.getDate())
                .user(user)
                .build();
        return toResponse(recordRepository.save(record));
    }

    public FinancialRecordDto.Response updateRecord(Long id, FinancialRecordDto.Request request) {
        System.out.println(">>> Auth: " + SecurityContextHolder.getContext().getAuthentication());
        FinancialRecord record = getRecordById(id);
        checkWriteAccess(record);
        record.setDescription(request.getDescription());
        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setDate(request.getDate());
        return toResponse(recordRepository.save(record));
    }

    public void deleteRecord(Long id) {
        recordRepository.delete(getRecordById(id));
    }

    public DashboardSummary getDashboardSummary() {
        BigDecimal income  = recordRepository.sumByType(RecordType.INCOME);
        BigDecimal expense = recordRepository.sumByType(RecordType.EXPENSE);
        return new DashboardSummary(income, expense, income.subtract(expense));
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private User currentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    private FinancialRecord getRecordById(Long id) {
        return recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found: " + id));
    }

    private void checkReadAccess(FinancialRecord record) {
        User user = currentUser();
        if (user.getRole() == User.Role.VIEWER && !record.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("VIEWER can only view their own records");
        }
    }

    private void checkWriteAccess(FinancialRecord record) {
        User user = currentUser();
        boolean isOwner        = record.getUser().getId().equals(user.getId());
        boolean isPrivileged   = user.getRole() == User.Role.ADMIN || user.getRole() == User.Role.ANALYST;
        if (!isOwner && !isPrivileged) {
            throw new AccessDeniedException("You do not have permission to modify this record");
        }
    }

    private FinancialRecordDto.Response toResponse(FinancialRecord r) {
        FinancialRecordDto.Response dto = new FinancialRecordDto.Response();
        dto.setId(r.getId());
        dto.setDescription(r.getDescription());
        dto.setAmount(r.getAmount());
        dto.setType(r.getType());
        dto.setDate(r.getDate());
        dto.setUsername(r.getUser().getUsername());
        return dto;
    }
}