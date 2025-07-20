package ir.hamqadam.core.model;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SendMessageRequest {
    private String recipient; // email or telegramId (as string)
    private String message;
}
