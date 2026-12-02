package com.example.thymeleaftutorial4.controller;

import com.example.thymeleaftutorial4.service.ContributionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/contributions")
@PreAuthorize("hasAnyRole('ADMIN', 'TREASURER', 'SECRETARY')")
@RequiredArgsConstructor
public class ContributionController {

    private final ContributionService contributionService;

    // View all campaigns / contribution titles
   /* @GetMapping
    public String listCampaigns(Model model) {
        model.addAttribute("campaigns", contributionService.getAllCampaigns());
        return "contributions/list";
    }*/
    @GetMapping
    public String listCampaigns(Model model) {
        model.addAttribute("campaigns", contributionService.getAllCampaigns());
        model.addAttribute("totalRaised", contributionService.getTotalRaised());
        model.addAttribute("campaignCount", contributionService.getCampaignCount());
        return "contributions/list";
    }
    // View details and contributors for a specific campaign
    @GetMapping("/{id}")
    public String viewCampaignDetails(@PathVariable Long id, Model model) {
        model.addAttribute("campaign", contributionService.getCampaignById(id));
        return "contributions/details";
    }

    // Create a new campaign title
    @PostMapping("/campaign/add")
    public String addCampaign(@RequestParam String title,
                              @RequestParam(required = false) String description,
                              @RequestParam(required = false) Double targetAmount) {
        contributionService.createCampaign(title, description, targetAmount);
        return "redirect:/contributions";
    }

    // Add a contributor to a specific campaign
    @PostMapping("/{campaignId}/contributor/add")
    public String addContributor(@PathVariable Long campaignId,
                                 @RequestParam String contributorName,
                                 @RequestParam Double amount,
                                 @RequestParam(required = false) String phoneNumber,
                                 @RequestParam(required = false) String paymentMethod) {
        contributionService.addContributor(campaignId, contributorName, amount, phoneNumber, paymentMethod);
        return "redirect:/contributions/" + campaignId;
    }

    // Delete a campaign
    @PostMapping("/campaign/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TREASURER')")
    public String deleteCampaign(@PathVariable Long id) {
        contributionService.deleteCampaign(id);
        return "redirect:/contributions";
    }
}