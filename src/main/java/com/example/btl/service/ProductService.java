package com.example.btl.service;

import com.example.btl.domain.Product;
import com.example.btl.domain.User;
import com.example.btl.dto.ProductDtos;
import com.example.btl.repository.ProductRepository;
import com.example.btl.repository.UserRepository;
import com.example.btl.util.FileHashUtil;
import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.core.io.Resource;
import java.io.InputStream;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final FileStorageService fileStorageService;

    public ProductService(ProductRepository productRepository, UserRepository userRepository, AuditLogService auditLogService, FileStorageService fileStorageService) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
        this.fileStorageService = fileStorageService;
    }

    public List<ProductDtos.Response> listMine() {
        User me = currentUser();
        return productRepository.findByOwner(me).stream().map(this::toDto).collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<ProductDtos.Response> listAll() {
        return productRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public ProductDtos.Response create(ProductDtos.CreateRequest req, MultipartFile file) {
        User me = currentUser();
        Product p = Product.builder()
                .name(req.getName())
                .description(req.getDescription())
                .price(req.getPrice())
                .owner(me)
                .build();
        if (file != null && !file.isEmpty()) {
            FileStorageService.StoredFile stored = fileStorageService.store(file);
            p.setFileName(stored.originalName());
            p.setFileContentType(stored.contentType());
            p.setFileSize(stored.size());
            p.setFileSha256(stored.sha256());
            p.setFilePath(stored.path());
        }
        Product saved = productRepository.save(p);
        auditLogService.record(me, "CREATE_PRODUCT", saved.getId().toString());
        return toDto(saved);
    }

    @Transactional
    public ProductDtos.Response update(Long id, ProductDtos.UpdateRequest req, MultipartFile file) {
        Product p = productRepository.findById(id).orElseThrow();
        User me = currentUser();
        if (!isOwnerOrAdmin(me, p)) throw new AccessDeniedException("Forbidden");
        if (req.getName() != null) p.setName(req.getName());
        if (req.getDescription() != null) p.setDescription(req.getDescription());
        if (req.getPrice() != null) p.setPrice(req.getPrice());
        if (file != null && !file.isEmpty()) {
            FileStorageService.StoredFile stored = fileStorageService.store(file);
            p.setFileName(stored.originalName());
            p.setFileContentType(stored.contentType());
            p.setFileSize(stored.size());
            p.setFileSha256(stored.sha256());
            p.setFilePath(stored.path());
        }
        Product saved = productRepository.save(p);
        auditLogService.record(me, "UPDATE_PRODUCT", saved.getId().toString());
        return toDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        Product p = productRepository.findById(id).orElseThrow();
        User me = currentUser();
        if (!isOwnerOrAdmin(me, p)) throw new AccessDeniedException("Forbidden");
        productRepository.delete(p);
        auditLogService.record(me, "DELETE_PRODUCT", String.valueOf(id));
    }

    private boolean isOwnerOrAdmin(User me, Product p) {
        return p.getOwner().getId().equals(me.getId()) || me.getRoles().stream().anyMatch(r -> r.name().equals("ROLE_ADMIN"));
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByEmail(auth.getName()).orElseThrow();
    }

    private ProductDtos.Response toDto(Product p) {
        ProductDtos.Response r = new ProductDtos.Response();
        r.setId(p.getId());
        r.setName(p.getName());
        r.setDescription(p.getDescription());
        r.setPrice(p.getPrice());
        r.setFileName(p.getFileName());
        r.setFileSize(p.getFileSize());
        r.setFileSha256(p.getFileSha256());
        r.setOwnerId(p.getOwner() != null ? p.getOwner().getId() : null);
        return r;
    }

    public FileDownload getFileForDownload(Long id) {
        Product p = productRepository.findById(id).orElseThrow();
        User me = currentUser();
        if (!isOwnerOrAdmin(me, p)) throw new AccessDeniedException("Forbidden");
        if (p.getFilePath() == null) {
            return null;
        }
        Resource res = fileStorageService.loadAsResource(p.getFilePath());
        if (!res.exists()) {
            return null;
        }
        try (InputStream in = res.getInputStream()) {
            String actualSha = FileHashUtil.sha256Hex(in);
            if (p.getFileSha256() != null && !p.getFileSha256().equalsIgnoreCase(actualSha)) {
                throw new IllegalStateException("Integrity check failed");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file for integrity check", e);
        }
        return new FileDownload(res, p.getFileName(), p.getFileContentType());
    }

    public record FileDownload(Resource resource, String originalName, String contentType) {}
}


