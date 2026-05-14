package com.nyayavoice.nyayavoice.service;

import org.springframework.stereotype.Service;

@Service
public class ConstitutionalFallbackLawyerService {

    public String generateFallbackArgument(String opponentArgument, String constitutionContext) {
        String lower = opponentArgument.toLowerCase();

        if (lower.contains("liberty") ||
                lower.contains("life") ||
                lower.contains("detention") ||
                lower.contains("article 21")) {

            return """
                    With respect, counsel's submission must satisfy Article 21 scrutiny. Personal liberty cannot be curtailed except through fair, just and reasonable procedure established by law. If the State action is arbitrary, disproportionate, or contrary to natural justice, it also attracts Article 14 review. The Constitution permits lawful restriction; it does not permit unchecked executive power.
                    """;
        }

        if (lower.contains("equality") ||
                lower.contains("arbitrary") ||
                lower.contains("discrimination") ||
                lower.contains("article 14")) {

            return """
                    With respect, the argument fails the Article 14 test. State action must not be arbitrary, discriminatory, or manifestly unreasonable. Equality before law is not a decorative principle; it is a constitutional limitation on power. If the classification lacks intelligible differentia or rational nexus, judicial review must intervene.
                    """;
        }

        if (lower.contains("speech") ||
                lower.contains("expression") ||
                lower.contains("protest") ||
                lower.contains("article 19")) {

            return """
                    With respect, Article 19 protects liberty of speech and expression, but any restriction must be reasonable, proportionate, and constitutionally justified. The State cannot convert public order into a blanket excuse for suppressing dissent. The restriction must survive judicial review, not merely administrative convenience.
                    """;
        }

        return """
                With respect, counsel's submission is constitutionally incomplete. Every State action must survive the tests of fairness, non-arbitrariness, proportionality, and judicial review. Fundamental rights are not empty promises; they are enforceable limits on power. Unless the restriction is backed by law and constitutional reason, it cannot stand.
                """;
    }
}