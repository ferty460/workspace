package com.example.workspace.finance.service;

import com.example.workspace.core.exception.NotFoundException;
import com.example.workspace.core.model.dto.PageResponse;
import com.example.workspace.finance.exception.CategoryTypeMismatchException;
import com.example.workspace.finance.mapper.OperationMapper;
import com.example.workspace.finance.model.Account;
import com.example.workspace.finance.model.Operation;
import com.example.workspace.finance.model.OperationCategory;
import com.example.workspace.finance.model.OperationType;
import com.example.workspace.finance.model.dto.OperationRequestDto;
import com.example.workspace.finance.model.dto.OperationResponseDto;
import com.example.workspace.finance.repository.AccountRepository;
import com.example.workspace.finance.repository.OperationCategoryRepository;
import com.example.workspace.finance.repository.OperationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperationService {

    private final OperationRepository operationRepository;
    private final OperationCategoryRepository categoryRepository;
    private final AccountRepository accountRepository;
    private final OperationMapper operationMapper;

    @Transactional(readOnly = true)
    public PageResponse<OperationResponseDto> getAllByAccountId(Long accountId, Long userId, int page, int size) {
        if (!accountRepository.existsByIdAndOwnerId(accountId, userId)) {
            throw new NotFoundException("Account not found");
        }

        PageRequest pageable = PageRequest.of(
                page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt")
        );
        Page<Operation> operations = operationRepository.findAllByAccountAndOwner(accountId, userId, pageable);

        return PageResponse.of(operations.map(operationMapper::toDto));
    }

    @Transactional(readOnly = true)
    public OperationResponseDto getById(Long operationId, Long userId) {
        Operation op = operationRepository.findByIdAndAccountOwnerId(operationId, userId)
                .orElseThrow(() -> new NotFoundException("Operation not found"));
        return operationMapper.toDto(op);
    }

    @Transactional
    public OperationResponseDto create(Long accountId, OperationRequestDto dto, Long userId) {
        Account account = loadOwnedAccountForUpdate(accountId, userId);

        Operation op = operationMapper.toEntity(dto);
        op.setAccount(account);
        op.setCategory(resolveCategory(dto.categoryId(), userId, dto.type()));

        Operation saved = operationRepository.save(op);
        applyDelta(account, saved.signedAmount());

        log.info("Operation created: id={}, accountId={}, type={}, amount={}",
                saved.getId(), accountId, saved.getType(), saved.getAmount());
        return operationMapper.toDto(saved);
    }

    @Transactional
    public OperationResponseDto update(Long operationId, OperationRequestDto dto, Long userId) {
        Operation op = operationRepository.findByIdAndAccountOwnerId(operationId, userId)
                .orElseThrow(() -> new NotFoundException("Operation not found"));

        BigDecimal oldSigned = op.signedAmount();
        Long oldAccountId = op.getAccount().getId();
        boolean moving = dto.accountId() != null && !dto.accountId().equals(oldAccountId);

        OperationCategory newCategory = resolveCategoryForUpdate(dto, op, userId);

        if (moving) {
            Long first = Math.min(oldAccountId, dto.accountId());
            Long second = Math.max(oldAccountId, dto.accountId());

            Account firstAcc = loadOwnedAccountForUpdate(first, userId);
            Account secondAcc = loadOwnedAccountForUpdate(second, userId);
            Account oldAccount = first.equals(oldAccountId) ? firstAcc : secondAcc;
            Account targetAccount = first.equals(dto.accountId()) ? firstAcc : secondAcc;

            operationMapper.updateEntityFromDto(dto, op);
            op.setAccount(targetAccount);
            op.setCategory(newCategory);

            BigDecimal newSigned = op.signedAmount();
            applyDelta(oldAccount, oldSigned.negate());
            applyDelta(targetAccount, newSigned);
            log.info("Operation moved: id={}, {} -> {}", operationId, oldAccountId, targetAccount.getId());

            return operationMapper.toDto(op);
        }

        Account account = loadOwnedAccountForUpdate(oldAccountId, userId);
        operationMapper.updateEntityFromDto(dto, op);
        op.setCategory(newCategory);

        BigDecimal newSigned = op.signedAmount();
        applyDelta(account, newSigned.subtract(oldSigned));

        log.info("Operation updated: id={}, accountId={}", operationId, account.getId());
        return operationMapper.toDto(op);
    }

    @Transactional
    public void delete(Long operationId, Long userId) {
        Operation op = operationRepository.findByIdAndAccountOwnerId(operationId, userId)
                .orElseThrow(() -> new NotFoundException("Operation not found"));

        Account account = loadOwnedAccountForUpdate(op.getAccount().getId(), userId);
        applyDelta(account, op.signedAmount().negate());
        operationRepository.delete(op);

        log.info("Operation deleted: id={}, accountId={}", operationId, account.getId());
    }

    private OperationCategory resolveCategory(Long categoryId, Long userId, OperationType type) {
        if (categoryId == null) return null;
        OperationCategory category = categoryRepository.findByIdAndOwnerId(categoryId, userId)
                .orElseThrow(() -> new NotFoundException("Category not found"));
        if (category.getType() != type) {
            throw new CategoryTypeMismatchException(type);
        }

        return category;
    }

    private OperationCategory resolveCategoryForUpdate(OperationRequestDto dto, Operation op, Long userId) {
        if (dto.categoryId() != null) {
            return resolveCategory(dto.categoryId(), userId, dto.type());
        }
        if (op.getCategory() != null && op.getType() != dto.type()) {
            return null;
        }

        return op.getCategory();
    }

    private void applyDelta(Account account, BigDecimal delta) {
        if (delta.signum() == 0) return;
        account.setMoney(account.getMoney().add(delta));
    }

    private Account loadOwnedAccountForUpdate(Long accountId, Long userId) {
        return accountRepository.findByIdAndOwnerIdForUpdate(accountId, userId)
                .orElseThrow(() -> new NotFoundException("Account not found"));
    }

}
