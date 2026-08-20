package com.qaautomation.ax;

import java.nio.file.Path;

public final class FailureAnalysisService {

    private final OllamaFailureAnalyzer analyzer;
    private final FailureReportWriter reportWriter;

    public FailureAnalysisService() {
        this(new OllamaFailureAnalyzer(), new FailureReportWriter());
    }

    FailureAnalysisService(
            OllamaFailureAnalyzer analyzer,
            FailureReportWriter reportWriter
    ) {
        this.analyzer = analyzer;
        this.reportWriter = reportWriter;
    }

    public Path analyzeAndWrite(FailureContext context) {
        return reportWriter.write(context, analyzer.analyze(context));
    }
}
