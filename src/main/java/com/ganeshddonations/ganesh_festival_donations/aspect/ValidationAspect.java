package com.ganeshddonations.ganesh_festival_donations.aspect;


import com.ganeshddonations.ganesh_festival_donations.entity.Donation;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Aspect
@Component
public class ValidationAspect {

    private static final Logger logger = LoggerFactory.getLogger(ValidationAspect.class);

    @Pointcut("@annotation(com.ganeshdontations.annotation.ValidateDonation)")
    public void validateDonationPointcut() {}

    @Before("validateDonationPointcut()")
    public void validateDonationBefore(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();

        for (Object arg : args) {
            if (arg instanceof Donation) {
                Donation donation = (Donation) arg;
                validateDonation(donation);
                break;
            }
        }
    }

    private void validateDonation(Donation donation) {
        logger.info("Validating donation: {}", donation.getId());

        if (donation.getAmount() == null || donation.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Donation amount must be positive");
        }

        if (donation.getDonationType() == null) {
            throw new IllegalArgumentException("Donation type is required");
        }

        if (donation.getPaymentMethod() == null) {
            throw new IllegalArgumentException("Payment method is required");
        }

        if (donation.getDonor() == null) {
            throw new IllegalArgumentException("Donor information is required");
        }

        logger.info("Donation validation successful");
    }
}
