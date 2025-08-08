package dev.vedant.scp.service;

import dev.vedant.scp.model.Finding;
import net.sourceforge.pmd.PMDConfiguration;
import net.sourceforge.pmd.Report;                 // PMD 6 (root package)
import net.sourceforge.pmd.RuleContext;
import net.sourceforge.pmd.RulePriority;
import net.sourceforge.pmd.RuleSet;
import net.sourceforge.pmd.RuleSetLoader;
import net.sourceforge.pmd.RuleSets;
import net.sourceforge.pmd.SourceCodeProcessor;
import net.sourceforge.pmd.lang.LanguageRegistry;
import net.sourceforge.pmd.lang.java.JavaLanguageModule;
import org.springframework.stereotype.Service;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PmdAnalyzer {

    public List<Finding> analyzeJava(String code) {
        try {
            // Configure PMD for Java 17
            PMDConfiguration cfg = new PMDConfiguration();
            cfg.setDefaultLanguageVersion(
                    LanguageRegistry.getLanguage(JavaLanguageModule.NAME).getVersion("17")
            );

            // Load standard Java rulesets (PMD 6)
            RuleSetLoader loader = new RuleSetLoader().warnDeprecated(false);
            List<RuleSet> ruleSetList = Arrays.asList(
                    loader.loadFromResource("category/java/errorprone.xml"),
                    loader.loadFromResource("category/java/bestpractices.xml"),
                    loader.loadFromResource("category/java/security.xml")
            );
            RuleSets ruleSets = new RuleSets(ruleSetList);

            // Set up report + context
            Report report = new Report();
            RuleContext ctx = new RuleContext();
            ctx.setReport(report);
            ctx.setSourceCodeFilename("Input.java");

            // Analyze the in-memory source
            SourceCodeProcessor proc = new SourceCodeProcessor(cfg);
            proc.processSourceCode(new StringReader(code), ruleSets, ctx);

            // Map PMD violations
            List<Finding> findings = new ArrayList<>();
            report.getViolations().forEach(v -> {
                String ruleId = v.getRule().getName();
                String message = v.getDescription();
                String severity = mapSeverity(v.getRule().getPriority());
                int begin = v.getBeginLine();
                int end = v.getEndLine();
                findings.add(new Finding(ruleId, message, severity, begin, end));
            });

            // Add custom detection for hardcoded credentials (portfolio-friendly)
            findings.addAll(findHardcodedCredentials(code));

            return findings;
        } catch (Exception e) {
            throw new RuntimeException("PMD analysis failed: " + e.getMessage(), e);
        }
    }

    private String mapSeverity(RulePriority p) {
        switch (p) {
            case HIGH: return "HIGH";
            case MEDIUM_HIGH: return "MEDIUM";
            default: return "LOW";
        }
    }

    /**
     * Simple heuristic to flag likely hardcoded secrets.
     * Triggers on String variables with suspicious names assigned to non-empty string literals.
     */
    private List<Finding> findHardcodedCredentials(String code) {
        // e.g., String password = "secret123";
        Pattern assignment = Pattern.compile(
                "\\bString\\s+([a-zA-Z_]\\w*)\\s*=\\s*\"([^\"]{4,})\"\\s*;",
                Pattern.MULTILINE
        );

        // variable names that look like credentials
        Pattern credName = Pattern.compile(
                "(?i)(pass(word)?|passwd|pwd|secret|token|api[_-]?key|apikey|auth|credential|privateKey|clientSecret|bearer|jwt)"
        );

        List<Finding> out = new ArrayList<>();
        Matcher m = assignment.matcher(code);

        while (m.find()) {
            String var = m.group(1);
            if (credName.matcher(var).matches()) {
                int beginLine = lineOfOffset(code, m.start());
                out.add(new Finding(
                        "HardcodedCredential",
                        "Possible hardcoded secret in variable '" + var + "'.",
                        "HIGH",
                        beginLine,
                        beginLine
                ));
            }
        }
        return out;
    }

    /** Convert character offset to 1-based line number. */
    private int lineOfOffset(String text, int offset) {
        int line = 1;
        for (int i = 0; i < offset && i < text.length(); i++) {
            if (text.charAt(i) == '\n') line++;
        }
        return line;
    }
}
