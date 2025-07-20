package ir.hamqadam.core.controller.dto;

import ir.hamqadam.core.model.NotificationUser;
import lombok.*;

import java.util.List;

@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserListResponse {
    private List<NotificationUser> users;
}
