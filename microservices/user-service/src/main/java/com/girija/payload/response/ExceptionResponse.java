package com.girija.payload.response;

import java.time.LocalDateTime;

public class ExceptionResponse {
   
   private String message;
   private String error;
   private LocalDateTime timetamp;

   public ExceptionResponse() {
   }

   public ExceptionResponse(String message, String error, LocalDateTime timetamp) {
      this.message = message;
      this.error = error;
      this.timetamp = timetamp;
   }

   public String getMessage() {
      return message;
   }

   public void setMessage(String message) {
      this.message = message;
   }

   public String getError() {
      return error;
   }

   public void setError(String error) {
      this.error = error;
   }

   public LocalDateTime getTimetamp() {
      return timetamp;
   }

   public void setTimetamp(LocalDateTime timetamp) {
      this.timetamp = timetamp;
   }
}
