package com.nyayavoice.nyayavoice.service;

import org.springframework.stereotype.Service;

@Service
public class FallbackLawyerService {

    public String generateFallback(String side, String opponentArgument) {
        if (side == null || side.isBlank()) {
            side = "defence";
        }

        if (opponentArgument == null || opponentArgument.isBlank()) {
            opponentArgument = "the opposing submission";
        }

        return """
My Lord, on behalf of the %s side, I respectfully submit that the opposing argument is legally unsustainable.

The submission advanced by the other side — "%s" — is incomplete and fails to satisfy constitutional scrutiny.

First, the argument overlooks the fact that constitutional rights are interpreted in light of reasonableness, judicial discipline, and the balance between rights and restrictions.

Second, the opposing side has not established sufficient legal justification or constitutional grounding for the position it advances.

Therefore, I respectfully submit that the argument deserves to be rejected, and the case of the %s side merits stronger consideration.
""".formatted(side, opponentArgument, side);
    }
}