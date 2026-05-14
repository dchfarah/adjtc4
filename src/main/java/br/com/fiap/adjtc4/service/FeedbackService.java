package br.com.fiap.adjtc4.service;

import br.com.fiap.adjtc4.dto.FeedbackRequestDTO;
import br.com.fiap.adjtc4.model.Feedback;
import br.com.fiap.adjtc4.model.Urgency;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class FeedbackService {

    @Inject
    NotificationService notificationService;

    @Transactional
    public Feedback processFeedback(FeedbackRequestDTO dto) {
        Urgency urgency = (dto.rating() < 3) ? Urgency.CRITICAL : Urgency.NORMAL;

        Feedback feedback = Feedback.create(
                dto.description(),
                dto.rating(),
                urgency
        );

        feedback.persist();

        if (Urgency.CRITICAL.equals(urgency)) {
            notificationService.sendCriticalAlert(feedback);
        }

        return feedback;
    }
}