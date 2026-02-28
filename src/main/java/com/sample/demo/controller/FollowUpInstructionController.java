package com.sample.demo.controller;

import com.sample.demo.entity.FollowUpInstruction;
import com.sample.demo.repository.FollowUpInstructionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/followupinstruction")
public class FollowUpInstructionController {

    @Autowired
    private FollowUpInstructionRepository repo;

    @GetMapping("/search")
    public List<FollowUpInstruction> search(@RequestParam("query") String q) {
        return repo.findByTextContainingIgnoreCaseAndIsDeletedFalse(q);
    }

    @GetMapping("/byIds")
    public List<FollowUpInstruction> byIds(@RequestParam("ids") List<Long> ids) {
        return repo.findAllById(ids);
    }

    @PostMapping
    public FollowUpInstruction create(@RequestBody FollowUpInstruction e) {
        return repo.save(e);
    }

    @PutMapping("/{id}")
    public FollowUpInstruction update(@PathVariable Long id, @RequestBody FollowUpInstruction incoming) {
        return repo.findById(id).map(existing -> {
            existing.setText(incoming.getText());
            existing.setDetails(incoming.getDetails());
            return repo.save(existing);
        }).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.findById(id).map(existing -> {
            try {
                java.lang.reflect.Field f = existing.getClass().getDeclaredField("isDeleted");
                f.setAccessible(true);
                f.setBoolean(existing, true);
            } catch (Exception ex) {
                try { existing.getClass().getMethod("setDeleted", boolean.class).invoke(existing, true); } catch (Exception e) { /* ignore */ }
            }
            return repo.save(existing);
        }).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
    }
}
