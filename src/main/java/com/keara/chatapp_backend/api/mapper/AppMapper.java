package com.keara.chatapp_backend.api.mapper;

import com.keara.chatapp_backend.api.dto.MessageDTO;
import com.keara.chatapp_backend.api.dto.UserDTO;
import com.keara.chatapp_backend.api.model.ChatMessage;
import com.keara.chatapp_backend.api.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface AppMapper {
    AppMapper INSTANCE = Mappers.getMapper(AppMapper.class);

    UserDTO toUserDTO(User user);

    @Mapping(target = "sender", source = "sender")
    @Mapping(target = "receiver", source = "receiver")
    MessageDTO toMessageDTO(ChatMessage msg);
}
