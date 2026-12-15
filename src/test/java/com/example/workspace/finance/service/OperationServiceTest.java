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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OperationService")
class OperationServiceTest {

    @Mock OperationRepository operationRepository;
    @Mock OperationCategoryRepository categoryRepository;
    @Mock AccountRepository accountRepository;
    @Mock OperationMapper operationMapper;

    @InjectMocks OperationService operationService;

    private Account account(Long id, String money) {
        Account a = new Account();
        a.setId(id);
        a.setMoney(new BigDecimal(money));
        return a;
    }

    private OperationCategory category(Long id, OperationType type) {
        OperationCategory c = new OperationCategory();
        c.setId(id);
        c.setName("cat-" + id);
        c.setType(type);
        return c;
    }

    private Operation operation(Long id, Account acc, OperationType type, String amount) {
        Operation o = new Operation();
        o.setId(id);
        o.setAccount(acc);
        o.setType(type);
        o.setAmount(new BigDecimal(amount));

        return o;
    }

    private OperationResponseDto dto(Long id, Long accountId, OperationType type, String amount) {
        return new OperationResponseDto(id, accountId, type, new BigDecimal(amount),
                null, null, null, Instant.now());
    }

    private OperationResponseDto dtoWithCategory(
            Long id, Long accountId, OperationType type, String amount,
            Long categoryId, String categoryName
    ) {
        return new OperationResponseDto(id, accountId, type, new BigDecimal(amount),
                null, categoryId, categoryName, Instant.now());
    }

    @Nested
    @DisplayName("create")
    class Create {

        @Test
        @DisplayName("INCOME without category increases balance")
        void incomeIncreasesBalance() {
            Account acc = account(1L, "100.00");
            OperationRequestDto req = new OperationRequestDto(
                    OperationType.INCOME, new BigDecimal("50.00"), null, null, null
            );
            Operation mapped = operation(null, null, OperationType.INCOME, "50.00");

            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 7L)).thenReturn(Optional.of(acc));
            when(operationMapper.toEntity(req)).thenReturn(mapped);
            when(operationRepository.save(mapped)).thenAnswer(_ -> {
                mapped.setId(10L);
                mapped.setAccount(acc);
                return mapped;
            });
            when(operationMapper.toDto(mapped))
                    .thenReturn(dto(10L, 1L, OperationType.INCOME, "50.00"));

            operationService.create(1L, req, 7L);

