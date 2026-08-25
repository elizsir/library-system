package org.elizsir.infrastructure.postgres.mappers;

import org.elizsir.domain.entities.User;
import org.elizsir.infrastructure.postgres.entities.UserJPA;
import org.springframework.stereotype.Component;

@Component
public class UserJPAMapper {
    public User toModel(UserJPA userJPA){
        return new User(userJPA.getName(), userJPA.getId(), userJPA.getUserRole(), userJPA.getPasswordHash(), userJPA.getCreatedAt(), userJPA.isDeleted());
    }

    public UserJPA toJPA(User user){
        return new UserJPA(user.getName(), user.getId(), user.getPasswordHash(), user.getUserRole(), user.getCreatedAt(), user.isDeleted());
    }
}