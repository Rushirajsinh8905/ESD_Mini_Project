package com.esd.placement.controller;

import com.esd.placement.dto.*;
import com.esd.placement.entity.OfferStatus;
import com.esd.placement.service.PlacementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminPlacementController {
    private final PlacementService service;

    @GetMapping("/offers")
    public PagedResponse<OfferSummaryResponse> offers(
            @RequestParam(required = false) OfferStatus status,
            @RequestParam(required = false) Long organisationId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.listOffers(status, organisationId, search, page, size);
    }

    @GetMapping("/offers/{offerId}")
    public OfferDetailResponse offerDetails(@PathVariable Long offerId) {
        return service.offerDetails(offerId);
    }

    @GetMapping("/offers/{offerId}/candidates")
    public PagedResponse<CandidateResponse> candidates(
            @PathVariable Long offerId,
            @RequestParam(required = false) Long domainId,
            @RequestParam(required = false) Long specialisationId,
            @RequestParam(required = false) BigDecimal minimumCgpa,
            @RequestParam(defaultValue = "ALL") CandidateStatusFilter applicationStatus,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.listCandidates(offerId, domainId, specialisationId, minimumCgpa,
                applicationStatus, search, page, size);
    }

    @GetMapping("/domains")
    public List<FilterOptionResponse> domains() {
        return service.domains();
    }

    @GetMapping("/specialisations")
    public List<FilterOptionResponse> specialisations(@RequestParam(required = false) Long domainId) {
        return service.specialisations(domainId);
    }

    @PutMapping("/offers/{offerId}/applications/{applicationId}/select")
    public ApplicationActionResponse select(@PathVariable Long offerId, @PathVariable Long applicationId) {
        return service.selectApplication(offerId, applicationId);
    }

    @PutMapping("/offers/{offerId}/applications/{applicationId}/reject")
    public ApplicationActionResponse reject(@PathVariable Long offerId, @PathVariable Long applicationId) {
        return service.rejectApplication(offerId, applicationId);
    }
}
