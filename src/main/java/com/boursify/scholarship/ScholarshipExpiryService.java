package com.boursify.scholarship;

import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ScholarshipExpiryService {

    private final ScholarshipRepository scholarshipRepository;

    public ScholarshipExpiryService(ScholarshipRepository scholarshipRepository) {
        this.scholarshipRepository = scholarshipRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void expireOffersOnStartup() {
        expireClosedOffers();
    }

    @Scheduled(cron = "0 15 0 * * *")
    @Transactional
    public void expireClosedOffers() {
        List<Scholarship> expired = scholarshipRepository.findAllByStatusAndDeadlineBefore(
                ScholarshipStatus.PUBLISHED, LocalDate.now());
        expired.forEach(Scholarship::markExpired);
        scholarshipRepository.saveAll(expired);
    }
}
