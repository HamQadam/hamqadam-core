package ir.hamqadam.core.model;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NotificationUser {
    private Long chat_id;
    private String username;
    private String full_name;
}
