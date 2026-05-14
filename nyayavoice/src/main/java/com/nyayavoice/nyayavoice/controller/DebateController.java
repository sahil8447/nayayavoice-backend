package com.nyayavoice.nyayavoice.controller;

import com.nyayavoice.nyayavoice.model.DebateRequest;
import com.nyayavoice.nyayavoice.model.DebateResponse;
import com.nyayavoice.nyayavoice.service.DebateService;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/debate")
public class DebateController {

    private final DebateService debateService;

    public DebateController(DebateService debateService) {
        this.debateService = debateService;
    }

    @PostMapping
    public DebateResponse debate(@RequestBody DebateRequest request) throws Exception {
        return debateService.generateArgument(
                request.getUserId(),
                request.getSide(),
                request.getOpponentArgument()
        );
    }
}