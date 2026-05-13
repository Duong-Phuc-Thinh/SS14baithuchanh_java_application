package com.example.ss14baithuchanh.controller;

import com.example.ss14baithuchanh.dto.TransferRequest;
import com.example.ss14baithuchanh.service.BankingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BankController {

    private final BankingService bankingService;

    public BankController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @GetMapping({"/", "/accounts"})
    public String accounts(Model model) {
        model.addAttribute("accounts", bankingService.getAccounts());
        return "accounts";
    }

    @GetMapping("/transfer")
    public String transferForm(Model model) {
        if (!model.containsAttribute("transferRequest")) {
            model.addAttribute("transferRequest", new TransferRequest());
        }
        model.addAttribute("accounts", bankingService.getAccounts());
        return "transfer";
    }

    @PostMapping("/transfer")
    public String transfer(@ModelAttribute TransferRequest transferRequest, RedirectAttributes redirectAttributes) {
        try {
            bankingService.transferMoney(
                    transferRequest.getFromAccountId(),
                    transferRequest.getToAccountId(),
                    transferRequest.getAmount()
            );
            redirectAttributes.addFlashAttribute("message", "Chuyen tien thanh cong.");
            return "redirect:/accounts";
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
            redirectAttributes.addFlashAttribute("transferRequest", transferRequest);
            return "redirect:/transfer";
        }
    }

    @PostMapping("/transfer/simulate-error")
    public String simulateTransferError(@ModelAttribute TransferRequest transferRequest,
                                        RedirectAttributes redirectAttributes) {
        try {
            bankingService.transferMoneyWithFailure(
                    transferRequest.getFromAccountId(),
                    transferRequest.getToAccountId(),
                    transferRequest.getAmount()
            );
            redirectAttributes.addFlashAttribute("message", "Chuyen tien thanh cong.");
            return "redirect:/accounts";
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("error", "Da rollback giao dich: " + exception.getMessage());
            redirectAttributes.addFlashAttribute("transferRequest", transferRequest);
            return "redirect:/transfer";
        }
    }

    @GetMapping("/logs")
    public String logs(Model model) {
        model.addAttribute("logs", bankingService.getLogs());
        return "logs";
    }

    @GetMapping("/cache-demo")
    public String cacheDemo(Model model) {
        boolean sameInstance = bankingService.demonstrateFirstLevelCache(1L);
        model.addAttribute("sameInstance", sameInstance);
        model.addAttribute("accounts", bankingService.getAccounts());
        return "cache-demo";
    }
}
