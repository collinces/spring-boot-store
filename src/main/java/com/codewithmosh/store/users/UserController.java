package com.codewithmosh.store.controllers;

import com.codewithmosh.store.dtos.ChangePasswordRequest;
import com.codewithmosh.store.dtos.RegisterUserRequest;
import com.codewithmosh.store.dtos.UpdateUserRequest;
import com.codewithmosh.store.dtos.UserDto;
import com.codewithmosh.store.entities.Role;
import com.codewithmosh.store.mappers.UserMapper;
import com.codewithmosh.store.repositories.UserRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;
import java.util.Set;


@RestController
@AllArgsConstructor
@RequestMapping("/users")
public class UserController {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @GetMapping()
    public List<UserDto> getUsers(@RequestParam(required = false, defaultValue = "", name = "sort") String sortmkllm) {
        // if the sorting parameter is not among listed below then sort by name
        if(!Set.of("name", "email").contains(sortmkllm))
            sortmkllm = "name";
        return userRepository.findAll(Sort.by(sortmkllm))// get all users from users table in db and sort by name
                .stream() // we use stream api to map user obj to user dto
                .map(userMapper::userToUserDto) // automatically mapping user to userdto
                .toList(); // map returns a stream obj. here we convert it to a list


    }

    @GetMapping("/{id}")
    // with Generic class ResponseEntity we can customize our http response code
    public ResponseEntity<UserDto> findUserById(@PathVariable long id) {
       var user = userRepository.findById(id).orElse(null);
       if (user == null) {
           return ResponseEntity.notFound().build();
       }

       var userDto = userMapper.userToUserDto(user);
       return ResponseEntity.ok(userDto);
    }

    @PostMapping()
    // @valid annotation will throw an MethodArgumentNotValidException if request is not valid
    // then the handleValidationErrors method will kick in
    // ? means method return anything we want
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterUserRequest request, UriComponentsBuilder uriBuilder) {

        if(userRepository.existsByEmail(request.getEmail())){
            return ResponseEntity.badRequest().body(Map.of("email", "Email is already in use"));
        }

        var user = userMapper.toEntity(request); // mapping request obj to user obj entity
       user.setPassword(passwordEncoder.encode(user.getPassword())); // encode password
        user.setRole(Role.USER);
        userRepository.save(user); // save to database

        var userDto = userMapper.userToUserDto(user); // mapping user to userDto
        var uri = uriBuilder.path("/users/{id}").buildAndExpand(userDto.getId()).toUri();

        return ResponseEntity.created(uri).body(userDto); // returning a 201 http status

    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(@PathVariable(name = "id") long id, @RequestBody UpdateUserRequest request) {
        var user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        userMapper.updateUser(request, user);
        userRepository.save(user);
        var userDto = userMapper.userToUserDto(user);
        return ResponseEntity.ok(userDto);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable(name = "id") long id) {
        var user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        userRepository.delete(user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/change-password")
    public ResponseEntity<Void> changePassword(@PathVariable(name = "id") Long id,
                                               @RequestBody ChangePasswordRequest request) {
        // checking if the user with this id exist
        var user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build(); // return a 404 if not found
        }

        if(!user.getPassword().equals(request.getOldPassword())) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        user.setPassword(request.getNewPassword());
        userRepository.save(user);

        return ResponseEntity.noContent().build(); // 204 http response

    }





}
