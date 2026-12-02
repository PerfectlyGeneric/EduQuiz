package org.uvt.eduquiz.DTO;

import org.uvt.eduquiz.entity.enums.RoleEnum;

public record UserDto(Long id,
                      String name,
                      String email,
                      RoleEnum role,
                      Boolean active) {
}
