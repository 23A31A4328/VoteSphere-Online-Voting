package com.votesphere.controller;

import com.votesphere.dto.Dtos.ResultResponse;
import com.votesphere.dto.Dtos.ResultSummary;
import com.votesphere.service.ResultService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/results")
public class ResultController {
    private final ResultService resultService;

    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }

    @GetMapping
    public List<ResultSummary> published() {
        return resultService.published();
    }

    @GetMapping("/{id}")
    public ResultResponse result(@PathVariable("id") Long id) {
        return resultService.result(id);
    }
}
