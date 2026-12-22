package com.myself.portfolio.dto;

public record UploadResponse(String url, String originalName, long size, String contentType) {
}