package com.accenture.capstone.service;

import com.accenture.capstone.dto.ai.AiProductSuggestion;
import com.accenture.capstone.dto.ai.RecommendationReq;
import com.accenture.capstone.dto.ai.RecommendationRes;
import com.accenture.capstone.entity.Customer;
import com.accenture.capstone.entity.InsuranceProduct;
import com.accenture.capstone.entity.PolicyRecommendation;
import com.accenture.capstone.repository.CustomerPolicyRepo;
import com.accenture.capstone.repository.CustomerRepo;
import com.accenture.capstone.repository.InsuranceProductRepo;
import com.accenture.capstone.repository.PolicyRecommendationRepo;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AiRecommendationService {

    private final ChatClient chatClient;
    private final CustomerRepo customerRepo;
    private final InsuranceProductRepo productRepo;
    private final CustomerPolicyRepo policyRepo;
    private final PolicyRecommendationRepo recommendationRepo;

    @Value("${spring.ai.bedrock.converse.chat.options.model:global.anthropic.claude-haiku-4-5-20251001-v1:0}")
    private String configuredModelName;

    public AiRecommendationService(
            ChatClient.Builder chatClientBuilder,
            CustomerRepo customerRepo,
            InsuranceProductRepo productRepo,
            CustomerPolicyRepo policyRepo,
            PolicyRecommendationRepo recommendationRepo) {
        this.chatClient = chatClientBuilder.build();
        this.customerRepo = customerRepo;
        this.productRepo = productRepo;
        this.policyRepo = policyRepo;
        this.recommendationRepo = recommendationRepo;
    }

    @Transactional
    public List<RecommendationRes> generateRecommendations(String email, RecommendationReq req) {
        Customer customer = customerRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + email));

        // 1. Resolve DOB (request override or customer profile) and calculate age via Java Time API
        LocalDate effectiveDob = Optional.ofNullable(req)
                .map(RecommendationReq::dateOfBirth)
                .orElse(customer.getDateOfBirth());

        LocalDate today = LocalDate.now();
        if (effectiveDob == null || effectiveDob.isAfter(today)) {
            throw new IllegalStateException("Valid Date of Birth is required to calculate eligibility");
        }
        int customerAge = Period.between(effectiveDob, today).getYears();

        // 2. Retrieve owned product IDs and filter active + age-eligible + unowned DB products
        Set<Long> ownedProductIds = policyRepo.findByCustomerCustomerId(customer.getCustomerId()).stream()
                .map(cp -> cp.getProduct().getProductId())
                .collect(Collectors.toSet());

        List<InsuranceProduct> eligibleProducts = productRepo.findByActiveTrue().stream()
                .filter(p -> !ownedProductIds.contains(p.getProductId()))
                .filter(p -> customerAge >= p.getMinEntryAge() && customerAge <= p.getMaxEntryAge())
                .toList();

        if (eligibleProducts.isEmpty()) {
            throw new IllegalStateException("No eligible unowned insurance products available for your age");
        }

        // Map by productCode to strictly validate AI output against DB catalog
        Map<String, InsuranceProduct> eligibleByCode = eligibleProducts.stream()
                .collect(Collectors.toMap(InsuranceProduct::getProductCode, Function.identity()));

        String catalogJson = eligibleProducts.stream()
                .map(p -> """
                        - productCode: %s | name: %s | type: %s | termYears: %d | frequency: %s | premium: %s | sumInsured: %s
                        """.formatted(
                        p.getProductCode(), p.getPolicyName(), p.getPolicyType(),
                        p.getPolicyTermYears(), p.getPremiumFrequency(),
                        p.getPremiumAmount(), p.getSumInsured()))
                .collect(Collectors.joining());

        String goals = extractText(req != null ? req.insuranceGoals() : null, "General financial protection");
        String prefTerm = (req != null && req.preferredTermYears() != null)
                ? req.preferredTermYears() + " years" : "Any";
        String prefType = extractText(req != null ? req.preferredPolicyType() : null, "Any");

        // 3. Call Spring AI ChatClient with structured output mapped to Java 21 record list
        List<AiProductSuggestion> aiSuggestions = chatClient.prompt()
                .system("""
                        You are an insurance advisor for HealthDekho.
                        Recommend ONLY products from the provided Eligible Catalog.
                        Never invent product codes or modify numbers.
                        Return 1 to 3 best matching products with a clear recommendationReason and suitabilityDescription (e.g., HIGH / MEDIUM fit and why).
                        """)
                .user("""
                        Customer Profile & Preferences:
                        - Calculated Age: %d years
                        - Insurance Goals: %s
                        - Preferred Term: %s
                        - Preferred Policy Type: %s

                        Eligible Catalog (ONLY choose from these productCode values):
                        %s
                        """.formatted(customerAge, goals, prefTerm, prefType, catalogJson))
                .call()
                .entity(new ParameterizedTypeReference<List<AiProductSuggestion>>() {});

        if (aiSuggestions == null || aiSuggestions.isEmpty()) {
            throw new IllegalStateException("AI did not return any policy recommendations");
        }

        // 4. Filter out any hallucinated codes, deduplicate, and persist to policy_recommendations
        List<PolicyRecommendation> entitiesToSave = aiSuggestions.stream()
                .filter(s -> s.productCode() != null && eligibleByCode.containsKey(s.productCode()))
                .collect(Collectors.toMap(
                        AiProductSuggestion::productCode,
                        Function.identity(),
                        (first, dup) -> first))
                .values().stream()
                .map(s -> {
                    PolicyRecommendation rec = new PolicyRecommendation();
                    rec.setCustomer(customer);
                    rec.setProduct(eligibleByCode.get(s.productCode()));
                    rec.setCustomerGoal(goals);
                    rec.setCustomerAge(customerAge);
                    rec.setRecommendationReason(s.recommendationReason());
                    rec.setSuitabilityDescription(s.suitabilityDescription());
                    rec.setAiModel(configuredModelName);
                    return rec;
                })
                .toList();

        if (entitiesToSave.isEmpty()) {
            throw new IllegalStateException("AI recommendations did not match any eligible catalog products");
        }

        return recommendationRepo.saveAll(entitiesToSave).stream()
                .map(RecommendationRes::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RecommendationRes> getCustomerRecommendationHistory(String email) {
        Customer customer = customerRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + email));
        return recommendationRepo.findByCustomerCustomerIdOrderByCreatedAtDesc(customer.getCustomerId()).stream()
                .map(RecommendationRes::from)
                .toList();
    }

    // Java 21 pattern matching with instanceof
    private String extractText(Object input, String fallback) {
        if (input instanceof String text && !text.isBlank()) {
            return text.trim();
        }
        return fallback;
    }
}