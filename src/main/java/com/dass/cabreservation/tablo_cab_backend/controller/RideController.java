package com.dass.cabreservation.tablo_cab_backend.controller;

import com.dass.cabreservation.tablo_cab_backend.exception.ResourceNotFoundException;
import com.dass.cabreservation.tablo_cab_backend.model.*;
import com.dass.cabreservation.tablo_cab_backend.repository.*;
import com.dass.cabreservation.tablo_cab_backend.service.EmailService;

import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/rides")
public class RideController {

    @Autowired
    private RideBookingRepository rideRepository;
    @Autowired
    private VehicleServiceRepository vehicleServiceRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EmailService emailService;

    @Data
    public static class BookingRequest {
        private Long companyId;
        private Long vehicleServiceId;
        private String customerName;
        private String customerEmail;
        private String customerPhone;
        private String pickupAddress;
        private Double pickupLat;
        private Double pickupLon;
        private String dropoffAddress;
        private Double dropoffLat;
        private Double dropoffLon;
        private double estimatedDistanceKm;
        private LocalDateTime scheduledPickupTime; // Optional (null for ASAP)
        private String paymentIntentId;
    }

    @Data
    public static class StatusUpdateRequest {
        private RideStatus status;
        private Integer driverId; // Used when assigning a driver
    }

    // 1. PUBLIC: Create a new ride booking
    @PostMapping
    public RideBooking createBooking(@RequestBody BookingRequest request) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        VehicleService service = vehicleServiceRepository.findById(request.getVehicleServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle service not found"));

        // Find or create customer
        Customer customer = customerRepository.findByEmail(request.getCustomerEmail()).orElseGet(() -> {
            Customer c = new Customer();
            c.setEmail(request.getCustomerEmail());
            c.setName(request.getCustomerName());
            c.setPhone(request.getCustomerPhone());
            return customerRepository.save(c);
        });

        // Calculate dynamic fare: Base Fare + (Distance * PricePerKm)
        double calculatedFare = service.getBaseFare() + (request.getEstimatedDistanceKm() * service.getPricePerKm());

        RideBooking booking = new RideBooking();
        booking.setCompany(company);
        booking.setCustomer(customer);
        booking.setVehicleService(service);
        booking.setPickupAddress(request.getPickupAddress());
        booking.setPickupLat(request.getPickupLat());
        booking.setPickupLon(request.getPickupLon());
        booking.setDropoffAddress(request.getDropoffAddress());
        booking.setDropoffLat(request.getDropoffLat());
        booking.setDropoffLon(request.getDropoffLon());
        booking.setEstimatedDistanceKm(request.getEstimatedDistanceKm());
        booking.setTotalPrice(Math.round(calculatedFare * 100.0) / 100.0); // Round to 2 decimals
        booking.setStatus(RideStatus.PENDING_ASSIGNMENT);
        booking.setScheduledPickupTime(request.getScheduledPickupTime());
        booking.setPaymentIntentId(request.getPaymentIntentId());

        RideBooking savedBooking = rideRepository.save(booking);

        // REAL-TIME PUSH: Notify company dispatchers & drivers via WebSockets
        messagingTemplate.convertAndSend("/topic/company/" + company.getId() + "/rides", savedBooking);

        return savedBooking;
    }

    // 2. ADMIN/DISPATCHER: Get all company rides
    @GetMapping("/company/all")
    public List<RideBooking> getCompanyRides() {
        try {
            User currentUser = getCurrentUser();
            // If Super Admin, show all rides
            if (currentUser.getRole() == Role.SUPER_ADMIN) {
                return rideRepository.findAll();
            }
            // If Company Admin, show only their company's rides
            if (currentUser.getCompany() != null) {
                return rideRepository.findByCompanyIdOrderByIdDesc(currentUser.getCompany().getId());
            }
        } catch (Exception e) {
            // Fallback for MVP testing if token parsing has any hiccup: return all rides
            System.err.println("Auth scope fallback triggered: " + e.getMessage());
        }
        return rideRepository.findAll();
    }

    // 3. PUBLIC: Track ride status by ID (For customer confirmation page)
    @GetMapping("/{id}")
    public RideBooking getRideById(@PathVariable Long id) {
        return rideRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Ride not found"));
    }

    // 4. ADMIN/DRIVER: Update ride status (Assign driver, accept ride, complete
    // trip)
    @PatchMapping("/{id}/status")
    public RideBooking updateRideStatus(@PathVariable Long id, @RequestBody StatusUpdateRequest request) {
        RideBooking ride = rideRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found"));

        if (request.getStatus() != null) {
            ride.setStatus(request.getStatus());
        }

        RideBooking updated = rideRepository.save(ride);

        // ✅ Fire email notifications based on status
        if (updated.getStatus() == RideStatus.CONFIRMED) {
            emailService.sendRideConfirmedNotification(updated);
        } else if (updated.getStatus() == RideStatus.CANCELLED) {
            emailService.sendRideCancelledNotification(updated);
        }

        messagingTemplate.convertAndSend("/topic/company/" + ride.getCompany().getId() + "/rides", updated);

        return updated;
    }

    @GetMapping("/api/public/companies/by-slug/{slug}")
    public Company getCompanyBySlug(@PathVariable String slug) {
        return companyRepository.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
    }

    @Data
    public static class AssignDriverRequest {
        private String assignedDriverName;
    }

    @PatchMapping("/{id}/driver")
    public RideBooking assignDriver(@PathVariable Long id, @RequestBody AssignDriverRequest request) {
        RideBooking ride = rideRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found"));
        ride.setAssignedDriverName(request.getAssignedDriverName());
        return rideRepository.save(ride);
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("No authenticated user found");
        }

        Object principal = auth.getPrincipal();

        // If Spring Security stored the User entity directly
        if (principal instanceof User) {
            return (User) principal;
        }

        // If Spring Security stored the username/email as a String, look it up from the
        // database
        if (principal instanceof String) {
            String email = (String) principal;
            return userRepository.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        }

        // Fallback for UserDetails object
        if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
            String email = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
            return userRepository.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        }

        throw new RuntimeException("Unable to determine current user from principal");
    }
}