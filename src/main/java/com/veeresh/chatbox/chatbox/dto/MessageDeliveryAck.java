package com.veeresh.chatbox.chatbox.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MessageDeliveryAck {
    @JsonProperty("messageId")
    private  Long MessageId;
}