            assertThat(acc.getMoney()).isEqualByComparingTo("150.00");
            assertThat(mapped.getCategory()).isNull();
            verifyNoInteractions(categoryRepository);
        }

        @Test
        @DisplayName("EXPENSE without category decreases balance")
        void expenseDecreasesBalance() {
            Account acc = account(1L, "100.00");
            OperationRequestDto req = new OperationRequestDto(
                    OperationType.EXPENSE, new BigDecimal("30.00"), null, null, null
            );
            Operation mapped = operation(null, null, OperationType.EXPENSE, "30.00");

            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 7L)).thenReturn(Optional.of(acc));
            when(operationMapper.toEntity(req)).thenReturn(mapped);
            when(operationRepository.save(mapped)).thenAnswer(_ -> {
                mapped.setId(11L);
                mapped.setAccount(acc);
                return mapped;
            });
            when(operationMapper.toDto(mapped)).thenReturn(dto(11L, 1L, OperationType.EXPENSE, "30.00"));

            operationService.create(1L, req, 7L);

            assertThat(acc.getMoney()).isEqualByComparingTo("70.00");
        }

        @Test
        @DisplayName("resolves and assigns category when categoryId is provided")
        void attachesCategory() {
            Account acc = account(1L, "100.00");
            OperationCategory cat = category(3L, OperationType.EXPENSE);
            OperationRequestDto req = new OperationRequestDto(
                    OperationType.EXPENSE, new BigDecimal("20.00"), "lunch", 3L, null
            );
            Operation mapped = operation(null, null, OperationType.EXPENSE, "20.00");

            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 7L)).thenReturn(Optional.of(acc));
            when(categoryRepository.findByIdAndOwnerId(3L, 7L)).thenReturn(Optional.of(cat));
            when(operationMapper.toEntity(req)).thenReturn(mapped);
            when(operationRepository.save(mapped)).thenAnswer(_ -> {
                mapped.setId(12L);
                mapped.setAccount(acc);
                return mapped;
            });
            when(operationMapper.toDto(mapped)).thenReturn(dtoWithCategory(
                    12L, 1L, OperationType.EXPENSE, "20.00", 3L, "cat-3"
            ));

            operationService.create(1L, req, 7L);

            assertThat(mapped.getCategory()).isSameAs(cat);
        }

        @Test
        @DisplayName("throws NotFound when category does not belong to user")
        void throwsWhenCategoryMissing() {
            Account acc = account(1L, "100.00");
            OperationRequestDto req = new OperationRequestDto(
                    OperationType.EXPENSE, new BigDecimal("20.00"), null, 99L, null
            );

            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 7L)).thenReturn(Optional.of(acc));
            when(categoryRepository.findByIdAndOwnerId(99L, 7L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> operationService.create(1L, req, 7L))
                    .isInstanceOf(NotFoundException.class);
            verify(operationRepository, never()).save(any());
        }

        @Test
        @DisplayName("throws CategoryTypeMismatch when category type differs")
        void throwsWhenCategoryTypeMismatch() {
            Account acc = account(1L, "100.00");
            OperationCategory incomeCat = category(3L, OperationType.INCOME);
            OperationRequestDto req = new OperationRequestDto(
                    OperationType.EXPENSE, new BigDecimal("20.00"), null, 3L, null
            );

            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 7L)).thenReturn(Optional.of(acc));
            when(categoryRepository.findByIdAndOwnerId(3L, 7L)).thenReturn(Optional.of(incomeCat));

            assertThatThrownBy(() -> operationService.create(1L, req, 7L))
                    .isInstanceOf(CategoryTypeMismatchException.class);
            verify(operationRepository, never()).save(any());
        }

        @Test
        @DisplayName("throws NotFound when account not owned")
        void throwsWhenAccountMissing() {
            OperationRequestDto req = new OperationRequestDto(
                    OperationType.INCOME, new BigDecimal("10.00"), null, null, null
            );
            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 7L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> operationService.create(1L, req, 7L))
                    .isInstanceOf(NotFoundException.class);

            verify(operationRepository, never()).save(any());
        }

    }

    @Nested
    @DisplayName("update")
    class Update {

        @Test
        @DisplayName("same account: applies delta between old and new signed amounts")
        void sameAccountAppliesDelta() {
            Account acc = account(1L, "100.00");
            Operation op = operation(5L, acc, OperationType.INCOME, "40.00");
            OperationRequestDto req = new OperationRequestDto(
                    OperationType.EXPENSE, new BigDecimal("10.00"), null, null, null
            );

            when(operationRepository.findByIdAndAccountOwnerId(5L, 7L))
                    .thenReturn(Optional.of(op));
            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 7L))
                    .thenReturn(Optional.of(acc));
            doAnswer(_ -> {
                op.setType(req.type());
                op.setAmount(req.amount());
                return null;
            }).when(operationMapper).updateEntityFromDto(req, op);
            when(operationMapper.toDto(op)).thenReturn(dto(5L, 1L, OperationType.EXPENSE, "10.00"));

            operationService.update(5L, req, 7L);

            assertThat(acc.getMoney()).isEqualByComparingTo("50.00");
        }

        @Test
        @DisplayName("moving between accounts: locks min/max and updates both balances")
        void moveBetweenAccounts() {
            Account a1 = account(1L, "100.00");
            Account a2 = account(2L, "200.00");
            Operation op = operation(5L, a1, OperationType.INCOME, "40.00");
            OperationRequestDto req = new OperationRequestDto(
                    OperationType.INCOME, new BigDecimal("40.00"), null, null, 2L
            );

            when(operationRepository.findByIdAndAccountOwnerId(5L, 7L))
                    .thenReturn(Optional.of(op));
            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 7L))
                    .thenReturn(Optional.of(a1));
            when(accountRepository.findByIdAndOwnerIdForUpdate(2L, 7L))
                    .thenReturn(Optional.of(a2));
            doAnswer(_ -> {
                op.setType(req.type());
                op.setAmount(req.amount());
                return null;
            }).when(operationMapper).updateEntityFromDto(req, op);
            when(operationMapper.toDto(op)).thenReturn(
                    dto(5L, 2L, OperationType.INCOME, "40.00"));

            operationService.update(5L, req, 7L);

            assertThat(a1.getMoney()).isEqualByComparingTo("60.00");
            assertThat(a2.getMoney()).isEqualByComparingTo("240.00");
            verify(accountRepository).findByIdAndOwnerIdForUpdate(1L, 7L);
            verify(accountRepository).findByIdAndOwnerIdForUpdate(2L, 7L);
        }

        @Test
        @DisplayName("attaches new category when categoryId provided")
        void attachesCategory() {
            Account acc = account(1L, "100.00");
            Operation op = operation(5L, acc, OperationType.EXPENSE, "10.00");
            OperationCategory cat = category(3L, OperationType.EXPENSE);
            OperationRequestDto req = new OperationRequestDto(
                    OperationType.EXPENSE, new BigDecimal("10.00"), null, 3L, null
            );

            when(operationRepository.findByIdAndAccountOwnerId(5L, 7L)).thenReturn(Optional.of(op));
            when(categoryRepository.findByIdAndOwnerId(3L, 7L)).thenReturn(Optional.of(cat));
            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 7L)).thenReturn(Optional.of(acc));
            doAnswer(_ -> {
                op.setType(req.type());
                op.setAmount(req.amount());
                return null;
            }).when(operationMapper).updateEntityFromDto(req, op);
            when(operationMapper.toDto(op)).thenReturn(dtoWithCategory(
                    5L, 1L, OperationType.EXPENSE, "10.00", 3L, "cat-3"
            ));

            operationService.update(5L, req, 7L);

            assertThat(op.getCategory()).isSameAs(cat);
        }

        @Test
        @DisplayName("drops category when type changes and no categoryId provided")
        void dropsCategoryOnTypeChange() {
            Account acc = account(1L, "100.00");
            OperationCategory oldCat = category(3L, OperationType.INCOME);
            Operation op = operation(5L, acc, OperationType.INCOME, "40.00");
            op.setCategory(oldCat);
            OperationRequestDto req = new OperationRequestDto(
                    OperationType.EXPENSE, new BigDecimal("10.00"), null, null, null
            );

            when(operationRepository.findByIdAndAccountOwnerId(5L, 7L)).thenReturn(Optional.of(op));
            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 7L)).thenReturn(Optional.of(acc));
            doAnswer(_ -> {
                op.setType(req.type());
                op.setAmount(req.amount());
                return null;
            }).when(operationMapper).updateEntityFromDto(req, op);
            when(operationMapper.toDto(op)).thenReturn(dto(5L, 1L, OperationType.EXPENSE, "10.00"));

            operationService.update(5L, req, 7L);

            assertThat(op.getCategory()).isNull();
        }

        @Test
        @DisplayName("throws CategoryTypeMismatch when category type differs")
        void throwsWhenCategoryTypeMismatch() {
            Account acc = account(1L, "100.00");
            Operation op = operation(5L, acc, OperationType.EXPENSE, "10.00");
            OperationCategory incomeCat = category(3L, OperationType.INCOME);
            OperationRequestDto req = new OperationRequestDto(
                    OperationType.EXPENSE, new BigDecimal("10.00"), null, 3L, null
            );

            when(operationRepository.findByIdAndAccountOwnerId(5L, 7L)).thenReturn(Optional.of(op));
            when(categoryRepository.findByIdAndOwnerId(3L, 7L)).thenReturn(Optional.of(incomeCat));

            assertThatThrownBy(() -> operationService.update(5L, req, 7L))
                    .isInstanceOf(CategoryTypeMismatchException.class);
        }

        @Test
        @DisplayName("throws NotFound when operation missing")
        void throwsWhenOperationMissing() {
            OperationRequestDto req = new OperationRequestDto(
                    OperationType.INCOME, new BigDecimal("10.00"), null, null, null
            );
            when(operationRepository.findByIdAndAccountOwnerId(5L, 7L))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> operationService.update(5L, req, 7L))
                    .isInstanceOf(NotFoundException.class);
        }

    }

    @Nested
    @DisplayName("delete")
    class Delete {

        @Test
        @DisplayName("reverts balance and deletes the operation")
        void revertsBalance() {
            Account acc = account(1L, "100.00");
            Operation op = operation(5L, acc, OperationType.EXPENSE, "25.00");

            when(operationRepository.findByIdAndAccountOwnerId(5L, 7L)).thenReturn(Optional.of(op));
            when(accountRepository.findByIdAndOwnerIdForUpdate(1L, 7L)).thenReturn(Optional.of(acc));

            operationService.delete(5L, 7L);

            assertThat(acc.getMoney()).isEqualByComparingTo("125.00");
            verify(operationRepository).delete(op);
        }

        @Test
        @DisplayName("throws NotFound when operation missing")
        void throwsWhenMissing() {
            when(operationRepository.findByIdAndAccountOwnerId(5L, 7L))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> operationService.delete(5L, 7L))
                    .isInstanceOf(NotFoundException.class);
        }

    }

    @Nested
    @DisplayName("read operations")
    class Reads {

        @Test
        @DisplayName("getById maps the found operation")
        void getByIdMaps() {
            Account acc = account(1L, "0.00");
            Operation op = operation(5L, acc, OperationType.INCOME, "10.00");
            when(operationRepository.findByIdAndAccountOwnerId(5L, 7L)).thenReturn(Optional.of(op));
            when(operationMapper.toDto(op)).thenReturn(dto(5L, 1L, OperationType.INCOME, "10.00"));

            assertThat(operationService.getById(5L, 7L).id()).isEqualTo(5L);
        }

        @Test
        @DisplayName("getById returns category info when present")
        void getByIdReturnsCategory() {
            Account acc = account(1L, "0.00");
            OperationCategory cat = category(3L, OperationType.INCOME);
            Operation op = operation(5L, acc, OperationType.INCOME, "10.00");
            op.setCategory(cat);

            when(operationRepository.findByIdAndAccountOwnerId(5L, 7L)).thenReturn(Optional.of(op));
            when(operationMapper.toDto(op)).thenReturn(dtoWithCategory(
                    5L, 1L, OperationType.INCOME, "10.00", 3L, "cat-3"
            ));

            OperationResponseDto result = operationService.getById(5L, 7L);

            assertThat(result.categoryId()).isEqualTo(3L);
            assertThat(result.categoryName()).isEqualTo("cat-3");
        }

        @Test
        @DisplayName("getById throws NotFound when missing")
        void getByIdThrows() {
            when(operationRepository.findByIdAndAccountOwnerId(5L, 7L))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> operationService.getById(5L, 7L))
                    .isInstanceOf(NotFoundException.class);
        }

        @Test
        @DisplayName("getAllByAccountId returns paged result")
        void getAllPaged() {
            Account acc = account(1L, "0.00");
            Operation op = operation(5L, acc, OperationType.INCOME, "10.00");
            Page<Operation> page = new PageImpl<>(List.of(op), PageRequest.of(0, 20), 1);

            when(accountRepository.existsByIdAndOwnerId(1L, 7L)).thenReturn(true);
            when(operationRepository.findAllByAccountAndOwner(eq(1L), eq(7L), any())).thenReturn(page);
            when(operationMapper.toDto(op)).thenReturn(dto(5L, 1L, OperationType.INCOME, "10.00"));

            PageResponse<OperationResponseDto> result = operationService.getAll(1L, 7L, 1, 20);

            assertThat(result.content()).hasSize(1);
            assertThat(result.totalElements()).isEqualTo(1);
        }

        @Test
        @DisplayName("getAllByAccountId throws when account not owned")
        void getAllThrows() {
            when(accountRepository.existsByIdAndOwnerId(1L, 7L)).thenReturn(false);

            assertThatThrownBy(() -> operationService.getAll(1L, 7L, 1, 20))
                    .isInstanceOf(NotFoundException.class);
        }

    }

}