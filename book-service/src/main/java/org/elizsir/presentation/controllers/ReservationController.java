package org.elizsir.presentation.controllers;

import lombok.RequiredArgsConstructor;
import org.elizsir.application.contracts.ReservationService;
import org.elizsir.application.dto.request.ReservationRequestDto;
import org.elizsir.application.dto.response.ReservationResponseDto;
import org.elizsir.infrastructure.security.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ReservationResponseDto> create(@RequestBody ReservationRequestDto reservationRequestDto, Authentication authentication){
        UUID userId = getUserId(authentication);
        return new ResponseEntity<>(reservationService.create(reservationRequestDto, userId), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity deleteById(@PathVariable UUID id, Authentication authentication){
        if (isAdmin(authentication) || reservationService.isOwner(id, getUserId(authentication))){
            reservationService.deleteById(id);
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity(HttpStatus.FORBIDDEN);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ReservationResponseDto> findById(@PathVariable UUID id, Authentication authentication){
        if (isAdmin(authentication) || reservationService.isOwner(id, getUserId(authentication))){
            return new ResponseEntity(reservationService.findById(id), HttpStatus.OK);
        } else {
            return new ResponseEntity(HttpStatus.FORBIDDEN);
        }
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ReservationResponseDto>> findAll(Authentication authentication){
        if (isAdmin(authentication)){
            return new ResponseEntity<>(reservationService.findAll(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(reservationService.findByUserId(getUserId(authentication)), HttpStatus.OK);
        }

    }

    private UUID getUserId(Authentication authentication) {
        return ((CustomUserDetails) authentication.getPrincipal()).getId();
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
