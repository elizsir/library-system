package org.elizsir.presentation.controllers;

import lombok.RequiredArgsConstructor;
import org.elizsir.application.contracts.UserService;
import org.elizsir.application.dto.request.UserRequestDto;
import org.elizsir.application.dto.response.UserResponseDto;
import org.elizsir.infrastructure.security.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    @PostMapping("/clients")
    public ResponseEntity<UserResponseDto> createClient(@RequestBody UserRequestDto userRequestDto){
        return new ResponseEntity<>(userService.createClient(userRequestDto), HttpStatus.CREATED);
    }

    @PostMapping("/admins")
    public ResponseEntity<UserResponseDto> createAdmin(@RequestBody UserRequestDto userRequestDto){
        return new ResponseEntity<>(userService.createAdmin(userRequestDto), HttpStatus.CREATED);
    }

    @DeleteMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity delete(Authentication authentication){
        var userId = getUserId(authentication);
        userService.deleteById(userId);
        return new ResponseEntity(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponseDto> find(Authentication authentication){
        var userId = getUserId(authentication);
        return new ResponseEntity<>(userService.findById(userId), HttpStatus.OK);
    }

    @GetMapping()
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDto>> findAll(){
        return new ResponseEntity<>(userService.findAll(), HttpStatus.OK);
    }

    private UUID getUserId(Authentication authentication) {
        return ((CustomUserDetails) authentication.getPrincipal()).getId();
    }
}