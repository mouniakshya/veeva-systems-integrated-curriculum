package com.pharmatrack.service;

import com.pharmatrack.dto.ProductRequest;
import com.pharmatrack.exception.BusinessRuleException;
import com.pharmatrack.exception.ResourceNotFoundException;
import com.pharmatrack.model.Product;
import com.pharmatrack.model.User;
import com.pharmatrack.repository.BatchRepository;
import com.pharmatrack.repository.ComplaintRepository;
import com.pharmatrack.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final BatchRepository batchRepository;
    private final ComplaintRepository complaintRepository;
    private final AuditLogService auditLogService;

    public ProductService(ProductRepository productRepository,
                          BatchRepository batchRepository,
                          ComplaintRepository complaintRepository,
                          AuditLogService auditLogService) {
        this.productRepository = productRepository;
        this.batchRepository = batchRepository;
        this.complaintRepository = complaintRepository;
        this.auditLogService = auditLogService;
    }

    public List<Product> findAll(String search) {
        List<Product> all = productRepository.findAllByOrderByIdDesc();
        if (search == null || search.isBlank()) {
            return all;
        }
        String term = search.trim().toLowerCase();
        return all.stream()
                .filter(p -> p.getProductCode().toLowerCase().contains(term)
                        || p.getName().toLowerCase().contains(term)
                        || p.getCategory().toLowerCase().contains(term)
                        || p.getManufacturer().toLowerCase().contains(term))
                .toList();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + id));
    }

    @Transactional
    public Product create(ProductRequest req, User actor) {
        String code = req.getProductCode().trim().toUpperCase();
        if (productRepository.existsByProductCodeIgnoreCase(code)) {
            throw new BusinessRuleException("Product code already exists: " + code);
        }
        Product product = new Product(
                code,
                req.getName().trim(),
                req.getCategory().trim(),
                req.getDosageForm().trim(),
                req.getStrength().trim(),
                req.getManufacturer().trim(),
                req.getStorageCondition().trim()
        );
        product.setActive(req.getActive() == null || req.getActive());
        Product saved = productRepository.save(product);

        auditLogService.record(actor, "PRODUCT", saved.getProductCode(), "CREATED",
                null, saved.getName(), "Registered medicine " + saved.getName() + " (" + saved.getStrength() + ")");
        return saved;
    }

    @Transactional
    public Product update(Long id, ProductRequest req, User actor) {
        Product existing = findById(id);
        String newCode = req.getProductCode().trim().toUpperCase();
        if (!existing.getProductCode().equalsIgnoreCase(newCode)
                && productRepository.existsByProductCodeIgnoreCase(newCode)) {
            throw new BusinessRuleException("Product code already exists: " + newCode);
        }

        String oldSummary = existing.getName() + " (" + existing.getStrength() + ")";
        existing.setProductCode(newCode);
        existing.setName(req.getName().trim());
        existing.setCategory(req.getCategory().trim());
        existing.setDosageForm(req.getDosageForm().trim());
        existing.setStrength(req.getStrength().trim());
        existing.setManufacturer(req.getManufacturer().trim());
        existing.setStorageCondition(req.getStorageCondition().trim());
        if (req.getActive() != null) {
            existing.setActive(req.getActive());
        }

        Product updated = productRepository.save(existing);
        String newSummary = updated.getName() + " (" + updated.getStrength() + ")";
        auditLogService.record(actor, "PRODUCT", updated.getProductCode(), "UPDATED",
                oldSummary, newSummary, "Updated medicine details");
        return updated;
    }

    @Transactional
    public void delete(Long id, User actor) {
        Product existing = findById(id);
        if (batchRepository.existsByProductId(id) || complaintRepository.existsByProductId(id)) {
            throw new BusinessRuleException("Cannot delete medicine that has linked batches or complaints");
        }
        productRepository.delete(existing);
        auditLogService.record(actor, "PRODUCT", existing.getProductCode(), "DELETED",
                existing.getName(), null, "Deleted medicine record");
    }
}
