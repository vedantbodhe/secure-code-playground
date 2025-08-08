package dev.vedant.scp.controller;
import dev.vedant.scp.model.AnalyzeRequest;
import dev.vedant.scp.model.Finding;
import dev.vedant.scp.service.PmdAnalyzer;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/analyze")
public class AnalyzeController {
  private final PmdAnalyzer analyzer;
  public AnalyzeController(PmdAnalyzer analyzer) { this.analyzer = analyzer; }

  @PostMapping public List<Finding> analyze(@Valid @RequestBody AnalyzeRequest req) {
    if (!"java".equalsIgnoreCase(req.getLanguage()))
      throw new IllegalArgumentException("Only 'java' supported in v1");
    return analyzer.analyzeJava(req.getCode());
  }

  @GetMapping("/health") public Map<String,String> health() { return Map.of("status","OK"); }
}
