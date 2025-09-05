package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Entities.User;

public class UserMapper {
    public static UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullname(user.getFullname());
        dto.setMobile(user.getMobile());
        dto.setCode(user.getCode());
        dto.setGender(user.getGender());
        dto.setAddress(user.getAddress());
        dto.setStatus(user.isStatus());
        return dto;
    }
}
