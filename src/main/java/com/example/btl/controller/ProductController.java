package com.example.btl.controller;

import com.example.btl.dto.ProductDtos;
import com.example.btl.service.ProductService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductDtos.Response>> listMine() {
        return ResponseEntity.ok(productService.listMine());
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProductDtos.Response>> listAll() {
        return ResponseEntity.ok(productService.listAll());
    }

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<ProductDtos.Response> create(@Valid @RequestPart("data") ProductDtos.CreateRequest req,
                                                       @RequestPart(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.ok(productService.create(req, file));
    }

    @PostMapping(value = "/simple", consumes = {"multipart/form-data"})
    public ResponseEntity<ProductDtos.Response> createSimple(@RequestParam("name") String name,
                                                             @RequestParam(value = "description", required = false) String description,
                                                             @RequestParam(value = "price", required = false) java.math.BigDecimal price,
                                                             @RequestPart(value = "file", required = false) MultipartFile file) {
        ProductDtos.CreateRequest req = new ProductDtos.CreateRequest();
        req.setName(name);
        req.setDescription(description);
        req.setPrice(price);
        return ResponseEntity.ok(productService.create(req, file));
    }

    @PostMapping(consumes = {"application/json"})
    public ResponseEntity<ProductDtos.Response> createJson(@Valid @RequestBody ProductDtos.CreateRequest req) {
        return ResponseEntity.ok(productService.create(req, null));
    }

    @PutMapping(value = "/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<ProductDtos.Response> update(@PathVariable Long id,
                                                       @Valid @RequestPart("data") ProductDtos.UpdateRequest req,
                                                       @RequestPart(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.ok(productService.update(id, req, file));
    }

    @PutMapping(value = "/{id}/simple", consumes = {"multipart/form-data"})
    public ResponseEntity<ProductDtos.Response> updateSimple(@PathVariable Long id,
                                                             @RequestParam(value = "name", required = false) String name,
                                                             @RequestParam(value = "description", required = false) String description,
                                                             @RequestParam(value = "price", required = false) java.math.BigDecimal price,
                                                             @RequestPart(value = "file", required = false) MultipartFile file) {
        ProductDtos.UpdateRequest req = new ProductDtos.UpdateRequest();
        req.setName(name);
        req.setDescription(description);
        req.setPrice(price);
        return ResponseEntity.ok(productService.update(id, req, file));
    }

    @PutMapping(value = "/{id}", consumes = {"application/json"})
    public ResponseEntity<ProductDtos.Response> updateJson(@PathVariable Long id,
                                                           @Valid @RequestBody ProductDtos.UpdateRequest req) {
        return ResponseEntity.ok(productService.update(id, req, null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        var file = productService.getFileForDownload(id);
        if (file == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.originalName() + "\"")
                .contentType(file.contentType() != null ? MediaType.parseMediaType(file.contentType()) : MediaType.APPLICATION_OCTET_STREAM)
                .body(file.resource());
    }
}


