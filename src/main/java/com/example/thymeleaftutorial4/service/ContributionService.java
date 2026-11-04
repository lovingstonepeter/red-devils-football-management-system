package com.example.thymeleaftutorial4.service;

import com.example.thymeleaftutorial4.entity.ContributionCampaign;
import com.example.thymeleaftutorial4.entity.ContributorRecord;
import com.example.thymeleaftutorial4.repository.ContributionCampaignRepository;
import com.example.thymeleaftutorial4.repository.ContributorRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ContributionService {

    private final ContributionCampaignRepository campaignRepository;
    private final ContributorRecordRepository contributorRepository;

    public List<ContributionCampaign> getAllCampaigns() {
        return campaignRepository.findAll();
    }

    public ContributionCampaign getCampaignById(Long id) {
        return campaignRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Campaign not found with ID: " + id));
    }

    public void createCampaign(String title, String description, Double targetAmount) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Campaign title is required.");
        }
        if (campaignRepository.existsByTitle(title.trim())) {
            throw new IllegalArgumentException("A campaign with this title already exists.");
        }

        ContributionCampaign campaign = new ContributionCampaign();
        campaign.setTitle(title.trim());
        campaign.setDescription(description != null ? description.trim() : "");
        campaign.setTargetAmount(targetAmount != null ? targetAmount : 0.0);

        campaignRepository.save(campaign);
    }

    public void addContributor(Long campaignId, String contributorName, Double amount, String phoneNumber, String paymentMethod) {
        ContributionCampaign campaign = getCampaignById(campaignId);

        if (contributorName == null || contributorName.isBlank()) {
            throw new IllegalArgumentException("Contributor name is required.");
        }
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("A valid contribution amount is required.");
        }

        ContributorRecord record = new ContributorRecord();
        record.setContributorName(contributorName.trim());
        record.setAmount(amount);
        record.setPhoneNumber(phoneNumber != null ? phoneNumber.trim() : "");
        record.setPaymentMethod(paymentMethod != null ? paymentMethod.trim() : "Cash");
        record.setCampaign(campaign);

        contributorRepository.save(record);
    }

    public void deleteCampaign(Long id) {
        campaignRepository.deleteById(id);
    }
    // Calculate total funds raised across all campaigns
    public Double getTotalRaised() {
        return contributorRepository.findAll()
                .stream()
                .mapToDouble(com.example.thymeleaftutorial4.entity.ContributorRecord::getAmount)
                .sum();
    }

    // Get total number of campaigns
    public long getCampaignCount() {
        return campaignRepository.count();
    }
}