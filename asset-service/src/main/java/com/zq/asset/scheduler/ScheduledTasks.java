package com.zq.asset.scheduler;

import com.zq.asset.service.AssetAssignmentService;
import com.zq.asset.service.AssetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledTasks {

    private final AssetService assetService;
    private final AssetAssignmentService assignmentService;

    @Scheduled(cron = "0 0 1 * * ?")
    public void updateDepreciation() {
        log.info("Starting scheduled depreciation update task...");
        try {
            assetService.updateDepreciation();
            log.info("Depreciation update task completed successfully");
        } catch (Exception e) {
            log.error("Depreciation update task failed: {}", e.getMessage());
        }
    }

    @Scheduled(cron = "0 0 2 * * ?")
    public void checkOverdueAssignments() {
        log.info("Starting scheduled overdue assignments check task...");
        try {
            assignmentService.checkOverdueAssignments();
            log.info("Overdue assignments check task completed successfully");
        } catch (Exception e) {
            log.error("Overdue assignments check task failed: {}", e.getMessage());
        }
    }

    @Scheduled(cron = "0 0 9 * * ?")
    public void checkWarrantyExpiry() {
        log.info("Checking for warranty expiry notifications...");
    }
}
