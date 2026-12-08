package com.esd.placement.service;

import com.esd.placement.dto.*;
import com.esd.placement.entity.OfferStatus;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;

public interface PlacementService {
    PagedResponse<OfferSummaryResponse> listOffers(OfferStatus status, Long organisationId,
                                                    String search, int page, int size);
    OfferDetailResponse offerDetails(Long offerId);
    PagedResponse<CandidateResponse> listCandidates(Long offerId, Long domainId, Long specialisationId,
                                                     BigDecimal minimumCgpa, CandidateStatusFilter status,
                                                     String search, int page, int size);
    List<FilterOptionResponse> domains();
    List<FilterOptionResponse> specialisations(Long domainId);
    ApplicationActionResponse selectApplication(Long offerId, Long applicationId);
    ApplicationActionResponse rejectApplication(Long offerId, Long applicationId);
    List<StudentOfferResponse> studentOffers(String email);
    ApplicationActionResponse apply(String email, Long offerId, ApplyRequest request);
    ApplicationActionResponse withdraw(String email, Long offerId);
}
