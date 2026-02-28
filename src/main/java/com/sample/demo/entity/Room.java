package com.sample.demo.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonBackReference;
import lombok.*;
import java.util.Set;

@Entity
@Table(name = "rooms")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Room {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ward;
    private String roomNumber;
    private String type; // General / ICU / Deluxe

//    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL)
//    private Set<Bed> beds;

    private boolean isDeleted = false;
    private boolean isAvailable = true;

    private boolean deleted = false;
    public void setId(Long id) {
        this.id = id;
    }

}