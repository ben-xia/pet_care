package com.petcare.common;

public class ApiResponse<T> {
  private boolean success;
  private T data;
  private String message;

  public static <T> ApiResponse<T> ok(T data) {
    ApiResponse<T> response = new ApiResponse<T>();
    response.success = true;
    response.data = data;
    response.message = "ok";
    return response;
  }

  public static <T> ApiResponse<T> fail(String message) {
    ApiResponse<T> response = new ApiResponse<T>();
    response.success = false;
    response.message = message;
    return response;
  }

  public boolean isSuccess() {
    return success;
  }

  public T getData() {
    return data;
  }

  public String getMessage() {
    return message;
  }
}
