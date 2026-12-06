package com.innernest.decor.common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

class GlobalExceptionHandlerTest {
  @Test
  void oversizedUploadsReturnPayloadTooLargeInsteadOfGenericServerError() {
    var response = new GlobalExceptionHandler()
        .uploadTooLarge(new MaxUploadSizeExceededException(10 * 1024 * 1024));

    assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, response.getStatusCode());
    assertEquals(413, response.getBody().status());
    assertEquals("Image is too large. Maximum upload size is 10 MB", response.getBody().message());
  }
}
