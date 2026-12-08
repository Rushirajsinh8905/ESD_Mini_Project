package com.esd.placement.service;

import com.esd.placement.dto.*;
import com.esd.placement.entity.*;
import com.esd.placement.exception.ApiException;
import com.esd.placement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PlacementServiceImpl implements PlacementService {
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private final PlacementOfferRepository offerRepository;
    private final PlacementApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final DomainRepository domainRepository;
    private final SpecialisationRepository specialisationRepository;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<OfferSummaryResponse> listOffers(OfferStatus status, Long organisationId,
                                                           String search, int page, int size) {
        PageRequest pageable = pageRequest(page, size, Sort.by(Sort.Direction.ASC, "deadline", "profile"));
        String term = likeOrNull(search);
        Page<PlacementOffer> offers = offerRepository.search(status, organisationId, term, pageable);
        return PagedResponse.from(offers, this::toSummary);
    }

    @Override
    @Transactional(readOnly = true)
    public OfferDetailResponse offerDetails(Long offerId) {
        PlacementOffer offer = loadOffer(offerId);
        Organisation org = offer.getOrganisation();
        List<String> domains = offer.getFilters().stream().map(PlacementFilter::getDomain)
                .filter(Objects::nonNull).map(AcademicDomain::getName).distinct().sorted().toList();
        List<String> specialisations = offer.getFilters().stream().map(PlacementFilter::getSpecialisation)
                .filter(Objects::nonNull).map(Specialisation::getName).distinct().sorted().toList();
        return new OfferDetailResponse(offer.getId(), org.getName(), org.getAddress(), offer.getProfile(),
                offer.getDescription(), offer.getIntake(), offer.getMinimumGrade(), offer.getDeadline(),
                offer.getStatus(), selectedCount(offer.getId()), domains, specialisations);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CandidateResponse> listCandidates(Long offerId, Long domainId, Long specialisationId,
                                                            BigDecimal minimumCgpa, CandidateStatusFilter status,
                                                            String search, int page, int size) {
        PlacementOffer offer = loadOffer(offerId);
        if (domainId != null && !domainRepository.existsById(domainId)) {
            throw ApiException.notFound("DOMAIN_NOT_FOUND", "The requested academic domain does not exist.");
        }
        if (specialisationId != null && !specialisationRepository.existsById(specialisationId)) {
            throw ApiException.notFound("SPECIALISATION_NOT_FOUND", "The requested specialisation does not exist.");
        }
        if (minimumCgpa != null && (minimumCgpa.compareTo(BigDecimal.ZERO) < 0 || minimumCgpa.compareTo(BigDecimal.TEN) > 0)) {
            throw ApiException.badRequest("INVALID_GRADE_FILTER", "CGPA filter must be between 0 and 10.");
        }

        CandidateStatusFilter filter = status == null ? CandidateStatusFilter.ALL : status;
        boolean onlyApplicants = switch (filter) {
            case APPLIED, SELECTED, REJECTED, WITHDRAWN -> true;
            default -> false;
        };
        boolean onlyNonApplicants = filter == CandidateStatusFilter.NOT_APPLIED;
        ApplicationStatus applicationStatus = switch (filter) {
            case APPLIED -> ApplicationStatus.APPLIED;
            case SELECTED -> ApplicationStatus.SELECTED;
            case REJECTED -> ApplicationStatus.REJECTED;
            case WITHDRAWN -> ApplicationStatus.WITHDRAWN;
            default -> null;
        };

        Page<Student> pageOfStudents = studentRepository.findCandidates(offerId, domainId, specialisationId,
                minimumCgpa, likeOrNull(search), onlyApplicants, onlyNonApplicants, applicationStatus,
                pageRequest(page, size, Sort.by(Sort.Order.desc("cgpa"), Sort.Order.asc("rollNumber"))));
        List<Long> studentIds = pageOfStudents.getContent().stream().map(Student::getId).toList();
        Map<Long, PlacementApplication> applications = studentIds.isEmpty() ? Map.of()
                : applicationRepository.findByOffer_IdAndStudent_IdIn(offerId, studentIds).stream()
                .collect(java.util.stream.Collectors.toMap(a -> a.getStudent().getId(), a -> a));

        return PagedResponse.from(pageOfStudents, student -> toCandidate(offer, student, applications.get(student.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FilterOptionResponse> domains() {
        return domainRepository.findAllByOrderByNameAsc().stream()
                .map(domain -> new FilterOptionResponse(domain.getId(), domain.getName(), null)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FilterOptionResponse> specialisations(Long domainId) {
        List<Specialisation> values;
        if (domainId == null) {
            values = specialisationRepository.findAllByOrderByNameAsc();
        } else {
            if (!domainRepository.existsById(domainId)) {
                throw ApiException.notFound("DOMAIN_NOT_FOUND", "The requested academic domain does not exist.");
            }
            values = specialisationRepository.findAllByDomain_IdOrderByNameAsc(domainId);
        }
        return values.stream().map(value -> new FilterOptionResponse(value.getId(), value.getName(), value.getDomain().getId())).toList();
    }

    @Override
    @Transactional
    public ApplicationActionResponse selectApplication(Long offerId, Long applicationId) {
        PlacementOffer offer = lockOffer(offerId);
        ensureAcceptingSelections(offer);
        PlacementApplication application = loadApplication(offerId, applicationId);
        if (application.getStatus() != ApplicationStatus.APPLIED) {
            throw ApiException.conflict("APPLICATION_NOT_PENDING", "Only a pending application can be selected.");
        }
        List<String> reasons = eligibilityReasons(offer, application.getStudent());
        if (!reasons.isEmpty()) {
            throw ApiException.conflict("STUDENT_NOT_ELIGIBLE", "The applicant no longer meets this offer's eligibility criteria.");
        }
        if (selectedCount(offerId) >= offer.getIntake()) {
            throw ApiException.conflict("INTAKE_FULL", "The offer has reached its selection capacity.");
        }
        application.setStatus(ApplicationStatus.SELECTED);
        applicationRepository.saveAndFlush(application);
        return new ApplicationActionResponse(application.getId(), application.getStatus(), LocalDateTime.now(),
                "Student selected for this offer.");
    }

    @Override
    @Transactional
    public ApplicationActionResponse rejectApplication(Long offerId, Long applicationId) {
        lockOffer(offerId);
        PlacementApplication application = loadApplication(offerId, applicationId);
        if (application.getStatus() != ApplicationStatus.APPLIED) {
            throw ApiException.conflict("APPLICATION_NOT_PENDING", "Only a pending application can be rejected.");
        }
        application.setStatus(ApplicationStatus.REJECTED);
        applicationRepository.saveAndFlush(application);
        return new ApplicationActionResponse(application.getId(), application.getStatus(), LocalDateTime.now(),
                "Application marked as not selected.");
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentOfferResponse> studentOffers(String email) {
        Student student = studentByEmail(email);
        List<PlacementOffer> offers = offerRepository.findAllByOrderByDeadlineAsc();
        List<StudentOfferResponse> result = new ArrayList<>();
        for (PlacementOffer offer : offers) {
            PlacementApplication application = applicationRepository.findByOffer_IdAndStudent_Id(offer.getId(), student.getId()).orElse(null);
            List<String> reasons = eligibilityReasons(offer, student);
            result.add(new StudentOfferResponse(offer.getId(), offer.getOrganisation().getName(), offer.getProfile(),
                    offer.getDescription(), offer.getIntake(), offer.getMinimumGrade(), offer.getDeadline(), offer.getStatus(),
                    reasons.isEmpty(), reasons.isEmpty() ? "Meets the academic criteria" : String.join("; ", reasons),
                    application == null ? null : application.getId(), application == null ? null : application.getStatus()));
        }
        return result;
    }

    @Override
    @Transactional
    public ApplicationActionResponse apply(String email, Long offerId, ApplyRequest request) {
        Student student = studentByEmail(email);
        PlacementOffer offer = loadOffer(offerId);
        ensureAcceptingApplications(offer);
        List<String> reasons = eligibilityReasons(offer, student);
        if (!reasons.isEmpty()) {
            throw ApiException.conflict("STUDENT_NOT_ELIGIBLE", String.join("; ", reasons));
        }
        PlacementApplication application = applicationRepository.findByOffer_IdAndStudent_Id(offerId, student.getId()).orElse(null);
        if (application != null && application.getStatus() != ApplicationStatus.WITHDRAWN) {
            throw ApiException.conflict("APPLICATION_ALREADY_EXISTS", "You already have an application for this offer.");
        }
        if (application == null) {
            application = new PlacementApplication();
            application.setOffer(offer);
            application.setStudent(student);
        }
        application.setResumeUrl(request.resumeUrl().trim());
        application.setStatement(request.statement().trim());
        application.setStatus(ApplicationStatus.APPLIED);
        application.setComments(null);
        application.setAppliedAt(LocalDateTime.now());
        applicationRepository.saveAndFlush(application);
        return new ApplicationActionResponse(application.getId(), application.getStatus(), application.getAppliedAt(),
                "Application submitted.");
    }

    @Override
    @Transactional
    public ApplicationActionResponse withdraw(String email, Long offerId) {
        Student student = studentByEmail(email);
        PlacementApplication application = applicationRepository.findByOffer_IdAndStudent_Id(offerId, student.getId())
                .orElseThrow(() -> ApiException.notFound("APPLICATION_NOT_FOUND", "You have no application for this offer."));
        if (application.getStatus() != ApplicationStatus.APPLIED) {
            throw ApiException.conflict("APPLICATION_NOT_PENDING", "Only a pending application can be withdrawn.");
        }
        application.setStatus(ApplicationStatus.WITHDRAWN);
        application.setComments("Withdrawn by student.");
        applicationRepository.saveAndFlush(application);
        return new ApplicationActionResponse(application.getId(), application.getStatus(), LocalDateTime.now(),
                "Application withdrawn.");
    }

    private OfferSummaryResponse toSummary(PlacementOffer offer) {
        return new OfferSummaryResponse(offer.getId(), offer.getOrganisation().getName(), offer.getProfile(),
                offer.getDescription(), offer.getIntake(), offer.getMinimumGrade(), offer.getDeadline(), offer.getStatus(),
                selectedCount(offer.getId()));
    }

    private CandidateResponse toCandidate(PlacementOffer offer, Student student, PlacementApplication application) {
        List<String> reasons = eligibilityReasons(offer, student);
        return new CandidateResponse(student.getId(), student.getRollNumber(), student.getFullName(), student.getEmail(),
                student.getCgpa(), student.getGraduationYear(), student.getDomain().getName(), student.getSpecialisation().getName(),
                reasons.isEmpty(), reasons, application == null ? null : application.getId(),
                application == null ? null : application.getStatus(), application == null ? null : application.getAppliedAt(),
                application == null ? null : application.getResumeUrl(), application == null ? null : application.getStatement());
    }

    private List<String> eligibilityReasons(PlacementOffer offer, Student student) {
        List<String> reasons = new ArrayList<>();
        if (student.getCgpa().compareTo(offer.getMinimumGrade()) < 0) {
            reasons.add("CGPA is below the offer minimum of " + offer.getMinimumGrade().stripTrailingZeros().toPlainString());
        }
        Set<Long> allowedDomains = new HashSet<>();
        Set<Long> allowedSpecialisations = new HashSet<>();
        for (PlacementFilter filter : offer.getFilters()) {
            if (filter.getDomain() != null) allowedDomains.add(filter.getDomain().getId());
            if (filter.getSpecialisation() != null) allowedSpecialisations.add(filter.getSpecialisation().getId());
        }
        if (!allowedDomains.isEmpty() && !allowedDomains.contains(student.getDomain().getId())) {
            reasons.add("Academic domain is outside the offer criteria");
        }
        if (!allowedSpecialisations.isEmpty() && !allowedSpecialisations.contains(student.getSpecialisation().getId())) {
            reasons.add("Specialisation is outside the offer criteria");
        }
        return reasons;
    }

    private void ensureAcceptingApplications(PlacementOffer offer) {
        if (offer.getStatus() != OfferStatus.OPEN) {
            throw ApiException.conflict("OFFER_CLOSED", "This placement offer is closed.");
        }
        if (offer.getDeadline().isBefore(LocalDate.now())) {
            throw ApiException.conflict("APPLICATION_DEADLINE_PASSED", "The application deadline has passed.");
        }
    }

    private void ensureAcceptingSelections(PlacementOffer offer) {
        ensureAcceptingApplications(offer);
    }

    private PlacementOffer loadOffer(Long id) {
        return offerRepository.findWithOrganisationById(id)
                .orElseThrow(() -> ApiException.notFound("OFFER_NOT_FOUND", "Placement offer " + id + " was not found."));
    }

    private PlacementOffer lockOffer(Long id) {
        return offerRepository.findByIdForUpdate(id)
                .orElseThrow(() -> ApiException.notFound("OFFER_NOT_FOUND", "Placement offer " + id + " was not found."));
    }

    private PlacementApplication loadApplication(Long offerId, Long applicationId) {
        return applicationRepository.findByIdAndOffer_Id(applicationId, offerId)
                .orElseThrow(() -> ApiException.notFound("APPLICATION_NOT_FOUND", "Application " + applicationId + " was not found for this offer."));
    }

    private Student studentByEmail(String email) {
        return studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> ApiException.notFound("STUDENT_NOT_FOUND", "The signed-in student was not found."));
    }

    private long selectedCount(Long offerId) {
        return applicationRepository.countByOffer_IdAndStatus(offerId, ApplicationStatus.SELECTED);
    }

    private static PageRequest pageRequest(int page, int size, Sort sort) {
        if (page < 0) throw ApiException.badRequest("INVALID_PAGE", "Page must be 0 or greater.");
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw ApiException.badRequest("INVALID_PAGE_SIZE", "Page size must be between 1 and " + MAX_PAGE_SIZE + ".");
        }
        return PageRequest.of(page, size, sort);
    }

    private static String likeOrNull(String value) {
        return value == null || value.isBlank() ? null : "%" + value.trim().toLowerCase(Locale.ROOT) + "%";
    }
}
