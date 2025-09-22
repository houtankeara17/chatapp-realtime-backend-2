package com.keara.chatapp_backend.api.mapper;

import com.keara.chatapp_backend.api.dto.UserResponse;
import com.keara.chatapp_backend.api.model.User;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
    List<UserResponse> toResponses(List<User> users);
}