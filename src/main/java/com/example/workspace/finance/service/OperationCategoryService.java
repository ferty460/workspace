package com.example.workspace.finance.service;

import com.example.workspace.auth.model.User;
import com.example.workspace.core.exception.NotFoundException;
import com.example.workspace.finance.exception.CategoryTypeMismatchException;
import com.example.workspace.finance.exception.OperationCategoryAlreadyExistsException;
import com.example.workspace.finance.mapper.OperationCategoryMapper;
import com.example.workspace.finance.model.OperationCategory;
import com.example.workspace.finance.model.OperationType;
import com.example.workspace.finance.model.dto.OperationCategoryRequestDto;
import com.example.workspace.finance.model.dto.OperationCategoryResponseDto;
import com.example.workspace.finance.repository.OperationCategoryRepository;
import com.example.workspace.finance.repository.OperationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperationCategoryService {

    private static final List<OperationCategoryRequestDto> DEFAULTS = List.of(
            new OperationCategoryRequestDto("Зарплата", OperationType.INCOME),
            new OperationCategoryRequestDto("Подарки", OperationType.INCOME),
            new OperationCategoryRequestDto("Вернули долг", OperationType.INCOME),
            new OperationCategoryRequestDto("Другое", OperationType.INCOME),
            new OperationCategoryRequestDto("Продукты", OperationType.EXPENSE),
            new OperationCategoryRequestDto("Транспорт", OperationType.EXPENSE),
            new OperationCategoryRequestDto("Дал в долг", OperationType.EXPENSE),
            new OperationCategoryRequestDto("Вернул долг", OperationType.EXPENSE),
            new OperationCategoryRequestDto("Другое", OperationType.EXPENSE)
    );

    private final OperationCategoryRepository categoryRepository;
    private final OperationRepository operationRepository;
    private final OperationCategoryMapper categoryMapper;

    @Transactional
    public List<OperationCategoryResponseDto> list(User user, OperationType type) {
        Long userId = user.getId();
        if (categoryRepository.countByOwnerId(userId) == 0) {
            initDefaults(user);
        }

        Sort sort = Sort.by(Sort.Direction.ASC, "name");
        List<OperationCategory> list = (type == null)
                ? categoryRepository.findAllByOwnerId(userId, sort)
                : categoryRepository.findAllByOwnerIdAndType(userId, type, sort);

        return list.stream()
                .map(categoryMapper::toDto)
                .toList();
    }

    @Transactional
    public OperationCategoryResponseDto create(OperationCategoryRequestDto dto, User owner) {
        String name = dto.name().trim();
        if (categoryRepository.existsByOwnerIdAndNameIgnoreCaseAndType(owner.getId(), name, dto.type())) {
            throw new OperationCategoryAlreadyExistsException(name, dto.type());
        }

        OperationCategory category = categoryMapper.toEntity(dto);
        category.setName(name);
        category.setOwner(owner);

        return categoryMapper.toDto(categoryRepository.save(category));
    }

    @Transactional
    public OperationCategoryResponseDto rename(Long id, OperationCategoryRequestDto dto, Long userId) {
        OperationCategory category = loadOwned(id, userId);

        if (dto.type() != category.getType()) {
            throw new CategoryTypeMismatchException(category.getType());
        }

        String name = dto.name().trim();
        if (!category.getName().equalsIgnoreCase(name)) {
            if (categoryRepository.existsByOwnerIdAndNameIgnoreCaseAndType(userId, name, category.getType())) {
                throw new OperationCategoryAlreadyExistsException(name, category.getType());
            }
            category.setName(name);
        }

        return categoryMapper.toDto(category);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        OperationCategory category = loadOwned(id, userId);

        operationRepository.detachCategory(id);
        categoryRepository.delete(category);
    }

    @Transactional
    public void initDefaults(User owner) {
        for (OperationCategoryRequestDto dto : DEFAULTS) {
            OperationCategory category = categoryMapper.toEntity(dto);
            category.setName(dto.name().trim());
            category.setOwner(owner);

            categoryRepository.save(category);
        }
    }

    private OperationCategory loadOwned(Long id, Long userId) {
        return categoryRepository.findByIdAndOwnerId(id, userId)
                .orElseThrow(() -> new NotFoundException("Category not found"));
    }

}
