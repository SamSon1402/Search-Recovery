package app.picnic.searchrecovery.api;

import app.picnic.searchrecovery.api.dto.SearchEventRequest;
import app.picnic.searchrecovery.api.dto.SearchRequest;
import app.picnic.searchrecovery.api.dto.SearchResponse;
import app.picnic.searchrecovery.service.SearchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @PostMapping("/search")
    public SearchResponse search(
            @Valid @RequestBody SearchRequest request
    ) {
        return searchService.search(request);
    }

    @PostMapping("/search/events")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, Object> event(
            @Valid @RequestBody SearchEventRequest request
    ) {
        // Production direction:
        // Emit into Kafka / experimentation analytics rather than returning
        // only acknowledgement.
        return Map.of(
                "accepted", true,
                "sessionId", request.sessionId(),
                "eventType", request.eventType()
        );
    }
}
