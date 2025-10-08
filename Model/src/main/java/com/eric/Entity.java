package com.eric;

import jakarta.persistence.*;

import java.io.Serializable;

@MappedSuperclass
public class Entity<ID> implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", columnDefinition = "integer")
    private ID id;

    public Entity() {
        //constructor implicit
    }

    public ID getId() {
        return id;
    }

    public void setId(ID id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "Entity{" +
                "id=" + id +
                '}';
    }
}
