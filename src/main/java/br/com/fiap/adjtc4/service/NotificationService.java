package br.com.fiap.adjtc4.service;

import br.com.fiap.adjtc4.model.Feedback;

public interface NotificationService {
    void sendCriticalAlert(Feedback feedback);
}