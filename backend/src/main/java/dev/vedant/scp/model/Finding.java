package dev.vedant.scp.model;

public class Finding {
  private String ruleId, message, severity;
  private int beginLine, endLine;
  public Finding() {}
  public Finding(String ruleId, String message, String severity, int beginLine, int endLine) {
    this.ruleId = ruleId; this.message = message; this.severity = severity;
    this.beginLine = beginLine; this.endLine = endLine;
  }
  public String getRuleId() { return ruleId; }
  public String getMessage() { return message; }
  public String getSeverity() { return severity; }
  public int getBeginLine() { return beginLine; }
  public int getEndLine() { return endLine; }
}
