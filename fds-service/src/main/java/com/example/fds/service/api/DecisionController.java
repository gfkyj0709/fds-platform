package com.example.fds.service.api;

import com.example.fds.core.model.Decision;
import com.example.fds.service.app.DecisionAppService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/fds")
public class DecisionController {
  private final DecisionAppService decisionAppService;

  public DecisionController(DecisionAppService decisionAppService) {
    this.decisionAppService = decisionAppService;
  }

  @PostMapping("/decision")
  public Decision decide(@RequestBody @Valid DecisionRequest req) {
    return decisionAppService.decide(req);
  }
}
