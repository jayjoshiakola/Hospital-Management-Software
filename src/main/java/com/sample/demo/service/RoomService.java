package com.sample.demo.service;

import com.sample.demo.entity.Room;
import com.sample.demo.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RoomService {

    @Autowired
    private RoomRepository repository;

    public List<Room> findAll() {
        return repository.findAll();
    }

    public Room save(Room entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Room findById(Long id) {
        return repository.findById(id).orElse(null);
    }
}