package com.keara.chatapp_backend.exception;

public class CustomBusinessException extends RuntimeException {
  public CustomBusinessException(String message) { super(message); }
}
