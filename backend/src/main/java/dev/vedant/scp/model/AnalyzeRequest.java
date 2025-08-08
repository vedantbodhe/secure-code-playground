package dev.vedant.scp.model;
import jakarta.validation.constraints.NotBlank;

public class AnalyzeRequest {
  @NotBlank private String language;
  @NotBlank private String code;
  public String getLanguage() { return language; }
  public void setLanguage(String language) { this.language = language; }
  public String getCode() { return code; }
  public void setCode(String code) { this.code = code; }
}
