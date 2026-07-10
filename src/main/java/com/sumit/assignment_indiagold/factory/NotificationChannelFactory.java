package com.sumit.assignment_indiagold.factory;

import com.sumit.assignment_indiagold.enums.NotificationChannel;
import com.sumit.assignment_indiagold.strategy.NotificationChannelService;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class NotificationChannelFactory {

    private final List<NotificationChannelService> channelServices;

    public NotificationChannelFactory(List<NotificationChannelService> channelServices) {
        this.channelServices = channelServices;
    }

    public NotificationChannelService getService(NotificationChannel channel) {
        return channelServices.stream()
                .filter(service -> service.supports(channel))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported notification channel: " + channel));
    }
}
