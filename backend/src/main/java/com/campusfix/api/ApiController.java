package com.campusfix.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class ApiController {
    private final IssueRepository repository;
    private final AiService aiService;
    public ApiController(IssueRepository repository, AiService aiService){this.repository=repository;this.aiService=aiService;}

    @GetMapping("/issues") public List<Issue> all(@RequestParam(required=false) String status,@RequestParam(required=false) String q){
        List<Issue> items = (status==null||status.isBlank()) ? repository.findAllByOrderByCreatedAtDesc() : repository.findByStatusIgnoreCaseOrderByCreatedAtDesc(status);
        if(q==null||q.isBlank()) return items;
        String term=q.toLowerCase(); return items.stream().filter(i -> safe(i.getTitle()).contains(term)||safe(i.getDescription()).contains(term)||safe(i.getLocation()).contains(term)||safe(i.getCategory()).contains(term)).toList();
    }
    @GetMapping("/issues/{id}") public Issue get(@PathVariable Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Issue not found"));}
    @PostMapping("/issues") @ResponseStatus(HttpStatus.CREATED) public Issue create(@RequestBody Issue issue){
        if(blank(issue.getTitle())||blank(issue.getDescription())||blank(issue.getLocation())||blank(issue.getReporter())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Title, description, location and reporter are required");
        Map<String,String> ai=aiService.analyze(issue.getTitle()+". "+issue.getDescription());
        issue.setCategory(ai.get("category")); issue.setAiSuggestion(ai.get("suggestion"));
        if(blank(issue.getPriority())) issue.setPriority("MEDIUM"); issue.setStatus("OPEN"); issue.setId(null); return repository.save(issue);
    }
    @PatchMapping("/issues/{id}") public Issue update(@PathVariable Long id,@RequestBody Map<String,String> changes){
        Issue issue=get(id);
        if(changes.containsKey("status")){String s=changes.get("status").toUpperCase(); if(!List.of("OPEN","IN_PROGRESS","RESOLVED").contains(s)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid status"); issue.setStatus(s);}
        if(changes.containsKey("priority")){String p=changes.get("priority").toUpperCase(); if(!List.of("LOW","MEDIUM","HIGH","URGENT").contains(p)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid priority"); issue.setPriority(p);}
        return repository.save(issue);
    }
    @DeleteMapping("/issues/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){repository.delete(get(id));}
    @GetMapping("/dashboard") public Map<String,Long> dashboard(){List<Issue> all=repository.findAll();return Map.of("total",(long)all.size(),"open",count(all,"OPEN"),"inProgress",count(all,"IN_PROGRESS"),"resolved",count(all,"RESOLVED"));}
    @PostMapping("/ai/analyze") public Map<String,String> analyze(@RequestBody Map<String,String> body){if(blank(body.get("text")))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Text is required");return aiService.analyze(body.get("text"));}
    private long count(List<Issue> list,String status){return list.stream().filter(i->status.equals(i.getStatus())).count();}
    private boolean blank(String s){return s==null||s.isBlank();}
    private String safe(String s){return s==null?"":s.toLowerCase();}
}
