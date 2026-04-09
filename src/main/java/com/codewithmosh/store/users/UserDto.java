/*a DTO(Data Transfer Object) is a simple java object used to transfer data between different layers of an
* application */
package com.codewithmosh.store.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class UserDto {
    private Long id;
    private String name;
    private String email;

}
