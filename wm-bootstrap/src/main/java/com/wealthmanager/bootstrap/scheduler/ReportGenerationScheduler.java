package com.wealthmanager.bootstrap.scheduler;

import com.wealthmanager.application.ScheduledReportGenerationUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "wealthmanager.reports.scheduled.enabled", havingValue = "true", matchIfMissing = true)
public class ReportGenerationScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReportGenerationScheduler.class);

    private final ScheduledReportGenerationUseCase scheduledReportGenerationUseCase;

    public ReportGenerationScheduler(ScheduledReportGenerationUseCase scheduledReportGenerationUseCase) {
        this.scheduledReportGenerationUseCase = scheduledReportGenerationUseCase;
    }

    @Scheduled(
            fixedDelayString = "${wealthmanager.reports.scheduled.fixed-delay-ms:86400000}",
            initialDelayString = "${wealthmanager.reports.scheduled.initial-delay-ms:86400000}")
    public void generateAllPortfolioReports() {
        var outcomes = scheduledReportGenerationUseCase.generateAllPortfolioReports();
        long failures = outcomes.stream().filter(outcome -> !outcome.success()).count();
        log.info("Scheduled report generation completed: {} generated, {} failed", outcomes.size() - failures, failures);
        outcomes.stream()
                .filter(outcome -> !outcome.success())
                .forEach(outcome -> log.warn(
                        "Scheduled report generation failed for portfolio {}: {}",
                        outcome.portfolioId(),
                        outcome.errorMessage()));
    }
}
