package com.example.btl.dto;

import lombok.Data;

import java.math.BigDecimal;

public class ProductDtos {
    @Data
    public static class CreateRequest {
        private String name;
        private String description;
        private BigDecimal price;
    }

    @Data
    public static class UpdateRequest {
        private String name;
        private String description;
        private BigDecimal price;
    }

    @Data
    public static class Response {
        private Long id;
        private String name;
        private String description;
        private BigDecimal price;
        private String fileName;
        private Long fileSize;
        private String fileSha256;
        private Long ownerId;
    }
}


