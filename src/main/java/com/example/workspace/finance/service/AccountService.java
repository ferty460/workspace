package com.example.workspace.finance.service;

import com.example.workspace.auth.model.User;
import com.example.workspace.core.exception.NotFoundException;
import com.example.workspace.finance.exception.AccountAlreadyExistsException;
import com.example.workspace.finance.model.Account;
import com.example.workspace.finance.model.dto.AccountDetailsDto;
import com.example.workspace.finance.model.dto.AccountRequestDto;
import com.example.workspace.finance.model.dto.AccountResponseDto;
import com.example.workspace.finance.repository.AccountRepository;
import com.example.workspace.finance.repository.OperationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final OperationRepository operationRepository;

    @Transactional
    public AccountResponseDto create(AccountRequestDto dto, User owner) {
        String name = dto.name().trim();
        Long userId = owner.getId();

        if (accountRepository.existsByOwnerIdAndNameIgnoreCase(userId, name)) {
            throw new AccountAlreadyExistsException(name);
        }

        Account account = new Account();
        account.setName(name);
        account.setMoney(dto.balance());
        account.setOwner(owner);

        if (dto.includeInTotalBalance() != null) {
            account.setIncludeInTotalBalance(dto.includeInTotalBalance());
        }

        Account saved = accountRepository.save(account);
        log.info("Account created: id={}, ownerId={}", saved.getId(), userId);

        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public AccountDetailsDto get(Long accountId, Long userId) {
        Account account = loadOwnedForUpdate(accountId, userId);
        return toDetailsDto(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDto> getByOwnerId(Long userId) {
        return accountRepository.findAllByOwnerId(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalBalance(Long userId) {
        return accountRepository.sumMoneyByOwnerId(userId);
    }

    @Transactional
    public AccountResponseDto edit(Long accountId, AccountRequestDto dto, Long userId) {
        Account account = loadOwnedForUpdate(accountId, userId);
        String newName = dto.name().trim();

        if (!account.getName().equalsIgnoreCase(newName)) {
            if (accountRepository.existsByOwnerIdAndNameIgnoreCase(userId, newName)) {
                throw new AccountAlreadyExistsException(newName);
            }
            account.setName(newName);
        }
        account.setMoney(dto.balance());

        if (dto.includeInTotalBalance() != null) {
            account.setIncludeInTotalBalance(dto.includeInTotalBalance());
        }

        return toDto(account);
    }

    @Transactional
    public void delete(Long accountId, Long userId) {
        Account account = loadOwnedForUpdate(accountId, userId);

        operationRepository.deleteByAccountId(accountId);
        accountRepository.delete(account);

        log.info("Account deleted: id={}, ownerId={}", accountId, userId);
    }

    private Account loadOwnedForUpdate(Long accountId, Long userId) {
        return accountRepository.findByIdAndOwnerIdForUpdate(accountId, userId)
                .orElseThrow(() -> new NotFoundException("Account not found"));
    }

    private AccountResponseDto toDto(Account a) {
        return new AccountResponseDto(a.getId(), a.getName(), a.getMoney(), a.isIncludeInTotalBalance());
    }

    private AccountDetailsDto toDetailsDto(Account saved) {
        long count = operationRepository.countByAccountId(saved.getId());
        return new AccountDetailsDto(
                saved.getId(),
                saved.getName(),
                saved.getMoney(),
                count,
                saved.isIncludeInTotalBalance()
        );
    }

}
