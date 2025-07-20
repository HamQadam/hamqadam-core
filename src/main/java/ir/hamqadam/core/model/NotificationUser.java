package ir.hamqadam.core.model;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NotificationUser {
    private Long chatId;
    private String username;
    private String fullName;
}
