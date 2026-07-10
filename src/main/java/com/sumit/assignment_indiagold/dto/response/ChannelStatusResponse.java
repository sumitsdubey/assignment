package com.sumit.assignment_indiagold.dto.response;

import com.sumit.assignment_indiagold.enums.NotificationChannel;
import com.sumit.assignment_indiagold.enums.NotificationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChannelStatusResponse {

    private NotificationChannel channel;
    private NotificationStatus status;
}
