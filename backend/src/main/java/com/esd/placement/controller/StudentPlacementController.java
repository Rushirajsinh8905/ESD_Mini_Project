package com.esd.placement.controller;

import com.esd.placement.dto.ApplicationActionResponse;
import com.esd.placement.dto.ApplyRequest;
import com.esd.placement.dto.StudentOfferResponse;
import com.esd.placement.service.PlacementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentPlacementController {
    private final PlacementService service;

    @GetMapping("/offers")
    public List<StudentOfferResponse> offers(@AuthenticationPrincipal OidcUser user) {
        return service.studentOffers(user.getEmail());
    }

    @PostMapping("/offers/{offerId}/applications")
    public ApplicationActionResponse apply(@AuthenticationPrincipal OidcUser user,
                                           @PathVariable Long offerId,
                                           @Valid @RequestBody ApplyRequest request) {
        return service.apply(user.getEmail(), offerId, request);
    }

    @DeleteMapping("/offers/{offerId}/applications")
    public ApplicationActionResponse withdraw(@AuthenticationPrincipal OidcUser user,
                                              @PathVariable Long offerId) {
        return service.withdraw(user.getEmail(), offerId);
    }
}
