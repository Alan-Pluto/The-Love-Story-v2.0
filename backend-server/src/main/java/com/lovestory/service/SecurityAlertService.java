package com.lovestory.service;

import com.lovestory.entity.SecurityEvent;

public interface SecurityAlertService {

    void notifyIfMatched(SecurityEvent event);
}
