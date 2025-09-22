package com.keara.chatapp_backend.base;

import lombok.Builder;

@Builder
public record ApiFieldError(String field, String message) {
}
